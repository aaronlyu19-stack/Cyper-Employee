package cn.caijiajia.channelcore.service.bo.lend;


import cn.caijiajia.channelcore.enums.ApiBusinessTypeEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendTrialReq {
    @NotBlank(message = "uid不能为空")
    private String uid;

    @NotBlank(message = "cuid不能为空")
    private String cuid;

    @NotBlank(message = "第三方流水号")
    private String serial;

    @NotNull(message = "stage不能为空")
    private Integer stage;

    @NotNull(message = "amount不能为空")
    private Integer amount;

    @NotBlank(message = "prePayType不能为空")
    private String prePayType;

    @NotBlank(message = "channel不能为空")
    private String channel;

    private String extInfo;
    /**
     * 优惠券ID
     */
    private String couponId;

    private String loanLifeToken;

    /**
     * 年化利率
     */
    private BigDecimal  annualFeeRate;

    /**
     * 业务类型
     */
    private ApiBusinessTypeEnum apiBusinessTypeEnum;

    /**
     * 外部渠道是否支持权益借款
     */
    private Indicator channelSupportEquityLend = Indicator.N;
}
