package cn.caijiajia.payment.common.resp.paymgr.account;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 账户交易相关文件上传响应
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel(value = "账户交易相关文件上传响应")
public class AccountTransUploadFileResp {

    /**
     * 桶名
     */
    @ApiModelProperty(value = "桶名")
    @NotBlank(message = "桶名不能为空")
    private String bucketName;

    /**
     * 文件编号
     */
    @ApiModelProperty(value = "桶名")
    @NotBlank(message = "桶名不能为空")
    private String fileNo;

    /**
     * 文件路径
     */
    @ApiModelProperty(value = "文件夹路径")
    @NotBlank(message = "文件夹路径不能为空")
    private String folderPath;

    /**
     * 文件名称
     */
    @ApiModelProperty(value = "文件名称")
    @NotBlank(message = "文件名称不能为空")
    private String fileName;

}
