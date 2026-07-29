package cn.caijiajia.fundcore.service.standard.lend.fmbank;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.CreditCommonReq;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.infrustracture.mq.consumer.credit.CreditLimitChangesService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 富民银行,借款前调额结果处理
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_BEFORE_PERSONALIZATION)
public class FundStandardOutFmbankAdjustApplyProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private CreditLimitChangesService creditLimitChangesService;
    @Autowired
    private SequenceUtil sequenceUtil;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        log.info("富民借款前调额调价申请Process处理中，uid={}, bizSerial={}", lendTransBo.getUid(), lendTransBo.getLendForm().getBizSerial());
        //调额开始时间
        long startAdjustProcessTime = lendTransBo.getDataJson().getLongValue("startAdjustProcessTime");
        if (startAdjustProcessTime == 0) {
            lendTransBo.getDataJson().put("startAdjustProcessTime", System.currentTimeMillis());
        }

        String adjustApplyNo = sequenceUtil.getSeqNo(lendTransBo.getBank(), BizSupportEnum.PROMOTE_LIMIT);
        //调额申请流水号放参数里
        lendTransBo.getDataJson().put("adjustApplyNo", adjustApplyNo);
        CreditCommonReq creditCommonReq = CreditCommonReq.builder().uid(lendTransBo.getLendForm().getUid())
                .bank(lendTransBo.getBank())
                .adjustCreditLimit(lendTransBo.getDataJson().getIntValue("creditLimitToAdjust"))
                .applyNo(adjustApplyNo)
                .dataJson(lendTransBo.getDataJson())
                .cutLineMode(String.valueOf(processContext.getFacts().getOrDefault("cutLineMode", "")))
                .build();
        StatusEnum statusEnum = null;
        try {
            statusEnum = creditLimitChangesService.adjustCreditLimit(creditCommonReq, lendTransBo);
        } catch (Exception e) {
            log.warn("调额调价申请异常,，uid={}, bizSerial={}", lendTransBo.getUid(), lendTransBo.getLendForm().getBizSerial(), e);
        }

        if (StatusEnum.SUCCESS.equals(statusEnum)) {
            processContext.addFact("adjustStatus", StatusEnum.SUCCESS.name());
        } else {
            processContext.addFact("adjustStatus", StatusEnum.FAIL.name());
            log.warn("调额调价申请返回未知状态，uid={}, bizSerial={}, status={}",
                    lendTransBo.getUid(), lendTransBo.getLendForm().getBizSerial(), statusEnum);
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
