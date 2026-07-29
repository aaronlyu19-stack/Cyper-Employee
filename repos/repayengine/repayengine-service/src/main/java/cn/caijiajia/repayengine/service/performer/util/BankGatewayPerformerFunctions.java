package cn.caijiajia.repayengine.service.performer.util;

import cn.caijiajia.bankgateway.common.resp.RepayResp;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayQueryResult;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * @author liMingLiang
 * @date 2020/2/11
 */
@Slf4j
@Component
public class BankGatewayPerformerFunctions {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private ConfigFunctions configFunctions;

    public void refreshResult(BaseDeductBill deductBill, RepayQueryResult repayResult, RepayResp repayResp) {
        repayResult.fetchExtInfo().setTransChannelFinalTime(repayResp.getRepayTime());
        repayResult.fetchExtInfo().setDockingIncomeDate(getDockingIncomeDate(repayResp));
        if (repayResult.getResult() == RepayQueryResult.RepayResult.UNKNOWN && StringUtils.equals("NOT_FOUND", repayResp.getTransResult())) {
            RE_LOG.suppressWarn(null, LogPayLoad.of("向 bankgateway 查询还款结果时，还款单未找到", deductBill.getDeductBillNo()));

            int interval = configFunctions.notFoundOverTimeInterval(deductBill.getAssetBank());
            if (overtime(deductBill.getUpdateAt(), interval)) {
                repayResp.setMessage("扣款单未找到超时" + interval + "分钟置失败");
                repayResult.setResult(RepayQueryResult.RepayResult.FAILED);
                RE_LOG.error(null, "向 bankgateway 查询还款结果时，还款单未找到，超时" + interval + "分钟置失败处理, deductBillNo: " + deductBill.getDeductBillNo());
            }
        }
    }

    private LocalDateTime getDockingIncomeDate(RepayResp repayResp) {
        if (MapUtils.isNotEmpty(repayResp.getExt()) && ObjectUtils.isNotEmpty(repayResp.getExt().get("dockingIncomeDate"))) {
            Object dockingIncomeDateObject = repayResp.getExt().get("dockingIncomeDate");
            if (dockingIncomeDateObject instanceof String) {
                return DateUtil.parseDateString((String) dockingIncomeDateObject);
            }
        }
        return null;
    }

    private boolean overtime(Date submitTime, int interval) {
        LocalDateTime launchDateTime = LocalDateTime.ofInstant(submitTime.toInstant(), ZoneId.systemDefault());
        return launchDateTime.plusMinutes(interval).isBefore(LocalDateTime.now());
    }
}
