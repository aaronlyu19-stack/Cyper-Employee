package cn.caijiajia.payment.common.req.paymgr.account;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 账户交易相关文件请求
 */
@Data
@ApiModel(value = "账户交易相关文件请求")
public class UploadFileReq {

    /**
     * 桶名
     */
    @ApiModelProperty(value = "桶名")
    @NotBlank(message = "桶名不能为空")
    private String bucketName;

    /**
     * 文件路径
     */
    @ApiModelProperty(value = "文件夹路径")
    @NotBlank(message = "文件夹路径不能为空")
    private String folderPath;

    /**
     * 文件编号
     */
    @ApiModelProperty(value = "文件编号")
    @NotBlank(message = "文件编号不能为空")
    private String fileNo;

    /**
     * 文件名称
     */
    @ApiModelProperty(value = "文件名称")
    @NotBlank(message = "文件名称不能为空")
    private String fileName;

}
