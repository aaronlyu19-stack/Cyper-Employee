package cn.caijiajia.repayengine.common.constant;

/**
 * @desc：Bizflow process bean name constants
 * @date：2019-08-02 15:44
 * @author：lujie
 */
public class BizFlowConstants {

    public static final String BIZFLOW_REPAY_TRIAL_APPLY = "repay_trial"; //还款试算流程key

//    public static final String BIZFLOW_ENJOYPAY_V4_0_0_APPLY = "ve400_apply"; //还享花400同步流程key
//    public static final String BIZFLOW_ENJOYPAY_V4_0_0_HANDLE = "ve400_handle"; //还享花400异步流程key

    @Deprecated
    public static final String BIZFLOW_ENJOYPAY_V3_3_0_APPLY = "ve330_apply"; //还享花330同步流程key
    @Deprecated
    public static final String BIZFLOW_ENJOYPAY_V3_3_0_HANDLE = "ve330_handle"; //还享花330异步流程key


    @Deprecated
    public static final String BIZFLOW_ORDER_V3_0_0_APPLY = "vr300_apply"; //灵活还款v300同步流程key
    @Deprecated
    public static final String BIZFLOW_ORDER_V3_0_0_HANDLE = "vr300_handle"; //灵活还款v300异步流程key

    @Deprecated
    public static final String BIZFLOW_HEAVY_V3_0_1_APPLY = "vh301_apply"; //重资产vh301同步流程key
    @Deprecated
    public static final String BIZFLOW_HEAVY_V3_0_1_HANDLE = "vh301_handle"; //重资产vh301异步流程key
    @Deprecated
    public static final String BIZFLOW_HEAVY_V3_0_1_INCOME = "vh301_income"; //重资产vh301异步入账流程key

    @Deprecated
    public static final String BIZFLOW_HEAVY_V3_1_0_APPLY = "vh310_apply"; //重资产vh310同步流程key
    @Deprecated
    public static final String BIZFLOW_HEAVY_V3_1_0_HANDLE = "vh310_handle"; //重资产vh310异步流程key

    public static final String BIZFLOW_LIGHT_V3_1_0_APPLY = "vl310_apply"; //轻资产vh310同步流程key
    public static final String BIZFLOW_LIGHT_V3_1_0_HANDLE = "vl310_handle"; //轻资产vh310异步流程key
    public static final String BIZFLOW_LIGHT_V3_1_0_INCOME = "vl310_income"; //轻资产vh310异步入账流程key

    public static final String BIZFLOW_LIGHT_V3_2_0 = "vl320"; //轻资产同步还款vl320流程key

    public static final String BIZFLOW_HEAVY_V4_0_0_APPLY = "vh400_apply"; //重资产vh400同步主流程key
    public static final String BIZFLOW_HEAVY_V4_0_0_HANDLE = "vh400_handle"; //重资产vh400异步主流程key
    public static final String BIZFLOW_HEAVY_V4_0_0_INCOME = "vh400_income"; //重资产vh400异步子流程key

    /****================================bizflow对应的BizKey start====================================*****/

    public static final String BIZFLOW_BIZ_KEY_ENJOYPAY_V4_0_0_APPLY = "PF-tradebiz-repayapply_enjoypay_ve400"; //账期制V400还款同步流程
    public static final String BIZFLOW_BIZ_KEY_ENJOYPAY_V4_0_0_HANDLE = "PF-tradebiz-repayhandle_enjoypay_ve400"; //账期制V400还款异步流程

    public static final String BIZFLOW_BIZ_KEY_HEAVY_V4_0_1_APPLY = "PF-tradebiz-repayapply_orderpay_vh401"; //分期制重资产V401还款同步流程
    public static final String BIZFLOW_BIZ_KEY_HEAVY_V4_0_1_HANDLE = "PF-tradebiz-repayhandle_orderpay_vh401"; //分期制重资产V401还款异步流程
    public static final String BIZFLOW_BIZ_KEY_HEAVY_V4_0_1_INCOME = "PF-tradebiz-repayincome_orderpay_vh401"; //分期制重资产V401还款异步入账流程


