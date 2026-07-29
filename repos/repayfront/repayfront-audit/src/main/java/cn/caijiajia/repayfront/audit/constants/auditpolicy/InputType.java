package cn.caijiajia.repayfront.audit.constants.auditpolicy;

import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2020/2/26
 */
public enum InputType {
    /**
     * inputType
     */
    CHECK_BOX("多选框"),
    RADIO("单选框"),
    TEXT("文本框"),
    INPUT_NUM("数字文本框"),
    INPUT_MONEY("金额文本框"),
    DATE("日期"),
    DROP_DOWN("下拉菜单"),
    FEATURE_STORE("特征平台文本域"),
    APICHANNEL_STORE("API渠道选择文本域"),
    NONE("无"),

    ;
    @Getter
    private String caption;

    InputType(String caption) {
        this.caption = caption;
    }
}
