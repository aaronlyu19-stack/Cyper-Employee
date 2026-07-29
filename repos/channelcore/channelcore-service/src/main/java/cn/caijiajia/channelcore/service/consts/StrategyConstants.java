package cn.caijiajia.channelcore.service.consts;

/**
 * <pre>
 * 策略相关常量
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/9/19
 */
public class StrategyConstants {

    /**
     * 撞库结果通过
     */
    public static final String ACCESS_ACCEPTED = "Y";
    /**
     * 撞库结果拒绝
     */
    public static final String ACCESS_DENIED = "N";
    /**
     * 策略参数uid
     */
    public static final String STRATEGY_PARAM_UID = "uid";
    /**
     * 准入撞库结果对象
     */
    public static final String ACCESS_STRATEGY_RESULT = "accessMode";
    /**
     * 进件撞库结果对象-重撞库结果标签
     */
    public static final String CREDIT_STRATEGY_HEIGHTFLAG = "heightFlag";
    /**
     * 进件撞库结果对象-轻撞库结果标签
     */
    public static final String CREDIT_STRATEGY_LIGHTFLAG = "lightFlag";
    /**
     * 准入撞库业务流
     */
    public static final String ACCESS_STRATEGY_BIZKEY = "accessStrategyProcess";
    /**
     * 进件撞库业务流
     */
    public static final String CREDIT_STRATEGY_BIZKEY = "creditStrategyProcess";
}
