package cn.caijiajia.fundcore.service.pipeline.postloan;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.reconciliation.AssistPlanBo;
import cn.caijiajia.fundcore.constant.ContractConstant;
import cn.caijiajia.fundcore.domain.PostLoanStatus;
import cn.caijiajia.fundcore.domain.PostLoanStatusExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.feign.loan.LoanClient;
import cn.caijiajia.fundcore.mapper.PostLoanStatusMapper;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.redis.client.DistributedLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.fundcore.constant.ContractConstant.INCLUDE_PLAN;
import static cn.caijiajia.fundcore.constant.ContractConstant.TRUE;
import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_NEED_UPDATE_LOAN_STATUS;

/**
 * 后续资金方无需使用
 *
 * Created by zhanghao on 2019/8/27.
 */
@Service
public class QueryPostLoanStatusProcess extends AutoNameProcess<AssistPlanBo> {
    private static final String LOCK_POST_LOAN = "post_loan_status_query:";

    @Autowired
    private LoanClient loanClient;

    @Autowired
    private PostLoanStatusMapper postLoanStatusMapper;

    @Autowired
    private DistributedLock distributedLock;

    @Override
    protected ProcessResult doProcess(ProcessContext<AssistPlanBo> processContext, AssistPlanBo assistPlanBo) {
        try {
            distributedLock.lock(LOCK_POST_LOAN + assistPlanBo.getStageOrderNo());
            if (!alreadyQueryPostLoan(assistPlanBo)) {
                Map<String, String> map = new HashMap<>();
                map.put(ContractConstant.ORDER_NO, assistPlanBo.getStageOrderNo());
                map.put(INCLUDE_PLAN, TRUE);
                StageOrdersResp loanOrdersInfo = loanClient.getLoanOrdersInfo(map);
                savePostLoanStatus(loanOrdersInfo, assistPlanBo);
                processContext.addFact(FACT_NEED_UPDATE_LOAN_STATUS, StatusEnum.FAIL.toString());
            } else {
                processContext.addFact(FACT_NEED_UPDATE_LOAN_STATUS, StatusEnum.SUCCESS.toString());
            }
            return createSuccessProcessResult();
        } finally {
            distributedLock.unlock(LOCK_POST_LOAN + assistPlanBo.getStageOrderNo());
        }
    }

    private boolean alreadyQueryPostLoan(AssistPlanBo assistPlanBo) {
        PostLoanStatusExample postLoanStatusExample = new PostLoanStatusExample();
        postLoanStatusExample.createCriteria().andStageOrderNoEqualTo(assistPlanBo.getStageOrderNo()).andReportDateEqualTo(assistPlanBo.getDate());
        postLoanStatusExample.setOrderByClause("created_at limit 1");
        return postLoanStatusMapper.countByExample(postLoanStatusExample) > 0;
    }

    @Transactional
    private void savePostLoanStatus(StageOrdersResp loanOrdersInfo, AssistPlanBo assistPlanBo) {
        List<OrdersInfo.PlanInfo> collection = loanOrdersInfo.getOrdersInfoList().get(0).getPlanInfoList();
        for (OrdersInfo.PlanInfo planInfo : collection) {
            PostLoanStatusExample postLoanStatusExample = new PostLoanStatusExample();
            postLoanStatusExample.createCriteria().andStageOrderNoEqualTo(assistPlanBo.getStageOrderNo()).andStageNoEqualTo(planInfo.getStageNo());
            if (postLoanStatusMapper.countByExample(postLoanStatusExample) > 0) {
                PostLoanStatus updatePostLoanStatus = buildPostLoanStatus(loanOrdersInfo, planInfo, assistPlanBo);
                postLoanStatusMapper.updateByExampleSelective(updatePostLoanStatus, postLoanStatusExample);
            } else {
                PostLoanStatus newPostLoanStatus = buildPostLoanStatus(loanOrdersInfo, planInfo, assistPlanBo);
                newPostLoanStatus.setStageOrderNo(assistPlanBo.getStageOrderNo());
                newPostLoanStatus.setXwContractNo(assistPlanBo.getXwContractNo());
                newPostLoanStatus.setStageNo(planInfo.getStageNo());
                newPostLoanStatus.setTotalStage(assistPlanBo.getStagePlans().get(0).getTotalStage());
                newPostLoanStatus.setRepayDate(planInfo.getRepaymentDate());
                newPostLoanStatus.setReportDate(assistPlanBo.getDate());
                newPostLoanStatus.setFund(BankEnum.XWYH.toString());
                postLoanStatusMapper.insertSelective(newPostLoanStatus);
            }
        }
    }

