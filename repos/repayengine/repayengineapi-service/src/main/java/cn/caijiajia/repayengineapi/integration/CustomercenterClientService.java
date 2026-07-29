package cn.caijiajia.repayengineapi.integration;

import cn.caijiajia.customercenter.base.enums.CardChangeTypeEnum;
import cn.caijiajia.customercenter.base.enums.CardTypeEnum;
import cn.caijiajia.customercenter.base.enums.SceneEnum;
import cn.caijiajia.customercenter.base.req.card.CardPutReq;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.card.CardPutResp;
import cn.caijiajia.customercenter.base.resp.card.CardWrapperResp;
import cn.caijiajia.customercenter.feignclient.CustomerCardFeignClient;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengineapi.integration.bo.CardBo;
import cn.caijiajia.repayengineapi.integration.bo.CreateCardBo;
import cn.caijiajia.repayengineapi.utils.REExceptionUtil;
import cn.caijiajia.repayengineapi.utils.RepayMapping;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 客户中心
 * @description: 客户中心
 * @author: wuqingwu
 * @create: 2024/09/25 16:55
 */
@Component
public class CustomercenterClientService {

    public static final int STATUS_CODE = 200;


    @Autowired
    private CustomerCardFeignClient customerCardFeignClient;


    /**
     * 创建卡信息
     * @param createCardBo 卡信息对象
     * @return 卡id
     */
    public String createCard(CreateCardBo createCardBo){

        CardPutReq cardPutReq = CardPutReq.builder()
                .cardNo(createCardBo.getCardNo())
                .cardType(CardTypeEnum.valueOf(createCardBo.getCardType()))
                .certificateType(createCardBo.getCertificateType())
                .certificateNo(createCardBo.getCertificateNo())
                .name(createCardBo.getName())
                .dataSource(CommonConst.REPAY_ENGINE)
                .mobile(createCardBo.getMobile())
                .creditLimit(createCardBo.getCreditLimit())
                .bindChannel(createCardBo.getBindChannel())
                .repaymentDay(createCardBo.getRepaymentDay())
                .operationType(CardChangeTypeEnum.BIND)
                .build();
        cardPutReq.setUid(createCardBo.getUid());
        cardPutReq.setScene(SceneEnum.valueOf(createCardBo.getScene()));
        cardPutReq.setBizSerial(IDUtils.genUUID());
        cardPutReq.setChannel(cardPutReq.getBindChannel());
        ResponseData<CardPutResp> cardPutRespResponseData = customerCardFeignClient.create(cardPutReq);
        //响应校验
        checkResp(cardPutRespResponseData);
        if(StringUtils.isBlank(cardPutRespResponseData.getData().getCardId())){
            throw REExceptionUtil.newServerException(ErrorCode.RPC_RESPONSE_ERROR,cardPutRespResponseData.getMessage());
        }
        //返回卡id
        return cardPutRespResponseData.getData().getCardId();

    }

    public CardBo getCardByCardNo(String cardNo){

        ResponseData<CardWrapperResp> responseData = customerCardFeignClient.getCardByCardNo(cardNo, null, null, null, null);
        checkResp(responseData);

        CardWrapperResp cardWrapperResp = responseData.getData();
        if(cardWrapperResp == null || cardWrapperResp.getCardVo() == null){
            throw REExceptionUtil.newServerException(ErrorCode.RPC_RESPONSE_ERROR,responseData.getMessage());
        }
        return RepayMapping.INSTANCE.convertCardBo(cardWrapperResp.getCardVo());
    }


    /**
     * 校验客户中心响应对象
     * @param responseData 响应对象
     */
    private void checkResp(ResponseData responseData) {
        if(responseData == null){
            throw REExceptionUtil.newServerException(ErrorCode.RPC_RESPONSE_ERROR,"客户中心创建卡返回为空");
        }
        if(responseData.getCode() != STATUS_CODE || responseData.getData() == null ){
            throw REExceptionUtil.newServerException(ErrorCode.RPC_RESPONSE_ERROR,responseData.getMessage());
        }
    }


}
