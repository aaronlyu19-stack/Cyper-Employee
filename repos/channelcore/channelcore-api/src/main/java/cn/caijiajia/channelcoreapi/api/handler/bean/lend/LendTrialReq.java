package cn.caijiajia.channelcoreapi.api.handler.bean.lend;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseReq;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;

/**
 * 借款试算请求参数
 *
 * @author liuchenglong
 * @date 2025-02-14 16:33
 */
@Getter
@Setter
@Accessors(chain = true)
public class LendTrialReq extends BaseReq {

    private static final long serialVersionUID = 8887529498506347333L;
    /**
     * 借款试算流水号
     */
    @NotBlank(message = "借款试算流水号不能为空")
    private String channelLendTrialSerial;

    /**
     * 渠道授信流水号
     */
    private String channelCreditSerial;

    /**
     * 借款金额
     */
    @NotNull(message = "借款金额不能为空")
    @Positive(message = "借款金额必须大于0")
    private Integer amount;

    /**
     * 借款期数
     */
    private Integer stage;

    /**
     * 优惠券ID
     * 说明: 优惠券会影响借款试算年化利率
     */
    private String couponId;

    /**
     * 外部渠道是否支持权益借款
     */
    private Indicator channelSupportEquityLend = Indicator.N;

}
