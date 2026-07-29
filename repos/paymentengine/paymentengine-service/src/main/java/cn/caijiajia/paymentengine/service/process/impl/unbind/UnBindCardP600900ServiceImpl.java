package cn.caijiajia.paymentengine.service.process.impl.unbind;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.paymentengine.common.bo.RemoveBindRelationBo;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.domain.bo.card.UnBindCardBo;
import cn.caijiajia.paymentengine.domain.context.UnBindCardContext;
import cn.caijiajia.paymentengine.feign.impl.CustomerCenterFeignClient;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 客户中心解绑卡
 *
 * @author: wuqingwu
 * @create: 2024/12/21 16:40
 */

@Slf4j
@Process(BizFlowConstants.UN_BIND_CARD_NODE_P600900)
public class UnBindCardP600900ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private CustomerCenterFeignClient customerCenterFeignClient;

    @Override
    public String getName() {
        return BizFlowConstants.UN_BIND_CARD_NODE_P600900;
    }

    /**
     * 流程处理
     * @param unBindCardContext 上下文对象
     * @return 节点处理结果
     */
    @Override
    public ProcessResult process(UnBindCardContext unBindCardContext) {
        UnBindCardBo unBindCardBo = unBindCardContext.getUnBindCardBo();
        if(!unBindCardBo.getTransStatus().isSuccessStatus()){
            return createSuccessProcessResult();
        }
        customerCenterFeignClient.unBindCard(unBindCardBo);
        return createSuccessProcessResult();
    }
}
