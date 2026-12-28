# KitSheet — Consola de Maletas, Tarifas OT y Call Sheets

**KitSheet** (`com.northfield.kitsheet`) es una consola de campo nativa para Android creada para directores de fotografía, 1st ACs, gaffers, sonidistas y operadores de equipos audiovisuales. Controla maletas Pelican y bandejas de espuma anidadas con números de serie y valores de reemplazo, verifica la carga frente al cierre con alertas de elementos faltantes, calcula horas extra y tarifas de kit en tiempo real, y genera órdenes de trabajo limpias sin conexión.

## Características Principales
- **Árbol de Maletas y Bandejas Anidadas**: Organiza estuches rígidos con pesos (`lbs`), valores de reemplazo (`$`), estado propio o subalquilado, y controles rápidos de Carga / Cierre.
- **Lienzo Interactivo de Carga y Línea de Tiempo OT**: Medidor de verificación de maletas con alerta de cierre y un control táctil de horas extra de 10h/12h en incrementos de `0.25h` (`1.5x` horas 9–10, `2.0x` horas 11+).
- **Escáner CameraX y Tile de Configuración Rápida**: Linterna de estudio para ambientes oscuros + captura de series y un Tile rápido para el modo Wrap-Check.
- **Generador de Call Sheets y Exportaciones**: Exportación de manifiestos en CSV y texto (Gratis), además de extracción de briefs con Gemini 2.5 Flash, PDFs profesionales de Carnet de Seguro y Call Sheets, y Sincronización Cloud opcional con Google (Pro).
- **Funcionamiento 100% Offline y Sin Anuncios**: Listas de verificación, cálculos de tarifas y creación de órdenes operan sin internet ni registro obligatorio.

## Compilación desde el Código Fuente
```bash
./gradlew assembleDebug
```
