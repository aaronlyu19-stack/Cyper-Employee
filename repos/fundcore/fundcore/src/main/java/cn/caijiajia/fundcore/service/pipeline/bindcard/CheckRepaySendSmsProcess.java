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
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.BindCardErrorEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.bindcard.BindCardService;
import cn.caijiajia.fundcore.service.fundcore.bindcard.CommonBindCardService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Slf4j
@Component
public class CheckRepaySendSmsProcess extends AutoNameProcess<BindCardBo> {

    @Autowired
    private CommonBindCardService commonBindCardService;

    @Autowired
    private BindCardService bindCardService;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private StagePlanService stagePlanService;

    @Override
    protected ProcessResult doProcess(ProcessContext<BindCardBo> processContext, BindCardBo bindCardBo) {

        TryBindCardReq tryBindCardReq = bindCardBo.getTryBindCardReq();

        try {
            List<StagePlan> stagePlanList = null;
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                    .uid(tryBindCardReq.getUid()).bank(tryBindCardReq.getBank())
                    .assetId(tryBindCardReq.getBank()).build());
            processContext.addFact(DecisionInputConstant.FACT_CHECK_REPAY_NEED_SEND_SMS, YesNoEnum.NO);
            if (tryBindCardReq.getExtParam() != null && tryBindCardReq.getExtParam().containsKey("repaymentList")) {
                List<String> planNos = JSONObject.parseArray(tryBindCardReq.getExtParam().get("repaymentList").toString(), String.class);
                log.info("检查是否需要资方发送验证码，repaymentList={}", JSONObject.toJSONString(planNos));
                StagePlanExample stagePlanExample = new StagePlanExample();
                stagePlanExample.createCriteria().andStagePlanNoIn(planNos)
                        .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
                stagePlanList = stagePlanService.getStagePlanByExample(stagePlanExample);
            }

            if (creditInfo == null || CollectionUtils.isEmpty(stagePlanList)) {
                log.warn("检查是否需要资方发送验证码，creditInfo或stagePlan为空");
                bindCardBo.setTryBindCardResp(bindCardService.buildBindCardFailResp(BindCardErrorEnum.CARD_INVALID, "提交绑卡申请失败"));
                return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
            }

            JSONObject dataJson = new JSONObject();
            dataJson.put("repayAmount", stagePlanList.stream().mapToLong(StagePlan::getTotalAmount).sum());
            RepaySendSmsBo repaySendSmsBo = RepaySendSmsBo.builder().applyNo(Optional.ofNullable(creditInfo).map(cf -> cf.getRsv1()).orElse(null))
                    .bank(tryBindCardReq.getBank())
                    .loanNo(Optional.ofNullable(stagePlanList.get(0).getLoanReceiptNo()).orElse(null))
                    .tryBindCardReq(tryBindCardReq)
                    .dataJson(dataJson)
                    .build();
            TryBindCardResult tryBindCardResult = commonBindCardService.queryRepayNeedSendSms(repaySendSmsBo);
            bindCardBo.setTryBindCardResp(bindCardService.buildRepayNeedSendSms(tryBindCardResult));
            if (tryBindCardResult.getFundSend()) {
                processContext.addFact(DecisionInputConstant.FACT_CHECK_REPAY_NEED_SEND_SMS, YesNoEnum.YES);
            }
        } catch (Exception e) {
            log.warn("检查是否需要资方发送验证码，tryBindCardReq={}，detail={}", JSONObject.toJSONString(tryBindCardReq), e);
            processContext.addFact(DecisionInputConstant.FACT_CHECK_REPAY_NEED_SEND_SMS, YesNoEnum.NO);
            bindCardBo.setTryBindCardResp(bindCardService.buildBindCardFailResp(BindCardErrorEnum.TIME_OUT, BindCardErrorEnum.TIME_OUT.getErrorMsg()));
        }
        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
    }
}
