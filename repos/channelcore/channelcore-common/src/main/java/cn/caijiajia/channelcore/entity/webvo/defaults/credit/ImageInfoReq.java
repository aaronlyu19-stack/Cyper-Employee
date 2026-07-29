package cn.caijiajia.channelcore.entity.webvo.defaults.credit;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("影像信息")
public class ImageInfoReq {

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


}