    /****================================bizflow对应的BizKey start====================================*****/



    /****================================bizflow内部变量定义 start====================================*****/

    public static final String REPAY_SPLIT_FINISHED = "repaySplitFinished"; //还款模式策略执行是否结束
//    public static final String DEDUCT_SPLIT_FINISHED = "deductSplitFinished"; //扣款单是否拆单完成
    public static final String DEDUCT_FINISHED = "deductFinished"; //扣款单是否完成扣款
    public static final String FUND_INCOME_FINISHED = "fundIncomeFinished"; //资方完成入账
    public static final String REPAY_FINISHED = "repayFinished"; //还款子流程是否完成

    /****================================bizflow内部变量定义 start====================================*****/



    /****================================以下为流程节点====================================*****/
    public static final String REPAY_TRIAL_PROCESS_NODE_P010010 = "repayTrialP01001";
    public static final String REPAY_TRIAL_PROCESS_NODE_P010020 = "repayTrialP01002";
    public static final String REPAY_TRIAL_PROCESS_NODE_P010030 = "repayTrialP01003";
    public static final String REPAY_TRIAL_PROCESS_NODE_P010040 = "repayTrialP01004";
    public static final String REPAY_TRIAL_PROCESS_NODE_P010041 = "repayTrialP010041";
    public static final String REPAY_TRIAL_PROCESS_NODE_P010041S2 = "repayTrialP010041S2";
    public static final String REPAY_TRIAL_PROCESS_NODE_P010041S3 = "repayTrialP010041S3";
    public static final String REPAY_TRIAL_PROCESS_NODE_P010050 = "repayTrialP01005";

