package cn.caijiajia.customercenter.customer.po;

import lombok.Data;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 客户教育信息表
 *
 * @author 付晓飞
 * @date 2024/6/27 下午8:08
 */
@Data
@Table(name = "customer_education_info")
public class CustomerEducationInfo {

    /**
     * 主键ID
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
     * 渠道
     */
    private String channel;

    /**
     * 学历
     */
    private String academic;

    /**
     * 学位
     */
    private String degree;

    /**
     * 专业
     */
    private String major;

    /**
     * 毕业院校
     */
    private String school;

    /**
     * 教育性质
     */
    private String schoolSystem;

    /**
     * 学历证书影像件ID
     */
    private String educationImgId;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;

}