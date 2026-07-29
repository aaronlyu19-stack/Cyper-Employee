package cn.caijiajia.repayfront.audit.util;

import cn.caijiajia.repayfront.constants.ErrorRspCode;
import cn.caijiajia.repayfront.repository.auditrecord.constants.AuditStatus;
import cn.caijiajia.repayfront.util.RepayExceptionUtils;

/**
 * @author liMingLiang
 * @date 2020/3/11
 */
public class RepayAuditUtils {

    private RepayAuditUtils() {
    }

    public static boolean isFinished(AuditStatus status) {
        switch (status) {
            case ACCEPTED:
            case REJECTED:
                return true;
            case AUDITING:
                return false;
            default:
                throw RepayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCode.REQ_CHECK_TYPE_RANGE_ILLEGAL, status.name());
        }
    }
}
