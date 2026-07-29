package cn.caijiajia.customercenter.base.req.customer;

import cn.caijiajia.customercenter.base.enums.CertificateType;
import cn.caijiajia.customercenter.base.enums.DataRecognitionType;
import cn.caijiajia.customercenter.base.enums.SceneEnum;
import cn.caijiajia.customercenter.base.req.BaseReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 客户身份证信息
 *
 * @author 林选伟
 * @date 2024/4/25 17:20
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CustomerCertificateUpdateReq extends BaseReq {

    public CustomerCertificateUpdateReq() {
    }

    @Builder
    public CustomerCertificateUpdateReq(String uid, String customerNo, SceneEnum scene, String bizSerial, String channel,
                                        String reason, String name, String gender, String nationality,
                                        CertificateType certificateType, String certificateNo, DataRecognitionType certificateRecognitionType,
                                        String certificateRecognitionSerial, String nation, String birthday, String birthPlace,
                                        String identificationAddress, String certificateValidFrom, String certificateValidTo,
                                        String issueGroup, String certificateFrontId, String certificateBackId, String operator) {
        super(uid, customerNo, scene, bizSerial, channel, reason);
        this.name = name;
        this.gender = gender;
        this.nationality = nationality;
        this.certificateType = certificateType;
        this.certificateNo = certificateNo;
        this.certificateRecognitionType = certificateRecognitionType;
        this.certificateRecognitionSerial = certificateRecognitionSerial;
        this.nation = nation;
        this.birthday = birthday;
        this.birthPlace = birthPlace;
        this.identificationAddress = identificationAddress;
        this.certificateValidFrom = certificateValidFrom;
        this.certificateValidTo = certificateValidTo;
        this.issueGroup = issueGroup;
        this.certificateFrontId = certificateFrontId;
        this.certificateBackId = certificateBackId;
        this.operator = operator;
    }

    /**
     * 客户姓名
     */
//    @NotBlank(message = "客户姓名不能为空")
    @ApiModelProperty("客户姓名")
    private String name;

    /**
     * 性别,男、女、未知
     */
//    @NotBlank(message = "客户性别不能为空")
    @ApiModelProperty("客户性别")
    private String gender;

    /**
     * 国籍，中国
     */
    @ApiModelProperty("客户国籍")
    private String nationality;

    /**
     * 证件类型，身份证、护照
     */
//    @NotNull(message = "客户证件类型不能为空")
    @ApiModelProperty("客户证件类型")
    private CertificateType certificateType = CertificateType.ID_CARD;

    /**
     * 证件号码，身份证号码
     */
//    @NotBlank(message = "客户证件号码不能为空")
    @ApiModelProperty("客户证件号码")
    private String certificateNo;

    /**
     * 证件识别类型
     */
    @ApiModelProperty("证件识别类型")
    private DataRecognitionType certificateRecognitionType;

    /**
     * 证件识别流水号
     */
    @ApiModelProperty("证件识别流水号")
    private String certificateRecognitionSerial;

    /**
     * 客户民族
     */
//    @NotBlank(message = "客户民族不能为空")  暂时取消校验
    @ApiModelProperty("客户民族")
    private String nation;

    /**
     * 出生日期，格式：1998-09-01
     */
    @ApiModelProperty("客户出生日期")
    private String birthday;

    /**
     * 籍贯,即身份证地址
     */
    @ApiModelProperty("客户籍贯")
    private String birthPlace;

    /**
     * 身份证地址
     */
//    @NotBlank(message = "客户身份证地址不能为空")
    @ApiModelProperty("身份证地址")
    private String identificationAddress;

    /**
     * 证件有效期开始
     */
//    @NotBlank(message = "客户证件有效开始日期不能为空")
    @ApiModelProperty("客户证件有效开始日期，格式为：YYYY.MM.dd")
    private String certificateValidFrom;

    /**
     * 证件有效期结束
     */
//    @NotBlank(message = "客户证件有效结束日期不能为空")
    @ApiModelProperty("客户证件结束日期，格式为：YYYY.MM.dd")
    private String certificateValidTo;

    /**
     * 发证机关
     */
//    @NotBlank(message = "客户发证机关不能为空")
    @ApiModelProperty("发证机关")
    private String issueGroup;

    /**
     * 证件正面影像id
     */
//    @NotBlank(message = "证件正面影像id不能为空")
    @ApiModelProperty("证件正面影像id")
    private String certificateFrontId;

    /**
     * 证件反面影像id
     */
//    @NotBlank(message = "证件反面影像id不能为空")
    @ApiModelProperty("证件反面影像id")
    private String certificateBackId;

    /**
     * 操作人
     */
    @ApiModelProperty("操作人")
    private String operator;

}
