package cn.caijiajia.repayengine.common.constant;

/**
 * @description: 接口地址常量
 * @author: wuqingwu
 * @create: 2020/08/28 18:09
 */
public class FeignMethodUrlConst {

    /**
     * 分离部署服务名code。按业务划分
     */
    public static final String DEFAULT = "DEFAULT";
    public static final String AUTO_DEDUCT_ADDBATCH = "AUTO_DEDUCT_ADDBATCH";

    /***     当业务属于AUTO_DEDUCT_ADDBATCH 时，对extInfoMap中参数检验固定值     ***/
    public static final String ADD_BATCH = "addBatch";// value
    public static final String BATCH_FLAG = "batchFlag";   //key

    /***         repayengine 接口地址     *****/
    public static final String REPAY_APPLY_RESULT = "/repay/apply_result";
    public static final String REPAY_APPLY_SUBMIT = "/repay/apply_submit";
    public static final String REPAY_TRIAL_V2_0_0 = "/repayengine/repay_trial/v2.0.0";
    public static final String REPAY_TRIAL = "/repayengine/repay_trial";
    public static final String APPLY_RESULT = "/apply_result";
    public static final String DATA_MANAGE_QUERY_REPAY_APPLY = "/repayengine/data_manage/query/repay_apply";
    public static final String DATA_MANAGE_QUERY_DEDUCT_BILL = "/repayengine/data_manage/query/deduct_bill";
    public static final String DATA_MANAGE_QUERY_REFUND_BILL = "/repayengine/data_manage/query/refund_bill";
    public static final String DATA_MANAGE_QUERY_REBACK_BILL = "/repayengine/data_manage/query/rebackInfo";

    /***         开票退款接口地址     *****/
    public static final String REFUND_APPLY = "/repayengine/refund/apply";
    public static final String REFUND_BATCH_APPLY = "/repayengine/refund/batchApply";

}
