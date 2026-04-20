# Procesador de Efectos de Imagen RGB y Alpha

Este proyecto en Java proporciona un motor simple pero poderoso para aplicar distintos efectos de procesamiento de imágenes a nivel de píxel. El programa carga una imagen con soporte de transparencia (canal Alpha), aplica una serie de algoritmos matemáticos para modificar sus canales ARGB (Alpha, Rojo, Verde, Azul) y guarda automáticamente los resultados iterando sobre diferentes configuraciones.

## 📂 Estructura de Carpetas

- **Entrada**: El programa buscará obligatoriamente una imagen de entrada en la ruta `src/picture/colorful.png`.
- **Salida**: Todas las imágenes procesadas se generarán de forma automática en el directorio `src/pictureResult/`.

---

## 🛠️ Cómo funciona a nivel de Píxel

Para modificar la imagen, el código lee cada píxel de izquierda a derecha y de arriba a abajo usando sus coordenadas $(x, y)$. En Java, el valor de un píxel se representa mediante un número entero de 32 bits (`int`), donde cada grupo de 8 bits corresponde a un canal de color (ARGB).

La extracción de canales original se hace usando operadores lógicos a nivel de bits (Bit Shift `>>` y máscara `& 0xFF`):

```java
int argb = src.getRGB(x, y);
int a = (argb >> 24) & 0xFF; // Canal Alpha (Transparencia)
int r = (argb >> 16) & 0xFF; // Canal Rojo
int g = (argb >> 8)  & 0xFF; // Canal Verde
int b = argb & 0xFF;         // Canal Azul
```

### Cálculo Base: Brillo
A partir de los canales de color, determinamos la "luminancia" o "brillo" promedio de cada píxel, sumando los tres colores y dividiéndolos entre tres.
$$ \text{Brillo} = \frac{R + G + B}{3} $$

### Ensamblaje del Píxel (Reconstrucción)
Una vez que las fórmulas matemáticas modifican los canales individuales de color (R, G, B) o la transparencia (A) según el efecto, es obligatorio re-empaquetar estos 4 valores independientes en un solo número entero de 32 bits para guardarlo en la nueva imagen.
Esto se logra mediante la operación inversa a la extracción: usando desplazamientos lógicos hacia la izquierda (`<<`) combinados con compuertas lógicas OR (`|`) para unir los agrupaderos de bits:

```java
// Empaqueta los 4 canales separados de 8 bits en un único int de 32 bits
int nuevoPixel = (a << 24) | (r << 16) | (g << 8) | b;
// Posteriormente se inyecta en las coordenadas de la nueva imagen
out.setRGB(x, y, nuevoPixel);
```

---

## 🧮 Fórmulas Matemáticas de los Efectos

El sistema incluye 6 efectos principales. Para algunos de estos (los retro), se utilizan variaciones $N$, donde $N$ representa la cantidad máxima de colores o rangos permitidos ($N \in \{2, 4, 8, 64, 128, 255\}$).

### ¿Qué significan los valores de N (2, 4, 8, 64, 128, 255)?
El valor $N$ dicta **cuántos tonos posibles puede tener un canal de color individual**. Por su formato matemático binario en computación, una imagen normal tiene 256 valores (desde el 0 hasta el 255). Al alterar $N$ estamos realizando un escalón drástico reduciendo la calidad intencionalmente para la estética:
- **N = 2**: Solo 2 colores por canal. El canal será 0 (apagado) o 255 (encendido al 100%). Produce la imagen más primitiva y abstracta.
- **N = 4, 8**: Muy baja resolución de color. Ideal para imitar el hardware de videojuegos de las décadas de 1970 y 1980 (ej. sistemas de 8 bits). Genera divisiones planas muy grandes (*Color banding* severo).
- **N = 64, 128**: Transiciones suaves. Aquí limitas un poco los colores, dando una leve apariencia "plástica", parecida a la de un GIF antiguo indexado, pero la fotografía conserva casi toda su fidelidad.
- **N = 255**: Es prácticamente el color original casi inalterado, sin compresión visual perceptible al ojo humano, excepto por descartar el color 256.

### 1. Vidrio Esmerilado (`vidrio`)
Este filtro enlaza la transparencia de la imagen a su brillo subyacente. Los píxeles blancos (muy brillantes) se vuelven más opacos, mientras que los colores oscuros se vuelven casi completamente transparentes.

**Fórmula de Opacidad ($A$):**
$$ A = 50 + \left( \frac{\text{Brillo} \times 205}{255} \right) $$
- **Explicación:** Base de Alpha 50 (transparencia base oscura). El rango sobrante hasta la opacidad total (255 - 50 = 205) se distribuye proporcionalmente según qué tan cercano está el brillo al valor máximo (255).

### 2. Desvanecimiento Circular (`circular`)
Este filtro mantiene el centro de la imagen en absoluta opacidad, difuminándola de forma esférica (transparencia gradual) a medida que los píxeles se acercan a los bordes y esquinas de la imagen.

