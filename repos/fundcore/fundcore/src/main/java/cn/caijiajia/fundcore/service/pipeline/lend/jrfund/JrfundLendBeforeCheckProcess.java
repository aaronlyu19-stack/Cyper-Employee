package cn.caijiajia.fundcore.service.pipeline.lend.jrfund;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 极融-授信查证
 * desc：借款环节，调用借款申请接口前，调用授信查证接口
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_BEFORE_PERSONALIZATION)
public class JrfundLendBeforeCheckProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    private CreditInfoService creditInfoService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
        if(creditInfo == null || !new Date().before(DateUtils.stringToDate(creditInfo.getRsv2(), DateStyle.YYYY_MM_DD))){
            context.addFact(DecisionInputConstant.FUNDSTANDARD_LEND_PERSONALIZED_STATUS, StatusEnum.FAIL);
            context.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.FAIL);
            QuotaHandleResult result = QuotaHandleResult.builder()
                    .status(StatusEnum.FAIL)
                    .retMsg("需重新授信申请")
                    .retCode("999999")
                    .build();
            lendTransBo.getLendProcess().setLendResult(result);
        }else{
            context.addFact(DecisionInputConstant.FUNDSTANDARD_LEND_PERSONALIZED_STATUS, StatusEnum.SUCCESS);
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
