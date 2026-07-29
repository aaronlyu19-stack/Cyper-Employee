package cn.caijiajia.fundcore.service.fundcore.clearing.queryplan;

import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCheckHelper;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author MJC
 * @create 2021/7/13
 * @desc 二清获取还款计划 工厂类
 **/
@Slf4j
@Component
public class ClearingFetchRepayPlanFactory {

    @Autowired
    private List<ClearingFetchRepayPlanService> supports;

    @Autowired
    private CommonClearingFetchRepayPlanHandler commonClearingFetchRepayPlanHandler;

    @Autowired
    private FetchLocalRepayPlanHandler fetchLocalRepayPlanHandler;
    @Autowired
    private BenefitFetchRepayPlanHandler benefitFetchRepayPlanHandler;

    @Autowired
    private ClearingCheckHelper clearingCheckHelper;

    /**
     * 获取 handler
     *
     * @param bank
     * @return
     */
    public ClearingFetchRepayPlanService getHandler(String bank, String assetId) {

        if (clearingCheckHelper.ifStandardBenefitBanks(bank)) {
            return benefitFetchRepayPlanHandler;
        }
        List<ClearingFetchRepayPlanService> handlerList =
                supports.stream().sorted(Comparator.comparingInt(ClearingFetchRepayPlanService::handlerOrder)).filter(supports -> supports.supportBanks().contains(bank)).collect(Collectors.toList());

        if (CollectionUtils.isEmpty(handlerList)) {
            if (clearingCheckHelper.ifFetchLocalPlan(bank, assetId)) {
                return fetchLocalRepayPlanHandler;
            }
            return commonClearingFetchRepayPlanHandler;
        }
        log.info("获取执行器,{},{}", handlerList.size(), JSON.toJSONString(handlerList));
        return handlerList.get(0);
    }


}
