package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.request.NoCodeBindCardReq;
import cn.caijiajia.paymentengine.domain.context.NoCodeBindCardContext;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.paymentengine.util.ParamPropertyValidator;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 静默绑卡受理
 * @description: 静默绑卡受理
 * @author: wuqingwu
 * @create: 2024/08/11 17:55
 */

@Slf4j
@Process(BizFlowConstants.NO_CODE_BIND_CARD_NODE_P500001)
public class NoCodeBindCardP500001ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private ParamPropertyValidator validator;


    @Override
    public String getName() {
        return BizFlowConstants.NO_CODE_BIND_CARD_NODE_P500001;
    }


    /**
     *
     * 流程处理
     * @param noCodeBindCardContext 上下文对象
     * @return 处理结果
     */
    @Override
    public ProcessResult process(NoCodeBindCardContext noCodeBindCardContext) {
        NoCodeBindCardReq noCodeBindCardReq = noCodeBindCardContext.getNoCodeBindCardReq();
        //协议参数校验
        if(CollectionUtils.isNotEmpty(noCodeBindCardReq.getContractInfoList())){
            noCodeBindCardReq.getContractInfoList().forEach(validator::validate);
        }
        return createSuccessProcessResult();
    }

}
