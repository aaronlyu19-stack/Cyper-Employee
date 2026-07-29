package cn.caijiajia.repayengine.common.api.req;

import cn.caijiajia.repayengine.common.api.enums.DeductWay;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 扣款单请求
 * 【小贷无担保迁移改造】新增类
 * 用于无担保场景下，数禾侧已完成扣款，将扣款信息同步到还款引擎
 * @author: wqw
 * @date: 2025/12/17 11:01
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "扣款单请求")
public class DeductBillReq {

    @ApiModelProperty("扣款流水号")
    @NotBlank(message = "扣款流水号不能为空")
    private String deductBillNo;

    @ApiModelProperty("扣款渠道")
    @NotNull(message = "扣款渠道不能为空")
    private PayChannel payChannel;

    @ApiModelProperty("支付方式")
    @NotNull(message = "支付方式不能为空")
    private PayType payType;

    @ApiModelProperty("支付工具号")
    @NotBlank(message = "支付工具号不能为空")
    private String payInstrumentNo;

    @ApiModelProperty("扣款金额")
    @NotNull(message = "扣款金额不能为空")
    private Integer deductAmount;

    @ApiModelProperty("扣款顺序号")
    @NotNull(message = "扣款顺序号不能为空")
    private Integer deductSeqNo;

    @ApiModelProperty("扣款商户号")
    private String deductMerchantNo;

    @ApiModelProperty("支付渠道")
    @NotBlank(message = "支付渠道不能为空")
    private String deductChannel;

    @ApiModelProperty("扣款成功时间")
    @NotNull(message = "扣款成功时间不能为空")
    private Date deductSuccessTime;

    @ApiModelProperty("扣款方式")
    @NotNull(message = "扣款方式不能为空")
    private DeductWay deductWayEnum;
}
