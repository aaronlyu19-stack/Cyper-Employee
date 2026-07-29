package cn.caijiajia.fundcore.service.standard.notify.compensatory;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.CompensatoryNotifyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BankTokenService;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepayService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 贷后数据通知
 */
@Slf4j
@Service
public class FundStandardOutCompensatoryNotifyProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {
    @Autowired
    private IRepayService repayService;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private Configs configs;
    @Autowired
    private BankTokenService bankTokenService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        CompensatoryNotifyResult repayResult = null;
        try {
            repayTransBo.setRequestNo(sequenceUtil.getSeqNo(repayTransBo.getBank(), BizSupportEnum.COMPENSATORY_NOTIFY));
            // 有token的资方
            if (configs.getGetBankTokenInfo().containsKey(repayTransBo.getBank())) {
                repayTransBo.setAccessToken(bankTokenService.getBankToken(repayTransBo.getBank()));
            }
            repayResult = repayService.compensatoryNotify(repayTransBo);
            if (!Objects.equals(repayResult.getStatus(), StatusEnum.SUCCESS)
                    && !Objects.equals(repayResult.getStatus(), StatusEnum.FAIL)) {
                return createPausedProcessResult("贷后数据通知处理中");
            }
        } catch (Exception e) {
            log.warn("贷后通知异常,bizSerial={}", repayTransBo.getBizSerial(), e);
            return createPausedProcessResult("贷后通知异常");
        }
        processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, repayResult != null ? repayResult.getStatus() : StatusEnum.PROCESS);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
