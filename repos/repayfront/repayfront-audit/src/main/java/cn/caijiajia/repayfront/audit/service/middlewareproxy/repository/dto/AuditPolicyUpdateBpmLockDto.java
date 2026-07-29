package cn.caijiajia.repayfront.audit.service.middlewareproxy.repository.dto;

import cn.caijiajia.repayfront.repository.auditrecord.constants.AuditStatus;
import lombok.Data;

import java.util.Date;

/**
 * @author liMingLiang
 * @date 2020/3/10
 */
@Data
public class AuditPolicyUpdateBpmLockDto {

    private String bizSerial;

    private AuditStatus status;

    private boolean expired;

    private Date updatedAt;
}
