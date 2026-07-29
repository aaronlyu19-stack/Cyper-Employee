package cn.caijiajia.lendengine.service.lendenginelog;

import cn.caijiajia.lendengine.base.LEConstants;
import cn.caijiajia.lendengine.constant.LoanAuditEnum;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendenginelog.constants.LogBizActionEnum;
import cn.caijiajia.lendengine.service.lendenginelog.constants.LogBizEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class LendEngineLogSupport {

    private static final String KEY_AGREEMENT_CREATION_NO = "agreementCreationNo";
    private static final String KEY_TEMPLATE_CODE = "templateCode";
    @Autowired
    private ILendengineLogService lendengineLogService;

    /**
     * 权益hold日志记录
     *
     * @param lendApplyNo 借款单号
     * @param actionEnum  动作枚举
     */
    public void saveForEquityHold(String lendApplyNo, LogBizActionEnum actionEnum) {
        LendengineLog log = lendengineLogService.buildLog(lendApplyNo, LogBizEnum.EQUITY_HOLD, actionEnum, null, null);
        lendengineLogService.saveLog(log, LEConstants.SYSTEM);
    }

    public void saveForCreateAgreementCreate(String lendApplyNo, String desc) {
        LendengineLog log = lendengineLogService.buildLog(lendApplyNo, LogBizEnum.CREATE_AGREEMENT_CREATION, LogBizActionEnum.CONTRACT_SUBMIT_CREATION, null, desc);
        lendengineLogService.saveLog(log, LEConstants.SYSTEM);
    }

    public void saveForCreateAgreementSigned(String lendApplyNo, String desc) {
        LendengineLog log = lendengineLogService.buildLog(lendApplyNo, LogBizEnum.CREATE_AGREEMENT_CREATION, LogBizActionEnum.CONTRACT_SIGNED, null, desc);
        lendengineLogService.saveLog(log, LEConstants.SYSTEM);
    }

    public void saveForCreateAuditResult(String orderNo, String result, String msg) {
        LendengineLog log = lendengineLogService.buildLog(orderNo, LogBizEnum.CREDIT_AUDIT_RESULT, LogBizActionEnum.CREDIT_RESULT, msg, result);
        lendengineLogService.saveLog(log, LEConstants.SYSTEM);
    }

    public void saveForLimitCheck(String orderNo, String msg) {
        LendengineLog log = lendengineLogService.buildLog(orderNo, LogBizEnum.LIMIT_CHECK, LogBizActionEnum.LIMIT_CHECK, msg, null);
        lendengineLogService.saveLog(log, LEConstants.SYSTEM);
    }

    public void saveForPricingReflesh(String orderNo, String oldAnnualFeeRate, String annualFeeRate) {
        JSONObject json = new JSONObject();
        json.put("oldAnnualFeeRate", oldAnnualFeeRate);
        json.put("annualFeeRate", annualFeeRate);
        LendengineLog log = lendengineLogService.buildLog(orderNo, LogBizEnum.PRICE_REFRESH, LogBizActionEnum.FEE_RATE_CHECK, null, json.toJSONString());
        lendengineLogService.saveLog(log, LEConstants.SYSTEM);
    }

    public void saveForCutlineLendAuditOvertime(String lendApplyNo, LoanAuditEnum loanAuditEnum) {
        LendengineLog log = lendengineLogService.buildLog(lendApplyNo, LogBizEnum.CUTLINE_LEND_AUDIT_OVERTIME, LogBizActionEnum.LEND_AUDIT_CONVERT, loanAuditEnum == null ? null : loanAuditEnum.name(), null);
        lendengineLogService.saveLog(log, LEConstants.SYSTEM);
    }

    /**
     * 二次风控审核结果
     *
     * @param bizSerial
     * @param msg
     * @param o
     */
    public void saveReAudit(String bizSerial, String msg, Object o) {
        LendengineLog log = lendengineLogService.buildLog(bizSerial, LendengineLog.BIZ_LEND_RECORD, "re_audit", msg, JSON.toJSONString(o));
        lendengineLogService.saveLog(log);
    }

    public void saveForActualAnnualFeeRateRefresh(String bizSerial, String oldActualAnnualFeeRate, String actualAnnualFeeRate) {
        JSONObject json = new JSONObject();
        json.put("oldActualAnnualFeeRate", oldActualAnnualFeeRate);
        json.put("newActualAnnualFeeRate", actualAnnualFeeRate);
        LendengineLog log = lendengineLogService.buildLog(bizSerial, LendengineLog.BIZ_LEND_RECORD,
                LogBizActionEnum.ACTUAL_ANNUAL_FEE_RATE_REFRESH.getKey(), LogBizActionEnum.ACTUAL_ANNUAL_FEE_RATE_REFRESH.getCaption(), json.toJSONString());
        lendengineLogService.saveLog(log, LEConstants.SYSTEM);
    }

    public void saveLendAmountUpdate(String bizSerial, Integer oldLendAmount, Integer newLendAmount) {
        JSONObject json = new JSONObject();
        json.put("oldLendAmount", oldLendAmount);
        json.put("newLendAmount", newLendAmount);
        LendengineLog log = lendengineLogService.buildLog(bizSerial, LendengineLog.BIZ_LEND_RECORD,
                LogBizActionEnum.LEND_AMOUNT_REFRESH.getKey(), LogBizActionEnum.LEND_AMOUNT_REFRESH.getCaption(), json.toJSONString());
        lendengineLogService.saveLog(log, LEConstants.SYSTEM);
    }

    public void saveForH2LRateCheck(String orderNo, String lightFeeRate, String heavyAnnualFeeRate) {
        JSONObject json = new JSONObject();
        json.put("lightFeeRate", lightFeeRate);
        json.put("heavyAnnualFeeRate", heavyAnnualFeeRate);
        LendengineLog log = lendengineLogService.buildLog(orderNo, LogBizEnum.RATE_CHECK, LogBizActionEnum.FEE_RATE_CHECK, null, json.toJSONString());
        lendengineLogService.saveLog(log, LEConstants.SYSTEM);
    }

    public void saveForStageLimitCheck(String orderNo, BigDecimal stageMin, BigDecimal stageMax, Integer lendAmount, String assetId) {
        JSONObject json = new JSONObject();
        json.put("stageMin", stageMin);
        json.put("stageMax", stageMax);
        json.put("lendAmount", lendAmount);
        json.put("assetId", assetId);
        LendengineLog log = lendengineLogService.buildLog(orderNo, LogBizEnum.STAGE_LIMIT_CHECK, LogBizActionEnum.LEND_STAGE_LIMIT_CHECK, null, json.toJSONString());
        lendengineLogService.saveLog(log, LEConstants.SYSTEM);
    }

    public void saveForHoldFail(String actBizSerial, String lendApplyNo, String actionMsg) {
        LendengineLog log = lendengineLogService.buildLog(StringUtils.isBlank(actBizSerial) ? lendApplyNo : actBizSerial,
                StringUtils.isBlank(actBizSerial) ? LendengineLog.BIZ_LEND_APPLY : LendengineLog.BIZ_LEND_RECORD,
                LendApplyStatus.lendFailed.name(), actionMsg, null);
        lendengineLogService.saveLog(log, LEConstants.SYSTEM);
    }
}
