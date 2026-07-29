package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.ccicbank;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.stageplan.ReconStagePlanBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.CompensatoryReconService;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zhanghua
 */
@Slf4j
@Service
public class CcicbankCompensatoryReconService extends CompensatoryReconService {
    //理赔缩期
    public static final String CLAIM = "CLAIM";

    @Override
    public boolean isHbDropped(Map<String, Object> map, ReconCounts reconCounts) {
        if (map.get("bankData") != null) {
            JSONObject object = (JSONObject) map.get("bankData");
            StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(object.getString("transId"));
            List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(stageOrder.getStageOrderNo());
            List<StagePlan> claimPlans = stagePlans.stream().filter(stagePlan -> CLAIM.equals(stagePlan.getFundPreStatus())).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(claimPlans)) {
                ReconStagePlanBo planBo = JSONObject.parseObject(object.getString("stagePlan"), ReconStagePlanBo.class);
                StagePlan updateStagePlan = new StagePlan();
                updateStagePlan.setPrincipal(planBo.getPrincipal());
                List<BankStagePlanBo.BalanceItem> components = planBo.getComponents();
                updateStagePlan.setInterest(components.stream().filter(item -> item.getType().equals("FEE")).mapToInt(BankStagePlanBo.BalanceItem::getAmount).sum());
                updateStagePlan.setTotalAmount(components.stream().mapToInt(cn.caijiajia.loanutil.bo.BankStagePlanBo.BalanceItem::getAmount).sum());
                updateStagePlan.setExtraParam(JSON.toJSONString(RepayPlanStoreResult.RepayPlan.builder()
                        .components(planBo.getComponents())
                        .realComponents(planBo.getRealComponents())
                        .build()));
                updateStagePlan.setId(claimPlans.get(0).getId());
                stagePlanService.updateStagePlanSelective(updateStagePlan);
            }
        }
        return false;
    }

    @Override
    public void bankDropped(ReconCounts reconCounts, Date orderDate) {

    }

    @Override
    public boolean compare(Map<String, Object> map, ReconCounts reconCounts) {
        return true;
    }

    @Override
    public void updateReconStatus(Map<String, Object> map) {

    }

    @Override
    public void saveDif2DB(Map<String, Object> map, Date orderDate) {

    }

    @Override
    public void summaryRecon(ReconCounts reconCounts, Date orderDate) {

    }
}
