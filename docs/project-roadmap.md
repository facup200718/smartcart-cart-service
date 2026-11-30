# Hoja de ruta del proyecto

La hoja de ruta refleja capacidades pendientes; no implica que las etapas indicadas estén implementadas o aprobadas.

## Base actual

- Aplicación Spring Boot con Java 21.
- Modelos `Cart` y `CartItem`.
- Repositorio Redis con TTL de 24 horas.
- Configuración de Actuator y endpoint de salud.

## Próximos pasos

1. Definir los casos de uso y contratos de la API de carrito.
2. Implementar la capa de servicio y controladores, con validación y pruebas.
3. Decidir reglas de expiración, actualización y asociación de carritos con usuarios.
4. Acordar contratos e integración con catálogo e inventario.
5. Diseñar e implementar checkout e integración con el servicio de órdenes.
6. Definir y probar estados y transiciones del ciclo de vida de una orden.

Cada paso depende de decisiones de dominio y de las interfaces de los sistemas involucrados; ajustar esta hoja de ruta cuando esas definiciones estén disponibles.
