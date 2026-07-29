package cn.caijiajia.fundcore.service.fundcore.repay.plan;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.feign.loan.LoanClient;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.BatchExecuteService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@Transactional
public class BatchPlanUpdateLoanService {
    @Autowired
    private LoanClient loanClient;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private BatchExecuteService batchExecuteService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private Configs configs;
    @Autowired
    private DataSourceTransactionManager txManager;

    public void batchUpdate(String bank){
        Map <String, List <String>> batchPlanConfig = configs.getBatchPlanConfig();
        List <String> orderNos = batchPlanConfig.get(bank);
        if(CollectionUtils.isEmpty(orderNos)){
            log.warn("跳过当前分期的分期计划");
            return;
        }
        TransactionTemplate transactionTemplate=new TransactionTemplate(txManager);
        String bankThreadLocal = DbKeyThreadlocalStore.getBankThreadLocal();
        Boolean execute = batchExecuteService.execute(orderNos, orderNo -> {
            String saveBank = DbKeyThreadlocalStore.getBankThreadLocal();
            try {
                DbKeyThreadlocalStore.setBankThreadLocal(bankThreadLocal);
                StageOrder stageOrderByStageOrderNo = stageOrderService.getStageOrderByStageOrderNo(orderNo);
                Map <String, String> map = new HashMap <>();
                map.put("uid", stageOrderByStageOrderNo.getUid());
                map.put("orderNo", stageOrderByStageOrderNo.getStageOrderNo());
                map.put("includePlan", "true");
                StageOrdersResp loanOrdersInfo = loanClient.getLoanOrdersInfo(map);
                OrdersInfo ordersInfo = loanOrdersInfo.getOrdersInfoList().get(0);
                List <OrdersInfo.PlanInfo> planInfoList = ordersInfo.getPlanInfoList();
                transactionTemplate.execute(status -> {
                    for (OrdersInfo.PlanInfo planInfo : planInfoList) {
                        StagePlan updateStagePlan = new StagePlan();
                        updateStagePlan.setPrincipal(planInfo.getPrincipal());
                        updateStagePlan.setInterest(planInfo.getFee());
                        updateStagePlan.setTotalAmount(updateStagePlan.getInterest()+updateStagePlan.getPrincipal());
                        updateStagePlan.setUpdatedAt(new Date());
                        stagePlanService.updatePlanByOrderNoAndStageNo(updateStagePlan, stageOrderByStageOrderNo.getStageOrderNo(), planInfo.getStageNo());
                    }
                    return null;
                });
                return true;
            } finally {
                DbKeyThreadlocalStore.setBankThreadLocal(saveBank);
            }
        }, null, orderNos.size());
        if(!execute){
            throw new CjjClientException(1001,"批量还款更新失败 异常信息观察 批量 执行异常:");
        }

    }



}
