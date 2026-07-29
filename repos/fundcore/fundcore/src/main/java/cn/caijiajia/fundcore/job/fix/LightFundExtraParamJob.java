package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StageOrderExample;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.mapper.StageOrderMapper;
import cn.caijiajia.fundcore.mapper.SubStagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.CommonOrderQueryService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static cn.caijiajia.fundcore.constant.SplitAmountConstant.*;

/**
 * Created by huangshimin on 2021-03-05.
 */
@Slf4j
@JobInfo
public class LightFundExtraParamJob extends FundcoreJobExecutor {

    @Autowired
    private CommonOrderQueryService commonOrderQueryService;
    @Autowired
    private StageOrderMapper stageOrderMapper;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private SubStagePlanMapper subStagePlanMapper;


    @Override
    protected void executeInternal(String requestData) {
        String[] split = requestData.split(",");
        int sucCount = 0;
        int count;
        List<String> orderNos;
        if (requestData.contains("true")) {
            List<StagePlan> stagePlans = this.subStagePlanMapper.selectByStatusAndExtraParam(split[0], DbKeyThreadlocalStore.getBankThreadLocal());
            count = stagePlans.size();
            orderNos = Lists.transform(stagePlans, StagePlan::getStageOrderNo);
            if (CollectionUtils.isNotEmpty(stagePlans)) {
                for (StagePlan plan : stagePlans) {
                    StageOrder order = stageOrderService.getStageOrderByStageOrderNo(plan.getStageOrderNo());
                    if (executePlan(order) > 0) {
                        sucCount++;
                    }
                }
            }
        } else {
            // 依次是状态、开始id，结束id
            List<StageOrder> stageOrderList = queryStageOrderList(split[0], Integer.valueOf(split[1]), Integer.valueOf(split[2]));
            count = stageOrderList.size();
            orderNos = Lists.transform(stageOrderList, StageOrder::getStageOrderNo);
            for (StageOrder order : stageOrderList) {
                sucCount += executePlan(order);
            }
        }

        log.info("{}更新存量分期计划总数:{}, 成功总数:{}, 订单号:{}", DbKeyThreadlocalStore.getBankThreadLocal(), count, sucCount, orderNos);

    }

    private int executePlan(StageOrder order) {
        RepayPlanStoreResult repayPlanStoreResult = null;
        try {
            repayPlanStoreResult = commonOrderQueryService.getRepayPlanStoreResult(order);
        } catch (Exception e) {
            log.info("{}查询资方还款计划异常", order.getStageOrderNo(), e);
            return 0;
        }
        if (!StatusEnum.SUCCESS.equals(repayPlanStoreResult.getStatus()) || CollectionUtils.isEmpty(repayPlanStoreResult.getPlans())) {
            log.warn("{}查询资方还款计划出错", order.getStageOrderNo());
            return 0;
        }

        List<StagePlan> localPlans = queryLocalPlan(order.getStageOrderNo());
        List<RepayPlanStoreResult.RepayPlan> fundPlans = repayPlanStoreResult.getPlans();
        RepayPlanStoreResult.RepayPlan fundPlan;
        for (StagePlan localPlan : localPlans) {
            Optional<RepayPlanStoreResult.RepayPlan> fundRepayPlan = fundPlans.stream().filter(plan -> plan.getStageNo().equals(localPlan.getStageNo())).findFirst();
            if (fundRepayPlan.isPresent()) {
                fundPlan = fundRepayPlan.get();
            } else {
                log.warn("本地还款计划与资方还款计划分期错误:{}", order.getStageOrderNo());
                continue;
            }
            StagePlan updatePlan = new StagePlan();
            String extraParam = localPlan.getExtraParam();
            BankStagePlanBo bankStagePlanBo = new BankStagePlanBo();
            if (StringUtils.isNotBlank(extraParam) && extraParam.startsWith("20")) {
                bankStagePlanBo.setRepayDateChangeLog(extraParam);
            }
            JSONObject fundExtParam = fundPlan.getExtParam();
            bankStagePlanBo.setPrincipal(fundExtParam.containsKey(REAL_PAY_PRINCIPAL) ? fundExtParam.getInteger(REAL_PAY_PRINCIPAL) : 0);
            bankStagePlanBo.setInterest(fundExtParam.containsKey(REAL_PAY_INTEREST) ? fundExtParam.getInteger(REAL_PAY_INTEREST) : 0);
            bankStagePlanBo.setShdPayPenalty(fundExtParam.containsKey(SHD_PAY_PENALTY) ? fundExtParam.getInteger(SHD_PAY_PENALTY) : 0);
            bankStagePlanBo.setRealPayPenalty(fundExtParam.containsKey(REAL_PAY_PENALTY) ? fundExtParam.getInteger(REAL_PAY_PENALTY) : 0);
            bankStagePlanBo.setRealPayProcedureFee(fundExtParam.containsKey(REAL_PAY_PROCEDURE_FEE) ? fundExtParam.getInteger(REAL_PAY_PROCEDURE_FEE) : 0);
            bankStagePlanBo.setShdPayProcedureFee(fundExtParam.containsKey(SHD_PAY_PROCEDURE_FEE) ? fundExtParam.getInteger(SHD_PAY_PROCEDURE_FEE) : 0);
            if (BankPlanStatusEnum.PAY_OFF.equals(fundPlan.getCurrentStatus())) {
                updatePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
                updatePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
                if (localPlan.getHbRepaidTime() == null) {
                    updatePlan.setHbRepaidTime(fundPlan.getRepaySuccessDate());
                }
                updatePlan.setFundRepaidTime(fundPlan.getRepaySuccessDate());
                updatePlan.setActualAmount(fundPlan.getPaidAmount());
                if (localPlan.getStageNo().equals(localPlan.getTotalStage()) && repayPlanStoreResult.getSettleUp() != null && repayPlanStoreResult.getSettleUp()) {
                    StageOrder updateOrder = new StageOrder();
                    updateOrder.setId(order.getId());
                    updateOrder.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
                    updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
                    updateOrder.setFundRepayTime(fundPlan.getRepaySuccessDate());
                    stageOrderService.updateByPrimaryKeySelective(updateOrder);
                }
            }
            int exceedDays = 0;
            if (BankPlanStatusEnum.OVERDUE.equals(fundPlan.getCurrentStatus())) {
                exceedDays = (int) (DateUtils.betweenDays(new Date(), localPlan.getRepayDate()));
            }
            bankStagePlanBo.setExceedDays(exceedDays);
            updatePlan.setId(localPlan.getId());
            updatePlan.setExtraParam(JSONObject.toJSONString(bankStagePlanBo));
            // 证明同步成功
            updatePlan.setFundRepayRequestId(StatusEnum.SUCCESS.name());
            stagePlanService.updateByPrimaryKeySelective(updatePlan);
        }
        return 1;
    }

    private List<StageOrder> queryStageOrderList(String status, Integer start, Integer end) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        stageOrderExample.createCriteria().andFundStatusEqualTo(status).andIdBetween(start, end)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stageOrderMapper.selectByExample(stageOrderExample);
    }

    private List<StagePlan> queryLocalPlan(String orderNo) {
        return stagePlanService.listStagePlanByOrderNo(orderNo);
    }
}
