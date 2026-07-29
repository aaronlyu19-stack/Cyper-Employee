package cn.caijiajia.fundcore.service.standard.lend.spd;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleInfoBo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import com.alibaba.fastjson.JSONObject;
import java.util.Date;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author admin
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_BEFORE_PERSONALIZATION)
public class FundStandardOutSpdWarrantApplyContractProcess extends AbstractStandardBizFlowProcess<LendTransBo> {


    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private ConfigurationService configurationService;
    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        // 用户ID
        String uid = lendForm.getUid();
        // 订单号
        String orderNo = lendForm.getStageOrderNo();
        // 支持的银行
        String bank = lendForm.getBank();
        JSONObject dataJson = lendTransBo.getDataJson() == null ? new JSONObject() : lendTransBo.getDataJson();
        dataJson.put(GwParamKeyConstant.COST_OF_CAPITAL, configurationService.getInterestRateByPeriods(lendForm.getBank(), lendForm.getAssetId(), lendForm.getTotalStage()));
        lendTransBo.setDataJson(dataJson);

        CreditApplyResult creditResult = lendTransBo.getLendProcess().getCreditResult();
        String applyNo = lendTransBo.getLendProcess().getApplyNo();
        Date lendApplyTime = new Date();
        QuotaHandleInfoBo quotaHandleInfoBo = QuotaHandleInfoBo.builder()
                .applyNo(applyNo)
                .creditContractNo(creditResult != null ? creditResult.getCreditContractNo() : null)
                .orderNo(lendForm.getStageOrderNo())
                .useAmt(lendForm.getAmount()).uid(uid).bank(bank).dataJson(dataJson)
                .entrustDt(lendTransBo.getLendProcess().getEntrustDt())
                .creditApplyNo(lendTransBo.getLendProcess().getCreditApplyNo())
                .transferReq(lendTransBo.getTransferSeq())
                .creditContractInfo(lendTransBo.getCreditContractInfo())
                .applyDt(lendApplyTime)
                .lendForm(lendTransBo.getLendForm())
                .lendProcessParam(lendTransBo.getLendProcess())
                .build();
        lendTransBo.getLendProcess().setLendApplyTime(lendApplyTime);
        QuotaHandleResult quotaHandleResult = fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.LEND_GARENTEE_APPLY, JSONObject.toJSONString(quotaHandleInfoBo), QuotaHandleResult.class);
        if (quotaHandleResult == null) {
            return createPausedProcessResult("浦发放款支用担保申请异常，请重试", true);
        }
        if (StatusEnum.PROCESS.equals(quotaHandleResult.getStatus())) {
            return createPausedProcessResult("浦发放款支用担保申请未明，请重试", true);
        }
        if (StatusEnum.FAIL.equals(quotaHandleResult.getStatus())) {
            processContext.addFact(DecisionInputConstant.LEND_GARENTEE_APPLY_STATUS, StatusEnum.FAILED);
        } else {
            processContext.addFact(DecisionInputConstant.LEND_GARENTEE_APPLY_STATUS, StatusEnum.SUCCESS);
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
