package cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.constants;

/**
 * @author limingliang
 */
public class CustomerStrategyConstants {

    /**
     * 正常响应
     */
    public static final int SUCCESS = 200;

    /**
     * 可用额度不足
     */
    public static final int FAIL_NO_LIMIT = 2002;

    /**
     * 没有配置
     */
    public static final int FAIL_NO_CONFIG = 2003;

    private CustomerStrategyConstants() {
    }
}
