# Almacen de confianza de firmas

`almacen-confianza.p12` contiene los certificados de las AC cuyas firmas se aceptan en
el PDF del resultado. No va versionado con la clave: la clave se pasa por la variable
de entorno `ANTSV_FIRMA_CLAVE_ALMACEN`.

## Que certificados van

- La **AC raiz** de la PKI Paraguay.
- Las **AC intermedias** de cada prestadora habilitada que emita los certificados de
  los firmantes.

Los certificados publicos se descargan del sitio de la autoridad de aplicacion de la
PKI Paraguay y de cada prestadora. Conviene verificar la huella SHA-256 de la raiz
contra la publicada oficialmente antes de importarla.

No hace falta indicar cual es raiz y cual intermedia: al arrancar, los autofirmados se
toman como raiz y el resto como intermedias. Las intermedias conviene tenerlas aca
porque muchos firmadores no las embeben en la firma.

## Crear o actualizar el almacen

```bash
export ANTSV_FIRMA_CLAVE_ALMACEN='...'

keytool -importcert -noprompt -storetype PKCS12 \
  -keystore almacen-confianza.p12 -storepass "$ANTSV_FIRMA_CLAVE_ALMACEN" \
  -alias ac-raiz-py -file ac-raiz-py.crt

keytool -importcert -noprompt -storetype PKCS12 \
  -keystore almacen-confianza.p12 -storepass "$ANTSV_FIRMA_CLAVE_ALMACEN" \
  -alias prestadora-x -file prestadora-x.crt

# Verificar
keytool -list -v -storetype PKCS12 -keystore almacen-confianza.p12 \
  -storepass "$ANTSV_FIRMA_CLAVE_ALMACEN" | grep -E 'Alias|Owner|Valid'
```

Agregar o quitar una prestadora requiere reiniciar el servicio: el almacen se lee una
sola vez al arrancar. Al arrancar se loguea cuantas raices e intermedias hay, y un
aviso por cada AC que vence en los proximos 90 dias.

En produccion puede ir fuera del jar:
`antsv.firma-digital.almacen-confianza=file:/etc/antsv/almacen-confianza.p12`.
