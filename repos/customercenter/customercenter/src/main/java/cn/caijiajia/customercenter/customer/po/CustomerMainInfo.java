package cn.caijiajia.customercenter.customer.po;

import cn.caijiajia.customercenter.base.enums.CustomerRealnameStatus;
import lombok.*;
import org.apache.commons.lang3.StringUtils;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 客户中心主表(一级信息表)
 *
 * @author 林选伟
 * @date 2024/4/23 11:59
 */
@Getter
@Setter
@Table(name = "customer_main_info")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomerMainInfo {
    /**
     * 主键自增ID
     */
    @Id
    private Long id;
    /**
     * 用户ID
     */
    private String uid;
    /**
     * 客户ID
     */
    private String customerNo;
    /**
     * 客户姓名
     */
    private String name;
    /**
     * 性别,男、女、未知
     */
    private String gender;
    /**
     * 国籍，中国
     */
    private String nationality;
    /**
     * 证件类型，身份证、护照
     */
    private String certificateType;
    /**
     * 证件号码，身份证号码
     */
    private String certificateNo;
    /**
     * 客户民族
     */
    private String nation;
    /**
     * 出生日期，格式：1998-09-01
     */
    private String birthday;
    /**
     * 籍贯,即出生地
     */
    private String birthPlace;
    /**
     * 身份证地址
     */
    private String identificationAddress;
    /**
     * 证件有效期开始
     */
    private String certificateValidFrom;
    /**
     * 证件有效期结束
     */
    private String certificateValidTo;
    /**
     * 发证机关
     */
    private String issueGroup;
    /**
     * 人脸id列表3~4张,多张用英文逗号分隔
     */
    private String faceIds;
    /**
     * 证件最好正面影像id
     */
    private String certificateFrontId;
    /**
     * 证件最好反面影像id
     */
    private String certificateBackId;
    /**
     * 职业，国家机关、党群组织、企业、事业单位负责人 专业技术人员 办事人员和有关人员 商业、服务业人员 农、林、牧、渔、水利业生产人员
     * 生产、运输设备操作人员及有关人员 军人 不便分类的其他从业人员 未知
     */
    private String professionCode;
    /**
     * 手机国籍区号，中国:86
     */
    private String mobileCode;
    /**
     * 最新联系手机，首次记录为注册手机
     */
    private String latestMobile;
    /**
     * 最新联系地址，首次记录为身份证地址
     */
    private String latestDetailAddress;
    
    /**
     * 最高学历:
     */
    private String highestAcademic;

    /**
     * 学位信息:博士|硕士|学士
     */
    private String highestDegree;

    /**
     * 收入下限，单位元
     */
    private Integer incomeLowerLimit;

    /**
     * 收入上限，单位元
     */
    private Integer incomeUpperLimit;

    /**
     * 居住状况：自置、按揭、亲属楼宇、集体宿舍、租房、共有住宅、其他
     */
    private String residenceStatus;

    /**
     * 当前工作单位
     */
    private String workCompanyName;

    /**
     * 是否死亡
     */
    private Boolean hasDead;
    
    /**
     * 死亡证明影响件ID
     */
    private String deathCertificate;

    /**
     * 实名状态: true:已实名 false:未实名
     */
    private Byte realname;
    /**
     * 实名时间
     */
    private Date realnameTime;
    /**
     * 客户状态（ACTIVE:正常、 CLOSED:注销、 BLOCKED:管制）
     */
    private String status;
    /**
     * 创建日期
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;

    /**
     * 最新进件地址id
     */
    private Long applyAddressId;

    /**
     * 居住地址ID
     */
    private Long residenceAddressId;
    /**
     * 婚姻状态：未婚、已婚、其他
     */
    private String marriage;

    /**
     * 邮箱账号
     */
    private String email;

    /**
     * 是否实名
     *
     * @return  实名：true 未实名：false
     */
    public boolean hasRealName() {
        return realname != null && realname == CustomerRealnameStatus.REALNAME.getCode();
    }

    /**
     * 证件号是否可修改
     *
     * @return 可修改：true 不可修改：false
     */
    public boolean certificateNoCanChange() {
        return StringUtils.isBlank(certificateNo) || realname == null || realname == CustomerRealnameStatus.INIT.getCode()
                || realname == CustomerRealnameStatus.REALNAME_REJECTED.getCode() || realname == CustomerRealnameStatus.TO_REALNAME.getCode();
    }

}
