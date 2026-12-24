# Cómo subir AETHERIUM-MOB-LEVELS a GitHub

Repo destino: https://github.com/darcus0esp435-sketch/Aetherium.mobs-levels-

## Opción A — Subir el proyecto completo (recomendado)

En tu PC (con Git instalado):

```bash
# 1) Clonar el repo vacío / actual
git clone https://github.com/darcus0esp435-sketch/Aetherium.mobs-levels-.git
cd Aetherium.mobs-levels-

# 2) Crear rama de trabajo
git checkout -b ci/github-actions

# 3) Borrar el zip suelto si estorba (opcional) y copiar TODO el proyecto aquí
#    (archivos: build.gradle.kts, src/, .github/, gradlew, etc.)

# 4) Commit y push
git add .
git commit -m "ci: proyecto completo + GitHub Actions (Java 21 / Paper 1.21.4)"
git push -u origin ci/github-actions
```

Luego en GitHub: Actions → debería aparecer **Build AETHERIUM-MOB-LEVELS**.

## Opción B — Solo el workflow (si el código ya está en main)

1. En el repo → Add file → Create new file  
2. Ruta: `.github/workflows/build.yml`  
3. Pega el contenido de ese archivo del proyecto  
4. Commit a `main` o a una rama `ci/github-actions`

## Opción C — Decirle a ChatGPT

1. Abre el repo en el navegador  
2. Pega el prompt de `docs/CHATGPT-PROMPT.md`  
3. Pídele el YAML del Action y que te diga los pasos de push  

## Verificar

- Actions → último run → verde  
- Artifacts → descarga `AETHERIUM-MOB-LEVELS-*.jar`  
- Copia el JAR a `plugins/` de tu servidor Paper 1.21.4  
