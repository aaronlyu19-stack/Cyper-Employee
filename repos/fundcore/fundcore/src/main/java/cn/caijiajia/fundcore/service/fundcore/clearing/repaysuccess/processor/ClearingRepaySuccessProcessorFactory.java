package cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.processor;

import cn.caijiajia.fundcore.domain.StageOrder;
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
public class ClearingRepaySuccessProcessorFactory {

    @Autowired
    private List<ClearingRepaySuccessProcessor> processors;

    @Autowired
    private CommonRepaySuccessProcessor commonRepaySuccessProcessor;


    /**
     * 获取 handler
     * @param stageOrder
     * @return
     */
    public ClearingRepaySuccessProcessor getProcessor(StageOrder stageOrder) {

        List<ClearingRepaySuccessProcessor> handlerList =
                processors.stream().filter(v -> v.support(stageOrder)).collect(Collectors.toList());

        if (CollectionUtils.isEmpty(handlerList)) {
            return commonRepaySuccessProcessor;
        }
        if (handlerList != null && handlerList.size() > 1) {
            log.warn("ClearingRepaySuccessBuilder 有{}个，请剔除多余的Handler",handlerList.size());
            return null;
        }
        return handlerList.get(0);
    }

    
}
