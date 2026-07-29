package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.common.response.OneClickBindCardApplyResp;
import cn.caijiajia.paymentengine.domain.bo.card.OneClickBindCardApplyBo;
import cn.caijiajia.paymentengine.domain.context.OneClickBindCardContext;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;

/**
 * @description: 组织返回参数
 * @author: wuqingwu
 * @create: 2021/11/05 11:39
 */
@Slf4j
@Process(BizFlowConstants.ONE_CLICK_BIND_CARD_APPLY_NODE_P050010)
public class OneClickBindCardP050010ServiceImpl extends AbstractBizFlowServiceImpl {


    @Override
    public String getName() {
        return BizFlowConstants.ONE_CLICK_BIND_CARD_APPLY_NODE_P050010;
    }

    @Override
    public ProcessResult process(OneClickBindCardContext oneClickBindCardContext) {
        OneClickBindCardApplyBo oneClickBindCardApplyBo = oneClickBindCardContext.getOneClickBindCardApplyBo();
        oneClickBindCardContext.setOneClickBindCardApplyResp(OneClickBindCardApplyResp.builder()
                .bizSerial(oneClickBindCardApplyBo.getBizSerial())
                .transSerial(oneClickBindCardApplyBo.getTransSerial())
                .bankParams(oneClickBindCardApplyBo.getBankParams())
                .bankUrl(oneClickBindCardApplyBo.getBankUrl())
                .transStatus(TransStatus.PROCESSING.name())
                .build());
        return createSuccessProcessResult();
    }
}
