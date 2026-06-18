# ServiPro — Plataforma de Contratación de Servicios Profesionales

**ServiPro** es una plataforma web Full-Stack diseñada para conectar a clientes con profesionales locales cualificados (fontaneros, informáticos, profesores particulares, etc.). 

El proyecto cuenta con geolocalización de perfiles en tiempo real, un asistente inteligente con IA para procesar lenguaje natural, y un microservicio asíncrono para generar facturas PDF. Todo ello en una arquitectura moderna, segura y 100% dockerizada.

## ✨ Características Principales
- **Asistente IA Avanzado:** Integración de Google Gemini capaz de procesar requerimientos en lenguaje natural ("busco al informático más barato") y devolver a los candidatos perfectos filtrando dinámicamente la base de datos completa.
- **Geolocalización In-App:** Visualización de profesionales en un mapa interactivo calculando la proximidad real al cliente mediante Google Maps API.
- **Flujo Completo de Servicios:** Creación de peticiones, aprobación por el profesional, finalización, pago simulado y sistema de reseñas/valoraciones con estrellas.
- **Microservicio de Facturación:** Un contenedor independiente en Node.js+Puppeteer que genera facturas y recibos PDF asíncronamente bajo demanda.
- **Paneles de Gestión Exclusivos:** Vistas y flujos adaptados para Cliente, Profesional y Administrador (para moderar plataformas y reseñas).

## 💻 Stack Tecnológico
- **Frontend:** Vue 3 (Composition API) servido en producción por Node.js / Express (puerto 3030).
- **Backend (API REST):** Java 17, Spring Boot 3, Spring Security (JWT) y Spring Data JPA (puerto 8090).
- **Base de Datos:** PostgreSQL 16.
- **Microservicios Auxiliares:** Node.js, Puppeteer.
- **Despliegue:** Docker y Docker Compose.

## 🚀 Despliegue (un solo comando)

```bash
docker compose up --build
```
> **Aviso de Configuración:** Por seguridad, las claves de las APIs externas (Google Maps y Gemini) han sido omitidas. Asegúrate de añadir tus propias claves en el archivo `compose.yaml` (variables `GEMINI_API_KEY` y `VITE_MAPS_API_KEY`) antes de construir los contenedores.

### Cuentas de Demostración Precargadas
- **Cliente:** `cliente@servipro.es` | `password123`
- **Profesional (Fontanero):** `carlos@servipro.es` | `password123`
- **Administrador:** `admin@servipro.es` | `Admin1234!`

## 🏗️ Arquitectura de contenedores
```text
[Frontend Node.js :3030] → proxy /api → [Backend Spring Boot :8090]
                                            ↓ JPA/JDBC
                                      [PostgreSQL :5440]
                                            ↓ HTTP POST
                                    [PDF Service Node.js :3020]
                                            ↓ HTTPS
                                      [Gemini API (externa)]
```
