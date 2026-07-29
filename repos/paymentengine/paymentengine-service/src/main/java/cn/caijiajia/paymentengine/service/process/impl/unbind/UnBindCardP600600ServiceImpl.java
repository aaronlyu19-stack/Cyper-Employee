package cn.caijiajia.paymentengine.service.process.impl.unbind;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.domain.bo.card.UnBindCardBo;
import cn.caijiajia.paymentengine.domain.context.UnBindCardContext;
import cn.caijiajia.paymentengine.service.card.unbind.UnBindCardService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 默认卡校验
 *
 * @author: wuqingwu
 * @create: 2024/12/21 11:33
 */
@Slf4j
@Process(BizFlowConstants.UN_BIND_CARD_NODE_P600600)
public class UnBindCardP600600ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private UnBindCardService unBindCardService;

    @Override
    public String getName() {
        return BizFlowConstants.UN_BIND_CARD_NODE_P600600;
    }

    /**
     * 流程处理
     * @param unBindCardContext 上下文对象
     * @return 节点处理结果
     */
    @Override
    public ProcessResult process(UnBindCardContext unBindCardContext) {
        UnBindCardBo unBindCardBo = unBindCardContext.getUnBindCardBo();

        Pair<HBCode, String> checkDefaultPair = unBindCardService.checkDefaultCard(unBindCardBo.getUid(), unBindCardBo.getCardId(), unBindCardBo.getCardChannel(), unBindCardBo.getCheckDefaultCard(), unBindCardBo.getUnSettleOrders());
        if(HBCode.HBCODE_SUCCESS_CODE == checkDefaultPair.getLeft()){
            unBindCardBo.setTransStatus(TransStatus.SUCCESS);
            unBindCardContext.setHbCode(HBCode.HBCODE_SUCCESS_CODE);
            return createSuccessProcessResult();
        }
        unBindCardBo.setTransStatus(TransStatus.FAILURE);
        unBindCardContext.setHbCode(checkDefaultPair.getLeft());
        unBindCardContext.setDesc(String.format(checkDefaultPair.getLeft().getMsg(), checkDefaultPair.getRight()));
        return createSuccessProcessResult();
    }
}
