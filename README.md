# Proyecto-M--Backend
Backend desde creo

## Recuperación de contraseña

El backend envía enlaces temporales de recuperación por SMTP. Configura estas variables de entorno antes de iniciar Spring Boot:

- `MAIL_HOST` y `MAIL_PORT`: servidor y puerto SMTP (normalmente `587`).
- `MAIL_USERNAME` y `MAIL_PASSWORD`: credenciales SMTP; para Gmail utiliza una contraseña de aplicación.
- `MAIL_FROM`: dirección remitente autorizada por el proveedor.
- `PASSWORD_RESET_URL`: URL pública del frontend, por defecto `http://localhost:5173/recuperar-contrasena`.
- `PASSWORD_RESET_EXPIRATION_MINUTES`: duración del enlace en minutos (por defecto `30`).

En PowerShell, define las variables en la misma terminal desde la que inicias el backend. No guardes credenciales SMTP en el repositorio ni las compartas. El formulario llama a `POST /api/auth/forgot-password`; el enlace del correo abre el formulario que llama a `POST /api/auth/reset-password`.
