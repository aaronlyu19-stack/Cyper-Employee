package cn.caijiajia.customercenter.template.sdk.bo;

import lombok.Getter;

/**
 * 功能: 模板字段枚举
 *
 * @author 刘豪
 * @date 2025/11/28
 */
@Getter
public enum TemplateFiled {
    CONTACT_RELATION("contactRelation", 1, "联系人关系"),
    GENDER("gender", 1, "性别"),
    INCOME("income", 0,"收入"),
    NATION("nation",1 , "民族"),
    PROFESSION_CODE("professionCode", 1,"职业信息"),
    MARRIAGE("marriage", 1,"婚姻");

    private TemplateFiled(String code, Integer commonFiled, String desc) {
        this.code = code;
        this.commonFiled = commonFiled;
        this.desc = desc;
    }
    private String code;
    private Integer commonFiled;
    private String desc;

    /**
     * 是否是常用字段
     *
     * @param code 字段编码
     * @return 是否是常用字段
     */
    public static Boolean isCommonFiled(String code) {
        for (TemplateFiled value : values()) {
            if (value.code.equals(code)) {
                return value.commonFiled == 1;
            }
        }
        return false;
    }

}
