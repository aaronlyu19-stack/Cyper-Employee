package cn.caijiajia.feecalculator.common.constant;

public enum BizFlowNodeEnum {
    // 借款试算
    loanConfigsBuildServiceProcess("配置处理"),
    loanConfigsBuildLightAssetServiceProcess("配置处理-轻资产"),
    fundTrialServiceProcess("调用资方试算"),
    calcPlansServiceProcess("计算分期计划"),
    lendBizFlowLightAssetCalcProcess("计算分期计划-轻资产"),
    lendBizFlowLightAssetCutInterestProcess("计划降息计算-轻资产"),
    lendBizFlowLightAssetRespBuildProcess("构建响应数据-轻资产"),
    lendSparklingPreServiceProcess("sparkling请求参数预处理"),
    lendSparklingPostServiceProcess("sparkling响应数据处理"),
    lendResponseBuildServiceProcess("构建响应数据"),
    lendSparklingRepayChannelPreProcess("构建还款渠道请求数据"),
    lendSparklingRepayChannelPostProcess("构建还款渠道响应数据"),

    // 还款试算
    P010001("查询资金配置中心"),
    P010002("调用资方试算"),
    P010003("查询产品化配置中心"),
    P010010("产品配置组合"),
    P010020("还款试算"),
    P010030("还款试算结果处理"),
    P010040("还款试算计算退款金额"),

    P011010("入账试算"),
    P011020("入账试算结果处理"),

    ;

    private String desc;

    BizFlowNodeEnum(String desc){
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
