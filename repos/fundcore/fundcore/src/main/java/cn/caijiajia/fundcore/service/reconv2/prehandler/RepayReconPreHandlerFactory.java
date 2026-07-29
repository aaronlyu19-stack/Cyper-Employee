package cn.caijiajia.fundcore.service.reconv2.prehandler;

import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconLineContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class RepayReconPreHandlerFactory {
    @Autowired
    private List<IRepayReconPreHandler> repayReconJoiners;
    @Autowired
    private BaseRepayReconPreHandler baseRepayReconJoiner;

    public void preHand(StageOrder stageOrder, RepayReconLineContext lineContext, FundCoreRepayReconContext repayReconContext) {
        IRepayReconPreHandler iRepayReconPreHandler = repayReconJoiners.stream()
                .sorted(Comparator.comparingInt(IRepayReconPreHandler::orderBy))
                .filter(handler -> handler.support(stageOrder, lineContext,repayReconContext))
                .findFirst()
                .orElse(baseRepayReconJoiner);
        iRepayReconPreHandler.preHand(stageOrder, lineContext,repayReconContext);
    }

}
