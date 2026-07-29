package cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank;

import cn.caijiajia.feecalculator.common.constant.RechargeBankStrategyEnum;
import cn.caijiajia.feecalculator.common.v3.bo.OrderBo;
import cn.caijiajia.feecalculator.service.Configs;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;

/**
 * <pre>
 *
 * </pre>
 * Created by maxinyu on 2021-04-15.
 */
@Service
public class RepayTrialFactory implements InitializingBean {

    @Autowired
    private List<ComponentsAdjustService> componentsAdjustServices;

    @Autowired
    private List<DeductDistributionService> deductDistributionServices;

    @Autowired
    private List<TrialDeductsService> trialDeductsServices;

    @Autowired
    private List<EnhanceOrderInfoStrategy> enhanceOrderInfoStrategies;

    @Autowired
    private Configs configs;

    //功能模块
    public static final HashMap<String,Object> repayTrialFactoryMap = Maps.newHashMap();
    //回灌资方
    public static final HashMap<RechargeBankStrategyEnum, Object> enchanceBankMap = Maps.newHashMap();

    public static final String COMPONENT_ADJUST = "componentsAdjust";
    public static final String DEDUCT_DISTRIBUTION = "deductDistribution";
    public static final String TRIAL_DEDUDT = "trialDeducts";

    @Override
    public void afterPropertiesSet() throws Exception {
        for (ComponentsAdjustService service : componentsAdjustServices) {
            repayTrialFactoryMap.put(service.getRepayTrialType(),service);
        }

        for (DeductDistributionService service : deductDistributionServices) {
            repayTrialFactoryMap.put(service.getRepayTrialType(),service);
        }

        for (TrialDeductsService service : trialDeductsServices) {
            repayTrialFactoryMap.put(service.getRepayTrialType(),service);
        }

        for (EnhanceOrderInfoStrategy service : enhanceOrderInfoStrategies) {
            enchanceBankMap.put(service.getStrategyNum(),service);
        }
    }

    /**
     * 根据bank获取还款试算类型
     * @param orderBo
     * @return
     */
    private String getRepayTrialType(OrderBo orderBo,String type) {
        if(configs.getRepayRechargeBanksConfig().contains(orderBo.getBank())) {
            return RepayTrialTypeEnum.RETURN_BANK.name().concat("_").concat(type);
        }
        return RepayTrialTypeEnum.INNER_COMPUTE.name().concat("_").concat(type);
    }

    public ComponentsAdjustService getComponentsAdjustMethod(OrderBo orderBo) {
        return (ComponentsAdjustService)repayTrialFactoryMap.get(getRepayTrialType(orderBo,COMPONENT_ADJUST));
    }

    public DeductDistributionService getDeductDistributionMethod(OrderBo orderBo) {
        return (DeductDistributionService)repayTrialFactoryMap.get(getRepayTrialType(orderBo,DEDUCT_DISTRIBUTION));
    }

    public TrialDeductsService getTrialDeductsMethod(OrderBo orderBo) {
        return (TrialDeductsService)repayTrialFactoryMap.get(getRepayTrialType(orderBo,TRIAL_DEDUDT));
    }

    public EnhanceOrderInfoStrategy getEnhanceStrategyService(RechargeBankStrategyEnum strategy) {
        return (EnhanceOrderInfoStrategy)enchanceBankMap.get(strategy);
    }

}
