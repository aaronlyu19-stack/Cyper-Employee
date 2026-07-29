package cn.caijiajia.fundcore.service.reconv2.repay.processor;

import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.service.reconv2.IReconBizSorter;

public interface IRepayPlanProcessor extends IReconBizSorter {

    /**
     * 比对并输出差异
     *
     * @param context fundcore 上下文
     * @return
     */
    void process(FundCoreRepayReconContext context);

    /**
     * 获取对应 核验类
     *
     * @param context
     * @return
     */
    boolean support(FundCoreRepayReconContext context);


}
