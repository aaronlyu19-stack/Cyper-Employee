package cn.caijiajia.fundcore.service.standard.credit.spd;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.CreditApplyInfoBo;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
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

@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.CREDIT_AFTER_PERSONALIZATION)
public class FundStandardOutSpdCreditContractApplyProcess extends AbstractStandardBizFlowProcess<LendTransBo> {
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
        CreditApplyInfoBo creditApplyInfo = CreditApplyInfoBo.builder()
                .uid(uid).orderNo(orderNo).bank(bank).applyNo(creditApplyNo)
                .amount(lendForm.getAmount()).stageTerm(lendForm.getTotalStage())
                .prodCode(lendForm.getAssetId()).dataJson(lendTransBo.getDataJson())
                .linkedTransferReq(lendTransBo.getTransferSeq())
                .applyDt(new Date())
                .lendForm(lendTransBo.getLendForm())
                .lendProcessParam(lendTransBo.getLendProcess())
                .build();

        CreditApplyResult creditApplyResult = fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.CONTRACT_APPLY, JSONObject.toJSONString(creditApplyInfo), CreditApplyResult.class);
        if (creditApplyResult == null) {
            return createPausedProcessResult("浦发网贷授信支用合同生成结果异常，请重试",true);
        }
        if (StatusEnum.SUCCESS.equals(creditApplyResult.getStatus())) {
            // 将授信结果存储到上下文中
            log.info("授信合同生成结果存储上下文内容：{}", JSONObject.toJSONString(creditApplyResult));

            lendTransBo.getLendProcess().getCreditResult().setCertNo(creditApplyResult.getCreditContractNo());
            lendTransBo.getLendProcess().getCreditResult().setCreditContractNo(creditApplyResult.getCreditContractNo());

            CreditInfoWithBLOBs creditInfoWithBLOBs = creditInfoService.queryCreditInfoWithBLOBs(lendTransBo.getCreditInfoCondition());
            CreditInfoWithBLOBs creditInfoWithBLOBsNew = new CreditInfoWithBLOBs();
            creditInfoWithBLOBsNew.setId(creditInfoWithBLOBs.getId());
            creditInfoWithBLOBsNew.setCertNo(creditApplyResult.getCreditContractNo());
            creditInfoService.updateByPrimaryKeySelective(creditInfoWithBLOBsNew);
        }else{
            return createPausedProcessResult("浦发网贷授信支用合同生成未成功，请重试",true);
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
