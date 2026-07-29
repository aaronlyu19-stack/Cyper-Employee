package cn.caijiajia.fundcore.service.fixrepayplan;

import cn.caijiajia.fundcore.bo.clearing.FixRepayPlanContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RepayPlanFixerFactory {
    @Autowired
    private List<IRepayPlanFixer> repayPlanFixers;


    public IRepayPlanFixer findFixer(FixRepayPlanContext context) {
        return repayPlanFixers.stream()
                .filter(fixer -> fixer.support(context))
                .findFirst()
                .orElse(null);
    }
}
