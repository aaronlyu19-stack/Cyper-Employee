package cn.caijiajia.fundcore.service.fundcore.jointloan.fbhybank;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.jointloan.JointLoanIncomeDetailBO;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.jointloan.IJointLoanTradePersonalService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.jointloan.JointLoanRepayService;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.IS_JOINT_LOAN;
import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.JOINT_LOAN_REPAY_PLAN_DETAIL;
import static cn.caijiajia.fundcore.enums.TransCodeEnum.REPAY_SYNC;


/**
 * 富邦华一联合贷个性化实现
 *
 * @author huchen
 * @date 2025/10/31
 */
@Component
@Slf4j
public class FBHYBANKJointLoanPersonalService implements IJointLoanTradePersonalService {

    @Autowired
    private JointLoanService jointLoanService;
    @Autowired
    private JointLoanRepayService jointLoanRepayService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    private static final String INCOME_NOTIFY_SUFFIX = "INCOME_NOTIFY";
    @Override
    public void doJointLoanLendAfter(ProcessContext processContext) {
        LendTransBo lendTransBo = (LendTransBo) processContext.getRequestParam();
        // 仅放款成功通知资方
        if (lendTransBo.getLendProcess() != null && lendTransBo.getLendProcess().getLendResult() != null
                && StatusEnum.SUCCESS.equals(lendTransBo.getLendProcess().getLendResult().getStatus())) {
            // 设置fact 富邦只通知资方 不需要查询
            processContext.getFacts().put(DecisionInputConstant.JOINT_LOAN_XD_LEND_RESULT_NEED_QUERY, YesNoEnum.NO.name());
            // 创建异步业务流
            jointLoanService.createJointLoanLendAfterNotifyFlow(processContext);
        }
    }


    @Override
    public void doJointLoanRepaySuccessAfter(ProcessContext processContext) {
        RepayTransBo repayTransBo = (RepayTransBo) processContext.getRequestParam();
        // 仅还款成功通知资方
        if (repayTransBo.getRepayResult() != null && StatusEnum.SUCCESS.equals(repayTransBo.getRepayResult().getStatus())) {
            // 查询联合贷子借据分账明细
            JointLoanIncomeDetailBO jointLoanRepayPlanResult = jointLoanRepayService.queryJointLoanRepayPlanResult(repayTransBo);
            if (jointLoanRepayPlanResult == null) {
                throw new RuntimeException("查询子借据分账明细失败，待重试！");
            }
            // 组建资方的repayTransBo
            buildFundRepayTransBo(repayTransBo, jointLoanRepayPlanResult);
            // 请求网关
            fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), REPAY_SYNC, JSON.toJSONString(repayTransBo), CommonResult.class);
        }

    }

    @Override
    public String getBank() {
        return BankEnum.FBHYBANK.name();
    }

    /**
     * 构建资方入账的transBo
     *
     * @param repayTransBo repayTransBo
     * @param jointLoanIncomeDetailBO jointLoanIncomeDetailBO
     */
    private void buildFundRepayTransBo(RepayTransBo repayTransBo, JointLoanIncomeDetailBO jointLoanIncomeDetailBO) {
        // 把分账明细放入dataJson中
        repayTransBo.getDataJson().put(JOINT_LOAN_REPAY_PLAN_DETAIL, jointLoanIncomeDetailBO);
        repayTransBo.getDataJson().put(IS_JOINT_LOAN, Boolean.TRUE);
    }

}
