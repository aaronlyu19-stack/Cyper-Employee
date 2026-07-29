package cn.caijiajia.customercenter.customer.po;


import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 客户工作信息表
 *
 * @author 林选伟
 * @date 2024/4/23 14:46
 */
@Getter
@Setter
@Table(name = "customer_work_info")
public class CustomerWorkInfo {
    /**
     * 主键id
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
     * 就业状况：11：国家公务员 13：专业技术人员 17：职员 21：企业管理人员 24：工人 27：农民 31：学生 37：现役军人 51：自由职业者 54：个体经营者 70：无业人员 80：退（离）休人员 90：其他 91：在职 99：未知
     */
    private String workStatus;
    /**
     * 工作单位名称
     */
    private String workCompanyName;
    /**
     * 单位所属行业
     */
    private String professionType;
    /**
     * 工作单位所在地
     */
    private String workAddress;
    /**
     * 工作单位邮编
     */
    private String postCode;
    /**
     * 工作电话
     */
    private String mobile;
    /**
     * 职称
     */
    private String position;
    /**
     * 担任职务
     */
    private String duty;
    /**
     * 工作开始日期
     */
    private Date workFrom;
    /**
     * 工作更新日期
     */
    private Date workTo;
    /**
     * 创建日期
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
}
