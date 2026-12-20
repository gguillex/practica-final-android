#!/usr/bin/env bash
# Hook PreToolUse de Claude Code para los comandos de Bash.
#
# Hace cumplir dos normas del equipo que GitHub no puede imponer mientras el
# repositorio sea privado y sin GitHub Pro (decisión D7):
#   1. Nada de commits ni pushes directos a main, ni push --force.
#   2. Sin atribución a Claude en los commits ni en las PRs.
#
# Recibe por la entrada estándar el JSON de la llamada a la herramienta.
# Salir con código 2 bloquea el comando y el texto de stderr le llega a Claude.

entrada=$(cat)

# Extrae el comando. Si jq no está instalado, se analiza el JSON entero:
# puede dar algún falso positivo, pero nunca deja pasar un comando prohibido.
if command -v jq >/dev/null 2>&1; then
  comando=$(printf '%s' "$entrada" | jq -r '.tool_input.command // ""')
else
  comando=$entrada
fi

bloquear() {
  echo "Bloqueado por .claude/hooks/proteger-main.sh: $1" >&2
  exit 2
}

directorio=${CLAUDE_PROJECT_DIR:-.}
rama_actual=$(git -C "$directorio" branch --show-current 2>/dev/null)

# 1. Atribución a Claude en commits o PRs.
if printf '%s' "$comando" | grep -Eq 'git[[:space:]]+commit|gh[[:space:]]+pr[[:space:]]+(create|edit)'; then
  if printf '%s' "$comando" | grep -Eiq 'co-authored-by:.*claude|noreply@anthropic\.com|generated with \[?claude'; then
    bloquear "el equipo no añade atribución a Claude en commits ni PRs. Quita la línea Co-Authored-By o 'Generated with Claude Code'."
  fi
fi

# 2. Commits en main. Se permite si el mismo comando crea antes otra rama.
if printf '%s' "$comando" | grep -Eq 'git[[:space:]]+commit' && [ "$rama_actual" = "main" ]; then
  if ! printf '%s' "$comando" | grep -Eq 'git[[:space:]]+(switch[[:space:]]+(-c|--create)|checkout[[:space:]]+-b)'; then
    bloquear "estás en main. Crea antes una rama: git switch -c feature/<ID>-<descripcion>."
  fi
fi

if printf '%s' "$comando" | grep -Eq 'git[[:space:]]+push'; then
  # 3. Push forzado (se permite --force-with-lease fuera de main).
  if printf '%s' "$comando" | grep -Eq -- '(^|[[:space:]])(--force|-f)([[:space:]]|$|")'; then
    bloquear "no se hace push --force. Si necesitas reescribir tu rama, usa --force-with-lease y nunca sobre main."
  fi
  # 4. Push a main, explícito (origin main, HEAD:main) o implícito desde main.
  if printf '%s' "$comando" | grep -Eq 'git[[:space:]]+push[^;&|]*([[:space:]]|:)main([[:space:]]|$|;|&|\||")'; then
    bloquear "no se hace push a main. Sube tu rama y abre una PR."
  fi
  if [ "$rama_actual" = "main" ] && ! printf '%s' "$comando" | grep -Eq 'git[[:space:]]+push[^;&|]*[[:space:]](feature|fix|docs|chore)/'; then
    bloquear "estás en main. Cambia a tu rama antes de hacer push."
  fi
fi

exit 0
