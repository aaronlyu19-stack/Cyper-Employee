package cn.caijiajia.fundcore.service.reconv2.repay.processor;

import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class RepayPlanProcessorFactory {
    @Autowired
    private List<IRepayPlanProcessor> repayPlanProcessors;

    public IRepayPlanProcessor findProcessor(FundCoreRepayReconContext context) {
        return repayPlanProcessors.stream()
                .sorted(Comparator.comparingInt(IRepayPlanProcessor::orderBy))
                .filter(porter -> porter.support(context))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("获取不到对应对账文件的processor"));
    }
}
