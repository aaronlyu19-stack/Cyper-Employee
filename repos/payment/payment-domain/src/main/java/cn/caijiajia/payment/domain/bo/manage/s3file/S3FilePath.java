package cn.caijiajia.payment.domain.bo.manage.s3file;

import cn.caijiajia.payment.domain.bo.manage.field.FileField;
import cn.caijiajia.payment.domain.bo.manage.fieldmodule.FileModule;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * @author liMingLiang
 * @date 2019-06-18
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class S3FilePath {

    @NotBlank(message = "bucket 不能为空")
    private String bucket;

    @NotNull(message = "path 不能为空")
    private Path path;

    @NotNull(message = "localPath 不能为空")
    private Path localPath;

    @NotBlank(message = "fileName 不能为空")
    private String fileName;

    @NotNull(message = "fileEdition 不能为空")
    private Integer fileEdition;

    @NotBlank(message = "merchantId 不能为空")
    private String merchantId;

    /**
     * 文件属性名称，用于对接kms兼容老配置
     */
    private String fieldName;

    public static S3FilePath build(FileField field, String merchantId) {
        FileModule module = field.getModule();
        return S3FilePath.builder()
                .fileName(field.getValue())
                .localPath(Paths.get(module.getLocalPath()))
                .path(Paths.get(module.getRemotePath()))
                .bucket(module.getRemoteBucket())
                .fileEdition(module.getEdition())
                .merchantId(merchantId)
                .fieldName(field.getName())
                .build();
    }

    public String key() {
        return merchantId + ":" + bucket + ":" + path + ":" + localPath + ":" + fileName;
    }
}
