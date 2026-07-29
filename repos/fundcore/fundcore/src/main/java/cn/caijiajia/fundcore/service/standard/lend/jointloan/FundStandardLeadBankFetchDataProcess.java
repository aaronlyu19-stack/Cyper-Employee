package cn.caijiajia.fundcore.service.standard.lend.jointloan;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.jointloan.SubLoanReceiptBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 小贷联合贷放款取数配置
 *
 * @author 黄士民
 * @date 2025/5/13 14:30
 */
@Service
public class FundStandardLeadBankFetchDataProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private JointLoanService jointLoanService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        // 设置当前处理为牵头行信息
        lendTransBo.getLendProcess().setJointLoanCurBank(lendTransBo.getLendProcess().getLeadBankBo().getSubFund());
        SubLoanReceiptBo leadBankBo = lendTransBo.getLendProcess().getLeadBankBo();

        // 2.获取小贷授信记录
        CreditInfo creditInfo = jointLoanService.queryXdCreditInfo(lendForm.getBank(), lendForm.getUid(), leadBankBo.getShareGroup());

        // 1.需要获取FBP的订单申请表编号
        StageOrder stageOrder = jointLoanService.queryFbpOrder(lendForm.getBank(), lendForm.getStageOrderNo());
        // FBP订单，无小贷借据号则暂停
        if (stageOrder != null && StringUtils.isBlank(stageOrder.getLoanReceiptNo())) {
            return createPausedProcessResult("FBP订单未成功");
        }
        Optional.ofNullable(stageOrder).ifPresent(fbpOrder ->  lendTransBo.getDataJson().put("focusPettyOrder", fbpOrder));

        // 小贷可用额度校验
        StatusEnum result = jointLoanService.checkAvailableLimit(lendForm, creditInfo, lendTransBo.getLendProcess());
        if (StatusEnum.FAIL == result) {
            // REQ-34370: 在贷余额超限场景，继续 bizflow 并标记放款失败
            QuotaHandleResult lendResult = lendTransBo.getLendProcess().getLendResult();
            if (lendResult != null && JointLoanService.XD_BALANCE_EXCEED_RET_CODE.equals(lendResult.getRetCode())) {
                processContext.addFact(DecisionInputConstant.FUNDSTANDARD_LEND_PERSONALIZED_STATUS, StatusEnum.FAIL);
                processContext.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.FAIL);
                return createSuccessProcessResult();
            }
            return createPausedProcessResult("小贷授信额度不足");
        }

        // 将小贷授信信息保存到上下文
        lendTransBo.getDataJson().put(GwParamKeyConstant.FOCUS_CREDIT_INFO, creditInfo);

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
