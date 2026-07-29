package cn.caijiajia.payment.client.wrapper.oss;

import lombok.*;

import java.io.InputStream;

/**
 * 文件上传请求
 *
 * @author: wuqingwu
 * @create: 2025/06/07 15:19
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FileUploadRequest {

    /**
     * 桶名
     */
    private String bucketName;

    /**
     * 文件路径
     */
    private String folderName;

    /**
     * 文件名
     */
    private String keyName;

    /**
     * 文件流
     */
    private InputStream inputStream;

    /**
     * 文件类型
     */
    private String contentType;

}
