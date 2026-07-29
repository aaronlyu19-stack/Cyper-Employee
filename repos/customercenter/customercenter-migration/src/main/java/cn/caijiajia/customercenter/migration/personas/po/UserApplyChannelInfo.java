package cn.caijiajia.customercenter.migration.personas.po;

import cn.caijiajia.customercenter.migration.job.datasyn.ISynData;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 用户渠道信息表
 *
 * @author 付晓飞
 * @date 2024/7/6 下午5:38
 */
@Getter
@Setter
@Table(name = "user_apply_channel_info")
public class UserApplyChannelInfo implements ISynData {
    /**
     * id
     */
    @Id
    private Long id;

    /**
     * 用户uid
     */
    private String uid;

    /**
     * 身份证正面
     */
    private String idCardFront;

    /**
     * 身份证背面
     */
    private String idCardBack;

    /**
     * 姓名
     */
    private String name;

    /**
     * 学历
     */
    private String academic;

    /**
     * 邮箱号
     */
    private String email;

    /**
     * 婚姻状态
     */
    private String marriage;

    /**
     * 地址
     */
    private String address;

    /**
     * 工作/居住地
     */
    private String residence;

    /**
     * 居住地址(省市区)
     */
    private String residentialAddress;

    /**
     * 居住详细地址(用户手填)
     */
    private String residentialDetailAddress;

    /**
     * 亲密联系人电话
     */
    private String closeMobile;

    /**
     * 一般联系人
     */
    private String commonMobile;

    /**
     * 身份证号
     */
    private String identificationNo;

    /**
     * 信用卡号
     */
    private String creditCardNo;

    /**
     * 手机号
     */
    private String mobile;

    /**
     * 生日
     */
    private Date birthday;

    /**
     * 卡片有效期
     */
    private String cardValidDate;

    /**
     * 发证机关
     */
    private String issueGroup;

    /**
     * 身份证地址
     */
    private String identAddress;

    /**
     * 亲密联系人
     */
    private String closeName;

    /**
     * 一边联系人名字
     */
    private String commonName;

    /**
     * 省
     */
    private String province;

    /**
     * 城市
     */
    private String city;

    /**
     * 地区
     */
    private String countryTown;

    /**
     * 经度
     */
    private String meridian;

    /**
     * 纬度
     */
    private String parallel;

    /**
     * 资金来源
     */
    private String fundSource;

    /**
     * 第三方申请信息
     */
    private String thirdApplyInfo;

    /**
     * 第三方审核结果
     */
    private String thirdAuditResultMemo;

    /**
     * 公司名称
     */
    private String companyName;

    /**
     * 授信额度
     */
    private Integer creditLimit;

    /**
     * 通讯录个数
     */
    private Integer userContactCount;

    /**
     * 通讯录中的敏感词个数
     */
    private Integer sensitiveUserContactCount;

    /**
     * product
     */
    private String product;

    /**
     * cjj_id
     */
    private String cjjId;

    /**
     * 申请手机号
     */
    private String auditMobile;

    /**
     * ip
     */
    private String ip;

    /**
     * ip类型（IPv4，IPv6）
     */
    private String ipType;

    /**
     * bssi
     */
    private String bssi;

    /**
     * set id
     */
    private String decisionSetId;

    /**
     * 性别
     */
    private String sex;

    /**
     * 民族
     */
    private String nation;

    /**
     * 申请业务类型
     */
    private String bizType;

    /**
     * 前后摄像头
     */
    private String cameraMode;

    /**
     * 审核时间
     */
    private Date auditTime;

    /**
     * 注册时间
     */
    private Date registerTime;

    /**
     * 绑卡类型
     */
    private String finallyBindCardType;

    /**
     * 储蓄卡号
     */
    private String debitCardNo;

    /**
     * 身份证有效期开始时间
     */
    private String cardValidDateBegin;

    /**
     * 身份证有效期结束时间
     */
    private String cardValidDateEnd;

    /**
     * 收入
     */
    private Long income;

    /**
     * 更新人
     */
    private String modifyBy;

    /**
     * 客群编码
     */
    private String customerGroupCode;

    /**
     * 客群版本
     */
    private String customerGroupVersion;

    /**
     * 渠道
     */
    private String channel;

    /**
     * 数据隔离标志（1：隔离，0：不隔离）
     */
    private Integer dataIsolationFlag;

    /**
     * 创建日期
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;

}