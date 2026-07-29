package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.fundgw.AssetInfoThreadLocal;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Author wangjingyuan
 * @Date 2020/12/3 5:52 下午
 * @Version 1.0
 **/
public abstract class RepayAutoNameProcess extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private StageOrderService stageOrderService;

    /**
     * 配置内容
     *
     * @param context
     * @param repayTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> context, RepayTransBo repayTransBo) {
        try {
            String orderNo = repayTransBo.getOrderNo();
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);
            AssetInfoThreadLocal.setAssetIdThreadLocal(stageOrder.getAssetId());
            return doProcessInternal(context, repayTransBo);
        } finally {
            AssetInfoThreadLocal.clearAssetIdThreadLocal();
        }
    }

    /**
     * 内部业务逻辑
     *
     * @param context
     * @param repayTransBo
     * @return
     */
    protected abstract ProcessResult doProcessInternal(ProcessContext<RepayTransBo> context, RepayTransBo repayTransBo);

}
