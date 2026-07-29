package cn.caijiajia.fundcore.service.individuation.repay.dxalbank;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepayService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * Created by huangshimin on 2022-03-29.
 */
@Slf4j
@Service
public class DxalBankOutRepayApplyProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private IRepayService repayService;

    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private TransLogService transLogService;


    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        RepayResult repayResult = null;
        TransLog transLog = transLogService.findTransLogByBizSerial(repayTransBo.getBizSerial());
        try {
            if (StringUtils.isNotBlank(transLog.getSerialNo())) {
                repayTransBo.setRepayApplyNo(transLog.getSerialNo());
            }
            repayResult = repayService.repayApply(repayTransBo);
            repayTransBo.setRepayResult(repayResult);
        } catch (Exception e) {
            log.warn("还款申请，还款异常,bizSerial={}", repayTransBo.getBizSerial(), e);
        }

        if (repayResult == null || !Objects.equals(StatusEnum.SUCCESS, repayResult.getStatus())) {
            afreshApplyNo(repayTransBo, transLog);
            return createPausedProcessResult("大兴安岭还款申请失败，等待重试申请");
        }

        processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, repayResult.getStatus());
        return createSuccessProcessResult();
    }

    private void afreshApplyNo(RepayTransBo repayTransBo, TransLog transLog) {
        String repayNo = sequenceUtil.getSeqNo(repayTransBo.getBank(), BizSupportEnum.REPAY);
        if (StringUtils.isNotBlank(repayNo)) {
            TransLog uploadLog = new TransLog();
            uploadLog.setTransSerial(transLog.getTransSerial());
            uploadLog.setSerialNo(repayNo);
            transLogService.updateByPrimaryKeySelective(uploadLog);
        } else {
            // 生成失败，抛异常
            throw new CjjClientException(ErrorResponse.DB_UPDATE_ERR_CODE, "还款申请号生成失败");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
