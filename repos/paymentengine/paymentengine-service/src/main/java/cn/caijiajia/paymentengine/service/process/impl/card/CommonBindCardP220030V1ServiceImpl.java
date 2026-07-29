package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.customercenter.base.resp.card.CardPutResp;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.paymentengine.common.bo.CreateCardBo;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.bo.contract.CardContractBo;
import cn.caijiajia.paymentengine.domain.context.BindCardConfirmContext;
import cn.caijiajia.paymentengine.feign.impl.CustomerCenterFeignClient;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.contract.IContractService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 客户中心绑卡
 * @author: wuqingwu
 * @create: 2024/08/06 20:19
 */
@Slf4j
@Process(BizFlowConstants.COMMON_BIND_CARD_HANDLE_NODE_P220030V1)
public class CommonBindCardP220030V1ServiceImpl  extends AbstractBizFlowServiceImpl {

    @Autowired
    private CustomerCenterFeignClient customerCenterFeignClient;
    @Autowired
    private ICardTransService cardTransService;
    @Autowired
    private IContractService contractService;

    @Override
    public String getName() {
        return BizFlowConstants.COMMON_BIND_CARD_HANDLE_NODE_P220030V1;
    }

    @Override
    public ProcessResult process(BindCardConfirmContext bindCardConfirmContext) {
        CardTrans cardTrans = bindCardConfirmContext.getBindCardConfirmBo().getCardTrans();
        if(!cardTrans.getTransTag().isSignSuccess()){
            cardTransService.updateByTransSerial(CardTrans.builder().transSerial(cardTrans.getTransSerial()).transStatus(TransStatus.FAILURE).build());
            return createSuccessProcessResult();
        }
        if(StringUtils.isNotBlank(cardTrans.getCardId())){
            return createSuccessProcessResult();
        }
        String cardId = null;
        try {
            cardId = bindCard(cardTrans);
        } catch (CjjServerException e){
            bindCardConfirmContext.setHbCode(e.getCode());
            throw e;
        }
        cardTransService.updateByTransSerial(buildCardTrans(cardTrans,cardId));
        return createSuccessProcessResult();
    }

    private CardTrans buildCardTrans(CardTrans cardTrans,String cardId) {
        String reBackFlag = (String) cardTrans.getExtInfo().get(CommonConst.REBACK_FLAG);
        if(StringUtils.isNotBlank(reBackFlag)){
            cardTrans.getExtInfo().put(CommonConst.REBACK_FLAG,CommonConst.REBACKED);
        }
        return CardTrans.builder().transSerial(cardTrans.getTransSerial()).cardId(cardId).transStatus(TransStatus.SUCCESS).statusDesc(TransStatus.SUCCESS.getCaption()).extInfo(cardTrans.getExtInfo()).build();
    }

    /**
     * 绑定卡
     * @param cardTrans 绑卡对象
     * @return
     */
    private String bindCard(CardTrans cardTrans) {
        //创建绑卡请求
        CardPutResp cardPutResp = customerCenterFeignClient.createCard(CreateCardBo.builder()
                .uid(cardTrans.getUid())
                .transSerial(cardTrans.getTransSerial())
                .sceneCode(cardTrans.getSceneCode())
                .cardNo(cardTrans.getCardNo())
                .cardType(cardTrans.getCardType())
                .userName(cardTrans.getUserName())
                .certificateType(cardTrans.getCertificateType())
                .certificateNo(cardTrans.getCertificateNo())
                .bankMobile(cardTrans.getBankMobile())
                .systemNo(cardTrans.getSystemNo())
                .build());
        if (cardPutResp == null || StringUtils.isBlank(cardPutResp.getCardId())) {
            throw PEExceptionUtils.newServerException(HBCode.BIND_CARD_RESP_ERROR);
        }
        //协议生成
        createCardContract(cardPutResp.getCardId(),cardTrans);
        return cardPutResp.getCardId();
    }

    /**
     * 创建协议
     * @param cardId 卡ID
     * @param cardTrans 绑卡对象
     */
    private void createCardContract(String cardId, CardTrans cardTrans) {
        contractService.createCardContract(CardContractBo.builder()
                .cardId(cardId)
                .certificateNo(cardTrans.getCertificateNo())
                .transSerial(cardTrans.getTransSerial())
                .uid(cardTrans.getUid())
                .cardNo(cardTrans.getCardNo())
                .cardChannel(cardTrans.getSystemNo().name())
                .build());
    }
}