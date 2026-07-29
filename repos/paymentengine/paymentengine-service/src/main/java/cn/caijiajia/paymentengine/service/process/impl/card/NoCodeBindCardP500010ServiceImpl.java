package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.constant.ValidationResultStatus;
import cn.caijiajia.payment.common.req.ValidationReq;
import cn.caijiajia.payment.common.resp.ValidationResultResp;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.request.NoCodeBindCardReq;
import cn.caijiajia.paymentengine.domain.context.NoCodeBindCardContext;
import cn.caijiajia.paymentengine.feign.impl.PaymentValidationClient;
import cn.caijiajia.paymentengine.service.card.ICardInfoService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 四要素校验
 * @description: 四要素校验
 * @author: wuqingwu
 * @create: 2024/08/11 17:57
 */
@Slf4j
@Process(BizFlowConstants.NO_CODE_BIND_CARD_NODE_P500010)
public class NoCodeBindCardP500010ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private PaymentValidationClient paymentValidationClient;
    @Autowired
    private ICardInfoService cardInfoService;

    @Override
    public String getName() {
        return BizFlowConstants.NO_CODE_BIND_CARD_NODE_P500010;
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
        //卡校验
        cardInfoService.cardInfoCheck(noCodeBindCardReq.getUid(),noCodeBindCardReq.getCertificateNo(),noCodeBindCardReq.getCardNo());

        //是否进行四要素校验
        if(BooleanUtils.isNotTrue(noCodeBindCardReq.getNeedCheckFourElement())){
            return createSuccessProcessResult();
        }
        //进行四要素校验
        ValidationReq validationReq = ValidationReq.builder()
                .bizCode("CCREPAY")
                .certificateType(null)
                .name(noCodeBindCardReq.getUserName())
                .cardNo(noCodeBindCardReq.getCardNo())
                .mobile(noCodeBindCardReq.getBankMobile())
                .cardType(noCodeBindCardReq.getCardType().name())
                .certificateNo(noCodeBindCardReq.getCertificateNo())
                .uid(noCodeBindCardReq.getUid())
                .build();
        //四要素校验
        ValidationResultResp validationResultResp = paymentValidationClient.cardValidationNotException(validationReq);
        if (ValidationResultStatus.SUCCESS != validationResultResp.getStatus()) {
            throw PEExceptionUtils.newServerException(HBCode.CARD_INFO_ERROR, StringUtils.isBlank(validationResultResp.getThirdPartyMessage()) ? validationResultResp.getMessage() : validationResultResp.getThirdPartyMessage());
        }
        return createSuccessProcessResult();
    }

}
