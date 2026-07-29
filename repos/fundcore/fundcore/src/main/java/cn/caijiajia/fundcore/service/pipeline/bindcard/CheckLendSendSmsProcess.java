package cn.caijiajia.fundcore.service.pipeline.bindcard;

import cn.caijiajia.bankgateway.common.bo.TryBindCardReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.common.BindCardBo;
import cn.caijiajia.fundcore.bo.common.RepaySendSmsBo;
import cn.caijiajia.fundcore.bo.common.TryBindCardResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.BindCardErrorEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.bindcard.BindCardService;
import cn.caijiajia.fundcore.service.fundcore.bindcard.CommonBindCardService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.lend.trial.LendTrialCacheService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Slf4j
@Component
public class CheckLendSendSmsProcess extends AutoNameProcess<BindCardBo> {

    @Autowired
    private CommonBindCardService commonBindCardService;

    @Autowired
    private BindCardService bindCardService;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private LendTrialCacheService lendTrialCacheService;

    @Autowired
    private ValidationLogService validationLogService;

    @Override
    protected ProcessResult doProcess(ProcessContext<BindCardBo> processContext, BindCardBo bindCardBo) {

        TryBindCardReq tryBindCardReq = bindCardBo.getTryBindCardReq();
        log.info("检查放款是否需要资方发送验证码，tryBindCardReq={}", JSONObject.toJSONString(tryBindCardReq));
        try {
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                    .uid(tryBindCardReq.getUid()).bank(tryBindCardReq.getBank())
                    .assetId(tryBindCardReq.getBank()).build());
            processContext.addFact(DecisionInputConstant.FACT_CHECK_REPAY_NEED_SEND_SMS, YesNoEnum.NO);
            JSONObject dataJson = new JSONObject();
            dataJson.put("creditInfo", creditInfo);
            dataJson.put("loanTrialNo", lendTrialCacheService.getCachedLoanTrialNo(tryBindCardReq.getBank(), tryBindCardReq.getUid()));
            RepaySendSmsBo repaySendSmsBo = RepaySendSmsBo.builder().applyNo(Optional.ofNullable(creditInfo).map(cf -> cf.getRsv1()).orElse(null))
                    .bank(tryBindCardReq.getBank())
                    .tryBindCardReq(tryBindCardReq)
                    .dataJson(dataJson)
                    .build();
            TryBindCardResult tryBindCardResult = commonBindCardService.queryLendNeedSendSms(repaySendSmsBo);
            bindCardBo.setTryBindCardResp(bindCardService.buildRepayNeedSendSms(tryBindCardResult));
            if (tryBindCardResult.getFundSend()) {
                processContext.addFact(DecisionInputConstant.FACT_CHECK_REPAY_NEED_SEND_SMS, YesNoEnum.YES);
            } else {
                validationLogService.insertSuccessValidationLog(tryBindCardReq);
            }
        } catch (Exception e) {
            log.warn("检查放款是否需要资方发送验证码，tryBindCardReq={}，detail={}", JSONObject.toJSONString(tryBindCardReq), e);
            processContext.addFact(DecisionInputConstant.FACT_CHECK_REPAY_NEED_SEND_SMS, YesNoEnum.NO);
            bindCardBo.setTryBindCardResp(bindCardService.buildBindCardFailResp(BindCardErrorEnum.TIME_OUT, BindCardErrorEnum.TIME_OUT.getErrorMsg()));
        }
        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
    }

}
