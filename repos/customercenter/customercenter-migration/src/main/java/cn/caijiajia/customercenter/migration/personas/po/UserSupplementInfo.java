package cn.caijiajia.customercenter.migration.personas.po;

import cn.caijiajia.customercenter.migration.job.datasyn.ISynData;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 用户补件表
 *
 * @author 付晓飞
 * @date 2024/7/6 下午4:32
 */
@Getter
@Setter
@Table(name = "user_supplement_info")
public class UserSupplementInfo implements ISynData {
    /**
     * 主键id
     */
    @Id
    private Long id;

    /**
     * 用户id
     */
    private String uid;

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
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 渠道
     */
    private String channel;

    /**
     * 数据隔离标志（1：隔离，0：不隔离）
     */
    private Integer dataIsolationFlag;

}