Encabezado y Badges: Plataforma (Android), Lenguaje (Java 11), Min SDK (26), Target SDK (37) y Licencia.
•
Descripción General: Propósito y visión general de la aplicación.
•
Características Principales:
◦
Autenticación segura y control de acceso basado en roles (ADMIN, DELEGADO, JUGADOR).
◦
Hashing de contraseñas mediante PBKDF2 con Salt.
◦
Flujo obligatorio de cambio de contraseña inicial.
◦
Gestión integral de personas/socios (jugadores, delegados, posiciones, fotos con cámara/galería, consentimiento para menores de edad, acciones rápidas para llamadas, WhatsApp y email).
◦
Gestión de usuarios y permisos.
◦
Gestión de campeonatos, equipos e inscripciones.
•
Matriz de Permisos por Rol: Tabla comparativa con las acciones permitidas para cada tipo de usuario.
•
Arquitectura y Tecnologías: Explicación de la arquitectura MVC/Fragment-based, Navigation Component, ViewBinding, SQLite nativo con DAOs y AppExecutors.
•
Estructura del Proyecto: Árbol claro de paquetes y clases.
•
Diagrama Mermaid ER: Diagrama Entidad-Relación interactivo reflejando el esquema de SQLite (persona, usuario, campeonato, equipo, inscripcion_equipo).
•
Credenciales por Defecto: Información de acceso inicial (admin@club.com / Admin123!).
•
Instalación y Seguridad: Pasos para clonar, importar en Android Studio y detalles de seguridad (protección contra SQL Injection y URIs seguras con FileProvider).
