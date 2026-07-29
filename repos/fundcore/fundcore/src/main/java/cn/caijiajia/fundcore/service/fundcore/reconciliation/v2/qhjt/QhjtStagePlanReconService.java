package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.qhjt;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.fundcore.bo.common.StagePlanReconBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.CommonReconService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class QhjtStagePlanReconService extends CommonReconService {

    @Override
    protected BankEnum getBank() {
        return BankEnum.QHJT;
    }

    @Override
    public void reconciliation(List<JSONObject> list, Date orderDate) {
        super.reconciliation(list, orderDate);
    }

    @Override
    public boolean isHbDropped(Map<String, Object> map, ReconCounts reconCounts) {
        log.info("qhjt isHbDropped:{}",false);
        return false;
    }

    @Override
    public boolean compare(Map<String, Object> map, ReconCounts reconCounts) {
        log.info("qhjt compare:{}",true);
        return true;
    }

    @Override
    public void updateReconStatus(Map<String, Object> map) {
        log.info("qhjt updateReconStatus-map:{}",JSONObject.toJSONString(map));
        JSONObject jsonObj = (JSONObject) map.get(ReconConstants.BANK_DATA);
        String loanNo = jsonObj.getString("loanNo");
        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(loanNo);
        List<StagePlanReconBo.StagePlanBo> planBoList = JSONObject.parseArray(jsonObj.getString("plans"), StagePlanReconBo.StagePlanBo.class);
        if (stageOrder != null && CollectionUtils.isNotEmpty(planBoList)) {
            for (StagePlanReconBo.StagePlanBo stagePlanBo : planBoList) {
                StagePlan updateStagePlan = new StagePlan();
                updateStagePlan.setExtraParam(stagePlanBo.getExtraParams());
                //更新extra_param
                stagePlanService.updatePlanByOrderNoAndStageNo(updateStagePlan, stageOrder.getStageOrderNo(), stagePlanBo.getStageNo());
            }
        }
    }

    @Override
    public void bankDropped(ReconCounts reconCounts, Date orderDate) {

    }

    @Override
    public void summaryRecon(ReconCounts reconCounts, Date orderDate) {

    }

    @Override
    public void saveDif2DB(Map<String, Object> map, Date orderDate) {

    }
}