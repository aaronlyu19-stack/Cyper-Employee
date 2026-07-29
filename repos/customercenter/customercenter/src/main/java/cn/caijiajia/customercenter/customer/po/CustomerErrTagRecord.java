package cn.caijiajia.customercenter.customer.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 客户数据异常标签记录表
 * 
 * @author 付晓飞
 * @date 2025/4/8 14:53
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerErrTagRecord {

    /**
     * 主键id
     */
    private Long id;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 客户号
     */
    private String customerNo;

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 变更场景
     */
    private String scene;

    /**
     * 原因
     */
    private String reason;

    /**
     * 异常标签
     */
    private String tag;

    /**
     * 异常字段和值
     */
    private String errFields;

    /**
     * 修复流水号
     */
    private String fixSerial;

    /**
     * 修复状态：INIT初始化|PROCESS修复中|SUC修复成功|FAILED修复失败
     */
    private String fixStatus;

    /**
     * 修复次数
     */
    private Integer fixTimes;

    /**
     * 修复后的字段和值
     */
    private String fixFields;

    /**
     * 创建日期
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;

}
