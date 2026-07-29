package cn.caijiajia.repayfront.audit.service.middlewareproxy.repository.dto;

import cn.caijiajia.repayfront.repository.auditrecord.constants.AuditStatus;
import lombok.Data;

/**
 * @author liMingLiang
 * @date 2020/3/10
 */
@Data
public class AuditPolicyUpdateBpmLockInnerData {

    private String serial;

    private AuditStatus status;
}
