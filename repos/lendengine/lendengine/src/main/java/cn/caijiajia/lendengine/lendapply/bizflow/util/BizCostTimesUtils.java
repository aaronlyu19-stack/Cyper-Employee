package cn.caijiajia.lendengine.lendapply.bizflow.util;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LogMonitorUtil;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.safetyrpc.client.dto.LeLoanAuditResp;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * @author: handian
 * @Date: 2021/11/2 11:12 上午
 * @Description:
 */
@Slf4j
public class BizCostTimesUtils {

    public static LeLoanAuditResp monitorAuditV2CostTimes(Supplier<LeLoanAuditResp> supplier, LendApplyBo lendApplyBo) {
        long start = System.currentTimeMillis();
        try {
            return supplier.get();
        } catch (Exception e) {
            lendApplyBo.updateLendResultReason("风控审核异常重试中");
            LELog.warn(log, e, ErrorRspCode.LOAN_AUDIT_SUBMIT_EXCEPTION::getMsg);
            throw ExceptionUtils.newClientException(ErrorRspCode.LOAN_AUDIT_SUBMIT_EXCEPTION);
        } finally {
            dealMonitor(lendApplyBo, start);
        }
    }

    private static void dealMonitor(LendApplyBo lendApplyBo, long start) {
        boolean flag = BizTypeCode.isFLASH_PAY(lendApplyBo.fetchAccount().getBizType())
                || BizTypeCode.isFLASH_PAY_EMPLOYEE(lendApplyBo.fetchAccount().getBizType());
        if (flag) {
            LogMonitorUtil.log(LogMonitorUtil.LOG_MONITOR_DCP_AUDIT_V2_COST_TIMES, () -> {
                Map<String, Object> jsonMap = new HashMap<>();
                jsonMap.put("costTimes", System.currentTimeMillis() - start);
                jsonMap.put("orderNo", lendApplyBo.getStageOrderNo());
                return jsonMap;
            });
        }
    }

    public static void monitorTryDeductAvailableLimit(Runnable runnable, LendApplyBo lendApplyBo) {
        long start = System.currentTimeMillis();
        boolean flag = BizTypeCode.isFLASH_PAY(lendApplyBo.fetchAccount().getBizType())
                || BizTypeCode.isFLASH_PAY_EMPLOYEE(lendApplyBo.fetchAccount().getBizType());
        runnable.run();
        if (flag) {
            LogMonitorUtil.log(LogMonitorUtil.LOG_MONITOR_DCP_TRY_DEDUCT_AVAILABLE_LIMIT, () -> {
                Map<String, Object> jsonMap = new HashMap<>();
                jsonMap.put("costTimes", System.currentTimeMillis() - start);
                jsonMap.put("orderNo", lendApplyBo.getStageOrderNo());
                return jsonMap;
            });
        }
    }


}
