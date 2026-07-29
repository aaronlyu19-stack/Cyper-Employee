package cn.caijiajia.customercenter.base.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 客户hash信息
 *
 * @author 黄士民
 * @date 2024/5/11 10:19
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerHashDto {

    /**
     * 用户ID
     */
    @ApiModelProperty("用户ID")
    private String uid;

    /**
     * 用户身份证
     */
    @ApiModelProperty("用户身份证")
    private String certificateNo;

    /**
     * 用户身份证md5
     */
    @ApiModelProperty("用户身份证md5")
    private String certificateNoMd5;

    /**
     * 用户手机号
     */
    @ApiModelProperty("用户手机号")
    private String mobile;

    /**
     * 用户手机号md5
     */
    @ApiModelProperty("用户手机号md5")
    private String mobileMd5;

    /**
     * 用户姓名
     */
    @ApiModelProperty("用户姓名")
    private String name;

    /**
     * 手机号 + 身份证md5
     */
    @ApiModelProperty("手机号 + 身份证md5")
    private String mobileCertificateNoMd5;

    /**
     * 身份证 + 手机号 md5值
     */
    @ApiModelProperty("身份证 + 手机号 md5值")
    private String certificateNoMobileMd5;

    /**
     * 姓名 + 手机号 md5值
     */
    @ApiModelProperty("姓名 + 手机号 md5值")
    private String nameMobileMd5;

    /**
     * 姓名 + 身份证 md5值
     */
    @ApiModelProperty("姓名 + 身份证 md5值")
    private String nameCertificateNoMd5;

    /**
     * 手机号 + 身份证 + 姓名 md5值
     */
    @ApiModelProperty("手机号 + 身份证 + 姓名 md5值")
    private String mobileCertificateNoNameMd5;

    /**
     * 身份证 sha256值
     */
    @ApiModelProperty("身份证 sha256值")
    private String certificateNoSha256;


    /**
     * 手机号 sha256值
     */
    @ApiModelProperty("手机号 sha256值")
    private String mobileSha256;
    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    private Date updatedAt;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    private Date createdAt;
}
