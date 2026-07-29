package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.mapper.StageOrderMapper;
import cn.caijiajia.fundcore.service.fundcore.batch.AbstractLimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.CommonOrderQueryService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * @author machi
 */
@Service
@Slf4j
public class FenqileStagePlanSyncService extends AbstractLimitQueryService {

    @Autowired
    private StageService stageService;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private StageOrderMapper stageOrderMapper;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private CommonOrderQueryService commonOrderQueryService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    private static final String PLAN_SYNC_PREFIX = "fundcore:stage:plan:sync:%s";

    @Override
    public Integer getCount(Date date) {
        return stageOrderMapper.selectOrderStatusByDateAndStatus(date).size();
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        List<StageOrder> stageOrderList = stageOrderMapper.selectOrderStatusByDateAndStatus(date);
        if (CollectionUtils.isNotEmpty(stageOrderList)){
            long count = stageOrderList.stream().map(this::buildBankStageOrderBo).count();
            log.info("分期乐更新存量分期计划成功总数:{}",  count);
        }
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

    @Transactional(rollbackFor = Exception.class)
    public Integer buildBankStageOrderBo(StageOrder order) {
        try {
            //1.资方订单状态查询
            QuotaHandleResult result = queryOrderStatus(order);
            if (result == null || result.getStatus().name() != StatusEnum.SUCCESS.name()){
                log.warn("分期乐查询资方订单状态异常，订单号 = {}",order.getStageOrderNo());
                return 0;
            }
            //资方订单成功，更新订单表状态
            if (result.getStatus() == StatusEnum.SUCCESS){
                order.setLoanReceiptNo(result.getLoanNo());
                order.setFundStatus(StagePlanStatusEnum.LENDING.name());
                order.setHbStatus(StagePlanStatusEnum.LENDING.name());
                order.setUpdatedAt(new Date());
                stageOrderService.updateByPrimaryKeySelective(order);
            }
            //2.调用还款计划查询接口
            RepayPlanStoreResult planStoreResult = commonOrderQueryService.getRepayPlanStoreResult(order);
            String syncKey = String.format(PLAN_SYNC_PREFIX, order.getStageOrderNo());
            boolean isLocked = distributedLock.tryLock(syncKey);
            if (isLocked) {
                try {
                    //资方订单结清，更新订单状态为结清
                    if (planStoreResult.getSettleUp()){
                        order.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
                        order.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
                        order.setSettleUpAt(planStoreResult.getPlans().get(planStoreResult.getPlans().size()-1).getRepaySuccessDate());
                        stageOrderService.updateByPrimaryKeySelective(order);
                    }
                    // 先删除，再插入
                    stageService.deleteStagePlansByStageOrderNo(order.getStageOrderNo());
                    List<RepayPlanStoreResult.RepayPlan> plans = planStoreResult.getPlans();
                    if (!CollectionUtils.isEmpty(plans) && plans.size() == order.getTotalStage()) {
                        List<StagePlan> stagePlans = buildStagePlans(plans, order.getStageOrderNo());
                        stageService.batchInsertStagePlan(stagePlans);
                    }
                } finally {
                    distributedLock.unlock(syncKey);
                }
            }
            return 1;
        }catch (Exception e){
            log.warn("分期乐还款计划更新异常，订单号 = {}" ,order.getStageOrderNo());
            e.printStackTrace();
            return 0;
        }
    }

    private QuotaHandleResult queryOrderStatus(StageOrder order) {
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(order.getUid()).bank(order.getFund())
                .assetId(order.getAssetId()).build());
        if (creditInfo == null) {
            return null;
        }
        Map<String,Object> param = new HashMap<>();
        param.put("bankAccountNo",creditInfo.getBankAccountNo());
        param.put("lendForm", JSONObject.toJSON(LendForm.builder().stageOrderNo(order.getStageOrderNo()).build()));
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("LendQuotaProcess",Boolean.TRUE);
        param.put("dataJson",jsonObject);
        return fundGatewayAdaptor.sendMsg(order.getFund(), TransCodeEnum.LEND_QUERY, JSONObject.toJSONString(param), QuotaHandleResult.class);
    }

    public List<StagePlan> buildStagePlans(List<RepayPlanStoreResult.RepayPlan> repayPlanList, String stageOrderNo) {
        StageOrder stageOrder = stageService.queryStageOrderByStageOrderNo(stageOrderNo);
        List<StagePlan> stagePlanList = Lists.newArrayList();
        for (RepayPlanStoreResult.RepayPlan repayPlan : repayPlanList) {
            if (repayPlan == null) {
                continue;
            }
            StagePlan stagePlan = new StagePlan();
            // 订单编号
            stagePlan.setStageOrderNo(stageOrderNo);
            // 还款计划编号
            stagePlan.setStagePlanNo(genStagePlanNo(stageOrder, repayPlan));
            // 订单ID
            stagePlan.setOrderId(stageOrder.getId());
            // 本期
            stagePlan.setStageNo(repayPlan.getStageNo());
            //总期数
            stagePlan.setTotalStage(stageOrder.getTotalStage());
            //还款日期
            stagePlan.setRepayDate(repayPlan.getRepayDate());
            // 本金
            stagePlan.setPrincipal(repayPlan.getPrincipal());
            // 利息
            stagePlan.setInterest(repayPlan.getInterest());
            // 还款总金额
            stagePlan.setTotalAmount(repayPlan.getTotalAmount());
            //手续费
            stagePlan.setFee(repayPlan.getFee());
            // 罚息
            stagePlan.setDamageFee(repayPlan.getDamageFee());
            //资金方
            stagePlan.setFund(stageOrder.getFund());
            String status = repayPlan.getCurrentStatus().name().equalsIgnoreCase("OVERDUE")  ? "LENDING" : repayPlan.getCurrentStatus().name();
            // 还呗还款状态
            stagePlan.setHbStatus(status);
            // 资方还款状态
            stagePlan.setFundStatus(status);
            // 资方借据号
            stagePlan.setLoanReceiptNo(stageOrder.getLoanReceiptNo());
            stagePlan.setBizSerial(stageOrder.getBizSerial());
            stagePlan.setTransSerial(stageOrder.getTransSerial());
            stagePlan.setReconState(ReconResultStatus.UNRECON.toString());
            stagePlan.setFundRepayRequestId(repayPlan.getRepayId());
            //资产编号
            stagePlan.setAssetId(stageOrder.getAssetId());
            if (repayPlan.getCurrentStatus().name().equals(StageOrderStatus.PAY_OFF.name())
                    && repayPlan.getRepaySuccessDate()!=null){
                stagePlan.setHbRepaidTime(repayPlan.getRepaySuccessDate());
                stagePlan.setFundRepaidTime(repayPlan.getRepaySuccessDate());
            }

            //对于金额组成成分多的全都放这个字段里
            if (CollectionUtils.isNotEmpty(repayPlan.getComponents()) || CollectionUtils.isNotEmpty(repayPlan.getRealComponents())) {
                stagePlan.setExtraParam(JSON.toJSONString(RepayPlanStoreResult.RepayPlan.builder()
                        .components(repayPlan.getComponents())
                        .realComponents(repayPlan.getRealComponents())
                        .build()));
            }
            stagePlanList.add(stagePlan);
        }
        return stagePlanList;
    }

    private String genStagePlanNo(StageOrder stageOrder, RepayPlanStoreResult.RepayPlan repayPlan) {
        return new StringBuilder(stageOrder.getStageOrderNo())
                .append(String.format("%02d", stageOrder.getTotalStage()))
                .append(String.format("%02d", repayPlan.getStageNo() - 1))
                .toString();
    }
}