    private PostLoanStatus buildPostLoanStatus(StageOrdersResp loanOrdersInfo, OrdersInfo.PlanInfo planInfo, AssistPlanBo assistPlanBo) {
        List<OrdersInfo.PlanInfo> collection = loanOrdersInfo.getOrdersInfoList().get(0).getPlanInfoList();
        PostLoanStatus postLoanStatus = new PostLoanStatus();
        // 每一期应还本金
        postLoanStatus.setDuePrin(planInfo.getPrincipal());
        // 每一期应还利息(即loan的手续费)
        postLoanStatus.setDueInt(planInfo.getFee());
        // 每一期的应还费用（即担保费）
        postLoanStatus.setDueFee(planInfo.getWarrantyFee());
        // 当天实还本金（即每一期的本金）
        postLoanStatus.setRepayPrin(StagePlanStatusEnum.PAY_OFF.toString().equals(planInfo.getLendStatus()) ? planInfo.getPrincipal() : 0);
        // 当天实还利息（即loan的手续费）
        postLoanStatus.setRepayInt(StagePlanStatusEnum.PAY_OFF.toString().equals(planInfo.getLendStatus()) ? planInfo.getFee() : 0);
        // 当天实还费用（每一期总金额 - 本金 - 手续费）
        postLoanStatus.setRepayFee(StagePlanStatusEnum.PAY_OFF.toString().equals(planInfo.getLendStatus()) ? planInfo.getAmount() - planInfo.getPrincipal() - planInfo.getFee() : 0);
        // 剩余本金（用户还有多少本金未还，对于发生的线下还款，由于还呗代收，没有及时同步给资方，导致该金额会与资方的剩余代还本金对不上）
        postLoanStatus.setUndrawnPrin(loanOrdersInfo.getOrdersInfoList().get(0).getOrderLeftPrincipal());
        // 逾期天数（当前时间与还款日差的天数）
        postLoanStatus.setOverdueDay(planInfo.exceed() ? DateUtils.getIntervalDays(new Date(), planInfo.getRepaymentDate()): 0);
        // 逾期本金（剩余的逾期本金之和）
        postLoanStatus.setOverduePrin(getOverduePrin(collection));
        // 逾期利息（剩余的逾期利息之和）
        postLoanStatus.setOverdueInt(getOverdueInt(collection));
        // 逾期费用（剩余的逾期费用之和）
        postLoanStatus.setOverdueFee(getOverdueFee(collection));
        // 状态
        postLoanStatus.setStatus(StagePlanStatus.PAY_OFF.toString().equals(planInfo.getLendStatus()) ? "PAY_OFF" : "LENDING");
        // 是否可用（不需要上传的数据设置为不可用）
        postLoanStatus.setFlag(assistPlanBo.getStageNo().contains(planInfo.getStageNo()));
        // 如果是可用的，则设置reportDate
        if (assistPlanBo.getStageNo().contains(planInfo.getStageNo())) {
            postLoanStatus.setReportDate(assistPlanBo.getDate());
        }
        return postLoanStatus;
    }

    // 得到剩余的逾期本金
    private Integer getOverduePrin(List<OrdersInfo.PlanInfo> collection) {
        return collection.stream().filter(OrdersInfo.PlanInfo::exceed).mapToInt(OrdersInfo.PlanInfo::getLeftPrincipal).sum();
    }

    // 得到剩余的逾期利息
    private Integer getOverdueInt(List<OrdersInfo.PlanInfo> collection) {
        return collection.stream().filter(OrdersInfo.PlanInfo::exceed).mapToInt(OrdersInfo.PlanInfo::getLeftFee).sum();
    }

    // 得到剩余的逾期费用
    private Integer getOverdueFee(List<OrdersInfo.PlanInfo> collection) {
        return collection.stream().filter(OrdersInfo.PlanInfo::exceed).mapToInt(planInfo -> planInfo.getLeftAmount() - planInfo.getLeftPrincipal() - planInfo.getLeftFee()).sum();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
