package cn.caijiajia.fundcore.service.standard.constant;

/**
 * 标准流程常量
 *
 * @author liuchenglong
 * @date 2021/12/29 上午11:30
 */
public class StandardProcessConstant {

    private StandardProcessConstant() {
        // 私有化构造
    }

    /**
     * 资方
     */
    public static final String BANK = "bank";

    /**
     * 资金包
     */
    public static final String ASSET_ID = "assetId";

    /**
     * 放款process防超放redis后缀
     */
    public static final String LEND_REDIS_SUFFIX = "LEND_REDIS_KEY";

    /**
     * 业务流拉取资方redis后缀
     */
    public static final String BIZ_FLOW_RESTORE_REDIS_SUFFIX = "RESTORE_BIZFLOW_REDIS_KEY";

}
