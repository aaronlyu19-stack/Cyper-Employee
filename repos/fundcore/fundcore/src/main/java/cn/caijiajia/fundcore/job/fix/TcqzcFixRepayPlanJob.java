package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StageOrderExample;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.mapper.StageOrderMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.CommonOrderQueryService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.curator.shaded.com.google.common.base.Splitter;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Created by huangshimin on 2021-07-21.
 */
@Slf4j
@JobInfo
public class TcqzcFixRepayPlanJob extends FundcoreJobExecutor {


    @Autowired
    private CommonOrderQueryService commonOrderQueryService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderMapper stageOrderMapper;


    @Override
    protected void executeInternal(String externalData) {
        List<StageOrder> stageOrderList;
        if (!externalData.startsWith("20")) {
            List<String> loanNos = Splitter.on(",").splitToList(externalData);
            stageOrderList = loanNos.stream().map(loanNo -> stageOrderService.getStageOrderLoanReceiptNo(loanNo)).collect(Collectors.toList());
        } else {
            List<String> dates = Splitter.on(",").splitToList(externalData);
            List<Date> bizDates = dates.stream().map(dateStr -> DateUtils.stringToDate(dateStr, DateStyle.YYYYMMDD)).collect(Collectors.toList());
            stageOrderList = queryOrderList(bizDates);

        }

        long sucCount = 0;
        Integer count = stageOrderList.size();

        if (CollectionUtils.isNotEmpty(stageOrderList)) {
            sucCount = stageOrderList.stream().map(this::syncRepayPlan).count();
        }

        log.info("{}更新存量分期计划总数:{}, 成功总数:{}", DbKeyThreadlocalStore.getBankThreadLocal(), count, sucCount);

    }

    private Integer syncRepayPlan(StageOrder order) {
        RepayPlanStoreResult repayPlanStoreResult = commonOrderQueryService.getRepayPlanStoreResult(order);
        if (!StatusEnum.SUCCESS.equals(repayPlanStoreResult.getStatus()) || CollectionUtils.isEmpty(repayPlanStoreResult.getPlans())) {
            log.warn("{}查询资方还款计划出错", order.getStageOrderNo());
            return 0;
        }

        List<StagePlan> localPlans = queryLocalPlan(order.getStageOrderNo());
        List<RepayPlanStoreResult.RepayPlan> fundPlans = repayPlanStoreResult.getPlans();
        RepayPlanStoreResult.RepayPlan fundPlan;
        for (StagePlan localPlan : localPlans) {
            Optional<RepayPlanStoreResult.RepayPlan> fundRepayPlan = fundPlans.stream().filter(plan -> plan.getStageNo().equals(localPlan.getStageNo()) && !StagePlanStatusEnum.PAY_OFF.name().equals(localPlan.getHbStatus())).findFirst();
            if (fundRepayPlan.isPresent()) {
                fundPlan = fundRepayPlan.get();
            } else {
                log.warn("本地还款计划与资方还款计划分期错误:{}", order.getStageOrderNo());
                continue;
            }


            StagePlan updatePlan = new StagePlan();
            updatePlan.setId(localPlan.getId());
            updatePlan.setRepayDate(fundPlan.getRepayDate());
            updatePlan.setInterest(fundPlan.getInterest());
            updatePlan.setPrincipal(fundPlan.getPrincipal());
            updatePlan.setTotalAmount(fundPlan.getTotalAmount());
            updatePlan.setFee(fundPlan.getFee());
            updatePlan.setDamageFee(fundPlan.getDamageFee());
            stagePlanService.updateByPrimaryKeySelective(updatePlan);
        }
        return 1;
    }

    private List<StagePlan> queryLocalPlan(String orderNo) {
        return stagePlanService.getStagePlanByStageOrderNo(orderNo);
    }

    private List<StageOrder> queryOrderList(List<Date> bizDates) {
        StageOrderExample example = new StageOrderExample();
        example.createCriteria()
                .andHbStatusIn(Lists.newArrayList(StageOrderStatus.LENDING.name(), StageOrderStatus.PAY_OFF.name()))
                .andBizDateIn(bizDates)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stageOrderMapper.selectByExample(example);

    }
}
