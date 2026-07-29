package cn.caijiajia.fundcore.service.fundcore.reconciliation.repayplan;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.clearing.ClearingSyncPlanContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingRepayRepository;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.syncplan.ClearingSyncPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.LightFundStagePlanService;
import cn.caijiajia.fundcore.util.MoneyUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
public class ZbbankRepayPlanService extends LightFundStagePlanService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private RepayPlanService repayPlanService;

    @Autowired
    private ClearingSyncPlanService clearingSyncPlanService;

    @Autowired
    private ClearingRepayRepository clearingRepayRepository;

    @Override
    protected void updateStagePlanExtraParam(String curLine) {
        try {
            if (StringUtils.isBlank(curLine)) {
                return;
            }
            List<String> format = Lists.newArrayList(Splitter.on("|").split(curLine));

            StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(format.get(17));
            log.info("众邦还款计划对账文件更新应还金额，{}, {}, {}", stageOrder.getStageOrderNo(), format.get(2), curLine);

            //更新应还成分
            updateRepayPlan(stageOrder, format);

        } catch (Exception ex) {
            log.warn("众邦银行还款计划对账文件逐行解析发生异常，curLine=[{}]", curLine, ex);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, "众邦银行还款计划对账文件逐行解析发生异常");
        }

    }

    private void updateRepayPlan(StageOrder stageOrder, List<String> format) {
        if (stageOrder == null) {
            log.warn("众邦还款计划对账，二清计划更新，未发现该订单,{}", JSON.toJSONString(format.get(1)));
            return;
        }
        // 原始还款计划
        RepayPlanItemBo origRepayPlan = checkAndSyncPlan(stageOrder, Integer.parseInt(format.get(2)));
        RepayPlanItemBo changeItemBo = new RepayPlanItemBo();
        BeanUtils.copyProperties(origRepayPlan, changeItemBo);

        //应还罚息 = 应还本金罚息 + 应还利息罚息
        BigDecimal principalPen = MoneyUtil.yuan2FenDecimal(format.get(11)).add(MoneyUtil.yuan2FenDecimal(format.get(13)));
        //应还本金
        changeItemBo.setDuePrincipal(MoneyUtil.yuan2FenDecimal(format.get(6)).intValue());
        //应还利息
        changeItemBo.setDueInterest(MoneyUtil.yuan2FenDecimal(format.get(9)).intValue());
        //应还罚息
        changeItemBo.setDuePenalty(principalPen.intValue());
        //应还总金额
        changeItemBo.setDueTotalAmount(changeItemBo.getDuePrincipal() + changeItemBo.getDueInterest() + changeItemBo.getDuePenalty());
        updateRepayPlan(changeItemBo, origRepayPlan);
    }

    /**
     * 检测是否存在还款计划
     * 不存在则同步
     *
     * @param stageOrder
     * @param stage
     */
    private RepayPlanItemBo checkAndSyncPlan(StageOrder stageOrder, int stage) {
        RepayPlanItemBo origRepayPlan = repayPlanService.getRepayPlan(stageOrder.getId().longValue(), stage);
        if (origRepayPlan == null) {
            clearingSyncPlanService.syncPlan(ClearingSyncPlanContext.builder().stageOrder(stageOrder).build());
            return repayPlanService.getRepayPlan(stageOrder.getId().longValue(), stage);
        }
        return origRepayPlan;
    }

    private void updateRepayPlan(RepayPlanItemBo currentRepayPlan, RepayPlanItemBo origRepayPlan) {
        clearingRepayRepository.updateRepayPlanByDueAdjust(currentRepayPlan, origRepayPlan);
    }

}
