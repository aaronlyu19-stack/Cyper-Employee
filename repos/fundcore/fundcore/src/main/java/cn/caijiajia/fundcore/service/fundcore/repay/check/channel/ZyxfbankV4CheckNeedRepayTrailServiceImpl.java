package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.ZyxfbankOrderQueryService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.ICheckNeedRepayTrailService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.impl.CommonRepayCheckService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * 检验是否需要试算
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.ZYXFBANKV4)
public class ZyxfbankV4CheckNeedRepayTrailServiceImpl implements ICheckNeedRepayTrailService {
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ZyxfbankOrderQueryService zyxfbankOrderQueryService;
    @Autowired
    private CommonRepayCheckService commonRepayCheckService;

    /**
     * 部分还款，资方是不支持的
     */
    private static final String PART_REPAY = "01";

    /**
     * 全部结清
     */
    private static final String ALL_SETTLE_REPAY = "04";

    /**
     * 归还欠款，非提前借钱的非部分还款
     */
    private static final String COMMON_REPAY = "05";


    @Override
    public boolean needRepayTrail(RepayTransBo repayTransBo) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getRepayReq().getOrderNo());
        boolean isPartRepay = checkPartRepay(repayTransBo, stageOrder);
        JSONObject dataJson = new JSONObject();
        String repayType = getRepayType(repayTransBo, isPartRepay);
        dataJson.put("repayType", repayType);
        repayTransBo.setDataJson(dataJson);
        if (PART_REPAY.equals(repayType)) {
            return false;
        }
        return true;
    }

    private String getRepayType(RepayTransBo repayTransBo, boolean isPartRepay) {
        if (commonRepayCheckService.isSettleAdvance(repayTransBo)) {
            return ALL_SETTLE_REPAY;
        } else if (isPartRepay) {
            return PART_REPAY;
        }
        return COMMON_REPAY;
    }

    private boolean checkPartRepay(RepayTransBo repayTransBo, StageOrder stageOrder) {
        if (repayTransBo.getRepayReq().getStagePlans().size() == 1) {
            RepayReq.StagePlanBo stagePlan = repayTransBo.getRepayReq().getStagePlans().get(0);
            RepayPlanStoreResult repayPlanStoreResult = zyxfbankOrderQueryService.getRepayPlanStoreResult(stageOrder);
            Integer totalAmt = getTotalAmt(repayPlanStoreResult, stagePlan.getStage());
            if (totalAmt > 0 && repayTransBo.getRepayReq().getRepayTotal() < totalAmt) {
                return true;
            }
        }
        return false;
    }

    private Integer getTotalAmt(RepayPlanStoreResult repayPlanStoreResult, Integer stageNo) {
        if (repayPlanStoreResult != null) {
            for (RepayPlanStoreResult.RepayPlan repayPlan : repayPlanStoreResult.getPlans()) {
                if (repayPlan.getStageNo().equals(stageNo)) {
                    return repayPlan.getTotalAmount();
                }
            }
        }
        return 0;
    }

    @Override
    public void dataMarker(RepayTransBo repayTransBo) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getRepayReq().getOrderNo());
        boolean isPartRepay = checkPartRepay(repayTransBo, stageOrder);
        JSONObject dataJson = new JSONObject();
        String repayType = getRepayType(repayTransBo, isPartRepay);
        dataJson.put("repayType", repayType);
        repayTransBo.setDataJson(dataJson);
    }
}
