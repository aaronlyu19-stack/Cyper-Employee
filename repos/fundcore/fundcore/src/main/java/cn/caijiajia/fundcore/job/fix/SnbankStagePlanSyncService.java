package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.AbstractLimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.CommonOrderQueryService;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author machi
 */
@Service
@Slf4j
public class SnbankStagePlanSyncService extends AbstractLimitQueryService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private CommonOrderQueryService commonOrderQueryService;
    @Resource
    private DistributedLock distributedLock;
    @Autowired
    private StageService stageService;
    @Autowired
    private StagePlanService stagePlanService;

    private static final String PLAN_SYNC_PREFIX = "fundcore:stage:plan:sync:%s";

    //1、更新stage_order 订单号
    //update stage_order set loan_receipt_no = '618432019282788353',hb_status='LENDING',fund_status='LENDING',stage_order_no = 'CH202205131086518'      where stage_order_no = 'CH202204301065423';
    //2、更新trans_log 状态
    //update trans_log set result = 'SUCCESS',name='SNBANK',stage_order_no = 'CH202205131086518' where stage_order_no = 'CH202204301065423'  and trans_type ='LEND';
    //3、stage_plan以及repay_plan表数据插入
    @Transactional(rollbackFor = Exception.class)
    public void updateLocalData(String oldOrderNo, String newOrderNo, String loanNo) {
        try {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(oldOrderNo);
            order.setLoanReceiptNo(loanNo);
            //更新订单表
            updateStageOrder(order, newOrderNo, loanNo);
            //更新trans_log
            updateTransLog(order, newOrderNo);
            //stage_plan同步资方还款计划
            updateStagePlan(order, newOrderNo);
        }catch (Exception e){
            log.warn("苏宁银行超放订单修复失败,{},{}}", oldOrderNo, newOrderNo);
        }

    }

    private void updateStagePlan(StageOrder order, String newOrderNo) {
        RepayPlanStoreResult result = commonOrderQueryService.getRepayPlanStoreResult(order);
        log.info("苏宁银行同步还款计划返回:{}", JSONObject.toJSONString(result));
        LendForm lendForm = LendForm.builder().stageOrderNo(newOrderNo).build();
        lendForm.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
        if (result != null && StatusEnum.SUCCESS == result.getStatus()) {
            String syncKey = String.format(PLAN_SYNC_PREFIX, order.getStageOrderNo());
            boolean isLocked = distributedLock.tryLock(syncKey);
            if (isLocked) {
                try {
                    // 落地还款计划
                    stageService.deleteStagePlansByStageOrderNo(order.getStageOrderNo());
                    List<RepayPlanStoreResult.RepayPlan> plans = result.getPlans();
                    if (!CollectionUtils.isEmpty(plans) && plans.size() == order.getTotalStage()) {
                        // 保存还款计划
                        stagePlanService.batchInsertPlan(plans, lendForm);
                    }
                } finally {
                    distributedLock.unlock(syncKey);
                }
            }
            log.warn("还款计划写入表异常，等待重试,请求参数:{}", JSONObject.toJSONString(lendForm));
        }
    }

    //更新trans_log日志
    private void updateTransLog(StageOrder order, String newOrderNo) {
        TransLog transLog = transLogService.selectTransLogByBizSerial(order.getBizSerial());

        TransLog updateTransLog = new TransLog();
        updateTransLog.setResult(StatusEnum.SUCCESS.name());
        updateTransLog.setStageOrderNo(newOrderNo);
        updateTransLog.setName(DbKeyThreadlocalStore.getBankThreadLocal());
        transLogService.updateTransLogByBizSerial(updateTransLog, transLog.getBizSerial());
    }

    private void updateStageOrder(StageOrder order, String newOrderNo, String loanNo) {
        StageOrder stageOrder = new StageOrder();
        stageOrder.setId(order.getId());
        stageOrder.setStageOrderNo(newOrderNo);
        stageOrder.setLoanReceiptNo(loanNo);
        stageOrder.setHbStatus(StageOrderStatus.LENDING.name());
        stageOrder.setFundStatus(StageOrderStatus.LENDING.name());

        stageOrderService.updateByPrimaryKeySelective(stageOrder);
    }
}

