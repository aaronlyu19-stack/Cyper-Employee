package cn.caijiajia.paymentengine.service.card.impl;

import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.customercenter.base.resp.card.CardPutResp;
import cn.caijiajia.customercenter.base.vo.CardVo;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.ValidationResultStatus;
import cn.caijiajia.payment.common.req.ValidationReq;
import cn.caijiajia.payment.common.resp.ValidationResultResp;
import cn.caijiajia.paymentengine.common.bo.CreateCardBo;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.domain.bo.contract.CardContractBo;
import cn.caijiajia.paymentengine.feign.ICardClient;
import cn.caijiajia.paymentengine.feign.impl.CustomerCenterFeignClient;
import cn.caijiajia.paymentengine.feign.impl.PaymentValidationClient;
import cn.caijiajia.paymentengine.service.bo.BindCardWithoutCodeBo;
import cn.caijiajia.paymentengine.service.card.ICardInfoService;
import cn.caijiajia.paymentengine.service.contract.IContractService;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import cn.caijiajia.paymentengine.wrapper.card.UserInfoBO;
import cn.caijiajia.paymentengine.wrapper.card.UserRealInfoBO;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @description: card系统操作类
 * @author: wuqingwu
 * @create: 2021/12/13 14:25
 */
@Service
@Slf4j
public class CardInfoServerImpl implements ICardInfoService {

    @Autowired
    private PaymentValidationClient paymentValidationClient;
    @Autowired
    private ICardClient cardClient;
    @Autowired
    private IContractService contractService;
    @Autowired
    private CustomerCenterFeignClient customerCenterFeignClient;


    @Override
    public CardWrapper getCard(String uid,String cardId) {
        return cardClient.getCard(uid,cardId);
    }

    /**
     * 无码绑卡，后续待优化
     * @return 卡ID
     */
    @Override
    public String bindCardWithoutCode(BindCardWithoutCodeBo bindCardWithoutCodeBo) {

        ValidationReq validationReq = ValidationReq.builder()
                .bizCode("CCREPAY")
                .certificateType(null)
                .name(bindCardWithoutCodeBo.getUserName())
                .cardNo(bindCardWithoutCodeBo.getCardNo())
                .mobile(bindCardWithoutCodeBo.getBankMobile())
                .cardType(bindCardWithoutCodeBo.getCardType().name())
                .certificateNo(bindCardWithoutCodeBo.getCertificateNo())
                .uid(bindCardWithoutCodeBo.getUid()).build();

        ValidationResultResp validationResultResp = paymentValidationClient.cardValidationNotException(validationReq);
        if (ValidationResultStatus.SUCCESS != validationResultResp.getStatus()) {
            throw PEExceptionUtils.newServerException(HBCode.CARD_INFO_ERROR, StringUtils.isBlank(validationResultResp.getThirdPartyMessage()) ? validationResultResp.getMessage() : validationResultResp.getThirdPartyMessage());
        }
        //信用卡无码绑卡、查询卡无码绑卡时无流水号
        if(StringUtils.isBlank(bindCardWithoutCodeBo.getTransSerial())){
            bindCardWithoutCodeBo.setTransSerial(IDUtils.genUUID());
        }
        //卡绑定
        String cardId = bindCard(bindCardWithoutCodeBo);
        //协议生成
        createCardContract(cardId,bindCardWithoutCodeBo);

        return cardId;


    }

    /**
     * 卡信息&已实名身份证号校验
     * 1.当前卡号是否已绑定其他uid
     * 2.如当前uid已实名，验证身份证号是否和当前身份证号一致
     * @param uid 用户标识
     * @param idNo 身份证号
     * @param cardNo 卡号
     */
    @Override
    public void cardInfoCheck(String uid, String idNo, String cardNo) {
        if(StringUtils.isNotBlank(cardNo)){
            CardVo cardVo = customerCenterFeignClient.getCardByCardNo(cardNo);
            if(cardVo != null && !uid.equals(cardVo.getUid())){
                throw PEExceptionUtils.newServerException(HBCode.REAL_NAME_USER_INFO_ERROR);
            }
        }
        if(StringUtils.isNotBlank(idNo)){
            UserRealInfoBO userRealInfo = customerCenterFeignClient.getUserRealInfo(uid);
            if(userRealInfo != null && !idNo.equalsIgnoreCase(userRealInfo.getCertificateNo())){
                throw PEExceptionUtils.newServerException(HBCode.USER_INFO_ERROR);
            }
        }
    }

    /**
     * 根据uid获取用户信息
     * @param uid 用户标识
     * @return 用户信息
     */
    @Override
    public UserInfoBO getUserInfo(String uid) {
        return customerCenterFeignClient.getUserInfo(uid);
    }


    /**
     * 卡绑定
     * @param bindCardWithoutCodeBo 参数对象
     * @return
     */
    private String bindCard(BindCardWithoutCodeBo bindCardWithoutCodeBo) {
        //创建绑卡请求
        CardPutResp cardPutResp = customerCenterFeignClient.createCard(CreateCardBo.builder()
                .uid(bindCardWithoutCodeBo.getUid())
                .transSerial(bindCardWithoutCodeBo.getTransSerial())
//                .sceneCode(bindCardWithoutCodeBo.getSceneCode())
                .cardNo(bindCardWithoutCodeBo.getCardNo())
                .cardType(CardTypeEnum.valueOf(bindCardWithoutCodeBo.getCardType().name()))
                .userName(bindCardWithoutCodeBo.getUserName())
                .certificateNo(bindCardWithoutCodeBo.getCertificateNo())
                .bankMobile(bindCardWithoutCodeBo.getBankMobile())
                .systemNo(bindCardWithoutCodeBo.getCardChannel())
                .creditLimit(bindCardWithoutCodeBo.getCardLimit())
                .repaymentDay(bindCardWithoutCodeBo.getRepayDay())
                .build());
        if (cardPutResp == null || StringUtils.isBlank(cardPutResp.getCardId())) {
            throw PEExceptionUtils.newServerException(HBCode.BIND_CARD_RESP_ERROR);
        }

        return cardPutResp.getCardId();
    }

    private void createCardContract(String cardId, BindCardWithoutCodeBo bindCardWithoutCodeBo) {
        contractService.createCardContract(CardContractBo.builder()
                .cardId(cardId)
                .certificateNo(bindCardWithoutCodeBo.getCertificateNo())
                .transSerial(bindCardWithoutCodeBo.getTransSerial())
                .uid(bindCardWithoutCodeBo.getUid())
                .cardNo(bindCardWithoutCodeBo.getCardNo())
                .cardChannel(bindCardWithoutCodeBo.getCardChannel().name())
                .build());
    }

}
