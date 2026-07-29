package cn.caijiajia.fundcore.service.fundcore.batch.fmbank;

import cn.caijiajia.bankgateway.common.req.FindRepayPlanReq;
import cn.caijiajia.bankgateway.common.req.FixRepayPlanReq;
import cn.caijiajia.bankgateway.common.resp.FindRepayPlanResp;
import cn.caijiajia.fundcore.configuration.SnbankConfigs;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.batch.LimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingDataFixService;
import cn.caijiajia.fundcore.service.fundcore.clearing.query.ClearingRepayQueryService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @author liuchenglong
 * @date 2022/08/29/14:30
 */
@Slf4j
@Service
public class FixClearingDataService extends LimitQueryService {

    @Autowired
    private SnbankConfigs snbankConfigs;

    @Autowired
    private ClearingRepayQueryService clearingRepayQueryService;

    @Autowired
    private ClearingDataFixService clearingDataFixService;

    @Autowired
    private StagePlanService stagePlanService;

    public void fixClearingData(@NonNull String bank, @NonNull String stageOrderNo, @NonNull Integer stageNo) {
        FindRepayPlanReq findRepayPlanReq = new FindRepayPlanReq();
        findRepayPlanReq.setBank(bank);
        findRepayPlanReq.setStageOrderNo(stageOrderNo);
        findRepayPlanReq.setStageNo(stageNo);
        FindRepayPlanResp repayPlanResp = clearingRepayQueryService.findRepayPlan(findRepayPlanReq);
        List<FindRepayPlanResp.FindRepayPlanBo> findRepayPlanBoList = repayPlanResp.getFindRepayPlanBoList();
        if (CollectionUtils.isEmpty(findRepayPlanBoList)) {
            log.info("FixClearingDataService findRepayPlan查询失败，bank:{}, stageOrderNo:{}, stageNo:{}", bank, stageOrderNo, stageNo);
            return;
        }
        FindRepayPlanResp.FindRepayPlanBo findRepayPlanBo = findRepayPlanBoList.get(0);
        FixRepayPlanReq fixRepayPlanReq = new FixRepayPlanReq();
        BeanUtils.copyProperties(findRepayPlanBo, fixRepayPlanReq);
        Integer principal = fixRepayPlanReq.getOrigDuePrincipal();
        Integer interest = fixRepayPlanReq.getOrigDueInterest();
        fixRepayPlanReq.setBank(bank);
        fixRepayPlanReq.setStageOrderNo(stageOrderNo);

        // 将应还和实还，按照原始应还修复
        fixRepayPlanReq.setDuePrincipal(principal);
        fixRepayPlanReq.setDueInterest(interest);
        fixRepayPlanReq.setActualRepaidPrincipal(principal);
        fixRepayPlanReq.setActualRepaidInterest(interest);

        clearingDataFixService.fixRepayPlan(fixRepayPlanReq);
    }

    @Override
    public Integer getCount(Date date) {
        return snbankConfigs.getSnbankStagePlanIds().size();
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        List<Integer> stagePlanIds = snbankConfigs.getSnbankStagePlanIds();
        if (org.springframework.util.CollectionUtils.isEmpty(stagePlanIds)) {
            return;
        }
        stagePlanIds.forEach(stagePlanId -> {
            StagePlan stagePlan = stagePlanService.selectByPrimaryKey(stagePlanId);
            fixClearingData(stagePlan.getFund(), stagePlan.getStageOrderNo(), stagePlan.getStageNo());
        });
    }

    @Override
    public Integer limit() {
        return 10000;
    }

    public void execute(Date date) {
        execute0(date);
    }
}
