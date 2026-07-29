package cn.caijiajia.customercenter.customer.po;


import lombok.*;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 客户联系人信息表(第一、第二、第三、第四联系人)
 *
 * @author 林选伟
 * @date 2024/4/24 15:13
 */

@Getter
@Setter
@Table(name = "customer_contact_info")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerContactInfo {

    /**
     * 自增主键ID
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
     * 联系人类型：一般联系人、亲密联系人、紧急联系人
     */
    private String contactType;
    /**
     * 联系人姓名
     */
    private String contactName;
    /**
     * 联系人号码
     */
    private String contactMobile;
    /**
     * 联系人关系
     */
    private String contactRelation;
    /**
     * 联系人信息获取方式(R:通讯录获取,O:手填,T:推荐联系人)
     */
    private String contactSourceType;
    /**
     * 联系人顺位:1，2，3，4等
     */
    private Byte contactOrder;
    /**
     * 联系人备注
     */
    private String contactInfoRemark;
    /**
     * 联系人状态，0:无效（历史），1:有效
     */
    @Column(name = "is_valid")
    private Boolean isValid;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
}
