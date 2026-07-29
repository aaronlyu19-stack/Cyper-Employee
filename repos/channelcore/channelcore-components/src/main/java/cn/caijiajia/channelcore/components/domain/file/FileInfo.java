package cn.caijiajia.channelcore.components.domain.file;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文件信息
 * @author xiayu
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("文件信息")
public class FileInfo {

    /**
     * 文件路径 不包含文件名
     */
    @ApiModelProperty("影像路径")
    private String filePath;

    /**
     * 文件桶
     */
    @ApiModelProperty("影像存储桶(bucketName)")
    private String bucketName;

    /**
     * 文件名
     */
    @ApiModelProperty("文件名")
    private String fileName;

    /**
     * 文件标签
     */
    @ApiModelProperty("文件标签")
    private String tag;

    @ApiModelProperty("文件base64")
    private String imgBase64;

    /**
     * 文件每行唯一标识
     */
    private String key;
}
