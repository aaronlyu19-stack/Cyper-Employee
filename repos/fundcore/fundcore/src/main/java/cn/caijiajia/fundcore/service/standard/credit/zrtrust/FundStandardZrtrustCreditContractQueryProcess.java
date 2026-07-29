package cn.caijiajia.fundcore.service.standard.credit.zrtrust;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.CreditApplyInfoBo;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.CREDIT_BEFORE_PERSONALIZATION)
public class FundStandardZrtrustCreditContractQueryProcess extends AbstractStandardBizFlowProcess<LendTransBo> {
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        // 用户ID
        String uid = lendForm.getUid();
        // 订单号
        String orderNo = lendForm.getStageOrderNo();
        // 支持的银行
        String bank = lendForm.getBank();

        String creditApplyNo = lendTransBo.getLendProcess().getCreditApplyNo();
        CreditApplyInfoBo creditApplyInfo = CreditApplyInfoBo.builder()
                .uid(uid).orderNo(orderNo).bank(bank).applyNo(creditApplyNo)
                .amount(lendForm.getAmount()).stageTerm(lendForm.getTotalStage())
                .prodCode(lendForm.getAssetId()).dataJson(lendTransBo.getDataJson())
                .linkedTransferReq(lendTransBo.getTransferSeq())
                .applyDt(new Date())
                .lendForm(lendTransBo.getLendForm())
                .lendProcessParam(lendTransBo.getLendProcess())
                .build();

        CreditApplyResult creditApplyResult = fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.CONTRACT_QUERY, JSONObject.toJSONString(creditApplyInfo), CreditApplyResult.class);
        if (creditApplyResult == null) {
            return createPausedProcessResult("中融授信合同查询异常，请重试", true);
        }
        if (StatusEnum.SUCCESS.equals(creditApplyResult.getStatus())) {
            processContext.addFact(DecisionInputConstant.CONTRACT_QUERY_STATUS, StatusEnum.SUCCESS);
            log.info("授信合同请求成功：{}", JSONObject.toJSONString(creditApplyResult));
        } else {
            processContext.addFact(DecisionInputConstant.CONTRACT_QUERY_STATUS, StatusEnum.PROCESS);
            return createPausedProcessResult("中融授信合同查询未成功，请重试", true);
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
