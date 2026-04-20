package separate;

import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Clase ejecutable independiente para el efecto Circular.
 */
public class Circular {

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

        System.out.println("Iniciando procesamiento de imagen (Efecto Circular)...");
        
        // 3. Carga de la imagen original a la memoria RAM preservando el canal Alpha
        BufferedImage src = ImageIO.read(inputFile);
        int w = src.getWidth(), h = src.getHeight();
        
        // Creamos nuestra nueva imagen "lienzo" en formato ARGB
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        
        // Cálculos preliminares para el Desvanecimiento Circular:
        // cx, cy -> Coordenadas precisas del punto central de la imagen
        // maxDist -> Magnitud más grande posible desde el centro a las esquinas
        double cx = w / 2.0, cy = h / 2.0;
        double maxDist = Math.hypot(cx, cy);

        // Iteración espacial plana
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = src.getRGB(x, y);
                
                int r = (argb >> 16) & 0xFF;
                int g = (argb >> 8) & 0xFF;
                int b = argb & 0xFF;

                // MATEMATICA DEL EFECTO CIRCULAR:
                // Calculamos cuan lejos está este píxel específico del punto central (cx, cy)
                double dist = Math.hypot(x - cx, y - cy);
                // Atenuación suave del canal Alpha: invertimos el acercamiento a los bordes y mantenemos el límite [0, 255]
                int a = Math.max(0, Math.min(255, (int) (255 * (1 - dist / maxDist))));

                // Ensamblamos los canales y aplicamos el cambio de alpha manteniendo RGB
                out.setRGB(x, y, (a << 24) | (r << 16) | (g << 8) | b);
            }
        }

        // Guardar el archivo
        String filename = "src/pictureResult/circular.png";
        ImageIO.write(out, "png", new File(filename));
        System.out.println("Efecto circular generado con éxito: " + filename);
    }
}
