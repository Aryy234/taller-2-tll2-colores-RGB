package separate;

import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Clase ejecutable independiente para el efecto Vidrio.
 */
public class Vidrio {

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

        System.out.println("Iniciando procesamiento de imagen (Efecto Vidrio)...");
        
        // 3. Carga de la imagen original a la memoria RAM preservando el canal Alpha
        BufferedImage src = ImageIO.read(inputFile);
        int w = src.getWidth(), h = src.getHeight();
        
        // Creamos nuestra nueva imagen "lienzo" en formato ARGB (esencial para transparencias)
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        
        // Iteración espacial plana: fila por fila (Y), columna por columna (X)
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                // Obtenemos el píxel de la imagen original codificado en 32 bits (ARGB)
                int argb = src.getRGB(x, y);
                
                int a = (argb >> 24) & 0xFF; // Extraemos canal Alpha original
                int r = (argb >> 16) & 0xFF; // Extraemos canal de color Rojo
                int g = (argb >> 8) & 0xFF;  // Extraemos canal de color Verde
                int b = argb & 0xFF;         // Extraemos canal de color Azul
                
                // Calculamos la luminancia general promediando todos los RGB
                int brightness = (r + g + b) / 3;

                // MATEMATICA DEL EFECTO VIDRIO:
                // Si 'brightness' es nulo, el alpha queda en su base 50.
                // Si es máximo 255 (muy brillante), se le suman 205 logrando la opacidad total de 255.
                a = 50 + (brightness * 205) / 255;

                // Ensamblamos todos nuestros canales ya procesados de vuelta a un entero 32 bits y los guardamos
                out.setRGB(x, y, (a << 24) | (r << 16) | (g << 8) | b);
            }
        }

        // Guardar el archivo
        String filename = "src/pictureResult/vidrio.png";
        ImageIO.write(out, "png", new File(filename));
        System.out.println("Efecto vidrio generado con éxito: " + filename);
    }
}
