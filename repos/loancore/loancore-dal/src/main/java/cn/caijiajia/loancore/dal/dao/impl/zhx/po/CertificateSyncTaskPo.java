package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Table;

/**
 * 凭证同步任务表
 *
 * @author wangzhicheng
 * @date 2025-11-17
 */
@Getter
@Setter
@Table(name = "certificate_sync_task")
public class CertificateSyncTaskPo extends BasePo {

    /**
     * 用户UID
     */
    private String uid;

    /**
     * 订单号
     */
    private String billNo;

    /**
     * 资方
     */
    private String bank;

    /**
     * 凭证类型
     */
    private String certificateType;

    /**
     * 文件路径
     */
    private String filePath;

    /**
     * 任务状态
     */
    private String taskStatus;

    /**
     * 错误信息
     */
    private String errorMsg;
}
