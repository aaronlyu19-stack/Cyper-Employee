package cn.caijiajia.channelcoreapi.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 调用外部接口异常类型
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/27
 */
@Getter
@AllArgsConstructor
public enum CallError {
	/**
	 * 调用首登归因消息异常
	 */
	CALL_ROCKETMQ_FIRST_LOGIN_ERROR("调用首登归因消息异常"),
    /**
     * 调用资金接口异常
     */
    CALL_FUNDCORE_ERROR("调用资金异常"),
    /**
     * 调用风控接口异常
     */
    CALL_RISK_ACCOUNT_ERROR("调用额度接口异常"),
    /**
     * 调用etunnel异常
     */
    CALL_ETUNNEL_ERROR("调用etunnel异常"),
    /**
     * 调用vcode异常
     */
    CALL_VCODE_ERROR("调用vcode异常"),
    /**
     * 调用进件接口异常
     */
    CALL_APPLY_CENTER_ERROR("调用进件接口异常"),
    /**
     * 调用风险接口异常
     */
    CALL_RISK_ERROR("调用风险接口异常"),
    /**
     * 调用额度接口异常
     */
    CALL_ACCOUNT_ERROR("调用额度接口异常"),
    /**
     * 调用卡接口异常
     */
    CALL_CARD_ERROR("调用卡接口异常"),
    /**
     * 调用借款接口异常
     */
    CALL_LEND_ERROR("调用借款接口异常"),
    /**
     * 调用还款接口异常
     */
    CALL_REPAY_ERROR("调用还款接口异常"),
    /**
     * 调用还款校验接口异常
     */
    CALL_REPAY_FRONT_ERROR("调用还款校验接口异常"),
    /**
     * 调用用户接口异常
     */
    CALL_USER_ERROR("调用用户接口异常"),
    /**
     * 调用客户接口异常
     */
    CALL_PERSONAS_ERROR("调用客户接口异常"),
    /**
     * 调用账务接口异常
     */
    CALL_LOAN_ERROR("调用账务接口异常"),
    /**
     * 调用文件接口异常
     */
    CALL_OSS_ERROR("调用文件接口异常"),
    /**
     * 调用缓存接口异常
     */
    CALL_CACHE_ERROR("调用缓存接口异常"),
    /**
     * 调用影像件接口异常
     */
    CALL_IMAGE_DATA_ERROR("调用影像件接口异常"),
    /**
     * 调用资信接口异常
     */
    CALL_CREDIT_CORE_ERROR("调用资信接口异常"),
    /**
     * 调用报文网关异常
     */
    CALL_CHANNEL_GW_ERROR("调用报文网关异常"),
    /**
     * 调用定价异常
     */
    CALL_PRICING_ERROR("调用定价异常"),
    /**
     * 调用绑卡异常
     */
    CALL_PAYMENT_ERROR("调用绑卡异常"),
    /**
     * 不支持delegator
     */
    NOT_SUPPORT_DELEGATOR_ERROR("不支持的delegator"),
    /**
     * 调用资金配置中心异常
     */
    CALL_FUND_CONFIG_ERROR("调用资金配置中心异常"),
    /**
     * 调用协议异常
     */
    CALL_CONTRACT_ERROR("调用协议异常"),
    /**
     * 调用文件网关异常
     */
    CALL_FILE_GW_ERROR("调用文件网关异常"),
    /**
     * 调用特征平台异常
     */
    CALL_FEATURE_ERROR("调用文件网关异常"),
    /**
     * 调用算费异常
     */
    CALL_FEE_CALCULATOR_ERROR("调用算费异常"),
    /**
     * 调用产品配置异常
     */
    CALL_PRODUCT_CONFIG_ERROR("调用产品配置异常"),
    ;
    private final String msg;

}
