package cn.caijiajia.fundcore.service.fundcore.jointloan.zycfc;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.service.fundcore.jointloan.IJointLoanTradePersonalService;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * zycfcv6联合贷放款后个性化流程
 *
 * @author huchen
 * @date 2025/07/28
 */
@Component
@Slf4j
public class ZYCFCV6JointLoanPersonalService implements IJointLoanTradePersonalService {



    @Autowired
    private StageService stageService;
    @Autowired
    private JointLoanService jointLoanService;

    @Override
    public void doJointLoanLendAfter(ProcessContext processContext) {
        LendTransBo lendTransBo = (LendTransBo) processContext.getRequestParam();
        // 放款成功后 传的协议 需要同步给资方 并设置资方参数
        if (lendTransBo.getLendProcess() != null && lendTransBo.getLendProcess().getLendResult() != null
                && StatusEnum.SUCCESS.equals(lendTransBo.getLendProcess().getLendResult().getStatus())) {
            processContext.addFact(DecisionInputConstant.FACT_NEED_FILE_TRANSFER_NOTIFY, YesNoEnum.YES);
            // 为协议设置资方合同编号
            lendTransBo.getLendProcess().getLendResult().setContractNo(lendTransBo.getLendProcess().getLoanBizNo());
            // 更新表里的fund_account_no
            stageService.updateStageOrderByFundAccountNo(lendTransBo.getLendProcess().getFundLendApplyNo(), lendTransBo.getStageOrderNo());
        }
    }

    @Override
    public void doJointLoanRepaySuccessAfter(ProcessContext processContext) {
        // 还款创建异步业务流去通知资方
        jointLoanService.createJointLoanRepayAfterNotifyFlow(processContext);
    }

    @Override
    public String getBank() {
        return BankEnum.ZYCFCV6.name();
    }
}
