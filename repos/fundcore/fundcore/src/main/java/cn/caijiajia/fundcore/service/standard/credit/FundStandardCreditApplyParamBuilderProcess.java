package cn.caijiajia.fundcore.service.standard.credit;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.CreditApplyInfoBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 授信申请
 *
 * @author zengxiaojie
 */

@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.CREDIT_APPLY_PARAM_ASSEMBLE)
public class FundStandardCreditApplyParamBuilderProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private CreditInfoService creditInfoService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        // 用户ID
        String uid = lendForm.getUid();
        // 订单号
        String orderNo = lendForm.getStageOrderNo();
        // 支持的银行卡
        String bankSupport = lendForm.getBank();

        // 获取序列号并保存到数据库中
        String creditApplyNo = lendTransBo.getLendProcess().getCreditApplyNo();
        creditInfoService.saveCreditApplyNoToCreditInfo(lendTransBo.getCreditInfoCondition(), creditApplyNo);

        CreditApplyInfoBo creditApplyInfo = CreditApplyInfoBo.builder()
                .uid(uid).orderNo(orderNo).bank(bankSupport).applyNo(creditApplyNo)
                .amount(lendForm.getAmount()).stageTerm(lendForm.getTotalStage())
                .prodCode(lendForm.getAssetId()).dataJson(lendTransBo.getDataJson())
                .linkedTransferReq(lendTransBo.getTransferSeq())
                .applyDt(new Date())
                .lendProcessParam(lendTransBo.getLendProcess())
                .creditMobile(lendTransBo.getSparklingStrategyOutBo().getFundConfiguration().getCreditMobile())
                .build();

        lendTransBo.getLendProcess().setCreditApplyInfo(creditApplyInfo);

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
