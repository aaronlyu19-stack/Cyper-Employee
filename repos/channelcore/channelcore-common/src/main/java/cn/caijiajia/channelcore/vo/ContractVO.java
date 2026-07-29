package cn.caijiajia.channelcore.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/8/13 17:45
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("协议信息对象")
public class ContractVO {

    @ApiModelProperty("需要查询的模板编码")
    @NotBlank(message = "授权时间不能为空")
    private String templateCode;

    /**
     * 文件路径 不包含文件名
     */
    @ApiModelProperty("文件路径")
    @NotBlank(message = "授权时间不能为空")
    private String filePath;

    @ApiModelProperty("授权时间")
    @NotNull(message = "授权时间不能为空")
    private Date authDate;

    @ApiModelProperty("签署时间")
    @NotNull(message = "签署时间不能为空")
    private Date signDate;

    @ApiModelProperty("资方")
    private String assetBank;

    @ApiModelProperty("资金包")
    private String assetId;
}
