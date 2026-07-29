package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.customercenter.base.resp.card.CardPutResp;
import cn.caijiajia.paymentengine.common.bo.CreateCardBo;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.request.NoCodeBindCardReq;
import cn.caijiajia.paymentengine.domain.context.NoCodeBindCardContext;
import cn.caijiajia.paymentengine.feign.impl.CustomerCenterFeignClient;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 客户中心绑卡
 * @description: 客户中心绑卡
 * @author: wuqingwu
 * @create: 2024/08/11 17:57
 */
@Slf4j
@Process(BizFlowConstants.NO_CODE_BIND_CARD_NODE_P500020)
public class NoCodeBindCardP500020ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private CustomerCenterFeignClient customerCenterFeignClient;

    @Override
    public String getName() {
        return BizFlowConstants.NO_CODE_BIND_CARD_NODE_P500020;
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
        //创建绑卡请求
        CardPutResp cardPutResp = customerCenterFeignClient.createCard(CreateCardBo.builder()
                .uid(noCodeBindCardReq.getUid())
                .transSerial(noCodeBindCardReq.getBizSerial())
                .cardNo(noCodeBindCardReq.getCardNo())
                .cardType(noCodeBindCardReq.getCardType())
                .userName(noCodeBindCardReq.getUserName())
                .certificateNo(noCodeBindCardReq.getCertificateNo())
                .bankMobile(noCodeBindCardReq.getBankMobile())
                .systemNo(Function.valueOf(noCodeBindCardReq.getCardChannel()))
                .build());
        if (cardPutResp == null || StringUtils.isBlank(cardPutResp.getCardId())) {
            noCodeBindCardContext.setHbCode(HBCode.BIND_CARD_RESP_ERROR.getCode());
            throw PEExceptionUtils.newServerException(HBCode.BIND_CARD_RESP_ERROR);
        }
        noCodeBindCardContext.setCardId(cardPutResp.getCardId());
        return createSuccessProcessResult();
    }

}
