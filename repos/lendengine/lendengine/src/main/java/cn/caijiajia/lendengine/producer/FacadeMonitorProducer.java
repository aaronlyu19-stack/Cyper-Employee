package cn.caijiajia.lendengine.producer;

import cn.caijiajia.lendengine.common.mq.LendConfirmMsg;
import cn.caijiajia.lendengine.constant.MonitorStepEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.realrisk.common.resp.LoanAuditResp;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class FacadeMonitorProducer {

    @Autowired
    private LendengineProducer lendengineProducer;

    public void sendLendStepMonitorMsg(MonitorStepEnum step, Object monitorObj) {
        String monitorMsg;
        if (monitorObj instanceof String) {
            monitorMsg = (String) monitorObj;
        } else {
            monitorMsg = JSON.toJSONString(monitorObj);
        }
        lendengineProducer.sendLendStepMonitorMsg(step, monitorMsg);
    }

    public void
    sendAuditResultMonitorMsg(LendApplyCommitInput input, LendApplyBo lendApplyBo, LoanAuditResp loanAuditResp) {
        try {
            doSendAuditResultMonitorMsg(input, lendApplyBo, loanAuditResp);
        } catch (Exception e) {
            LELog.warn(log, e, () -> "发送风控审核结果监控消息异常");
        }
    }

    private void doSendAuditResultMonitorMsg(LendApplyCommitInput input, LendApplyBo lendApplyBo, LoanAuditResp loanAuditResp) {
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();

        Map<String, Object> auditResultMonitor = Maps.newHashMap();
        auditResultMonitor.put("uid", input.getUid());
        auditResultMonitor.put("orderNo", lendApplyBo.getStageOrderNo());
        auditResultMonitor.put("loanAuditStatus", loanAuditResp.getLoanAuditStatus());
        auditResultMonitor.put("refuseReason", StringUtils.trimToEmpty(loanAuditResp.getRefuseReason()));
        auditResultMonitor.put("bizType", lendApplyBo.fetchAccount().getBizType());
        auditResultMonitor.put("assetBank", lendRecordDataBo.getBank());
        auditResultMonitor.put("assetProductId", lendRecordDataBo.getAssetId());
        auditResultMonitor.put("lendSource", lendApplyBo.getLendSource());

        auditResultMonitor.put("stage", BizFlowFieldGetter.stage(input, lendApplyBo));
        auditResultMonitor.put("lendAmount", BizFlowFieldGetter.lendAmount(input, lendApplyBo));
        auditResultMonitor.put("bizSerial", input.getBizSerial());
        auditResultMonitor.put("parentBizSerial", BizFlowFieldGetter.parentBizSerial(input, lendApplyBo));

        auditResultMonitor.put("businessModel", lendApplyBo.getCutLineMode());
        auditResultMonitor.put("auditStrategyOuts", lendApplyBo.fetchLoanAudit().fetchExtendResult());
        sendLendStepMonitorMsg(MonitorStepEnum.AUDIT_RESULT, auditResultMonitor);
    }

    public void sendLendConfirmMsg(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        LendApplyBo.Account account = lendApplyBo.fetchAccount();
        // 发送小时报请款消息
        LendConfirmMsg lendConfirmMsg = LendConfirmMsg.builder()
                .uid(input.getUid())
                .bank(lendRecordDataBo.getBank())
                .assetId(lendRecordDataBo.getAssetId())
                .orderNo(StringUtils.trimToEmpty(lendApplyBo.getStageOrderNo()))
                .amount(BizFlowFieldGetter.lendAmount(input, lendApplyBo))
                .businessType(account.getAccountType())
                .time(new Date())
                .build();

        lendengineProducer.sendLendConfirmMsg(lendConfirmMsg);
    }
}
