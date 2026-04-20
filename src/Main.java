import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class Main {

    /**
     * Método principal que orquesta la ejecución.
     * Verifica la existencia de las carpetas y genera todos los filtros de una pasada.
     */
    public static void main(String[] args) throws Exception {
    // 1. Declarar el archivo de entrada basándonos en la ruta específica solicitada
    File inputFile = new File("src/picture/colorful.png");
    if (!inputFile.exists()) {
        System.out.println("No se encontró la imagen en 'src/picture/colorful.png'.");
        return;
    }

    // 2. Verificar o crear el directorio de salida de resultados automáticamente
    File outDir = new File("src/pictureResult");
    if (!outDir.exists()) {
        outDir.mkdirs(); // Crea la carpeta si no existe
    }

    System.out.println("Iniciando procesamiento de imagen...");
    
    // 3. Carga de la imagen original a la memoria RAM preservando el canal Alpha
    BufferedImage img = ImageIO.read(inputFile);
    
    // 4. Aplicación de efectos directos (sin depender de un nivel de colores N)
    // Se envía N=0 ya que no interviene en sus fórmulas matemáticas.
    processAndSave(img, "vidrio", 0);
    processAndSave(img, "circular", 0);
    processAndSave(img, "byn", 0);

    // 5. Aplicación dinámica de iteraciones para Efectos Retro y escala de grises
    // Se procesan las versiones de la imagen limitando su profundidad a los valores en 'ns'
    int[] ns = {2, 4, 8, 64, 128, 255};
    for (int n : ns) {
        processAndSave(img, "retro1", n);
        processAndSave(img, "retro2", n);
        processAndSave(img, "grises", n);
    }
    
    System.out.println("Efectos generados con éxito como archivos .png");
    }

    /**
     * Función central de procesamiento encargada de leer píxel a píxel, mutar sus colores
     * y exportar la nueva imagen a disco.
     * 
     * @param src La imagen base original.
     * @param effect Identificador para el Switch matemático.
     * @param n El nivel de cuantificación, dictando cuantos colores máximos permitir (ej. {2, 4...}).
     */
    static void processAndSave(BufferedImage src, String effect, int n) throws Exception {
    int w = src.getWidth(), h = src.getHeight();
    // Creamos nuestra nueva imagen "lienzo" en formato ARGB (esencial para transparencias)
    BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
    
    // Cálculos preliminares para el Desvanecimiento Circular:
    // cx, cy -> Coordenadas precisas del punto central de la imagen
    // maxDist -> Magnitud más grande posible desde el centro a las esquinas
    double cx = w / 2.0, cy = h / 2.0;
    double maxDist = Math.hypot(cx, cy);

    // Iteración espacial plana: fila por fila (Y), columna por columna (X)
    for (int y = 0; y < h; y++) {
        for (int x = 0; x < w; x++) {
            // Obtenemos el píxel de la imagen original codificado en 32 bits (ARGB)
            int argb = src.getRGB(x, y);
            
            // Decodificación mediante corrimiento (Bit Shift) y máscaras lógicas (& 0xFF)
            int a = (argb >> 24) & 0xFF; // Extraemos canal Alpha original (0=Transparente, 255=Opaco)
            int r = (argb >> 16) & 0xFF; // Extraemos canal de color Rojo
            int g = (argb >> 8) & 0xFF;  // Extraemos canal de color Verde
            int b = argb & 0xFF;         // Extraemos canal de color Azul
            
            // Calculamos la luminancia general promediando todos los RGB (0 Oscuro a 255 Brillante)
            int brightness = (r + g + b) / 3;

            // Procesamos el color matemático según el efecto seleccionado
            switch (effect) {
                case "vidrio":
                    // Si 'brightness' es nulo, el alpha queda en su base 50.
                    // Si es máximo 255 (muy brillante), se le suman 205 logrando la opacidad total de 255.
                    a = 50 + (brightness * 205) / 255;
                    break;
                case "circular":
                    // Calculamos cuan lejos está este píxel específico del punto (cx, cy)
                    double dist = Math.hypot(x - cx, y - cy);
                    // Atenuación suave: invertimos el acercamiento a los bordes y mantenemos el límite [0, 255]
                    a = Math.max(0, Math.min(255, (int) (255 * (1 - dist / maxDist))));
                    break;
                case "retro1": // N colores por canal RGB (Mantiene Alpha idéntico)
                    r = quantize(r, n);
                    g = quantize(g, n);
                    b = quantize(b, n);
                    break;
                case "retro2": // N colores por canal RG, neutralizando el Azul (B=0, Mantiene Alpha)
                    r = quantize(r, n);
                    g = quantize(g, n);
                    b = 0; // Obligamos la inhibición estricta de este canal
                    break;
                case "byn": // Blanco y Negro (Binarización binaria tajante)
                    // Si la luminancia general supera el divisor de 128 es blanco (255), si no, negro profundo (0)
                    int v = brightness < 128 ? 0 : 255;
                    r = g = b = v; // Igualamos el canal al rango estricto detectado
                    break;
                case "grises": // Escala de grises restringida a N tonos de color
                    // Cuantificamos el nivel de iluminación base
                    int gr = quantize(brightness, n);
                    r = g = b = gr; 
                    break;
            }

            // Ensamblamos todos nuestros canales ya procesados de vuelta a un entero 32 bits (Bitwise OR | y Left Shift)
            // Ensamblamos todos nuestros canales ya procesados de vuelta a un entero 32 bits (Bitwise OR | y Left Shift)
            out.setRGB(x, y, (a << 24) | (r << 16) | (g << 8) | b);
        }
    }

    // Nombrado predictivo finalizando el guardado del archivo. Ej: circular.png, retro1_n128.png
    String filename = "src/pictureResult/" + effect + (n > 0 ? "_n" + n : "") + ".png";
    ImageIO.write(out, "png", new File(filename));
    }

    /**
     * Función matemática de Cuantificación (Color Banding). Limita la paleta real de 256 posibles valores a exactamente 'N'.
     * 
     * @param val El valor del color (o brillo) original en un rango de 0-255.
     * @param n Nivel máximo límite (por ejemplo, para N=4 limitará los saltos estrictamente a [0, 85, 170, 255]).
     * @return El nuevo valor en bit de color en base al muestreo discreto más cercano posible.
     */
    static int quantize(int val, int n) {
    if (n <= 1) return 0; // Previene divisiones por cero o bucles infinitamente negativos
    // (n-1) establece el último índice del color real en arrays basados en ceros. (ej. 255 por el índice 3)
    return (int) Math.round(1.0 * val / 255 * (n - 1)) * 255 / (n - 1);
    }
}
