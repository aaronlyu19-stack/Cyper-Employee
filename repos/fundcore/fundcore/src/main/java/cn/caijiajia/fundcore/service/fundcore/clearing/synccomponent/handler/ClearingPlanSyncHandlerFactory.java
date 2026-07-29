package cn.caijiajia.fundcore.service.fundcore.clearing.synccomponent.handler;

import cn.caijiajia.fundcore.enums.SyncFileComponentType;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.builder.ClearingRepayReconBuilder;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.builder.CommonRepayReconBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author MJC
 * @create 2021/7/13 
 * @desc 二清获取还款计划 工厂类
 **/
@Slf4j
@Component
public class ClearingPlanSyncHandlerFactory {

    @Autowired
    private List<AbstractClearingPlanSyncHandler> handlerList;

    @Autowired
    private ClearingPlanSyncHandler clearingPlanSyncHandler;


    /**
     * 获取 handler
     * @param syncFileComponentType
     * @return
     */
    public AbstractClearingPlanSyncHandler getBuilder(SyncFileComponentType syncFileComponentType) {

        List<AbstractClearingPlanSyncHandler> planSyncHandlers =
                handlerList.stream().filter(handler -> syncFileComponentType.equals(handler.getComponentType())).collect(Collectors.toList());

        if (CollectionUtils.isEmpty(planSyncHandlers)) {
            return clearingPlanSyncHandler;
        }
        if (planSyncHandlers != null && planSyncHandlers.size() > 1) {
            log.warn("ClearingRepayReconBuilder 有{}个，请剔除多余的Handler",planSyncHandlers.size());
            return clearingPlanSyncHandler;
        }
        return planSyncHandlers.get(0);
    }

    
}
