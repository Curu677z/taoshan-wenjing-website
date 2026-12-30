package com.taoshanwenjing.storage;

import org.springframework.web.multipart.MultipartFile;

/**
 * 极简文件存储抽象接口。
 * 当前默认实现为本地磁盘存储（LocalFileStorageService）；
 * 后续若切换阿里云 OSS / 腾讯云 COS，仅需新增一个实现类并切换 Bean，业务与前端零改动。
 */
public interface FileStorageService {

    /**
     * 上传图片或媒体文件并返回可直接访问的 URL 路径。
     *
     * @param file   上传文件
     * @param folder 业务分类目录（如 vessels、clays、tiles）
     * @return 对外可访问路径（如 /uploads/vessels/202612/xxx.jpg 或 https://oss.../xxx.jpg）
     */
    String upload(MultipartFile file, String folder);

    /**
     * 根据存储 URL 删除文件（可选能力，删除失败不阻塞主流程）。
     *
     * @param fileUrl 文件访问路径
     */
    void delete(String fileUrl);
}
