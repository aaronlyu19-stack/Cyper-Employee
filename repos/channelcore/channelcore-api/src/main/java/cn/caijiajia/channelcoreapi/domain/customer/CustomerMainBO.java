package cn.caijiajia.channelcoreapi.domain.customer;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 客户信息对象
 *
 * @author wangtaotao
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class CustomerMainBO {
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
     * 过滤后的客户姓名
     */
    private String nameFiltered;

    /**
     * 客户性别
     */
    private String gender;

    /**
     * 客户国籍
     */
    private String nationality;

    /**
     * 客户证件类型
     */
    private String certificateType;

    /**
     * 客户证件号码
     */
    private String certificateNo;

    /**
     * 客户民族
     */
    private String nation;

    /**
     * 客户出生日期
     */
    private String birthday;

    /**
     * 客户籍贯
     */
    private String birthPlace;

    /**
     * 身份证地址
     */
    private String identificationAddress;

    /**
     * 客户证件有效开始日期
     */
    private String certificateValidFrom;

    /**
     * 客户证件结束日期
     */
    private String certificateValidTo;

    /**
     * 发证机关
     */
    private String issueGroup;

    /**
     * 人脸照片id，对应影像中心的id，不是oss索引噢
     */
    private String faceIds;

    /**
     * 证件正面影像id
     */
    private String certificateFrontId;

    /**
     * 证件反面影像id
     */
    private String certificateBackId;

    /**
     * 职业描述
     */
    private String professionCode;

    /**
     * 手机号国际区号
     */
    private String mobileCode;

    /**
     * 最新联系手机，首次记录为注册手机
     */
    private String latestMobile;

    /**
     * 最高学历
     */
    private String highestAcademic;

    /**
     * 最高学位信息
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
     * 最新联系地址，首次记录为申请地址
     */
    private String latestDetailAddress;

    /**
     * 居住状况：自置、按揭、亲属楼宇、集体宿舍、租房、共有住宅、其他
     */
    private String residenceStatus;

    /**
     * 当前工作单位
     */
    private String workCompanyName;

    /**
     * 是否实名
     */
    private Boolean realname;

    /**
     * 是否死亡
     */
    private String hasDead;

    /**
     * 实名时间
     */
    private Date realnameTime;

    /**
     * 客户状态（ACTIVE:正常、 CLOSED:注销、 BLOCKED:管制）
     */
    private String status;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;

    /**
     * 最新申请地址，需要该数据请使用cn.caijiajia.customercenter.feignclient.CustomerFeignClient.queryInfo
     */
    private CustomerAddressBO applyAddress;

    /**
     * 最新居住地址，需要该数据请使用cn.caijiajia.customercenter.feignclient.CustomerFeignClient.queryInfo
     */
    private CustomerAddressBO residenceAddress;

    /**
     * 婚姻状态：未婚、已婚、其他
     */
    private String marriage;

    /**
     * 邮箱账号
     */
    private String email;

}