    public static final String REPAY_ROUTE_PROCESS_NODE_P040026 = "repayRouteP040026";
    public static final String REPAY_ROUTE_PROCESS_NODE_P040026S4 = "repayRouteP040026S4";
    public static final String REPAY_ROUTE_PROCESS_NODE_P040027 = "repayRouteP040027";
    public static final String REPAY_ROUTE_PROCESS_NODE_P040028 = "repayRouteP040028";
    public static final String REPAY_ROUTE_PROCESS_NODE_P040028S4 = "repayRouteP040028S4";

    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P010001 = "P010001";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P010002 = "P010002";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P010010 = "P010010";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P020001 = "P020001";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P020001S1 = "P020001S1";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P020099 = "P020099";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P025000 = "P025000";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P025001 = "P025001";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P025002 = "P025002";
    @Deprecated
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P025003 = "P025003";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P025004 = "P025004";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P025004S4 = "P025004S4";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P026000 = "P026000";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P030080 = "P030080";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P030081 = "P030081";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P030800 = "P030800";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P030800S1 = "P030800S1";
    @Deprecated
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P030810 = "P030810";
    @Deprecated
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P030811 = "P030811";
    @Deprecated
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P030812 = "P030812";
    @Deprecated
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P030814 = "P030814";
    @Deprecated
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P030815 = "P030815";
    @Deprecated
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P030816 = "P030816";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P030809 = "P030809";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P030686S1 = "P030686S1";
    @Deprecated
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P030687 = "P030687";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P030688 = "P030688";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P030817 = "P030817";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P030817S4 = "P030817S4";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P030900 = "P030900";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P030900S1 = "P030900S1";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P030990 = "P030990";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P030990S4 = "P030990S4";
    @Deprecated
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P030999 = "P030999";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH040001 = "PH040001";
    @Deprecated
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P040001 = "P040001";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH040006 = "PH040006";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P040010 = "P040010";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P040010S4 = "P040010S4";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P040020 = "P040020";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P040020S4 = "P040020S4";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P040023S4 = "P040023S4";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P040025 = "P040025";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P040030 = "P040030";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P040030S4 = "P040030S4";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P040041 = "P040041";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P040049 = "P040049";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P040050 = "P040050";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P040051 = "P040051";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P040054 = "P040054";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P040055 = "P040055";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P040056 = "P040056";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P040057 = "P040057";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P040058 = "P040058";
    @Deprecated
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P040059 = "P040059";
    @Deprecated
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P050999 = "P050999";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P040060 = "P040060";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P040061 = "P040061";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P040062 = "P040062";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P040070 = "P040070";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH040080 = "PH040080";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P040090 = "P040090";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P060010 = "P060010";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH060010 = "PH060010";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH060070 = "PH060070";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH060080 = "PH060080";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH060090 = "PH060090";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P060010S1 = "P060010S1";
    @Deprecated
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P060010S2 = "P060010S2";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P060020 = "P060020";
    @Deprecated
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P060090 = "P060090";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070000 = "P070000";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070001 = "P070001";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070005S4 = "P070005S4";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070071S4 = "P070071S4";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070002 = "P030081";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070010 = "P070010";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070010S4 = "P070010S4";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070011 = "P070011";
    @Deprecated
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070012 = "P070012";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH070018 = "PH070018";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070020 = "P070020";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070021 = "P070021";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070021S4 = "P070021S4";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070030 = "P070030";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070031 = "P070031";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070032 = "P070032";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070033 = "P070033";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P0700341 = "P0700341";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P0700342 = "P0700342";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070035S2 = "P070035S2";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070035S4 = "P070035S4";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070036S2 = "P070036S2";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070036S1 = "P070036S1";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH070036 = "PH070036";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070037 = "P070037";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH070037 = "PH070037";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070037S1 = "P070037S1";
    @Deprecated
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070038 = "P070038";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070038S1 = "P070038S1";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070039 = "P070039";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH070039 = "PH070039";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070039S1 = "P070039S1";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070040 = "P070040";
    @Deprecated
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070041 = "P070041";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH070041 = "PH070041";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070050 = "P070050";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070060 = "P070060";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070061 = "P070061";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070069 = "P070069";

    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070069S1 = "P070069S1";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070070 = "P070070";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070070S1 = "P070070S1";
    @Deprecated
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070070S2 = "P070070S2";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070075 = "P070075";
    @Deprecated
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070080 = "P070080";
    @Deprecated
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070085 = "P070085";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070999 = "P070999";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P080050 = "P080050";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH080050 = "PH080050";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P999999 = "P999999";

    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE010002 = "PE010002";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE010060 = "PE010060";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE020001 = "PE020001";
    @Deprecated
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE020002 = "PE020002";

    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE020002S1 = "PE020002S1";

    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE020020 = "PE020020";

    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE030026 = "PE030026";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE030028 = "PE030028";


    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE030080 = "PE030080";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE030800 = "PE030800";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE030810 = "PE030810";

    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE030890 = "PE030890";

    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE030900 = "PE030900";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE030900S1 = "PE030900S1";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE030920 = "PE030920";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE030920S1 = "PE030920S1";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE030940 = "PE030940";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE030980 = "PE030980";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE030999 = "PE030999";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE060001 = "PE060001";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE060010 = "PE060010";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE025002 = "PE025002";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE070011 = "PE070011";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE070020 = "PE070020";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE070021 = "PE070021";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE070028 = "PE070028";

    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE070031 = "PE070031";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE070032 = "PE070032";

