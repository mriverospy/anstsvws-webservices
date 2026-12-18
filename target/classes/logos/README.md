# logos

Recursos estaticos institucionales usados por la aplicacion
(reportes PDF, plantillas de correo, encabezados).

Archivos esperados:
- `logo-mitic.png`
- `logo-antsv.png`
- `escudo-py.png`

Acceso desde codigo:

```java
@Value("${antsv.recursos.logos-path}")
private String logosPath;

Resource logo = resourceLoader.getResource(logosPath + "logo-antsv.png");
```
