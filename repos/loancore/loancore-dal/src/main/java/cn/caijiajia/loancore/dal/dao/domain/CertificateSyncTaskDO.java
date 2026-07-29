package cn.caijiajia.loancore.dal.dao.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 凭证同步任务DO
 *
 * @author wangzhicheng
 * @date 2025-11-17
 */
@Getter
@Setter
@Accessors(chain = true)
public class CertificateSyncTaskDO extends BaseDO {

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
