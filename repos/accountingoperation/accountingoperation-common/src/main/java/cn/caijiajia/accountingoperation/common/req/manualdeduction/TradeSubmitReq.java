package cn.caijiajia.accountingoperation.common.req.manualdeduction;

import cn.caijiajia.accountingoperation.common.constants.Constants;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * 交易申请提交
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TradeSubmitReq {

    @NotBlank
    @ApiModelProperty("uid")
    private String uid;

    @NotBlank
    @ApiModelProperty("业务流水号，外部传人")
    private String bizSerial;

    @NotBlank
    @ApiModelProperty("前置交易流水号，外部传人")
    private String frontBizNo;

    @NotNull
    @ApiModelProperty("交易业务类型")
    private String tradeBizType = Constants.TRADE_BIZ_TYPE_REPAY;

    @NotNull
    @ApiModelProperty("交易业务码")
    private String tradeBizCode = Constants.TRADE_BIZ_CODE_REPAY_MANUAL_DEDUCT;

    @NotBlank
    @ApiModelProperty("请求来源")
    private String requestSource;

    @NotNull
    @ApiModelProperty("交易金额，单位分")
    private Integer amount;

    @ApiModelProperty("交易信息，不同的业务类型结构不同")
    private String tradeInfo;

    @ApiModelProperty("交易扩展信息，内容需与tradeorder约定")
    private Map<String, String> extend;

    // DB required

    @ApiModelProperty("扣款的支付卡 ID")
    private String cardId;
}