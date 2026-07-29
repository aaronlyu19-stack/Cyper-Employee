package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bankgateway.common.constant.boc.CardTreatStatus;
import cn.caijiajia.bankgateway.common.req.CardReq;
import cn.caijiajia.bankgateway.common.resp.CardResp;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardConfirmBo;
import cn.caijiajia.paymentengine.domain.bo.card.VerifyInfo;
import cn.caijiajia.paymentengine.domain.context.BindCardConfirmContext;
import cn.caijiajia.paymentengine.feign.impl.BankGateWayFeignClient;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.card.IVerifyInfoService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 设置资方默认卡
 * @author: wuqingwu
 * @create: 2021/12/06 14:13
 */
@Slf4j
@Process(BizFlowConstants.COMMON_BIND_CARD_HANDLE_NODE_P230010)
public class CommonBindCardP230010ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private IVerifyInfoService verifyInfoService;

    @Autowired
    private ICardTransService cardTransService;
    @Autowired
    private BankGateWayFeignClient bankGateWayFeignClient;

    @Override
    public String getName() {
        return BizFlowConstants.COMMON_BIND_CARD_HANDLE_NODE_P230010;
    }

    @Override
    public ProcessResult process(BindCardConfirmContext bindCardConfirmContext) {
        BindCardConfirmBo bindCardConfirmBo = bindCardConfirmContext.getBindCardConfirmBo();
        VerifyInfo verifyInfo = verifyInfoService.getByVerifySerial(bindCardConfirmBo.getVerifySerial());
        CardTrans cardTrans = cardTransService.getByTransSerial(bindCardConfirmBo.getTransSerial());
        bindCardConfirmBo.setCardTrans(cardTrans);
        bindCardConfirmBo.setVerifyInfo(verifyInfo);

        if(!verifyInfo.getVerifyStatus().isVerifySuccess() || !verifyInfo.fetchExtInfo().isDockingDefaultCard()){
            return createSuccessProcessResult();
        }
        CardReq cardReq = CardReq.builder()
                .uid(verifyInfo.getUid())
                .bankEnum(verifyInfo.getAssetBank())
                .assetId(verifyInfo.getAssetId())
                .cardNo(cardTrans.getCardNo())
                .cardType(CardType.DEBIT)
                .build();
        CardResp cardResp = bankGateWayFeignClient.setDefaultCard(cardReq);
        if (cardResp == null) {
            bindCardConfirmContext.setHbCode(HBCode.BIND_CARD_CHANNEL_ERROR.getCode());
            throw ExceptionUtils.newClientException(HBCode.BIND_CARD_CHANNEL_ERROR);
        }
        if(CardTreatStatus.SUCCESS != cardResp.getCardTreatStatus()){
            bindCardConfirmContext.setHbCode(HBCode.BIND_CARD_CHANNEL_ERROR.getCode());
            throw ExceptionUtils.newClientExceptionWithMsg(HBCode.BIND_CARD_CHANNEL_ERROR,cardResp.getFailMsg());
        }
        return createSuccessProcessResult();
    }
}
