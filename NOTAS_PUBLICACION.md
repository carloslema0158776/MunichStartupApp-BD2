# Notas de publicación

- El código Java original incluía una contraseña de PostgreSQL. En el paquete preparado fue sustituida por la variable de entorno `MUNICH_DB_PASSWORD`.
- Las transformaciones Pentaho contenían credenciales cifradas; se sustituyeron por variables de entorno. Configura esas variables antes de ejecutar Spoon.
- El proyecto público usa Maven para resolver PostgreSQL JDBC y PDFBox. Los archivos compilados y la configuración privada de NetBeans se conservan en el entorno local.
- El script de población OLTP no se incluyó en el paquete público porque contiene nombres y contactos de personas cuyo carácter ficticio no se ha confirmado.
- La ejecución integral de la aplicación y de los procesos ETL no se ha verificado.
