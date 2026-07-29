package cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.constants;

import lombok.Getter;

/**
 * @author limingliang
 */
public enum BizPredicateEnum {

    /**
     * 业务校验场景
     */
    LEND_APPLY_DATA_CHECK("lend_apply_data_check", "借款申请入参"),
    SELECTED_BANK("selected_bank", "已选择的资方"),
    ;

    @Getter
    private final String key;

    @Getter
    private final String caption;

    BizPredicateEnum(String key, String caption) {
        this.key = key;
        this.caption = caption;
    }
}
