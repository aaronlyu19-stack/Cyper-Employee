package cn.caijiajia.customercenter.operation.po;


import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 功能描述：姓名黑名单
 *
 * @author 刘豪
 * @date 2024/4/30 16:16
 */
@Getter
@Setter
@Table(name = "customer_invalid_black_name")
public class CustomerInvalidBlackName {
    /**
     * 数据库id
     */
    @Id
    private Long id;
    /**
     * 租户id
     */
    private String tenantId;
    /**
     * 姓名
     */
    private String name;
    /**
     * 创建日期
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
}
