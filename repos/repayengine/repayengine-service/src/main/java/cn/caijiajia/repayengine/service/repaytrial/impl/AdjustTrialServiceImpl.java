package cn.caijiajia.repayengine.service.repaytrial.impl;

import cn.caijiajia.feecalculator.common.bo.AdjustPlanBo;
import cn.caijiajia.feecalculator.common.bo.AdjustTrialOrderBo;
import cn.caijiajia.feecalculator.common.constant.AdjustTypeEnum;
import cn.caijiajia.feecalculator.common.req.adjust.order.AdjustTrialReq;
import cn.caijiajia.feecalculator.common.resp.adjust.order.AdjustOrderCalculateResp;
import cn.caijiajia.feecalculator.common.resp.adjust.order.AdjustTrialResp;
import cn.caijiajia.feecalculator.common.resp.adjust.order.PlanInfo;
import cn.caijiajia.feecalculator.rpc.feign.AdjustOrderFeignClient;
import cn.caijiajia.loan.common.req.order.AccountAdjustOrderReq;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.service.repaytrial.IAdjustTrialService;
import cn.caijiajia.repayengine.service.repaytrial.util.RepayTrialResultBuilder;
import cn.caijiajia.tradecommon.tradeutil.ConvertUtils;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/5/14
 */
@Service
public class AdjustTrialServiceImpl implements IAdjustTrialService {

    @Autowired
    private AdjustOrderFeignClient adjustOrderFeignClient;

    @Autowired
    private LoanClient loanClient;

    @Autowired
    private ModelMapper modelMapper;


    @Override
    public AdjustTrialResp adjustTrial(String orderNo, List<StagePlanRepayComponent> loanPlanList, List<StagePlanRepayComponent> dockingPlanList) {

        List<AdjustPlanBo> loanAdjustPlanBoList = loanPlanList.stream().map(RepayTrialResultBuilder::buildAdjustPlanBo).collect(Collectors.toList());
        List<AdjustPlanBo> dockingAdjustPlanBoList = dockingPlanList.stream().map(RepayTrialResultBuilder::buildAdjustPlanBo).collect(Collectors.toList());
        AdjustTrialOrderBo adjustTrialOrderBo = new AdjustTrialOrderBo();
        adjustTrialOrderBo.setOrderNo(orderNo);
        adjustTrialOrderBo.setAdjustTypeEnum(AdjustTypeEnum.BY_FINAL_PLAN);
        adjustTrialOrderBo.setOriginalPlan(loanAdjustPlanBoList);
        adjustTrialOrderBo.setFinalPlan(dockingAdjustPlanBoList);

        AdjustTrialReq req = new AdjustTrialReq();
        req.setAdjustTrialOrderBos(Lists.newArrayList(adjustTrialOrderBo));
        return adjustOrderFeignClient.adjustTrial(req);
    }

    @Override
    public void loanAdjust(AdjustTrialResp adjustTrialResp) {
        if (CollectionUtils.isEmpty(adjustTrialResp.getAdjustOrderResps())) {
            return;
        }

        for (AdjustOrderCalculateResp adjustOrderResp : adjustTrialResp.getAdjustOrderResps()) {
            if (BooleanUtils.isTrue(adjustOrderResp.getNeedAdjust())) {
                doAdjust(adjustOrderResp);
            }
        }
    }

    private void doAdjust(AdjustOrderCalculateResp adjustOrderResp) {
        AccountAdjustOrderReq adjustOrderReq = new AccountAdjustOrderReq();
        adjustOrderReq.setAdjustSerial(IDUtils.genUUID());
        adjustOrderReq.setOrderNo(adjustOrderResp.getOrderNo());
        adjustOrderReq.setPlanList(Lists.newArrayList());
        for (PlanInfo planInfo : adjustOrderResp.getPlanInfos()) {
            AccountAdjustOrderReq.AdjustPlan adjustPlan = new AccountAdjustOrderReq.AdjustPlan();
            adjustPlan.setStagePlanNo(planInfo.getStagePlanNo());
            adjustPlan.setAdjustDetails(ConvertUtils.convertByMapper(planInfo.getAdjustComponentDetails(), AccountAdjustOrderReq.AdjustDetail.class, modelMapper));
            adjustOrderReq.getPlanList().add(adjustPlan);
        }
        loanClient.adjustStagePlan(adjustOrderReq);
    }
}
