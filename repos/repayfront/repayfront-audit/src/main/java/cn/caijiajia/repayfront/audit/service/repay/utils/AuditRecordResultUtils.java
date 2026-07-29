package cn.caijiajia.repayfront.audit.service.repay.utils;

import cn.caijiajia.repayfront.audit.dto.repay.input.RepayAuditResultInput;
import cn.caijiajia.repayfront.constants.ErrorRspCode;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import org.apache.http.util.Args;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

/**
 * @author liMingLiang
 * @date 2020/8/31
 */
public class AuditRecordResultUtils {

    private AuditRecordResultUtils() {
    }

    public static void checkInput(RepayAuditResultInput input) {
        refreshPage(input);
        // 中间可以新增对记录编号的判断
        Args.notBlank(input.getUid(), "uid 不能为空");
        checkAndRefreshTime(input);
    }

    private static void refreshPage(RepayAuditResultInput input) {
        input.setPageNum(TradeUtils.nvl(input.getPageNum(), 1));
        input.setPageSize(TradeUtils.nvl(input.getPageSize(), 10));
    }

    private static void checkAndRefreshTime(RepayAuditResultInput input) {
        if (input.getTimeStart() == null) {
            input.setTimeStart(Date.from(ZonedDateTime.now().minusDays(7).toInstant()));
        }
        if (input.getTimeEnd() == null) {
            input.setTimeEnd(Date.from(Instant.now()));
        }
        LocalDateTime start = LocalDateTime.ofInstant(input.getTimeStart().toInstant(), ZoneId.systemDefault());
        LocalDateTime end = LocalDateTime.ofInstant(input.getTimeEnd().toInstant(), ZoneId.systemDefault());
        if (start.isAfter(end)) {
            throw ExceptionUtils.newClientException(ErrorRspCode.REQ_CHECK_TIME_RANGE_ILLEGAL);
        }
    }
}
