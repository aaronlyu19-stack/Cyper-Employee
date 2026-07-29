package cn.caijiajia.lendengine.constant;

import lombok.Getter;

/**
 * 重资产路由结果类型
 *
 * @author fuxiaofei
 * at 2022/5/18 6:28 下午
 */
@Getter
public enum HeavyRouteResultType {

    TC_REFUSE("头寸未通过"),
    AD_REFUSE("准入未通过"),
    STAGE_DOWNGRADE("分期降级"),
    REPAY_TYPE_DOWNGRADE("还款方式降级"),
    STRATEGY_RESULT_EMPTY("策略结果为空"),
    HEAVY_TO_LIGHT("重转轻"),
    OTHER_ERROR("其他错误"),
    SUCCESS("成功"),
    ;

    /**
     * 描述
     */
    private String desc;

    HeavyRouteResultType(String desc) {
        this.desc = desc;
    }

}
