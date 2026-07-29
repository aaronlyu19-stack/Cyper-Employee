package cn.caijiajia.fundcore.service.reconv2.repay.assembler;

import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class RepayPlanAssemblerFactory {
    @Autowired
    private List<IRepayPlanAssembler> repayPlanAssemblers;

    public IRepayPlanAssembler findAssembler(FundCoreRepayReconContext context, RepayReconBo reconBo) {
        return repayPlanAssemblers.stream()
                .sorted(Comparator.comparingInt(IRepayPlanAssembler::orderBy))
                .filter(porter -> porter.support(context,reconBo))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("获取不到对应对账文件的verifier"));
    }
}
