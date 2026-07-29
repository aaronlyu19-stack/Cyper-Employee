package cn.caijiajia.fundcore.service.reconv2.joiner;

import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class RepayReconJoinerFactory {
    @Autowired
    private List<IRepayReconJoiner> repayReconJoiners;
    @Autowired
    private BaseRepayReconJoiner baseRepayReconJoiner;

    public IRepayReconJoiner findJoiner(RepayReconBo reconBo, StageOrder stageOrder) {
        return repayReconJoiners.stream()
                .sorted(Comparator.comparingInt(IRepayReconJoiner::orderBy))
                .filter(joiner -> joiner.support(reconBo, stageOrder))
                .findFirst()
                .orElse(baseRepayReconJoiner);
    }
}
