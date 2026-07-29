package cn.caijiajia.fundcore.service.reconv2.repay.processor;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.clearing.jointloan.SubRepayPlanItemBo;
import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.domain.SubLoanReceipt;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingRepayRepository;
import cn.caijiajia.fundcore.service.fundcore.jointloan.SubLoanReceiptService;
import cn.caijiajia.fundcore.service.fundcore.jointloan.SubRepayPlanService;
import cn.caijiajia.fundcore.service.reconv2.ReconCounter;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Slf4j
@Service
public class SubRepayPlanProcessor implements IRepayPlanProcessor {


    @Autowired
    protected ClearingRepayRepository clearingRepayRepository;

    @Autowired
    protected SubLoanReceiptService subLoanReceiptService;

    @Autowired
    protected ReconCounter reconCounter;

    @Autowired
    protected SubRepayPlanService subRepayPlanService;

    @Override
    public int orderBy() {
        return Level.MIDDLE_LEVEL.getLevel();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void process(FundCoreRepayReconContext context) {
        for (SubRepayPlanItemBo repayPlanItemBo : context.getChangeSubRepayPlanList()) {
            Map<Integer, SubRepayPlanItemBo> origRepayPlanMap = context.getOrigSubRepayPlanMap();

            // 更新repay_plan并触发settlement事件
            updateRepayPlan(repayPlanItemBo, origRepayPlanMap);

            // 更新应结金额
            buildRepaidSubItem(repayPlanItemBo);
            // 重新查询一次repay_plan
            SubRepayPlanItemBo subRepayPlanItemBo = subRepayPlanService.querySubRepayPlanByLoanNoAndStageNo(repayPlanItemBo.getSubLoanReceiptNo(), repayPlanItemBo.getSubFund(), repayPlanItemBo.getStageNo());
            origRepayPlanMap.put(repayPlanItemBo.getStageNo(), subRepayPlanItemBo);

            // repayPlan 并触发repay事件
            updateRepayPlan(repayPlanItemBo, origRepayPlanMap);

            // 如果是最后一期，子借据对资状态也是结清
            if (repayPlanItemBo.getStageNo() == repayPlanItemBo.getTotalStage()
                    && ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == repayPlanItemBo.getFundStatus() ) {
                updateSubLoanReceipt(repayPlanItemBo);
            }

            counter(repayPlanItemBo, context.getReconBo());
        }
    }

    /**
     * 构造应结金额，用【实结】成份 覆盖 【应结】
     * @param subRepayPlanItemBo 子借据还款itemBo对象
     */
    private void buildRepaidSubItem(SubRepayPlanItemBo subRepayPlanItemBo) {
        subRepayPlanItemBo.setRepaidPrincipal(subRepayPlanItemBo.getActualRepaidPrincipal());
        subRepayPlanItemBo.setRepaidInterest(subRepayPlanItemBo.getActualRepaidInterest());
        subRepayPlanItemBo.setRepaidPenalty(subRepayPlanItemBo.getActualRepaidPenalty());
        subRepayPlanItemBo.setRepaidBreachOverdue(subRepayPlanItemBo.getActualRepaidBreachOverdue());
        subRepayPlanItemBo.setRepaidBreachEarlySettle(subRepayPlanItemBo.getActualRepaidBreachEarlySettle());
        subRepayPlanItemBo.setRepaidFee(subRepayPlanItemBo.getActualRepaidFee());
        subRepayPlanItemBo.setRepaidCharge(subRepayPlanItemBo.getActualRepaidCharge());

        subRepayPlanItemBo.setRepaidTotalAmount(subRepayPlanItemBo.getActualRepaidTotalAmount());
        subRepayPlanItemBo.setDueLabel(subRepayPlanItemBo.getActualLabel());
        subRepayPlanItemBo.setDueRepaidDate(subRepayPlanItemBo.getLastActualRepaidDate());
    }


    private void counter(SubRepayPlanItemBo repayPlanItemBo, RepayReconBo reconBo) {
        try {
            reconCounter.incr(repayPlanItemBo.getSubAssetId(), reconBo.getReconDate(), reconBo.getActualType());
            reconCounter.cacheCounterAssetId(repayPlanItemBo.getSubFund(), reconBo.getReconDate(), repayPlanItemBo.getSubAssetId());
        } catch (Exception e) {
            log.warn("标准化还款对账,counter异常,{}", JSONObject.toJSONString(reconBo), e);
        }

    }

    private void updateRepayPlan(SubRepayPlanItemBo changeRepayPlan, Map<Integer, SubRepayPlanItemBo> origRepayPlanMap) {
        clearingRepayRepository.updateRepayPlanByRecon(changeRepayPlan, origRepayPlanMap);
    }

    /**
     * 更新子借据对资状态
     * @param subRepayPlanItemBo 子分期
     */
    private void updateSubLoanReceipt(SubRepayPlanItemBo subRepayPlanItemBo) {
        SubLoanReceipt subLoanReceipt = new SubLoanReceipt();
        subLoanReceipt.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
        subLoanReceipt.setSettleTime(subRepayPlanItemBo.getFundRepaidTime());
        subLoanReceiptService.updateSubLoanReceipt2PayOffBySubFund(subLoanReceipt, subRepayPlanItemBo.getSubFund(), subRepayPlanItemBo.getStageOrderNo());
    }

    @Override
    public boolean support(FundCoreRepayReconContext context) {
        return context.getSubLoanReceipt() != null;
    }
}
