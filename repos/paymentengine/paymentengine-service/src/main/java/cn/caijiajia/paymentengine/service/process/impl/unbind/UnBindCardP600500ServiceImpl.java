package cn.caijiajia.paymentengine.service.process.impl.unbind;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.domain.bo.card.UnBindCardBo;
import cn.caijiajia.paymentengine.domain.context.UnBindCardContext;
import cn.caijiajia.paymentengine.service.card.unbind.UnBindCardService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 数禾支持的18家银行唯一校验
 *
 * @author: wuqingwu
 * @create: 2024/12/16 11:36
 */
@Slf4j
@Process(BizFlowConstants.UN_BIND_CARD_NODE_P600500)
public class UnBindCardP600500ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private UnBindCardService unBindCardService;

    @Override
    public String getName() {
        return BizFlowConstants.UN_BIND_CARD_NODE_P600500;
    }


    /**
     * 流程处理
     * @param unBindCardContext 上下文对象
     * @return 节点处理结果
     */
    @Override
    public ProcessResult process(UnBindCardContext unBindCardContext) {
        UnBindCardBo unBindCardBo = unBindCardContext.getUnBindCardBo();
        boolean onlyBank = unBindCardService.checkOnlyBank(unBindCardBo.getUid(), unBindCardBo.getCardId(),
                Function.BALANCE_TRANSFER == unBindCardBo.getCardChannel() ? CommonConst.HB : unBindCardBo.getCardChannel().name());
        if(BooleanUtils.isTrue(onlyBank)){
            unBindCardBo.setTransStatus(TransStatus.FAILURE);
            unBindCardContext.setHbCode(HBCode.UN_BIND_ONLY_CARD_ERROR);
            unBindCardContext.setDesc(HBCode.UN_BIND_ONLY_CARD_ERROR.getMsg());
        }
        return createSuccessProcessResult();
    }
}
