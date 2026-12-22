# Problemas encontrados

Base del apartado "Problemas encontrados y solución a los mismos" de la memoria. Se añade una fila cada vez que algo real cuesta más de lo esperado: un error que tarda en resolverse, una API que no funciona como se pensaba o una decisión que hay que cambiar.

| Fecha | Persona | Historia | Problema | Causa | Solución |
| --- | --- | --- | --- | --- | --- |
| 2026-12-20 | Guillermo | TT-01 | No se puede proteger `main` en GitHub: la API responde "Upgrade to GitHub Pro or make this repository public". | La protección de ramas en repositorios privados exige GitHub Pro, y el Student Developer Pack no se pudo conseguir. | Mientras el repo sea privado, la norma se hace cumplir con un hook de Claude Code (`.claude/hooks/proteger-main.sh`) y con revisión en cada PR. Al final se hace público y se protege `main` (D7). |
