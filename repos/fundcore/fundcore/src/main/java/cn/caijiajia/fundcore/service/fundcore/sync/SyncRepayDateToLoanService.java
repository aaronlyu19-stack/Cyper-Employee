package cn.caijiajia.fundcore.service.fundcore.sync;

import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.service.fundcore.batch.AbstractLimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@Slf4j
@Component
public class SyncRepayDateToLoanService extends AbstractLimitQueryService {

    @Autowired
    private BankDockingProducer bankDockingProducer;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StagePlanService stagePlanService;

    public void syncRepayDateToLoanByDate(Date date) {
        log.info("开始同步当前日期：{}", DateUtils.dateToString(date, DateStyle.YYYY_MM_DD));
        execute0(date);
    }

    @Override
    public Integer getCount(Date date) {
        return stageOrderService.countSuccessOrderByDate(date);
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        List<StageOrder> stageOrders = stageOrderService.getSuccessOrderByLimit(date, begin, limit);
        stageOrders.stream().forEach(order -> syncRepayDateToLoanByOrder(order));
    }

    public void syncRepayDateToLoanByOrderNo(String stageOrderNo) {
        try {
            log.info("开始同步订单：{}", stageOrderNo);
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
            syncRepayDateToLoanByOrder(stageOrder);
        } catch (Exception ex) {
            log.warn("当前订单：{}, 同步还款日信息异常", stageOrderNo, ex);
        }
    }

    private void syncRepayDateToLoanByOrder(StageOrder stageOrder) {
        try {
            if (stageOrder != null) {
                List<StagePlan> stagePlanList = stagePlanService.getStagePlanByStageOrderNo(stageOrder.getStageOrderNo());
                if (CollectionUtils.isNotEmpty(stagePlanList)) {
                    sendBankRepayDateMsg(stageOrder, buildBankStagePlanBoList(stagePlanList));
                }
            }
        } catch (Exception ex) {
            log.warn("当前订单：{}, 同步还款日信息异常", JSONObject.toJSONString(stageOrder), ex);
        }
    }

    private List<BankStagePlanBo> buildBankStagePlanBoList(List<StagePlan> stagePlanList) {
        List<BankStagePlanBo> bankStagePlanBoList = Lists.newArrayList();
        for (StagePlan stagePlan : stagePlanList) {
            bankStagePlanBoList.add(BankStagePlanBo.builder()
                    .stageNo(stagePlan.getStageNo())
                    .stageOrderNo(stagePlan.getStageOrderNo())
                    .repayDate(stagePlan.getRepayDate())
                    .build());
        }
        return bankStagePlanBoList;
    }

    private void sendBankRepayDateMsg(StageOrder stageOrder, List<BankStagePlanBo> bankStagePlanBoList) {
        BankStageOrderBo bankStageOrderBo = BankStageOrderBo.builder()
                .orderNo(stageOrder.getStageOrderNo())
                .uid(stageOrder.getUid())
                .bank(DbKeyThreadlocalStore.getBankThreadLocal())
                .stagePlans(bankStagePlanBoList)
                .build();
        log.info("repayDateMsg内容为：{}", bankStageOrderBo);
        bankDockingProducer.sendBankRepayDateMsg(bankStageOrderBo);
    }
}
