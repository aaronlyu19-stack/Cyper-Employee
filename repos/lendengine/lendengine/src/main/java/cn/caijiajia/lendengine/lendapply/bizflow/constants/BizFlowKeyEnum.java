package cn.caijiajia.lendengine.lendapply.bizflow.constants;

import lombok.Getter;

/**
 * bizFlow 业务流程 Key
 *
 * @author liMingLiang
 * @date 2020/3/6
 */
public enum BizFlowKeyEnum {

    /**
     * 资产输入型
     */
    LEND_APPLY_ASSET_ACCESS_COMMIT("LendEngine_LendApply_AssetAccess_Commit", "借款申请-主流程-资产输入-借款提交"),
    LEND_APPLY_ASSET_ACCESS_TERMINATE("LendEngine_LendApply_AssetAccess_Terminate", "借款申请-主流程-资产输入-申请终止"),
    LEND_APPLY_ASSET_ACCESS_RESUME("LendEngine_LendApply_AssetAccess_Resume", "借款申请-主流程-资产输入-继续处理"),

    /**
     * 轻资产
     */
    LEND_APPLY_LIGHT_ASSET_COMMIT("LendEngine_LendApply_LightAsset_Commit", "借款申请-主流程-轻资产-借款提交"),

    /**
     * 重资产
     */
    LEND_APPLY_HEAVY_ASSET_COMMIT("LendEngine_LendApply_HeavyAsset_Commit", "借款申请-主流程-重资产-借款提交"),

    /**
     * 还享花
     */
    LEND_APPLY_ENJOY_PAY_COMMIT("LendEngine_LendApply_EnjoyPay_Commit", "借款申请-主流程-还享花-借款提交"),

    /**
     * 借款提交-通用业务决策
     */
    GENERAL_DECISION("LendEngine_GeneralDecision", "借款-通用业务决策"),
    ;

    @Getter
    private final String bizKey;

    @Getter
    private final String caption;

    BizFlowKeyEnum(String bizKey, String caption) {
        this.bizKey = bizKey;
        this.caption = caption;
    }
}
