package cn.caijiajia.fundcore.service.reconv2.prehandler;

import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.reconv2.checker.ReconChecker;
import cn.caijiajia.fundcore.service.reconv2.joiner.RepayReconJoinerFactory;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconLineContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author MJC
 * @create 2022/9/2
 * @desc 通用 还款对账预处理执行器
 * 2022.12.30 初步设想用于对还款对账 数据相同进行合并处理，
 **/
@Slf4j
public abstract class AbstractRepayReconPreHandler implements IRepayReconPreHandler {

    @Autowired
    protected TransLogService transLogService;

    @Autowired
    protected RepayReconJoinerFactory repayReconJoinerFactory;

    @Autowired
    protected ReconChecker reconChecker;


    public boolean notStageNo(StageOrder stageOrder, RepayReconLineContext lineContext) {
        RepayReconBo reconBo = lineContext.getReconBo();
        if (null == reconBo.getStageNo() || reconBo.getStageNo() == 0) {
            return true;
        }
        return false;
    }

    public void join(RepayReconBo reconBo, StageOrder stageOrder, FundCoreRepayReconContext repayReconContext) {
        repayReconJoinerFactory.findJoiner(reconBo, stageOrder).process(reconBo, stageOrder, repayReconContext);
    }

}
