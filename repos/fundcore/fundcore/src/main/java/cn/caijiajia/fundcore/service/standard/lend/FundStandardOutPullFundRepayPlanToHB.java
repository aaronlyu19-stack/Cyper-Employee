package cn.caijiajia.fundcore.service.standard.lend;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreInfoBo;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.TOKEN;

/**
 * 拉取资方还款计划
 *
 * @author zengxiaojie
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_SYNC_REPAY_PLAN)
public class FundStandardOutPullFundRepayPlanToHB extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private CommonService commonService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        try {

            if (commonService.isDarkPeriod(lendTransBo.getBank(), lendTransBo.getAssetId(), lendTransBo.getBizSupport().name())) {
                return createPausedProcessResult(lendTransBo.getBank() + "资方黑暗期，暂停业务");
            }

            LendForm lendForm = lendTransBo.getLendForm();
            String bank = lendForm.getBank();
            QuotaHandleResult quotaHandleResult = lendTransBo.getLendProcess().getLendResult();

            CreditInfoCondition creditInfoCondition = CreditInfoCondition.builder()
                    .uid(lendForm.getUid())
                    .bank(lendForm.getBank()).assetId(lendForm.getAssetId()).build();
            String openId = creditInfoService.obtainFundOpenId(creditInfoCondition);
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(creditInfoCondition);


            RepayPlanStoreInfoBo infoBo = RepayPlanStoreInfoBo.builder()
                    .uid(lendForm.getUid()).orderNo(lendForm.getStageOrderNo()).bank(lendForm.getBank())
                    .applyNo(lendTransBo.getLendProcess().getApplyNo())
                    .loanNo(lendTransBo.getLendProcess().getLoanNo())
                    .totalStage(lendForm.getTotalStage())
                    .dataJson(lendTransBo.getDataJson())
                    .actualLendDt(quotaHandleResult.getActualLendDt())
                    .creditNo(lendTransBo.getLendProcess().getCreditApplyNo())
                    .lendForm(lendForm)
                    .contractNo(lendTransBo.getLendProcess().getLendResult().getContractNo())
                    .loanApplyDate(lendTransBo.getLendProcess().getLendResult().getApplyDate())
                    .fundOrderNo(lendTransBo.getLendProcess().getLoanNo())
                    .bankAccountNo(openId)
                    .build();

            JSONObject dataJson = (JSONObject) JSONObject.toJSON(infoBo);

            dataJson.put(GwParamKeyConstant.ID_CARD_NO, infoBo.getLendForm().getIdNo());
            dataJson.put(GwParamKeyConstant.CREDIT_NO, infoBo.getCreditNo());
            JSONObject reqJson = new JSONObject();
            reqJson.put(GwParamKeyConstant.TIMESTAMP, String.valueOf(DateUtils.getCurrentTimestamp()));
            reqJson.put(GwParamKeyConstant.DATA, dataJson);
            reqJson.put(GwParamKeyConstant.ORDER_NO, infoBo.getLendForm().getStageOrderNo());
            reqJson.put(GwParamKeyConstant.UID, infoBo.getUid());
            reqJson.put(GwParamKeyConstant.LOAN_NO, infoBo.getLoanNo());
            reqJson.put(TOKEN, infoBo.getDataJson().getString(TOKEN));
            reqJson.put(GwParamKeyConstant.BANK_ACCOUNT_NO, infoBo.getBankAccountNo());
            reqJson.put(GwParamKeyConstant.FUND_ORDER_NO, infoBo.getFundOrderNo());
            reqJson.put(GwParamKeyConstant.LEND_PROCESS_PARAM, lendTransBo.getLendProcess());
            reqJson.put(GwParamKeyConstant.CREDIT_INFO, creditInfo);

            RepayPlanStoreResult result = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.REPAY_PLAN_QUERY,
                    JSONObject.toJSONString(reqJson), RepayPlanStoreResult.class);

            if (result != null && StatusEnum.SUCCESS == result.getStatus()) {
                List<RepayPlanStoreResult.RepayPlan> plans = result.getPlans();
                if (!CollectionUtils.isEmpty(plans) && plans.size() == lendForm.getTotalStage()) {
                    lendTransBo.setRepayPlanStoreResult(result);
                    return createSuccessProcessResult();
                }
            }
            log.warn("{}还款计划返回异常，等待重试,请求参数:{}", bank, JSONObject.toJSONString(infoBo));
            return createPausedProcessResult("还款计划返回异常");
        } catch (Exception e) {
            return createPausedProcessResult("获取到还款计划异常");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