    @Deprecated
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE070036 = "PE070036";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE070036S1 = "PE070036S1";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE070037 = "PE070037";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE070038 = "PE070038";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE070040 = "PE070040";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE070041 = "PE070041";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE070050 = "PE070050";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE070069 = "PE070069";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE080050 = "PE080050";
















    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_D010002 = "D010002";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_D020001 = "D020001";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_D020002 = "D020002";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_D020003 = "D020003";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_D020004 = "D020004";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_D020001S1 = "D020001S1";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_D020020 = "D020020";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_D030080 = "D030080";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_D030800 = "D030800";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_D030810 = "D030810";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_D030081 = "D030081";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_D030900S1 = "D030900S1";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_D030920 = "D030920";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_D030940 = "D030940";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_D030999 = "D030999";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_D060010 = "D060010";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_D025002 = "D025002";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_D070011 = "D070011";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_D070021 = "D070021";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_D070020 = "D070020";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_D070028 = "D070028";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_D070036 = "D070036";

    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_D070037S2 = "D070037S2";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_D070038 = "D070038";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_D070039 = "D070039";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_D070040 = "D070040";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_D070041 = "D070041";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_D070069 = "D070069";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_D070080 = "D070080";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_D070999 = "D070999";

    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P000000 = "P000000";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P010002S3 = "P010002S3";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P020001S3 = "P020001S3";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P025004S3 = "P025004S3";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P030688S3 = "P030688S3";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P030817S3 = "P030817S3";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P030990S3 = "P030990S3";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P040010S3 = "P040010S3";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P040030S3 = "P040030S3";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P060010S3 = "P060010S3";

    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P065010S3 = "P065010S3";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P065026S3 = "P065026S3";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P065028S3 = "P065028S3";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P065028S4 = "P065028S4";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P065040S3 = "P065040S3";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P065050S3 = "P065050S3";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P065080S3 = "P065080S3";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070010S3 = "P070010S3";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070020S3 = "P070020S3";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070021S3 = "P070021S3";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070025S3 = "P070025S3";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070028S3 = "P070028S3";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070030S3 = "P070030S3";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070031S3 = "P070031S3";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070035S3 = "P070035S3";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070036S3 = "P070036S3";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070037S3 = "P070037S3";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070038S3 = "P070038S3";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070045S3 = "P070045S3";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P080050S3 = "P080050S3";


    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PL040010 = "PL040010";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PL040020 = "PL040020";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PL040030 = "PL040030";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PL040040 = "PL040040";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PL040050 = "PL040050";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PL040999 = "PL040999";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PL060010 = "PL060010";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PL060999 = "PL060999";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PL070001 = "PL070001";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PL070001_SYNC = "PL070001_SYNC";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PL070012 = "PL070012";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PL070021 = "PL070021";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PL070029 = "PL070029";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PL070032 = "PL070032";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PL070038 = "PL070038";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PL070070 = "PL070070";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PL070080 = "PL070080";
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PL070085 = "PL070085";


    //订单制新增节点  PR Vr3.0.0
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PR010002 = "PR010002";//金额验证、单订单验证
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P010010 = "P010010";//请求幂等
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PR020001 = "PR020001";//保存请求信息,分期信息不在此节点存储
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P030080 = "P030080";//支付工具初始化
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PR030688 = "PR030688";//订单信息初始化，订单下全部分期
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PR030817 = "PR030817";//拆还款单
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PR040006 = "PR040006";//锁单
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PR040010 = "PR040010";//试算，整合分期数据
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PR040030 = "PR040030";//保存还款单信息、分期信息
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH040001 = "PH040001";//preRepay校验
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PR040041 = "PR040041";//获取微信支付参数

//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P065010S3 = "P065010S3";//按照还款单循环拆单
    /********************此处按照还款单循环          start**/
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P065026S3 = "P065026S3";//策略入参
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P065028S3 = "P065028S3";//策略出参
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P065040S3 = "P065040S3";//BY决策结果聚合拆扣款单
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PR065050 = "PR065050";//限额拆扣款单,不拆单，扣款单排序
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PR040080 = "PR040080";//获取三方支付参数 ALIPAY
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P065080S3 = "P065080S3";//保存扣款单
    /********************此处按照还款单循环          end**/

    //    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P040030S3 = "P040030S3";//保存还款单支付工具信息
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PR025004 = "PR025004";//启动异步流程
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P026000 = "P026000";//组织还款受理结果报文

