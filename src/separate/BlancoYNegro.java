package separate;

import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Clase ejecutable independiente para el efecto de Blanco y Negro Binario.
 */
public class BlancoYNegro {

    public static void main(String[] args) throws Exception {
        // 1. Declarar el archivo de entrada
        File inputFile = new File("src/picture/colorful.png");
        if (!inputFile.exists()) {
            System.out.println("No se encontró la imagen en 'src/picture/colorful.png'.");
            return;
        }

        // 2. Verificar o crear el directorio de salida
        File outDir = new File("src/pictureResult");
        if (!outDir.exists()) {
            outDir.mkdirs();
        }

        System.out.println("Iniciando procesamiento de imagen (Efecto Blanco y Negro)...");
        
        // 3. Carga de la imagen original
        BufferedImage src = ImageIO.read(inputFile);
        int w = src.getWidth(), h = src.getHeight();
        
        // Creamos nuestra nueva imagen "lienzo" en formato ARGB
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        
        // Iteración espacial plana
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = src.getRGB(x, y);
                
                int a = (argb >> 24) & 0xFF; // Preservamos Alpha
                int r = (argb >> 16) & 0xFF;
                int g = (argb >> 8) & 0xFF;
                int b = argb & 0xFF;

                // Calculamos la luminancia general promediando todos los RGB (0 a 255)
                int brightness = (r + g + b) / 3;

                // MATEMATICA DEL EFECTO BLANCO Y NEGRO:
                // Blanco y Negro (Binarización binaria tajante)
                // Si la luminancia general supera el divisor de 128 es blanco (255), si no, negro profundo (0)
                int v = brightness < 128 ? 0 : 255;
                r = g = b = v; // Igualamos el canal al rango estricto detectado

                out.setRGB(x, y, (a << 24) | (r << 16) | (g << 8) | b);
            }
        }

        // Guardar el archivo
        String filename = "src/pictureResult/byn.png";
        ImageIO.write(out, "png", new File(filename));
        System.out.println("Efecto Blanco y Negro generado con éxito: " + filename);
    }
}
