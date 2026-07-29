package cn.caijiajia.customercenter.operation.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 功能描述：客户管制表
 *
 * @author 刘豪
 * @date 2024/4/30 16:15
 */
@Getter
@Setter
@Table(name = "customer_block")
public class CustomerBlock {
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
     * 客户号ID
     */
    private String customerNo;
    /**
     * 管制生效时间
     */
    private Date blockStartTime;
    /**
     * 管制终止时间
     */
    private Date blockEndTime;
    /**
     * 管制状态， INIT(初始化), BLOCK（管制中）, ACTIVE（管制失效）
     */
    private String blockStatus;
    /**
     * 管制类型,身份证，人脸等
     */
    private String blockType;
    /**
     * 创建人
     */
    private String createdBy;
    /**
     * 更新人
     */
    private String updatedBy;
    /**
     * 创建日期
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
}
