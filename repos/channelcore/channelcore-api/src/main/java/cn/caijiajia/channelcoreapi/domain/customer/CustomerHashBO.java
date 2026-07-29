package cn.caijiajia.channelcoreapi.domain.customer;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 客户hash信息对象
 *
 * @author wangtaotao
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class CustomerHashBO {
    /**
     * 用户ID
     */
    private String uid;
    /**
     * 用户身份证
     */
    private String certificateNo;
    /**
     * 用户身份证md5
     */
    private String certificateNoHash;
    /**
     * 用户手机号
     */
    private String mobile;
    /**
     * 用户手机号md5
     */
    private String mobileHash;
    /**
     * 用户姓名
     */
    private String name;
    /**
     * 手机号 + 身份证md5
     */
    private String mobileCertificateNoHash;
    /**
     * 身份证 + 手机号 md5值
     */
    private String certificateNoMobileHash;
    /**
     * 姓名 + 手机号 md5值
     */
    private String nameMobileHash;
    /**
     * 姓名 + 身份证 md5值
     */
    private String nameCertificateNoHash;
    /**
     * 手机号 + 身份证 + 姓名 md5值
     */
    private String mobileCertificateNoNameHash;
    /**
     * 身份证 sha256值
     */
    private String certificateNoSha256;
}
