package cn.caijiajia.channelcoreapi.constants.lend;

import org.springframework.lang.NonNull;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 审核状态
 *
 * @author liuchenglong
 * @date 2025-02-20 15:05
 */
@Getter
@AllArgsConstructor
public enum AuditStatus {

    audited("审核通过"),
    rejected("审核拒绝"),
    auditing("贷中风险审核中")
    ;

    private final String message;
    
    /**
     * 是否终态
     *
     * @param auditStatus 审核状态
     * @return true-终态，false-非终态
     */
    public static boolean isTerminalStatus(@NonNull AuditStatus auditStatus) {
        return audited.equals(auditStatus) || rejected.equals(auditStatus);
    }
}
