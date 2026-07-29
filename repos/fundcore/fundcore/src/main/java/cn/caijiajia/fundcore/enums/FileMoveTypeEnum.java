package cn.caijiajia.fundcore.enums;

import org.apache.commons.lang3.StringUtils;

/**
 *  文件移动类型通知
 *  @auth  ：majc
 *  @date  ：2025/2/28
 **/
public enum FileMoveTypeEnum {

    /**
     * 凭证
     */
    CERT,

    ;

    public static boolean ifEq(FileMoveTypeEnum pullModeEnum, String name) {
        return pullModeEnum.name().equals(name);
    }
    /**
     * 根据 name 获取枚举
     * @param name
     * @return
     */
    public static FileMoveTypeEnum getByCode(String name) {
        if (StringUtils.isBlank(name)) {
            return null;
        }
        for (FileMoveTypeEnum certFilePullModeEnum : values()) {
            if (certFilePullModeEnum.name().equals(name)) {
                return certFilePullModeEnum;
            }
        }
        return null;
    }
}
