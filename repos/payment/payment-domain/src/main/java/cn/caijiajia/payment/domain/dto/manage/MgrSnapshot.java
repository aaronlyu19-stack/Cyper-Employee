package cn.caijiajia.payment.domain.dto.manage;

import cn.caijiajia.payment.common.constant.SnapshotStatusEnum;
import cn.caijiajia.payment.common.constant.SnapshotTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * Created by zengxiaojie on 2019/6/25.
 */
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class MgrSnapshot {
    /**
     * 流水号
     */
    @NotNull
    private String serialNo;

    /**
     * 操作人ID
     */
    @NotNull
    private String uid;

    /**
     * 快照类型
     */
    @NotNull
    private SnapshotTypeEnum type;

    /**
     * 快照的当前状态「INIT、SUBMITTED」
     */
    @NotNull
    private SnapshotStatusEnum status;

    /**
     * 针对某一快照类型的快照的唯一标识
     */
    @NotNull
    private String key;

    /**
     * 扩展信息
     */
    private String extend;

    /**
     * 版本号，用于乐观锁控制
     */
    private Integer edition;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建者
     */
    @NotNull
    private String createdBy;

    /**
     * 更新时间
     */
    private Date updatedAt;

    /**
     * 更新者
     */
    @NotNull
    private String updatedBy;

    /**
     * 快照保存内容，格式通过type定义
     */
    @NotNull
    private String data;

}
