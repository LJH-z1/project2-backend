package ljw.back.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.UUID;

@Service
public class ImageStorageService {

    @Value("${app.upload-dir:uploads}")
    private String uploadDir;

    @PostConstruct
    public void initUploadDir() throws IOException {
        Path basePath = Paths.get(uploadDir).toAbsolutePath();
        if (Files.notExists(basePath)) {
            Files.createDirectories(basePath);
        }
    }

    /**
     * 将 base64 图片数据落盘为文件，并返回可访问的 URL。非 base64 字段直接原样返回。
     */
    public String storeImageIfNeeded(String candidate, String subFolder) {
        if (!StringUtils.hasText(candidate)) {
            return candidate;
        }
        if (!candidate.startsWith("data:image")) {
            return candidate;
        }
        String[] segments = candidate.split(",", 2);
        if (segments.length < 2) {
            return candidate;
        }
        String metadata = segments[0];
        String base64Data = segments[1];
        String extension = extractExtension(metadata);
        byte[] decoded = Base64.getDecoder().decode(base64Data);

        try {
            Path folderPath = Paths.get(uploadDir, subFolder).toAbsolutePath();
            if (Files.notExists(folderPath)) {
                Files.createDirectories(folderPath);
            }
            String fileName = UUID.randomUUID().toString().replace("-", "") + "." + extension;
            Path filePath = folderPath.resolve(fileName);
            Files.write(filePath, decoded);
            return "/uploads/" + subFolder + "/" + fileName;
        } catch (IOException ex) {
            throw new RuntimeException("Failed to store image file", ex);
        }
    }

    private String extractExtension(String metadata) {
        String defaultExt = "png";
        if (!metadata.contains("image/")) {
            return defaultExt;
        }
        String ext = metadata.substring(metadata.indexOf("image/") + 6);
        int separatorIndex = ext.indexOf(';');
        if (separatorIndex > -1) {
            ext = ext.substring(0, separatorIndex);
        }
        ext = ext.replaceAll("[^a-zA-Z0-9]", "");
        return StringUtils.hasText(ext) ? ext : defaultExt;
    }
}

