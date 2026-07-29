package cn.caijiajia.fundcore.service.standard.credit.spd;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.CreditAccessResult;
import cn.caijiajia.fundcore.bo.common.CreditApplyInfoBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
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
public class FundStandardOutSpdCreditAccessProcess extends AbstractStandardBizFlowProcess<LendTransBo> {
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

        // 获取序列号并保存到数据库中
        String creditApplyNo = lendTransBo.getLendProcess().getCreditApplyNo();
        creditInfoService.saveCreditApplyNoToCreditInfo(lendTransBo.getCreditInfoCondition(), creditApplyNo);

        CreditApplyInfoBo creditApplyInfo = CreditApplyInfoBo.builder()
                .uid(uid).orderNo(orderNo).bank(bank).applyNo(creditApplyNo)
                .amount(lendForm.getAmount()).stageTerm(lendForm.getTotalStage())
                .prodCode(lendForm.getAssetId()).dataJson(lendTransBo.getDataJson())
                .linkedTransferReq(lendTransBo.getTransferSeq())
                .applyDt(new Date())
                .lendForm(lendTransBo.getLendForm())
                .lendProcessParam(lendTransBo.getLendProcess())
                .build();

        CreditAccessResult creditAccessResult = fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.CREDIT_ACCESS, JSONObject.toJSONString(creditApplyInfo), CreditAccessResult.class);
        if (creditAccessResult == null) {
            return createPausedProcessResult("浦发撞库准入返回结果为空", true);
        }
        if (creditAccessResult.getIsAlreadyCredit()) {
            // 用户已在该平台授信，更新授信状态为失败
            processContext.addFact(DecisionInputConstant.IS_ACCESS_FLAG, YesNoEnum.NO);
        } else {
            processContext.addFact(DecisionInputConstant.IS_ACCESS_FLAG, YesNoEnum.YES);
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