    //异步
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070010S3 = "P070010S3";//决策出需要执行扣款的扣款单
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PR070020 = "P0000000";//分账调用清分 一期不实现
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070021S3 = "P070021S3";//执行扣款
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070025S3 = "P070025S3";//扣款结果
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PR070028 = "PR070028";//生成兜底扣款单

    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PR070300 = "PR070300";//是否需要先资方入账决策
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PR0700341 = "PR0700341";//客账入账前通知资方入账
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PR0700342 = "PR0700342";//客账入账前获取资方入账明细
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070030S3 = "P070030S3";//扣款后处理 ,前序扣款失败剩余置废弃
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070031S3 = "P070031S3";//入账前置，选择入账还款单
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PR070036 = "PR070036";//入账
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH070037 = "PH070037";//获取入账明细
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PR070038 = "PR070038";//入账后处理准备,更新订单
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH070039 = "PH070039";//调整额度
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH070041 = "PH070041";//入账后通知资方  一期不实现。空节点
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070045S3 = "P070045S3";//入账结果推送台账  一期不实现。空节点
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070069S1 = "P070069S1";//订单结清还款返现
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070075 = "P070075";//分期优惠返现
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P070070S1 = "P070070S1";//订单解锁
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH080050 = "PH080050";//发送结果消息
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_P999999 = "P999999";//发送结果消息


    /*****************************重资产v4新流程节点 start**********************************************/

    //同步
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH110001 = "PH110001";//准入校验
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH110010 = "PH110010";//请求幂等
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH130080 = "PH130080";//支付工具初始化
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH130090 = "PH130090";//保存请求信息
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH130688 = "PH130688";//订单信息初始化
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH130817 = "PH130817";//拆还款单
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH140010 = "PH140010";//preRepay校验
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH140020 = "PH140020";//锁单
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH140030 = "PH140030";//还款试算
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH150010 = "PH150010";//保存还款单

    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160026 = "PH160026";//决策入参
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160028 = "PH160028";//决策出参

    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160030 = "PH160030";//BY决策结果聚合拆扣款单
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160060 = "PH160060";//获取三方支付参数
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160060V1 = "PH160060V1";//获取三方支付参数
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160090 = "PH160090";//保存扣款单
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH161010 = "PH161010";//启动异步流程
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH161060 = "PH161060";//组织还款受理结果报文

    //异步主流程
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170005 = "PH170005";//开启异步子流程
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170080 = "PH170080";//等待子流程结束
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170090 = "PH170090";//订单解锁
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH180050 = "PH180050";//发送结果消息
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH999999 = "PH999999";//收尾节点

    //异步子流程
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170010 = "PH170010";//拆扣款单前置
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160026 = "PH160026";//决策入参
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160028 = "PH160028";//决策出参
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160030 = "PH160030";//BY决策结果聚合拆扣款单
        public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160050 = "PH160050";//限额拆扣款单
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160090 = "PH160090";//保存扣款单


    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170015 = "PH170015";//执行扣款前置
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170018 = "PH170018";//资方扣款指令
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170020 = "PH170020";//清分试算
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170021 = "PH170021";//执行扣款
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170030 = "PH170030";//获取扣款结果

    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170031 = "PH170031";//客账入账前通知资方入账
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170032 = "PH170032";//客账入账前获取资方入账明细

    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170033 = "PH170033";//生成兜底扣款单



    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170034 = "PH170034";//扣款后置处理，前序失败的扣款单置为废弃
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170036 = "PH170036";//客账入账
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170037 = "PH170037";//获取客账入账结果
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170038 = "PH170038";//入账后更新订单信息
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170039 = "PH170039";//恢复额度
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170041 = "PH170041";//通知资方入账
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170045 = "PH170045";//入账结果推送台账
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170069 = "PH170069";//结清返现记录
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170075 = "PH170075";//优惠返现记录
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170999 = "PH170999";//子流程结束节点处理

