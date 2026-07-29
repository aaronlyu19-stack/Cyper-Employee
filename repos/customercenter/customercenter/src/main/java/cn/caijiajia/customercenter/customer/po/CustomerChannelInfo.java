package cn.caijiajia.customercenter.customer.po;

import lombok.*;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 客户中心渠道表(二级信息表)
 *
 * @author 林选伟
 * @date 2024/4/23 11:59
 */
@Getter
@Setter
@Table(name = "customer_channel_info")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerChannelInfo {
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
     * 渠道:对应applycenter.apply_channel_dict表提供的API渠道sub_channel字段
     */
    private String channel;
    /**
     * 渠道给的手机号，可能是空
     */
    private String mobile;
    /**
     * 人脸id列表3~4张,多张用英文逗号分隔
     */
    private String faceIds;
    /**
     * 证件最新正面影像id
     */
    private String certificateFrontId;
    /**
     * 证件最新反面影像id
     */
    private String certificateBackId;
    /**
     * 婚姻状态：未婚、已婚、其他
     */
    private String marriage;

    /**
     * 职业，国家机关、党群组织、企业、事业单位负责人 专业技术人员 办事人员和有关人员 商业、服务业人员 农、林、牧、渔、水利业生产人员
     * 生产、运输设备操作人员及有关人员 军人 不便分类的其他从业人员 未知
     */
    private String professionCode;

    /**
     * 收入下限，单位元
     */
    private Integer incomeLowerLimit;
    
    /**
     * 收入上限，单位元
     */
    private Integer incomeUpperLimit;
    
    /**
     * 邮箱账号
     */
    private String email;
    /**
     * 微信帐号
     */
    private String wechatAccount;
    /**
     * 支付宝账号
     */
    private String alipayAccount;
    /**
     * 渠道给的详细地址
     */
    private String detailAddress;
    /**
     * LBS（省）
     */
    private String province;
    /**
     * LBS（城市）
     */
    private String city;
    /**
     * LBS（地区）
     */
    private String countryTown;
    /**
     * LBS（经度）
     */
    private String longitude;
    /**
     * LBS（纬度）
     */
    private String latitude;
    /**
     * 创建日期
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
}
