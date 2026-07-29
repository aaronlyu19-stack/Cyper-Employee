package cn.caijiajia.channelcore.difference.jingdong.service;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.req.CardForm;
import cn.caijiajia.card.common.resp.PutCardResp;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.card.BindCardInBo;
import cn.caijiajia.channelcore.service.common.card.IBindCardService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.localized.BindCardLocalService;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.framework.global.ErrorResponse;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.req.ShareSignContractReq;
import cn.caijiajia.payment.feignclient.ValidationFeignClient;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class JingdongBindCardService {

    @Resource
    private BindCardWrapMapper bindCardWrapMapper;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private CardFeignClient cardFeignClient;
    @Resource
    private ValidationFeignClient validationFeignClient;
    @Resource
    private BindCardLocalService bindCardLocalService;
    @Resource
    private UserInfoWrapMapper userInfoWrapMapper;
    @Autowired
    private IBindCardService bindCardServiceImpl;

    /**
     * 保存卡信心和协议号
     * @param cardInBo 包含用户绑定银行卡所需信息的对象。
     * @return 绑定银行卡后返回的卡ID。
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager")
    public String idempCompelBindCard(BindCardInBo cardInBo) {

        // 判断是否切换调用新接口
        boolean idempCompelBindCardV2 = configsUtil.commonInGray(CommonGraySwitch.IDEMP_COMPEL_BIND_CARD_V2, cardInBo.getChannel(), cardInBo.getUid());
        if(BooleanUtils.isTrue(idempCompelBindCardV2)){
            // 如果满足条件，调用新接口并返回结果
            return bindCardServiceImpl.idempCompelBindCardV2(cardInBo);
        }

        BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardNo(cardInBo.getCuid(),cardInBo.getChannel(),cardInBo.getCardNo());
        boolean isSign = null != bindCard && StringUtils.equals(CardSignStatusEnum.Y.name() , bindCard.getSignStatus());
        if (isSign) {
            log.info( "JDJQ bindCard用户ID:{}查询已经签约..", bindCard.getCuid());
            return bindCard.getCardId() ;
        }
        JSONObject channelParam = configsUtil.getChannelParam(cardInBo.getChannel());
        ////// 绑卡 Card
        CardForm cardForm = new CardForm();
        cardForm.setUid(cardInBo.getUid());
        if (StringUtils.equals(CardType.CREDIT.name(),cardInBo.getCardType()))
            cardForm.setCreditLimit(cardInBo.getCreditLimit());
        cardForm.setCardNo(cardInBo.getCardNo());
        cardForm.setCardType(CardType.valueOf(cardInBo.getCardType()));
        cardForm.setFromAppName(cardInBo.getChannel());
        cardForm.setCertificateNo(cardInBo.getCertificateNo());
        cardForm.setCertificateType(1);
        cardForm.setMobile(cardInBo.getMobile());
        //2021-5-27新增，绑卡协议区分导致
        List<Function> functions= Lists.newArrayList();
        if(channelParam.containsKey("cardFunction") &&StringUtils.isNotBlank(channelParam.getString("cardFunction"))){
            functions.add(Function.valueOf(channelParam.getString("cardFunction")));
        }else{
            functions.add(Function.BALANCE_TRANSFER);
        }
        cardForm.setFunctions(functions);
        cardForm.setUname(cardInBo.getName());
        PutCardResp cardResp = null;
        try {
            cardResp = cardFeignClient.putCard(cardForm);
        }catch (HttpClientException ce){
            ErrorResponse errorResponse =ce.getErrorResponse();
            log.warn("JDJQ 绑卡错误:"+errorResponse.getMessage(),ce);
            throw new ServiceException(ChannelBusinessErrorEnum.BIND_CARD_ERROR.getCode(),"绑卡异常,请重试");
        }catch (Exception e){
            log.warn("JDJQ 绑卡异常..",e);
            throw new ServiceException(ChannelBusinessErrorEnum.BIND_CARD_ERROR);
        }

        if(null == cardResp || StringUtils.isBlank(cardResp.getCardId()))
            throw new ServiceException(ChannelBusinessErrorEnum.BIND_CARD_ERROR.getCode() ,"绑卡异常,请重试");

        //针对需要保存支付协议号的渠道，调用payment保存支付协议号
        if(StringUtils.isNotBlank(cardInBo.getAgreementNo())) {
            ShareSignContractReq shareSignContractReq = new ShareSignContractReq();
            //放款方资方代码不能为空，与耿卓卓确认传渠道
            shareSignContractReq.setShareFund(cardInBo.getChannel());
            shareSignContractReq.setUid(cardInBo.getUid());
            shareSignContractReq.setName(cardInBo.getName());
            shareSignContractReq.setMobile(cardInBo.getMobile());
            shareSignContractReq.setCertificateNo(cardInBo.getCertificateNo());
            shareSignContractReq.setSignContractInfos(Lists.newArrayList(
                    ShareSignContractReq.SignContractInfo.builder()
                            .cardNo(cardInBo.getCardNo())
                            .bankName(cardInBo.getBankName())
                            .cardType(CardTypeEnum.DEBIT)
                            .contractNo(cardInBo.getAgreementNo())
                            .thirdPartyChannel(cardInBo.getThirdPartyChannel())
                            .needCheckContractNo(true)
                            .merchId(channelParam.getString("merchId"))
                            .build()
            ));
            try {
                validationFeignClient.batchSaveShareSignContract(shareSignContractReq);
            } catch (Exception e) {
                log.warn("JDJQ 绑卡保存代扣协议号异常..", e);
                throw new ServiceException(ChannelBusinessErrorEnum.SAVE_AGREENO_ERROR);
            }
        }
        ////// 构建持久层
        BindCard card=new BindCard();
        card.setSerial(cardInBo.getSerial());
        card.setChannel(cardInBo.getChannel());
        card.setCuid(cardInBo.getCuid());
        card.setUid(cardInBo.getUid());
        card.setIdNo(cardInBo.getCertificateNo());
        card.setMobile(cardInBo.getMobile());
        card.setName(cardInBo.getName());
        card.setBankCardNo(cardInBo.getCardNo());
        card.setCardId(cardResp.getCardId());
        card.setCardType(cardInBo.getCardType());
        card.setBankCode(cardInBo.getBankCode());
        card.setBankName(cardInBo.getBankName());
        card.setBankAddress(cardInBo.getBankAddress());
        if(StringUtils.equals(CardType.CREDIT.name(),cardInBo.getCardType())) {
            JSONObject extInfo=new JSONObject();
            extInfo.put("creditLimit",cardInBo.getCreditLimit());
            card.setExtInfo(extInfo.toJSONString());
            card.setSignStatus(CardSignStatusEnum.Y.name());
        } ;
        ////// 此方法适用于无绑卡流程的渠道 ，所以默认‘Y’
        card.setSignStatus(CardSignStatusEnum.Y.name());
        card.setCreatedAt(new Date());
        card.setUpdatedAt(card.getCreatedAt());
        bindCardLocalService.insertSelective(card);
        UserInfo userInfo = userInfoWrapMapper
                .queryByUidAndChannel(card.getUid(),card.getChannel());
        //////
        UserInfo update=new UserInfo();
        update.setId(userInfo.getId());
        update.setDefaultLendCard(cardInBo.getCardNo());
        update.setDefaultRepayCard(cardInBo.getCardNo());
        userInfoWrapMapper.updateByPrimaryKeySelective(update);
        return cardResp.getCardId();
    }

}