    /*****************************重资产v4新流程节点 end  **********************************************/



    /*****************************账期制v4新流程节点 start**********************************************/

    //同步
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE110001 = "PE110001";//准入校验
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE110010 = "PE110010";//请求幂等
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE110060 = "PE110060";//锁单
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE120001 = "PE120001";//还款试算
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE120006 = "PE120006";//整合试算结果，初始化还款单元数据
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE120020 = "PE120020";//获取资方数据
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE130080 = "PE130080";//支付工具初始化
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE130090 = "PE130090";//优惠券锁定

    //循环
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE130100 = "PE130100";//筛选还款单元数据
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE130626 = "PE130626";//还款模式策略入参
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE130628 = "PE130628";//还款模式策略出参
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE130630 = "PE130630";//聚合还款单元数据

    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE130817 = "PE130817";//拆还款单
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE150010 = "PE150010";//保存还款单

    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE160026 = "PE160026";//扣款渠道决策入参
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE160028 = "PE160028";//扣款渠道决策出参
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE160030 = "PE160030";//BY决策结果聚合拆扣款单
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE160060 = "PE160060";//获取三方支付参数
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE160090 = "PE160090";//保存扣款单

    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE161010 = "PE161010";//启动异步流程
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE161060 = "PE161060";//组织还款受理结果报文

    //异步主流程
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170005 = "PE170005";//筛选还款单

    //异步子流程 循环拆扣款单
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170010 = "PE170010";//拆扣款单前置
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170012 = "PE170012";//试算校验总金额

//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE160026 = "PE160026";//扣款渠道决策入参
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE160028 = "PE160028";//扣款渠道决策出参
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE160030 = "PE160030";//BY决策结果聚合拆扣款单
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE160050 = "PE160050";//限额拆扣款单
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE160090 = "PE160090";//保存扣款单


    //循环扣款
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170015 = "PE170015";//执行扣款前置，筛选扣款单
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170020 = "PE170020";//清分试算
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170021 = "PE170021";//执行扣款
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170030 = "PE170030";//获取扣款结果
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170031 = "PE170031";//生成兜底扣款单


    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170100 = "PE170100";//扣款后置处理，前序失败的扣款单置为废弃

//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170110 = "PE170110";//筛选还款单元数据
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170120 = "PE170120";//生成入账单

    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170130 = "PE170130";//筛选入账单

    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170132 = "PE170132";//客账入账前通知资方入账
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170133 = "PE170133";//客账入账前获取资方入账明细

    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170036 = "PE170036";//客账入账
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170037 = "PE170037";//获取客账入账结果
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170038 = "PE170038";//入账后更新订单信息
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170041 = "PE170041";//通知资方入账


    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170050 = "PE170050";//更新全局入账明细
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170060 = "PE170060";//恢复额度
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170045 = "PE170045";//入账结果推送台账
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170069 = "PE170069";//结清返现记录
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170070 = "PE170070";//订单解锁
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170090 = "PE170090";//优惠券消费
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE180050 = "PE180050";//发送结果消息
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PE999999 = "P999999";//收尾节点

    /*****************************账期制v4新流程节点 end  **********************************************/





    /*****************************重资产v401新流程节点 start**********************************************/

    //同步
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH110001 = "PH110001";//准入校验
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH110010 = "PH110010";//请求幂等
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH130080 = "PH130080";//支付工具初始化
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH130090 = "PH130090";//保存请求信息
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH130688 = "PH130688";//订单信息初始化
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH130817 = "PH130817";//拆还款单
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH140010 = "PH140010";//preRepay校验
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH140020 = "PH140020";//锁单
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH140030V1 = "PH140030V1";//还款试算


    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH140040 = "PH140040";//筛选还款单调用策略

    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH140624 = "PH140624";//获取资金方数据

    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH140626 = "PH140626";//还款模式策略入参
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH140628 = "PH140628";//还款模式策略出参
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH140630 = "PH140630";//按照策略结果拆还款单
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH150010 = "PH150010";//保存还款单

    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160026V1 = "PH160026V1";//扣款决策入参
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160028V1 = "PH160028V1";//扣款出参
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160030V1 = "PH160030V1";//BY决策结果聚合拆扣款单
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160060 = "PH160060";//获取三方支付参数
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160090 = "PH160090";//保存扣款单
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH161010V1 = "PH161010V1";//启动异步流程
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH161060 = "PH161060";//组织还款受理结果报文

