package cn.caijiajia.channelcore.service.bo.lend;

import cn.caijiajia.channelcore.entity.config.LendConfig;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeOutBo;
import cn.caijiajia.channelcoreapi.constants.lend.LendTrailActuator;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * 借款试算业务对象
 *
 * @author wangtaotao
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LendTrialInBo {
    /**
     * 用户交易业务类型
     */
    private UserTradBusineTypeOutBo userTradBusType;
    /**
     * 借款试算入参
     */
    private LendTrialReq lendTrialReq;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 借款路由结果
     */
    private LendRouteOutBo lendRouteOutBo;
    /**
     * 是否可以走权益
     */
    private Indicator chooseEquityLend;
	/**
	 * 借款配置(老)
	 */
	private LendConfig lendConfig;
	/**
	 * 借款配置(新)
	 */
	private cn.caijiajia.channelcoreapi.config.LendConfig lendConfigNew;
    /**
     * 借款试算执行器
     */
    private LendTrailActuator lendTrailActuator;
    /**
     * 借款试算年化利率
     * 借款试算执行器 是 BY_SELF 才需要有值
     */
    private BigDecimal annualFeeRate;
}
