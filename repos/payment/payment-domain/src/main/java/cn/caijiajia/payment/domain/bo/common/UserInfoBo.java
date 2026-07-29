package cn.caijiajia.payment.domain.bo.common;

import cn.caijiajia.payment.common.enums.CertificateType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 用户信息
 * 非 FullParam 结尾字段为上游系统传入原始信息
 * FullParam 结尾字段为 payment 填充参数
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class UserInfoBo {

    private String uid;

    private String name;

    private String certificateNo;

    /**
     * 证件类型
     */
    private CertificateType certificateType;

    /**
     * 用户手机系统
     */
    private String os;

}
