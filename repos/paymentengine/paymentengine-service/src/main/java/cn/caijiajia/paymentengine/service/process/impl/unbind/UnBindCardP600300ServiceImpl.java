package cn.caijiajia.paymentengine.service.process.impl.unbind;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.domain.bo.card.UnBindCardBo;
import cn.caijiajia.paymentengine.domain.bo.card.UnSettleOrderBo;
import cn.caijiajia.paymentengine.domain.context.UnBindCardContext;
import cn.caijiajia.paymentengine.service.card.unbind.UnBindCardService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * 已下线轻资产和分润资方在贷订单过滤
 *
 * @author: wuqingwu
 * @create: 2024/12/16 11:34
 */
@Slf4j
@Process(BizFlowConstants.UN_BIND_CARD_NODE_P600300)
public class UnBindCardP600300ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private UnBindCardService unBindCardService;

    @Override
    public String getName() {
        return BizFlowConstants.UN_BIND_CARD_NODE_P600300;
    }

    /**
     * 流程处理
     * @param unBindCardContext 上下文对象
     * @return 节点处理结果
     */
    @Override
    public ProcessResult process(UnBindCardContext unBindCardContext) {
        UnBindCardBo unBindCardBo = unBindCardContext.getUnBindCardBo();
        if(unBindCardBo.getTransStatus().isFinishedStatus()){
            return createSuccessProcessResult();
        }

        List<UnSettleOrderBo> unSettleOrders = unBindCardService.filterNeedCheckOrder(unBindCardBo.getUnSettleOrders());
        if(CollectionUtils.isEmpty(unSettleOrders)){
            unBindCardContext.setHbCode(HBCode.HBCODE_SUCCESS_CODE);
            unBindCardBo.setTransStatus(TransStatus.SUCCESS);
        }
        unBindCardBo.setUnSettleOrders(unSettleOrders);
        return createSuccessProcessResult();
    }
}
