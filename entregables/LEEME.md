# Entregables

Aqui va el APK firmado que pide la evaluacion.

## Como dejarlo listo

```bash
gradlew.bat assembleRelease
```

Luego copiar `app/build/outputs/apk/release/app-release.apk` a esta carpeta y commitearlo:

```bash
copy app\build\outputs\apk\release\app-release.apk entregables\app-release.apk
git add entregables/app-release.apk
```

La carpeta `app/build/` esta ignorada por git, por eso el APK se copia aqui: asi queda
versionado junto a la llave `keystore/mpaz-neb-release.jks` y a `keystore.properties`.

## Verificar que quedo firmado

```bash
apksigner verify --print-certs entregables/app-release.apk
```

Debe mostrar el certificado con `CN=MPAZ NEB, O=Duoc UC`.