    //异步主流程
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170005V1 = "PH170005V1";//开启异步子流程
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170080 = "PH170080";//等待子流程结束
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170090 = "PH170090";//订单解锁
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH180050 = "PH180050";//发送结果消息
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH999999 = "PH999999";//收尾节点

    //异步子流程


    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170007 = "PH170007";//子流程开始节点，数据序列化
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170010V1 = "PH170010V1";//拆扣款单前置，筛选还款单，设置支付方式
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160020 = "PH160020";//还款试算校验总金额
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160026V1 = "PH160026V1";//扣款决策入参
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160028V1 = "PH160028V1";//扣款出参
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160030V1 = "PH160030V1";//BY决策结果聚合拆扣款单
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160050V1 = "PH160050V1";//限额拆扣款单
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160090 = "PH160090";//保存扣款单


//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170015 = "PH170015";//执行扣款前置
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170018 = "PH170018";//资方扣款指令
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170020V1 = "PH170020V1";//清分试算
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170021 = "PH170021";//执行扣款
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170030 = "PH170030";//获取扣款结果
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170033 = "PH170033";//生成兜底扣款单


//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170034 = "PH170034";//扣款后置处理，前序失败的扣款单置为废弃

    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170141 = "PH170141";//入账前小贷无担保同步记录
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170120 = "PH170120";//生成入账单

    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170130 = "PH170130";//筛选入账单
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170131 = "PH170131";//客账入账前通知资方入账
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170132 = "PH170132";//客账入账前获取资方入账明细




    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170036V1 = "PH170036V1";//客账入账
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170037 = "PH170037";//获取客账入账结果

    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170241 = "PH170241";//入账后小贷无担保同步记录
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170038 = "PH170038";//入账后更新订单信息
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170039 = "PH170039";//恢复额度
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170041V1 = "PH170041V1";//通知资方入账
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170045 = "PH170045";//入账结果推送台账
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170069 = "PH170069";//结清返现记录
//    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170075 = "PH170075";//优惠返现记录
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170999V1 = "PH170999V1";//子流程结束节点处理

    /*****************************重资产v401新流程节点 end  **********************************************/



    /*****************************扣款失败话术策略公共流程节点 start  **********************************************/

    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PC170201 = "PC170201";//扣款失败话术策略入参
    public static final String REPAY_APPLY_SUBMIT_PROCESS_NODE_PC170202 = "PC170202";//扣款失败话术策略出参

    /*****************************扣款失败话术策略公共流程节点 end  **********************************************/


    /*****************************出让订单还款流程节点 start  **********************************************/

    // 出让订单还款流程 BizKey
    public static final String SOLD_REPAY_APPLY_PROCESS_KEY = "sold_repay_apply_v1"; // 出让订单还款流程

    public static final String SOLD_REPAY_APPLY_PROCESS_NODE_PS110001 = "PS110001"; // 参数校验节点
    public static final String SOLD_REPAY_APPLY_PROCESS_NODE_PS120001 = "PS120001"; // 创建还款记录节点
    public static final String SOLD_REPAY_APPLY_PROCESS_NODE_PS140001 = "PS140001"; // 组装Payment请求并提交扣款节点(已合并PS130001)
    public static final String SOLD_REPAY_APPLY_PROCESS_NODE_PS150001 = "PS150001"; // 轮询Payment结果并处理节点(已合并PS160001)

    /*****************************出让订单还款流程节点 end  **********************************************/

}
