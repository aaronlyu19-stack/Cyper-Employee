package cn.caijiajia.fundcore.service.reconv2.repay.assembler;

import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.service.reconv2.IReconBizSorter;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;

public interface IRepayPlanAssembler extends IReconBizSorter {

    /**
     * 比对并输出差异
     * @param context fundcore 上下文
     * @param reconBo 对账行
     * @return
     */
    void assemble(FundCoreRepayReconContext context, RepayReconBo reconBo);
    /**
     * 获取对应 核验类
     * @param context
     * @param reconBo
     * @return
     */
    boolean support(FundCoreRepayReconContext context, RepayReconBo reconBo);

}
