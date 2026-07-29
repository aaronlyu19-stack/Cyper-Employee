package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StageOrderExample;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.mapper.StageOrderMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.AbstractLimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.CommonOrderQueryService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * @author machi
 */
@Service
@Slf4j
public class FenqileStagePlanService extends AbstractLimitQueryService {

    @Autowired
    private StageOrderMapper stageOrderMapper;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private CommonOrderQueryService commonOrderQueryService;

    @Override
    public Integer getCount(Date date) {
        StageOrderExample example = new StageOrderExample();
        example.createCriteria()
                .andHbStatusIn(Lists.newArrayList(StageOrderStatus.LENDING.name(), StageOrderStatus.PAY_OFF.name()))
                .andBizDateEqualTo(date)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stageOrderMapper.countByExample(example);
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        StageOrderExample example = new StageOrderExample();
        example.createCriteria()
                .andHbStatusIn(Lists.newArrayList(StageOrderStatus.LENDING.name(), StageOrderStatus.PAY_OFF.name()))
                .andBizDateEqualTo(date)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        example.setOrderByClause(("id limit " + begin + "," + limit));
        List<StageOrder> stageOrderList = stageOrderMapper.selectByExample(example);

        if (CollectionUtils.isNotEmpty(stageOrderList)){
            long count = stageOrderList.stream().map(this::syncRepayPlan).count();
            log.info("分期乐更新存量分期计划成功总数:{}",  count);
        }
    }

    protected Integer syncRepayPlan(StageOrder order) {
        try {
            RepayPlanStoreResult repayPlanStoreResult = commonOrderQueryService.getRepayPlanStoreResult(order);
            if (!StatusEnum.SUCCESS.equals(repayPlanStoreResult.getStatus()) || CollectionUtils.isEmpty(repayPlanStoreResult.getPlans())) {
                log.warn("{}查询资方还款计划出错", order.getStageOrderNo());
                return 0;
            }

            //本地还款计划
            List<StagePlan> localPlans = queryLocalPlan(order.getStageOrderNo());
            //资方还款计划
            List<RepayPlanStoreResult.RepayPlan> fundPlans = repayPlanStoreResult.getPlans();
            RepayPlanStoreResult.RepayPlan fundPlan;
            for (StagePlan localPlan : localPlans) {
                Optional<RepayPlanStoreResult.RepayPlan> fundRepayPlan = fundPlans.stream().filter(plan -> plan.getStageNo().equals(localPlan.getStageNo())).findFirst();
                if (fundRepayPlan.isPresent() && fundRepayPlan.get().getCurrentStatus().name().equals(StageOrderStatus.PAY_OFF.name())
                        && fundRepayPlan.get().getRepaySuccessDate()!=null) {
                    fundPlan = fundRepayPlan.get();
                } else {
                    continue;
                }

                StagePlan updatePlan = new StagePlan();
                updatePlan.setId(localPlan.getId());
                //更新资方还款时间，换呗还款时间（和资方还款时间同步）
                updatePlan.setFundRepaidTime(fundPlan.getRepaySuccessDate());
                updatePlan.setHbRepaidTime(updatePlan.getFundRepaidTime());
                stagePlanService.updateByPrimaryKeySelective(updatePlan);
            }
            return 1;
        }catch (Exception e){
            log.warn("{}查询资方还款计划出错", order.getStageOrderNo());
            return 0;
        }

    }

    private List<StagePlan> queryLocalPlan(String orderNo) {
        return stagePlanService.getStagePlanByStageOrderNo(orderNo);
    }

    public List<StageOrder> queryOrderListByOrderNos(List<String> orderNos) {
        return stageOrderService.queryOrders(orderNos);
    }

    @Override
    public Integer limit() {
        return 1000;
    }

    public void execute(Date date) {
        execute0(date);
    }
}
