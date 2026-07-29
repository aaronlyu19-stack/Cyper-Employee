package cn.caijiajia.customercenter.base.req.customer;

import cn.caijiajia.customercenter.base.enums.AcademicEnum;
import cn.caijiajia.customercenter.base.enums.DegreeEnum;
import cn.caijiajia.customercenter.base.enums.SceneEnum;
import cn.caijiajia.customercenter.base.req.BaseReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerAddressForm;
import cn.caijiajia.customeroperation.common.req.PersonasUserApplyReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.Min;
import java.util.List;

/**
 * 客户个人常用信息（身份证信息除外的）
 *
 * @author 林选伟
 * @date 2024/4/25 17:20
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CustomerUpdateReq extends BaseReq {

    public CustomerUpdateReq() {
    }

    @Builder
    public CustomerUpdateReq(String uid, String customerNo, SceneEnum scene, String bizSerial, String channel,
                             String reason, String faceIds, String professionCode, String mobileCode, String mobile,
                             String auditMobile, String residenceStatus, String workCompanyName, String marriage,
                             AcademicEnum academic, DegreeEnum degree, Integer incomeLowerLimit, Integer incomeUpperLimit,
                             String email, String wechatAccount, String alipayAccount, String operator,
                             List<CustomerAddressForm> addressForms, PersonasUserApplyReq personasUserApplyReq) {
        super(uid, customerNo, scene, bizSerial, channel, reason);
        this.faceIds = faceIds;
        this.professionCode = professionCode;
        this.mobileCode = mobileCode;
        this.mobile = mobile;
        this.auditMobile = auditMobile;
        this.residenceStatus = residenceStatus;
        this.workCompanyName = workCompanyName;
        this.marriage = marriage;
        this.academic = academic;
        this.degree = degree;
        this.incomeLowerLimit = incomeLowerLimit;
        this.incomeUpperLimit = incomeUpperLimit;
        this.email = email;
        this.wechatAccount = wechatAccount;
        this.alipayAccount = alipayAccount;
        this.operator = operator;
        this.addressForms = addressForms;
        this.personasUserApplyReq = personasUserApplyReq;
    }

    /**
     * 人脸id列表3~4张,多张用英文逗号分隔
     */
    @ApiModelProperty("人脸照片id，对应影像中心的id")
    private String faceIds;

    /**
     * 职业，国家机关、党群组织、企业、事业单位负责人 专业技术人员 办事人员和有关人员 商业、服务业人员 农、林、牧、渔、水利业生产人员
     * 生产、运输设备操作人员及有关人员 军人 不便分类的其他从业人员 未知
     */
    @ApiModelProperty("职业描述")
    private String professionCode;

    /**
     * 手机国际区号，中国:86
     */
    @ApiModelProperty("手机号国际区号")
    private String mobileCode = "86";

    /**
     * 联系手机
     */
    @ApiModelProperty("联系手机")
    private String mobile;

    /**
     * 审核手机号
     */
    @ApiModelProperty("申请手机号")
    @Deprecated
    private String auditMobile;

    /**
     * 居住状况：自置、按揭、亲属楼宇、集体宿舍、租房、共有住宅、其他
     */
    @ApiModelProperty("居住状况：自置、按揭、亲属楼宇、集体宿舍、租房、共有住宅、其他")
    private String residenceStatus;

    /**
     * 当前工作单位
     */
    @ApiModelProperty("当前工作单位")
    private String workCompanyName;

    /**
     * 婚姻状态：未婚、已婚、其他
     */
    @ApiModelProperty("婚姻状态：未婚、已婚、其他")
    private String marriage;

    /**
     * 学历：小学、初中、高中（职高，高技、中专）、大专、本科、硕士研究生、博士研究生
     */
    @ApiModelProperty("学历：小学、初中、高中（职高，高技、中专）、大专、本科、硕士研究生、博士研究生")
    private AcademicEnum academic;

    /**
     * 学位信息:博士|硕士|学士
     */
    @ApiModelProperty("学位信息:博士|硕士|学士")
    private DegreeEnum degree;

    /**
     * 收入下限，单位元
     */
    @ApiModelProperty("收入下限，单位元")
    @Min(value = 0, message = "收入下限不能小于0")
    private Integer incomeLowerLimit;

    /**
     * 收入上限，单位元
     */
    @ApiModelProperty("收入上限，单位元")
    @Min(value = 0, message = "收入上限不能小于0")
    private Integer incomeUpperLimit;

    /**
     * 邮箱账号
     */
    @ApiModelProperty("邮箱账号")
    private String email;

    /**
     * 微信帐号
     */
    @ApiModelProperty("微信账号")
    private String wechatAccount;

    /**
     * 支付宝账号
     */
    @ApiModelProperty("支付宝账号")
    private String alipayAccount;

    /**
     * 操作人
     */
    @ApiModelProperty("操作人")
    private String operator;

    /**
     * 地址信息
     */
    @ApiModelProperty("地址信息")
    private List<CustomerAddressForm> addressForms;

    /**
     * personas 系统用户申请信息请求
     * 兼容双写逻辑，直接对接客户中心系统不需要此信息
     */
    @ApiModelProperty("personas 系统用户申请信息请求")
    private PersonasUserApplyReq personasUserApplyReq;

}
