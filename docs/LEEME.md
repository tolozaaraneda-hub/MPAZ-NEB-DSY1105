# docs

| Archivo | Contenido |
|---|---|
| `GUIA_DEFENSA.md` | Guia de la defensa individual, paso a paso segun la pauta de la Ev. 5 |
| `apk-firmado.png` | **Falta**: captura del APK firmado |
| `llave-jks.png` | **Falta**: captura de la llave de firma |

## Capturas que hay que agregar

La forma de entrega pide "captura del APK firmado y .jks". Son dos capturas de pantalla:

1. **`apk-firmado.png`**: en Android Studio, despues de `Build > Generate Signed App Bundle / APK`,
   la ventana que confirma que el APK se genero (o el explorador de archivos mostrando
   `app/build/outputs/apk/release/app-release.apk`). Tambien sirve la salida de
   `apksigner verify --print-certs entregables/app-release.apk`, que muestra el certificado.
2. **`llave-jks.png`**: la ventana de Android Studio con la ruta de
   `keystore/mpaz-neb-release.jks` y el alias `mpaz-neb`, o la salida de
   `keytool -list -v -keystore keystore/mpaz-neb-release.jks`.

Esas dos capturas se guardan en esta carpeta con esos nombres y quedan referenciadas desde
la seccion 6 del README.
