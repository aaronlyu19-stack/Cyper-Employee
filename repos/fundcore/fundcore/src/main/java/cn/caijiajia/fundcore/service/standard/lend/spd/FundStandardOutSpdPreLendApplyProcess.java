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
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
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
public class FundStandardOutSpdPreLendApplyProcess extends AbstractStandardBizFlowProcess<LendTransBo> {
    @Autowired
    private CreditInfoService creditInfoService;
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

        if(lendTransBo.getLendProcess().getExtParam() == null ){
            JSONObject contractName = new JSONObject();
            contractName.put("dkytsms",lendTransBo.getApplyNo().substring(6)+"d");
            lendTransBo.getLendProcess().setExtParam(contractName);
        }

        CreditApplyResult creditResult = lendTransBo.getLendProcess().getCreditResult();
        String applyNo = lendTransBo.getLendProcess().getApplyNo();
        Date lendApplyTime = new Date();
        lendTransBo.getDataJson().put(GwParamKeyConstant.COST_OF_CAPITAL,configurationService.getInterestRateByPeriods(lendForm.getBank(), lendForm.getAssetId(), lendForm.getTotalStage()));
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
        QuotaHandleResult quotaHandleResult = fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.PRE_LEND_APPLY, JSONObject.toJSONString(quotaHandleInfoBo), QuotaHandleResult.class);
        if (quotaHandleResult == null) {
            return createPausedProcessResult("浦发放款支用结果异常，请重试",true);
        }
        // 将授信结果存储到上下文中
        log.info("放款支用结果存储上下文内容：{}", JSONObject.toJSONString(quotaHandleResult));
        lendTransBo.getLendProcess().setLoanNo(quotaHandleResult.getLoanNo());
        lendTransBo.getLendProcess().setLoanBizNo(quotaHandleResult.getLoanBizNo());
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
