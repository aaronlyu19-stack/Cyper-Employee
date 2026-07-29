package cn.caijiajia.repayengine.common.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 扣款详情
 *
 * @author: wuqingwu
 * @create: 2025/02/27 13:44
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeductDetailInfo {

    @ApiModelProperty("银行流水号")
    @NotBlank(message = "银行流水号不能为空")
    private String bankSerial;
    @ApiModelProperty("扣款流水号")
    @NotBlank(message = "扣款流水号不能为空")
    private String deductSerial;
    @ApiModelProperty("扣款顺序号")
    @NotNull(message = "扣款顺序号不能为空")
    private Integer deductSeqNo;
    @ApiModelProperty("扣款金额")
    @NotNull(message = "扣款金额不能为空")
    private Integer deductAmount;
    @ApiModelProperty("挂账渠道")
    @NotBlank(message = "挂账渠道不能为空")
    private String chargeUpChannel;
    @ApiModelProperty("挂账渠道类型：线上/线下")
    @NotBlank(message = "挂账渠道类型不能为空")
    private String chargeUpChannelType;
}
