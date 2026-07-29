package cn.caijiajia.fundcore.service.standard.benefit.assembler;

import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.service.standard.bo.NotifyResultBo;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
public class BenefitPlanAmountItemAssemblerFactory {
    @Autowired
    private List<BenefitPlanAmountItemAssembler> batchDeductInfoAssemblers;
    @Autowired
    private BaseBenefitPlanAmountItemAssembler baseBenefitPlanAmountItemAssembler;

    public BenefitPlanAmountItemAssembler findAssembler(RepayResult repayResult) {
        List<BenefitPlanAmountItemAssembler> collect = batchDeductInfoAssemblers.stream()
                .filter(porter -> porter.support(repayResult.getBank())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(collect)) {
            return baseBenefitPlanAmountItemAssembler;
        }
        if (collect.size() > 1) {
            log.warn("获取到多个IBatchDeductInfoAssembler:{}", JSONObject.toJSONString(collect));
            throw new RuntimeException("获取到多个IBatchDeductInfoAssembler");
        }
        return collect.get(0);
    }
}
