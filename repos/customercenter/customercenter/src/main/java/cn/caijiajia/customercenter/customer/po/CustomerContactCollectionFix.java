package cn.caijiajia.customercenter.customer.po;

import lombok.*;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 客户号码服务修复数据表
 * Description: 客户号码服务修复数据表
 * Copyright: 数禾科技 Copyright(c) 2025-02-21
 *
 * @author 付晓飞
 * @date 2025/2/21 11:31
 */
@Getter
@Setter
@Table(name = "customer_contact_collection_fix")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerContactCollectionFix {
    /**
     * 自增主键
     */
    @Id
    private Long id;
    /**
     * 用户uid
     */
    private String uid;
    /**
     * 号码类型
     */
    private String phoneType;
    /**
     * 修复状态：INIT初始|SUCCESS成功
     */
    private String fixStatus;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
}
