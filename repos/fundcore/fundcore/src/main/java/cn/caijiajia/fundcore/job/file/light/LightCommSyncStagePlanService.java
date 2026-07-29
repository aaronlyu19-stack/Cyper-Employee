package cn.caijiajia.fundcore.job.file.light;

import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.LimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.CommonOrderQueryService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class LightCommSyncStagePlanService extends LimitQueryService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private CommonOrderQueryService commonOrderQueryService;

    @Override
    public Integer getCount(Date date) {
        return stageOrderService.countSuccessOrderByDate(date);
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        List<StageOrder> stageOrders = stageOrderService.getSuccessOrderByLimit(date,begin,limit);
        if(CollectionUtils.isEmpty(stageOrders)){
            log.warn("LightCommSyncStagePlanService_stageOrders_is_empty,{},{},{}",date,begin,limit);
            return;
        }
        log.info("LightCommSyncStagePlanService,{},{},{},{}",stageOrders.stream().map(StageOrder::getStageOrderNo).collect(Collectors.toList()),date,begin,limit);
        stageOrders.parallelStream().forEach(stageOrder->{
            DbKeyThreadlocalStore.setBankThreadLocal(stageOrder.getFund());
            commonOrderQueryService.syncBankStageOrderBo(stageOrder);
        });
    }

    /**
     * 根据订单号同步轻资产订单
     * @param stageOrderNo
     */
    public void handleByOrderNo(String stageOrderNo) {
        log.info("lightCommSyncStagePlanService_handleByOrderNo,{}",stageOrderNo);
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        commonOrderQueryService.syncBankStageOrderBo(stageOrder);
    }

    @Override
    public Integer limit() {
        return 1000;
    }

    public void execute(Date date) {
        execute0(date);
    }
}
