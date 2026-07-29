package cn.caijiajia.payment.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

/**
 * 刷新协议签约信息请求
 * @version 1.0.0
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "刷新协议签约信息请求")
public class RefreshSignContractInfoReq {

    /**
     * oss桶名称
     */
    @ApiModelProperty(value = "oss桶名称")
    @NotBlank(message = "oss桶名称")
    private String bucketName;

    /**
     * 文件路径
     */
    @ApiModelProperty(value = "文件路径")
    @NotBlank(message = "文件路径")
    private String filePath;

}
