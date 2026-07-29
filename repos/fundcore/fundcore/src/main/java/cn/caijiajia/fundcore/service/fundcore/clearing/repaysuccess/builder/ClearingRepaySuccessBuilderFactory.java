package cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder;

import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCheckHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder.scene.StandardBenefitRepaySuccessBuilder;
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
public class ClearingRepaySuccessBuilderFactory {

    @Autowired
    private List<ClearingRepaySuccessBuilder> builders;

    @Autowired
    private CommonRepaySuccessBuilder commonRepaySuccessBuilder;

    @Autowired
    private ClearingCheckHelper clearingCheckHelper;
    @Autowired
    private StandardBenefitRepaySuccessBuilder standardBenefitRepaySuccessBuilder;


    /**
     * 获取 handler
     * @param stageOrder
     * @return
     */
    public ClearingRepaySuccessBuilder getBuilder(StageOrder stageOrder) {
        if (clearingCheckHelper.ifStandardBenefitBanks(stageOrder.getFund())) {
            return standardBenefitRepaySuccessBuilder;
        }
        List<ClearingRepaySuccessBuilder> handlerList =
                builders.stream().filter(supports -> supports.supportBuild(stageOrder)).collect(Collectors.toList());

        if (CollectionUtils.isEmpty(handlerList)) {
            return commonRepaySuccessBuilder;
        }
        if (handlerList != null && handlerList.size() > 1) {
            log.warn("ClearingRepaySuccessBuilder 有{}个，请剔除多余的Handler",handlerList.size());
            return null;
        }
        return handlerList.get(0);
    }

    
}
