package cn.caijiajia.fundcore.service.reconv2.prehandler;

import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.reconv2.IReconBizSorter;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconLineContext;

public interface IRepayReconPreHandler extends IReconBizSorter {

    /**
     * 对对账数据进行预处理
     *
     * @return
     */
    void preHand(StageOrder stageOrder, RepayReconLineContext lineContext, FundCoreRepayReconContext repayReconContext);
    /**
     * 获取对应 拼接器
     *
     * @return
     */
    boolean support(StageOrder stageOrder, RepayReconLineContext lineContext, FundCoreRepayReconContext repayReconContext);

    /**
     * 排序规则
     * @return
     */
    default int orderBy() {
        return Level.BASIC_LEVEL.getLevel();
    }

}
