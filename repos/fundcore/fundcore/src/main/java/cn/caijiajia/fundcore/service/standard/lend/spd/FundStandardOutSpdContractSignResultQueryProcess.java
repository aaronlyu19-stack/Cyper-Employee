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
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * @author admin
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_BEFORE_PERSONALIZATION)
public class FundStandardOutSpdContractSignResultQueryProcess extends AbstractStandardBizFlowProcess<LendTransBo> {
    @Autowired
    private CreditInfoService creditInfoService;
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

        CreditApplyResult creditResult = lendTransBo.getLendProcess().getCreditResult();
        String applyNo = lendTransBo.getLendProcess().getApplyNo();
        Date lendApplyTime = new Date();
        QuotaHandleInfoBo quotaHandleInfoBo = QuotaHandleInfoBo.builder()
                .applyNo(applyNo)
                .creditContractNo(creditResult != null ? creditResult.getCreditContractNo() : null)
                .orderNo(lendForm.getStageOrderNo())
                .useAmt(lendForm.getAmount()).uid(uid).bank(bank).dataJson(lendTransBo.getDataJson())
                .entrustDt(lendTransBo.getLendProcess().getEntrustDt())
                .creditApplyNo(lendTransBo.getLendProcess().getCreditApplyNo())
                .transferReq(lendTransBo.getTransferSeq())
                .creditContractInfo(lendTransBo.getCreditContractInfo())
                .applyDt(lendApplyTime)
                .lendForm(lendTransBo.getLendForm())
                .lendProcessParam(lendTransBo.getLendProcess())
                .build();
        lendTransBo.getLendProcess().setLendApplyTime(lendApplyTime);
        QuotaHandleResult quotaHandleResult = fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.LEND_CONTRACT_SIGN_QRY, JSONObject.toJSONString(quotaHandleInfoBo), QuotaHandleResult.class);
        if (quotaHandleResult == null) {
            processContext.addFact(DecisionInputConstant.LEND_CONTRACT_SIGN_STATUS,StatusEnum.FAILED);
            return createSuccessProcessResult();
        }
        if(StatusEnum.SUCCESS.equals(quotaHandleResult.getStatus())){
            processContext.addFact(DecisionInputConstant.LEND_CONTRACT_SIGN_STATUS,StatusEnum.SUCCESS);
        }else{
            processContext.addFact(DecisionInputConstant.LEND_CONTRACT_SIGN_STATUS,StatusEnum.FAILED);
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
