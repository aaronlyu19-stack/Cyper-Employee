package cn.caijiajia.lendengine.constant;

import lombok.Getter;

/**
 * 轻资产路由过滤原因枚举
 *
 * @author fuxiaofei
 * at 2022/9/15 3:01 下午
 */
@Getter
public enum LightRouteFilterReasonEnum {

    BANK_LOAN_STATUS_FILTER("资方借款状态错误"),
    LOAN_SPARKING_STRATEGY_EMPTY("sparkling用信/准入策略为空"),
    PER_LOAN_SPARKING_STRATEGY_EMPTY("sparkling预借款准入策略为空"),
    STAGE_MIN_LIMIT("分期借款下限限制"),
    POLLING_BANK("已经轮询过的资方"),
    PRE_FILTER_RESULT_ABSENCE("前筛结果中不存在该资方"),
    ;

    /**
     * 描述
     */
    private String decs;

    LightRouteFilterReasonEnum(String decs) {
        this.decs = decs;
    }
}
