package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.request.TryBindCardReq;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardApplyBo;
import cn.caijiajia.paymentengine.domain.context.BindCardApplyContext;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 绑卡受理
 * @author: wuqingwu
 * @create: 2021/11/30 16:46
 */
@Slf4j
@Process(BizFlowConstants.COMMON_BIND_CARD_APPLY_NODE_P110001)
public class CommonBindCardP110001ServiceImpl extends AbstractBizFlowServiceImpl {

    @Override
    public String getName() {
        return BizFlowConstants.COMMON_BIND_CARD_APPLY_NODE_P110001;
    }

    @Override
    public ProcessResult process(BindCardApplyContext bindCardApplyContext) {
        TryBindCardReq tryBindCardReq = bindCardApplyContext.getTryBindCardReq();
        if (StringUtils.isBlank(tryBindCardReq.getSubSceneCode())) {
            tryBindCardReq.setSubSceneCode(CommonConst.DEFAULT);
        }
        //cardId和cardNo俩者必传一
        if(StringUtils.isBlank(tryBindCardReq.getCardId()) && StringUtils.isBlank(tryBindCardReq.getCardNo())){
            bindCardApplyContext.setHbCode(HBCode.PARAMS_EMPTY_ERROR.getCode());
            throw PEExceptionUtils.newServerException(HBCode.PARAMS_EMPTY_ERROR,"cardId和cardNo俩者必传一");
        }
        bindCardApplyContext.setBindCardApplyBo(BindCardApplyBo.builder().build());
        bindCardApplyContext.getBindCardApplyBo().buildBoByReq(tryBindCardReq);
        return createSuccessProcessResult();
    }

}