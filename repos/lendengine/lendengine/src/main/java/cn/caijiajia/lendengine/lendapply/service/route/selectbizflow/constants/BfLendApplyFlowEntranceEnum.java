package cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.constants;

import lombok.Getter;

/**
 * bizFlow业务流程入口枚举
 *
 * @author limingliang
 */
public enum BfLendApplyFlowEntranceEnum {

    /**
     * bfLendApplyEntranceEnum
     */
    ASSET_ACCESS("资产接入"),
    HEAVY_ASSET("重资产"),
    LIGHT_ASSET("轻资产"),
    DCP("还享花"),
    ;

    @Getter
    private final String caption;

    BfLendApplyFlowEntranceEnum(String caption) {
        this.caption = caption;
    }
}
