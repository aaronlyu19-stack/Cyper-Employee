package cn.caijiajia.lendengine.common.constant;

/**
 * Created by zhangrong on 17/2/9.
 */
public enum VcodeTemplate {
     LEND(14), COMMON(4), CASH_LEND(25), LARGE_LOAN(26);
    private Integer templateId;

    VcodeTemplate(Integer templateId) {
        this.templateId = templateId;
    }

    public Integer getTemplateId() {
        return templateId;
    }

}
