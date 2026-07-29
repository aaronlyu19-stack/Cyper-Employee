package cn.caijiajia.fundcore.service.reconv2.prehandler;

import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconLineContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class BaseRepayReconPreHandler extends AbstractRepayReconPreHandler {


    @Override
    public void preHand(StageOrder stageOrder, RepayReconLineContext lineContext, FundCoreRepayReconContext repayReconContext) {
        join(lineContext.getReconBo(), stageOrder,repayReconContext);
    }

    @Override
    public boolean support(StageOrder stageOrder, RepayReconLineContext lineContext,FundCoreRepayReconContext repayReconContext) {
        return false;
    }
}
