package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.customercenter.base.resp.card.CardPutResp;
import cn.caijiajia.paymentengine.common.bo.CreateCardBo;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.common.enums.TransTagEnum;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.bo.card.OneClickBindCardApplyBo;
import cn.caijiajia.paymentengine.domain.bo.contract.CardContractBo;
import cn.caijiajia.paymentengine.domain.context.OneClickBindCardContext;
import cn.caijiajia.paymentengine.feign.impl.CustomerCenterFeignClient;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.contract.IContractService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.paymentengine.util.DateUtil;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 客户中心绑卡
 * @author: wuqingwu
 * @create: 2024/08/11 11:45
 */
@Slf4j
@Process(BizFlowConstants.ONE_CLICK_BIND_CARD_HANDLE_NODE_P070020V1)
public class OneClickBindCardP070020V1ServiceImpl extends AbstractBizFlowServiceImpl {

    public static final Integer MINUTES = 20;
    public static final String MESSAGE = "message";
    public static final String CODE = "code";

    @Autowired
    private ICardTransService cardTransService;
    @Autowired
    private IContractService contractService;
    @Autowired
    private CustomerCenterFeignClient customerCenterFeignClient;

    @Override
    public String getName() {
        return BizFlowConstants.ONE_CLICK_BIND_CARD_HANDLE_NODE_P070020V1;
    }

    @Override
    public ProcessResult process(OneClickBindCardContext oneClickBindCardContext) {
        OneClickBindCardApplyBo oneClickBindCardApplyBo = oneClickBindCardContext.getOneClickBindCardApplyBo();
        CardTrans cardTrans = cardTransService.getByTransSerial(oneClickBindCardApplyBo.getTransSerial());
        if(cardTrans.getTransStatus().isFinishedStatus()){
            return createSuccessProcessResult();
        }
        if(!cardTrans.getTransTag().isSignFinishedStatus()){
            return createPausedProcessResult("交易状态异常,等待重试");
        }
        if(TransTagEnum.SIGN_SUCCESS != cardTrans.getTransTag()){
            cardTransService.updateStatusByTransSerial(TransStatus.FAILURE,null,cardTrans.getTransSerial());
            return createSuccessProcessResult();
        }
        try {
            //卡绑定
            String cardId = bindCard(cardTrans);
            //协议生成
            createCardContract(cardId,cardTrans);

            updCardTransSuccess(cardTrans.getTransSerial(),cardId);
            return createSuccessProcessResult();
        } catch (Exception e){
            if(DateUtil.differMinutes(cardTrans.getUpdatedAt(),DateUtil.getNowDate()) > MINUTES){
                String msg = TransStatus.FAILURE.getCaption();
                int code = HBCode.HBCODE_DEFAULT_CODE.getCode();
                if(StringUtils.isNotBlank(e.getMessage())){
                    JSONObject jsonObject = JSON.parseObject(e.getMessage());
                    msg = jsonObject == null ? TransStatus.FAILURE.getCaption() : jsonObject.getString(MESSAGE);
                    code = jsonObject == null ? HBCode.HBCODE_DEFAULT_CODE.getCode() : jsonObject.getInteger(CODE);
                }
                cardTransService.updateByTransSerial(CardTrans.builder().transSerial(cardTrans.getTransSerial()).transStatus(TransStatus.FAILURE)
                        .statusDesc(msg).hbCode(code).build());
                return createSuccessProcessResult();
            }
            return createPausedProcessResult("调用card绑卡响应异常,等待重试");
        }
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

        return cardPutResp.getCardId();
    }


    /**
     * 协议生成
     * @param cardId 卡ID
     * @param cardTrans 卡交易对象
     */
    private void createCardContract(String cardId, CardTrans cardTrans) {
        contractService.createCardContract(CardContractBo.builder()
                .cardId(cardId)
                .certificateNo(cardTrans.getCertificateNo())
                .transSerial(cardTrans.getTransSerial())
                .uid(cardTrans.getUid())
                .cardNo(cardTrans.getCardNo())
                .cardChannel(cardTrans.getSystemNo().name())
                .extInfo(cardTrans.getExtInfo())
                .build());
    }


    /**
     * 更新绑卡交易
     * @param transSerial 流水号
     * @param cardId 卡ID
     */
    private void updCardTransSuccess(String transSerial,String cardId){
        CardTrans updCardTrans = new CardTrans();
        updCardTrans.setTransSerial(transSerial);
        updCardTrans.setCardId(cardId);
        updCardTrans.setTransStatus(TransStatus.SUCCESS);
        updCardTrans.setStatusDesc(TransStatus.SUCCESS.getCaption());
        cardTransService.updateByTransSerial(updCardTrans);
    }

}
