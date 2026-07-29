package cn.caijiajia.fundcore.service.reconv2.repushrepaynotify;

import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.service.reconv2.IReconBizSorter;
import cn.caijiajia.fundrecon.bo.reconv2.BaseReconBo;
import cn.caijiajia.fundrecon.bo.reconv2.FileReconContext;
import cn.caijiajia.fundrecon.bo.reconv2.FundReconDifLog;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;

public interface IRePushRepayNotifyHandler extends IReconBizSorter {

    /**
     * 比对并输出差异
     *
     * @param context fundcore 上下文
     * @param reconBo 对账行
     * @return
     */
    void hand(FundCoreRepayReconContext context,RepayReconBo reconBo);

    /**
     * 获取对应 核验类
     *
     * @param context
     * @return
     */
    boolean support(FundCoreRepayReconContext context);


}
