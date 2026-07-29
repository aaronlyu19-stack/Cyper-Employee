package cn.caijiajia.lendengine.constant;

import lombok.Getter;

/**
 * 轻资产路由资方结果来源枚举
 *
 * @author fuxiaofei
 * at 2022/9/13 4:25 下午
 */
@Getter
public enum LightFundRouteStepEnum {

    WHITE_LIST("白名单"),
    TC("头寸"),
    AD("准入"),
    PRE_LOAN_AD("预借款准入"),
    SORT("排序"),
    STAGE_BUILD("分期构建"),
    DATA_ASSEMBLY("数据组装"),
    ;

    /**
     * 描述
     */
    private String decs;

    LightFundRouteStepEnum(String decs) {
        this.decs = decs;
    }

}
