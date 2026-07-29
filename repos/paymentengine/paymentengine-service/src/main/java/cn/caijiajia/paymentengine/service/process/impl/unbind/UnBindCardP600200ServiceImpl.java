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
 * 在贷订单获取并过滤
 * 过滤出属于当前解绑渠道的在贷订单
 * @author: wuqingwu
 * @create: 2024/12/16 11:32
 */
@Slf4j
@Process(BizFlowConstants.UN_BIND_CARD_NODE_P600200)
public class UnBindCardP600200ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private UnBindCardService unBindCardService;

    @Override
    public String getName() {
        return BizFlowConstants.UN_BIND_CARD_NODE_P600200;
    }

    /**
     * 流程处理
     * @param unBindCardContext 上下文对象
     * @return 节点处理结果
     */
    @Override
    public ProcessResult process(UnBindCardContext unBindCardContext) {
        UnBindCardBo unBindCardBo = unBindCardContext.getUnBindCardBo();
        List<UnSettleOrderBo> unSettleOrders = unBindCardService.getUnSettleOrder(unBindCardBo.getUid(), unBindCardBo.getCardChannel());
        //不存在未结清订单，可直接解绑
        if(CollectionUtils.isEmpty(unSettleOrders)){
            unBindCardContext.setHbCode(HBCode.HBCODE_SUCCESS_CODE);
            unBindCardBo.setTransStatus(TransStatus.SUCCESS);
        }
        //赋值未结清订单，后续节点使用
        unBindCardBo.setUnSettleOrders(unSettleOrders);
        return createSuccessProcessResult();
    }
}