**Fórmula de Distancia Euclidiana:**
Calculamos el centro $(cx, cy) = (\frac{\text{Ancho}}{2}, \frac{\text{Alto}}{2})$.
La distancia de cualquier píxel al centro es:
$$ dist = \sqrt{(x - cx)^2 + (y - cy)^2} $$

**Fórmula de Opacidad ($A$):**
$$ A = \max\left(0, \min\left(255, 255 \times \left(1 - \frac{dist}{maxDist}\right)\right)\right) $$
- **Explicación:** Se obtiene el radio máximo (`maxDist`) para normalizar el círculo. Un píxel en el centro $(dist = 0)$ da $A = 255$. En las esquinas $(dist = maxDist)$, $A = 0$.

### Función Principal de Reducción: Cuantificación
La función matemática clave para los efectos Retro y Escala de grises es la "cuantificación". Reduce el rango normal de colores de 8 bits (0-255) a solo $N$ bandas de color perimidas.
**Fórmula de Cuantificación para un canal $C$:**
$$ C_{nuevo} = \text{round}\left( \frac{C}{255} \times (N - 1) \right) \times \frac{255}{N - 1} $$
- **Explicación:** Si queremos $N=4$ colores en el canal rojo, los valores posibles que permitirá la fórmula matemática serán estrictamente los rangos escalados: $0, 85, 170$ o $255$.

### 3. Efecto Retro 1 (`retro1`)
Se reduce el espectro de colores de la imagen limitando independientemente todos los canales al muestreo $N$. 
- Los canales R, G y B experimentan cuantificación para la cantidad objetivo actual de $N$.
- **El Alpha se mantiene idéntico** al de la imagen base.

### 4. Efecto Retro 2 (`retro2`)
Muy parecido al Retro 1, pero se elimina completamente un canal de color para emular pantallas muy limitadas de las décadas de los 70s y 80s:
- Canal R y G pasan por la fórmula de cuantificación en $N$ pasos.
- **Canal B:** Se fuerza su valor sistemáticamente a $B = 0$.
- **El Alpha se mantiene idéntico.**

### 5. Efecto Blanco y Negro (`byn`)
Este filtro descarta todos los grises dejando píxeles 100% blancos o 100% negros matemáticamente según el brillo, usando un concepto de "Binarización por Umbral".
**Fórmula:**
$$ V = \begin{cases} 255, & \text{si Brillo} \ge 128 \\ 0, & \text{si Brillo} < 128 \end{cases} $$
Luego, se asigna este resultado a todo el bloque: $R = G = B = V$.

### 6. Escala de Grises Iterativa (`grises`)
A diferencia de un escalado de grises continuo ordinario ($R = G = B = \text{Brillo}$), sometemos el algoritmo a una reducción por $N$ ranuras de iluminación.
- Se cuantifica el `Brillo` usando la fórmula general para encajar en $N$.
- Una vez encontrado el brillo correspondiente, se igualan los tres canales del píxel a este único valor lumínico.

---

## 🚀 Ejecución del Código
1. Asegúrate de tener tu imagen en la carpeta correspondiente: `src/picture/colorful.png`.
2. Presiona ejecutar en tu editor / IDE favorito apuntalando la directiva de la clase `Main.java` (Compatible desde JDK 21 en adelante por el uso simplificado de métodos `void main()`).
3. Observa la consola para ver el avance, y busca tus imágenes en formato ideal (almacenando trasparencias puras Alpha) con formato PNG en la carpeta autogenerada `src/pictureResult/`. Todos los nombres estarán denotados con el efecto y escala _N_.

---

## 🖼️ Imágenes Generadas Explicadas
El programa producirá un total de **21 archivos** por cada iteración del script en la carpeta de destino (`src/pictureResult/`).

* **Tres efectos estáticos que no dependen de la variable N.** Generarán un archivo único cada uno:
    1.  `vidrio.png`: La imagen aplicada con la fórmula de esmerilado que enlaza la opacidad dependiente de la claridad natural.
    2.  `circular.png`: Una sola imagen con el gradiente de difuminación circular transparente.
    3.  `byn.png`: Variante binaria estricta de negro perfecto o blanco inmaculado en las áreas correspondientes.
* **Tres algoritmos escalativos sobre seis variables de N {2, 4, 8, 64, 128, 255}** Generarán un total de 18 archivos:
    1. `retro1_n[X].png`: Se generan 6 archivos (ej. `retro1_n4.png`). Aquí verás un pixel art acentuado de la imagen base. Una *N* muy baja (ej: 2) resultará de bajo nivel y bloques planos abstractos de pocos colores primarios.
    2. `retro2_n[X].png`: Se generan 6 archivos para esto, idénticos al retro anterior, sin embargo al inhibirse el color Azul entero notarás una imagen dominada únicamente por cían, verdes, amarillos y rojos dependientes en pantalla según cada muestreo de N.
    3. `grises_n[X].png`: Seis archivos grises, se ve similar al clásico "escala de grises", sin embargo un *N=4* revelerá una técnica estilo "comic book texturizado" al encajarse en sólo cuatro franjas de gris (Negro, Gris Oscuro, Gris Claro, y Blanco puro).