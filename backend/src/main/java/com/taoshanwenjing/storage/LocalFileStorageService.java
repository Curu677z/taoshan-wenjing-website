package com.taoshanwenjing.storage;

import com.taoshanwenjing.common.BusinessException;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import java.util.UUID;

/**
 * 本地磁盘存储实现：
 * 1. 按业务目录 + 年月分目录落盘（与 JAR 解耦，防发版丢失）
 * 2. 自动对手机直拍大图进行等比缩放与压缩，提升官网加载速度并节省硬盘/流量
 */
@Slf4j
@Service
public class LocalFileStorageService implements FileStorageService {

    private static final Set<String> ALLOWED_IMAGE_EXT = Set.of("jpg", "jpeg", "png", "webp");
    private static final Set<String> ALLOWED_FOLDERS = Set.of("vessels", "clays", "tiles", "site", "misc");
    private static final DateTimeFormatter MONTH_FMT = DateTimeFormatter.ofPattern("yyyyMM");

    @Value("${app.storage.local-dir:./uploads}")
    private String localDir;

    @Value("${app.storage.url-prefix:/uploads}")
    private String urlPrefix;

    @Value("${app.storage.max-image-dimension:1600}")
    private int maxImageDimension;

    @Value("${app.storage.image-quality:0.84}")
    private double imageQuality;

    @Override
    public String upload(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要上传的图片文件");
        }

        String safeFolder = (StringUtils.hasText(folder) && ALLOWED_FOLDERS.contains(folder.toLowerCase()))
                ? folder.toLowerCase()
                : "misc";

        String ext = extractExtension(file.getOriginalFilename());
        if (!ALLOWED_IMAGE_EXT.contains(ext)) {
            throw new BusinessException("仅支持 jpg / jpeg / png / webp 格式图片");
        }

        String monthSegment = LocalDate.now().format(MONTH_FMT);
        String targetExt = ("png".equals(ext) || "webp".equals(ext)) ? ext : "jpg";
        String filename = UUID.randomUUID().toString().replace("-", "") + "." + targetExt;

        Path rootPath = Paths.get(localDir).toAbsolutePath().normalize();
        Path targetDir = rootPath.resolve(safeFolder).resolve(monthSegment).normalize();
        if (!targetDir.startsWith(rootPath)) {
            throw new BusinessException("非法存储路径");
        }

        try {
            Files.createDirectories(targetDir);
            Path targetFile = targetDir.resolve(filename);
            saveOptimizedImage(file, targetFile, ext, targetExt);
            String cleanPrefix = urlPrefix.endsWith("/") ? urlPrefix.substring(0, urlPrefix.length() - 1) : urlPrefix;
            return cleanPrefix + "/" + safeFolder + "/" + monthSegment + "/" + filename;
        } catch (IOException ex) {
            log.error("Failed to store uploaded file", ex);
            throw new BusinessException(500, "图片保存失败，请检查服务器目录权限");
        }
    }

    @Override
    public void delete(String fileUrl) {
        if (!StringUtils.hasText(fileUrl) || !fileUrl.startsWith(urlPrefix + "/")) {
            return;
        }
        String relativePath = fileUrl.substring(urlPrefix.length() + 1);
        Path rootPath = Paths.get(localDir).toAbsolutePath().normalize();
        Path targetPath = rootPath.resolve(relativePath).normalize();
        if (!targetPath.startsWith(rootPath)) {
            return;
        }
        try {
            Files.deleteIfExists(targetPath);
        } catch (IOException ex) {
            log.warn("Failed to delete local file: {}", targetPath, ex);
        }
    }

    private void saveOptimizedImage(MultipartFile file, Path targetFile, String sourceExt, String targetExt) throws IOException {
        // WebP 在部分 JDK ImageIO 中无原生解码器，直接落盘原文件
        if ("webp".equals(sourceExt)) {
            file.transferTo(targetFile.toFile());
            return;
        }

        try (InputStream in = file.getInputStream()) {
            BufferedImage image = ImageIO.read(in);
            if (image == null) {
                throw new BusinessException("无法识别的图片内容，请重新选择图片");
            }
            int width = image.getWidth();
            int height = image.getHeight();
            Thumbnails.Builder<BufferedImage> builder = Thumbnails.of(image);
            if (width > maxImageDimension || height > maxImageDimension) {
                builder.size(maxImageDimension, maxImageDimension).keepAspectRatio(true);
            } else {
                builder.scale(1.0);
            }
            builder.outputFormat(targetExt)
                    .outputQuality(imageQuality)
                    .toFile(targetFile.toFile());
        }
    }

    private String extractExtension(String filename) {
        if (!StringUtils.hasText(filename) || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
    }
}
