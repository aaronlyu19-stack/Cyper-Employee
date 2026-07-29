package cn.caijiajia.channelcore.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 证件类型
 */
@Getter
@AllArgsConstructor
public enum CertificateType {
    ID_CARD(1, "身份证"),
    // PASSPORT("护照");
;

    /**
     * 响应码
     **/
    private Integer code;
    /**
     * 描述
     **/
    private String msg;

}
