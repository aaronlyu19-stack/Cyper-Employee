package cn.caijiajia.fundcore.enums.cert;

import org.apache.commons.lang3.StringUtils;

/**
 *  凭证文件拉取模式
 *  @auth  ：majc
 *  @date  ：2025/2/28
 **/
public enum CertFilePullModeEnum {

    /**
     * 根据文件名找订单
     */
    FILE_2_ORDER,

    /**
     * 根据订单找对应的文件
     */
    ORDER_2_FILE,


    /**
     * 调用文件网关获取文件
     */
    FILEGW_2_FILE,

    /**
     * 申请后调用网关拉取
     */
    APPLY_2_FILEGW

    ;

    public static boolean ifEq(CertFilePullModeEnum pullModeEnum, String name) {
        return pullModeEnum.name().equals(name);
    }
    /**
     * 根据 name 获取枚举
     * @param name
     * @return
     */
    public static CertFilePullModeEnum getByCode(String name) {
        if (StringUtils.isBlank(name)) {
            return null;
        }
        for (CertFilePullModeEnum certFilePullModeEnum : values()) {
            if (certFilePullModeEnum.name().equals(name)) {
                return certFilePullModeEnum;
            }
        }
        return null;
    }
}
