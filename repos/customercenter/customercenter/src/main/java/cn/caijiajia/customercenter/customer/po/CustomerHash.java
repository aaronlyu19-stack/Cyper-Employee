package cn.caijiajia.customercenter.customer.po;


import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;
import java.util.Objects;

/**
 * 客户信息hash表，API撞库使用
 *
 * @author 林选伟
 * @date 2024/4/23 14:22
 */

@Getter
@Setter
@Table(name = "customer_hash")
public class CustomerHash {
    /**
     * 主键自增ID
     */
    @Id
    private Long id;
    /**
     * 客户ID
     */
    private String uid;
    /**
     * 客户姓名
     */
    private String name;
    /**
     * 客户手机号
     */
    private String mobile;
    /**
     * 身份证号
     */
    private String certificateNo;
    /**
     * 身份证md5
     */
    private String certificateNoMd5;
    /**
     * 手机号md5
     */
    private String mobileMd5;
    /**
     * 手机号+身份证md5
     */
    private String mobileCertificateNoMd5;
    /**
     * 身份证+手机号md5
     */
    private String certificateNoMobileMd5;
    /**
     * 姓名+手机号md5
     */
    private String nameMobileMd5;
    /**
     * 姓名+身份证md5
     */
    private String nameCertificateNoMd5;
    /**
     * 手机号+身份证+姓名md5
     */
    private String mobileCertificateNoNameMd5;
    /**
     * 身份证号Sha256
     */
    private String certificateNoSha256;

    /**
     * 手机号Sha256
     */
    private String mobileSha256;
    /**
     * 创建日期
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        CustomerHash that = (CustomerHash) object;
        return Objects.equals(uid, that.uid)
                && Objects.equals(name, that.name)
                && Objects.equals(mobile, that.mobile)
                && Objects.equals(certificateNo, that.certificateNo)
                && Objects.equals(certificateNoMd5, that.certificateNoMd5)
                && Objects.equals(mobileMd5, that.mobileMd5)
                && Objects.equals(mobileCertificateNoMd5, that.mobileCertificateNoMd5)
                && Objects.equals(certificateNoMobileMd5, that.certificateNoMobileMd5)
                && Objects.equals(nameMobileMd5, that.nameMobileMd5)
                && Objects.equals(nameCertificateNoMd5, that.nameCertificateNoMd5)
                && Objects.equals(mobileCertificateNoNameMd5, that.mobileCertificateNoNameMd5)
                && Objects.equals(certificateNoSha256, that.certificateNoSha256)
                && Objects.equals(mobileSha256, that.mobileSha256);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uid, name, mobile, certificateNo, certificateNoMd5, mobileMd5, mobileCertificateNoMd5, certificateNoMobileMd5, nameMobileMd5, nameCertificateNoMd5, mobileCertificateNoNameMd5, certificateNoSha256, mobileSha256);
    }
}
