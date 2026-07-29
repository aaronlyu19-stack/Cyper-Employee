package cn.caijiajia.fundcore.enums.cert;

import org.apache.commons.lang3.StringUtils;

/**
 *  凭证文件申请模式
 *  @auth  ：majc
 *  @date  ：2025/2/28
 **/
public enum CertApplyModeEnum {


    /**
     * 还呗发起申请，通过凭证接口
     */
    HB_APPLY,
    /**
     * 资方发起凭证生成
     */
    FUND,

    ;

    public static boolean ifEq(CertApplyModeEnum pullModeEnum, String name) {
        return pullModeEnum.name().equals(name);
    }
    /**
     * 根据 name 获取枚举
     * @param name
     * @return
     */
    public static CertApplyModeEnum getByCode(String name) {
        if (StringUtils.isBlank(name)) {
            return null;
        }
        for (CertApplyModeEnum applyModeEnum : values()) {
            if (applyModeEnum.name().equals(name)) {
                return applyModeEnum;
            }
        }
        return null;
    }
}
