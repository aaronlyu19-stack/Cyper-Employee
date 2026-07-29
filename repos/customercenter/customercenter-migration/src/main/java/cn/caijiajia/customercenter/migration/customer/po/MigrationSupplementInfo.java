package cn.caijiajia.customercenter.migration.customer.po;

import cn.caijiajia.customercenter.migration.job.datasyn.ISynData;
import lombok.Data;

import javax.persistence.Id;
import java.util.Date;

/**
 * 客户补件表
 *
 * @author 付晓飞
 * @date 2024/6/27 下午8:07
 */
@Data
public class MigrationSupplementInfo implements ISynData {
    /**
     * 主键id
     */
    @Id
    private Long id;

    /**
     * 客户ID
     */
    private String customerNo;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 渠道
     */
    private String channel;

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 补件类型
     */
    private String type;

    /**
     * 场景一级
     */
    private String scene;

    /**
     * 二级场景
     */
    private String secScene;

    /**
     * 标签
     */
    private String tag;

    /**
     * 补件信息
     */
    private String supplementInfo;

    /**
     * 数据隔离标志（1：隔离，0：不隔离）
     */
    private Boolean dataIsolationFlag;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;

}