package separate;

import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Clase ejecutable independiente para el efecto Retro 2.
 * N colores por canal RG, neutralizando el Azul (B=0, Mantiene Alpha).
 */
public class Retro2 {

    public static void main(String[] args) throws Exception {
        File inputFile = new File("src/picture/colorful.png");
        if (!inputFile.exists()) {
            System.out.println("No se encontró la imagen en 'src/picture/colorful.png'.");
            return;
        }

        File outDir = new File("src/pictureResult");
        if (!outDir.exists()) {
            outDir.mkdirs();
        }

        BufferedImage imgOriginal = ImageIO.read(inputFile);
        
        // El efecto Retro2 depende de la variable N, iteramos sobre los valores estándar
        int[] ns = {2, 4, 8, 64, 128, 255};
        
        System.out.println("Iniciando procesamiento de imagen (Efecto Retro2)...");
        
        for (int n : ns) {
            System.out.println("Generando variante N = " + n);
            procesarRetro2(imgOriginal, n);
        }
        
        System.out.println("Efectos Retro2 generados con éxito.");
    }

    private static void procesarRetro2(BufferedImage src, int n) throws Exception {
        int w = src.getWidth(), h = src.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = src.getRGB(x, y);
                
                int a = (argb >> 24) & 0xFF;
                int r = (argb >> 16) & 0xFF;
                int g = (argb >> 8) & 0xFF;
                int b = argb & 0xFF; // Extraemos aunque será sobreescrito

                // MATEMATICA DEL EFECTO RETRO 2:
                // N colores por canal RG, neutralizando el Azul (B=0)
                r = quantize(r, n);
                g = quantize(g, n);
                b = 0; // Obligamos la inhibición estricta de este canal

                out.setRGB(x, y, (a << 24) | (r << 16) | (g << 8) | b);
            }
        }

        String filename = "src/pictureResult/retro2_n" + n + ".png";
        ImageIO.write(out, "png", new File(filename));
    }

    /**
     * Función matemática de Cuantificación (Color Banding). 
     * Limita la paleta real de 256 posibles valores a exactamente 'N'.
     */
    static int quantize(int val, int n) {
        if (n <= 1) return 0;
        return (int) Math.round(1.0 * val / 255 * (n - 1)) * 255 / (n - 1);
    }
}
