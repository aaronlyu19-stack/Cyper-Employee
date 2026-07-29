package cn.caijiajia.channelcoreapi.domain.lend;

import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.lend.LendScene;
import cn.caijiajia.channelcoreapi.constants.lend.LendTrailActuator;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * 借款试算申请业务对象
 *
 * @author liuchenglong
 * @date 2025-02-20 10:03
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LendTrialApplyBO {

    /**
     * 渠道
     */
    private String channel;

    /**
     * 渠道用户id
     */
    private String cuid;

    /**
     * 内部用户id
     */
    private String uid;

    /**
     * 借款试算流水号
     */
    private String channelLendTrialSerial;

    /**
     * 渠道授信流水号
     */
    private String channelCreditSerial;

    /**
     * 借款金额
     */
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

    /**
     * 是否以走权益
     */
    private Indicator useEquityLend;

    /**
     * 是否路由成功
     */
    private Indicator lendRouteSuccess;

    /**
     * 借款试算执行器
     */
    private LendTrailActuator lendTrailActuator;
    /**
     * 借款试算年化利率
     * 借款试算执行器 是 BY_SELF 才需要有值
     */
    private BigDecimal annualFeeRate;
    /**
     * 借款配置(新)
     */
    private LendConfig lendConfig;
    /**
     * 借款场景
     */
    private LendScene lendScene;
}
