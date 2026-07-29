package cn.caijiajia.customercenter.customer.bo;

import cn.caijiajia.customercenter.base.util.MD5Util;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

/**
 * 用户的hash值
 *
 * @author 黄士民
 * @date 2024/5/14 21:03
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CustomerInfoBo extends CustomerInfoBaseBo {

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
     * 构造全量的手机号，身份证，姓名的hash值
     */
    public void buildMobileCertificateNoNameHash() {
        setMobileMd5();
        setMobileSha256();
        setCertificateNoSha256();
        setCertificateNoMd5();
        setCertificateNoMobileMd5();
        setMobileCertificateNoMd5();
        setNameCertificateNoMd5();
        setMobileCertificateNoNameMd5();
        setNameMobileMd5();
    }

    /**
     * 身份证变更引起的相关数据变更
     */
    public void buildCertificateNoRelatedData() {
        setMobileSha256();
        setCertificateNoSha256();
        setCertificateNoMd5();
        setCertificateNoMobileMd5();
        setMobileCertificateNoMd5();
        setNameCertificateNoMd5();
        setMobileCertificateNoNameMd5();
    }

    /**
     * 手机号变更引起的相关数据变更
     */
    public void buildMobileRelatedData() {
        setMobileMd5();
        setMobileSha256();
        setCertificateNoMobileMd5();
        setMobileCertificateNoMd5();
        setMobileCertificateNoNameMd5();
        setNameMobileMd5();

    }

    /**
     * 姓名变更引起的相关数据变更
     */
    public void buildNameRelatedData() {
        setMobileCertificateNoNameMd5();
        setNameCertificateNoMd5();
        setNameMobileMd5();
    }

    /**
     * 手机号Sha256
     */
    private void setMobileSha256() {
        this.mobileSha256 = StringUtils.isNotBlank(this.mobile) ? MD5Util.sha256(this.mobile) : null;
    }

    /**
     * 身份证号Sha256
     */
    private void setCertificateNoSha256() {
        this.certificateNoSha256 = StringUtils.isNotBlank(this.certificateNo) ? MD5Util.sha256(this.certificateNo) : null;
    }

    /**
     * 身份证号md5加密后的值
     */
    private void setCertificateNoMd5() {
        this.certificateNoMd5 = StringUtils.isNotBlank(this.certificateNo) ? MD5Util.md5Encode(this.certificateNo, null) : null;
    }

    /**
     * 身份证+手机号hash
     */
    private void setCertificateNoMobileMd5() {
        this.certificateNoMobileMd5 = !StringUtils.isAnyBlank(this.mobile, this.certificateNo) ? MD5Util.md5Encode(this.certificateNo + this.mobile, null) : null;
    }

    /**
     * 手机号+身份证hash
     */
    private void setMobileCertificateNoMd5() {
        this.mobileCertificateNoMd5 = !StringUtils.isAnyBlank(this.mobile, this.certificateNo) ? MD5Util.md5Encode(this.mobile + this.certificateNo, null) : null;
    }

    /**
     * 手机号md5加密后的值
     */
    private void setMobileMd5() {
        this.mobileMd5 = StringUtils.isNotBlank(this.mobile) ? MD5Util.md5Encode(this.mobile, null) : null;
    }

    /**
     * 姓名+手机号hash
     */
    private void setNameMobileMd5() {
        this.nameMobileMd5 = !StringUtils.isAnyBlank(this.mobile, this.name) ? MD5Util.md5Encode(this.name + this.mobile, null) : null;
    }

    /**
     * 姓名+身份证hash
     */
    private void setNameCertificateNoMd5() {
        this.nameCertificateNoMd5 = !StringUtils.isAnyBlank(this.certificateNo, this.name) ? MD5Util.md5Encode(this.name + this.certificateNo, null) : null;
    }

    /**
     * 手机号+身份证+姓名hash
     */
    private void setMobileCertificateNoNameMd5() {
        this.mobileCertificateNoNameMd5 = !StringUtils.isAnyBlank(this.mobile, this.certificateNo, this.name) ? MD5Util.md5Encode(this.mobile + this.certificateNo + this.name, null) : null;
    }


}
