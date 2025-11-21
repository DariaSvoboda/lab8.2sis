import java.io.*;
import java.net.URL;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.file.*;

public class Main {

    private static final String PATH_TO_IMAGES = "images/";
    private static final String INPUT_FILE = "urls.txt";

    public static void main(String[] args) {
        try {
            Files.createDirectories(Paths.get(PATH_TO_IMAGES));

            try (BufferedReader reader = new BufferedReader(new FileReader(INPUT_FILE))) {
                String url;
                int count = 0;

                while ((url = reader.readLine()) != null) {
                    if (url.trim().isEmpty()) continue;

                    // получаем расширение файла
                    String extension = getExtensionFromUrl(url);
                    String savePath = PATH_TO_IMAGES + "image" + count + extension;

                    try {
                        downloadUsingNIO(url, savePath);
                        System.out.println("Скачали: " + savePath);
                        count++;
                    } catch (IOException e) {
                        System.err.println("Ошибка при скачивании " + url + " : " + e.getMessage());
                    }
                }
            }

            System.out.println("Процесс скачивания завершён.");

        } catch (IOException e) {
            System.err.println("Критическая ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void downloadUsingNIO(String url, String file) throws IOException {
        try (ReadableByteChannel channel = Channels.newChannel(new URL(url).openStream());
             FileOutputStream stream = new FileOutputStream(file)) {
            stream.getChannel().transferFrom(channel, 0, Long.MAX_VALUE);
        }
    }

    // определяем расширение файла по URL
    private static String getExtensionFromUrl(String url) {
        int i = url.lastIndexOf('.');
        if (i == -1) return ".jpg"; // если нет расширения
        String ext = url.substring(i);
        if (ext.length() > 5) return ".jpg"; // защита от мусора
        return ext;
    }
}
