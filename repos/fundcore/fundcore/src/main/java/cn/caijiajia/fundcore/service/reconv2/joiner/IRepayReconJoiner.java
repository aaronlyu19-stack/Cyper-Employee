package cn.caijiajia.fundcore.service.reconv2.joiner;

import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.reconv2.IReconBizSorter;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;

public interface IRepayReconJoiner extends IReconBizSorter {

    /**
     * 对对账数据进行拼接
     *
     * @return
     */
    void process(RepayReconBo reconBo, StageOrder stageOrder, FundCoreRepayReconContext repayReconContext);

    /**
     * 获取对应 拼接器
     *
     * @return
     */
    boolean support(RepayReconBo reconBo,StageOrder stageOrder);

    /**
     * 排序规则
     * @return
     */
    default int orderBy() {
        return Level.BASIC_LEVEL.getLevel();
    }

}
