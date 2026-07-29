package cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.builder;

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
public class ClearingRepayReconBuilderFactory {

    @Autowired
    private List<ClearingRepayReconBuilder> builders;

    @Autowired
    private CommonRepayReconBuilder commonRepayReconBuilder;


    /**
     * 获取 handler
     * @param buildItemBo
     * @return
     */
    public ClearingRepayReconBuilder getBuilder(ClearingRepayReconBuilder.BuildItemBo buildItemBo) {

        List<ClearingRepayReconBuilder> handlerList =
                builders.stream().filter(supports -> supports.supportBuild(buildItemBo)).collect(Collectors.toList());

        if (CollectionUtils.isEmpty(handlerList)) {
            return commonRepayReconBuilder;
        }
        if (handlerList != null && handlerList.size() > 1) {
            log.warn("ClearingRepayReconBuilder 有{}个，请剔除多余的Handler",handlerList.size());
            return commonRepayReconBuilder;
        }
        return handlerList.get(0);
    }

    
}
