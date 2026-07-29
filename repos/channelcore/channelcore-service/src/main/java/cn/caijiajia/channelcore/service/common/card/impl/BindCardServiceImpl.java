package cn.caijiajia.channelcore.service.common.card.impl;

import cn.caijiajia.bizflow.client.api.BizFlowStatelessClient;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.req.CardForm;
import cn.caijiajia.card.common.resp.PutCardResp;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.cardengine.common.constant.BizTypeCode;
import cn.caijiajia.cardengine.common.constant.SignCardChannelCode;
import cn.caijiajia.cardengine.common.constant.SignCardResultCode;
import cn.caijiajia.cardengine.common.constant.SystemNoCode;
import cn.caijiajia.cardengine.common.req.PreBindDebitCardReq;
import cn.caijiajia.cardengine.common.req.ResumeBindDebitCardReq;
import cn.caijiajia.cardengine.common.resp.PreBindDebitCardResp;
import cn.caijiajia.cardengine.common.resp.ResumeBindDebitCardResp;
import cn.caijiajia.cardengine.feign.SignDebitCardFeignClient;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.*;
import cn.caijiajia.channelcore.entity.config.BankConfig;
import cn.caijiajia.channelcore.entity.config.CardConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.enums.*;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.payment.PaymentDelegator;
import cn.caijiajia.channelcore.integration.http.feign.payment.PaymentFeignClient;
import cn.caijiajia.channelcore.integration.http.feign.paymentengine.PaymentEngineDelegator;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.card.BindCardInBo;
import cn.caijiajia.channelcore.service.bo.card.CardSigningInBo;
import cn.caijiajia.channelcore.service.bo.card.BindCardInfoBo;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.common.card.IBindCardService;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.*;
import cn.caijiajia.channelcore.service.localized.BindCardLocalService;
import cn.caijiajia.channelcore.service.localized.UserInfoLocalService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.framework.global.ErrorResponse;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.payment.common.constant.ValidationResultStatus;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.common.req.ShareSignContractReq;
import cn.caijiajia.payment.common.req.ValidationReq;
import cn.caijiajia.payment.common.resp.ValidationResultResp;
import cn.caijiajia.payment.feignclient.ValidationFeignClient;
import cn.caijiajia.paymentengine.common.enums.SceneCodeEnum;
import cn.caijiajia.paymentengine.common.enums.*;
import cn.caijiajia.paymentengine.common.request.*;
import cn.caijiajia.paymentengine.common.response.*;
import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import cn.caijiajia.paymentengine.common.vo.ContractChannelVo;
import cn.caijiajia.paymentengine.common.vo.SignCardVo;
import cn.caijiajia.paymentengine.feignclient.BindCardFeignClient;
import cn.caijiajia.user.common.constant.Meta;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author xun.wang
 * @description BindCardServiceImpl
 * @date 2020/6/3 4:20 下午
 */
@Slf4j
@Service
public class BindCardServiceImpl implements IBindCardService {
     static final String VALID_CARD_BIZ_CODE = "CCREPAY";

     private static final String NO_CARD_ID_VERIFY_SERIALS = "noCardIdVerifySerials";

     private static final String BUSINESS_TYPE = "businessType";

    @Resource
    private UserInfoWrapMapper userInfoWrapMapper;
    @Resource
    private BindCardWrapMapper bindCardWrapMapper;
    @Resource
    private UserInfoLocalService userInfoLocalService;
    @Autowired
    private CardFeignClient cardFeignClient;
    @Autowired
    private PaymentFeignClient paymentFeignClient;
    @Resource
    private BindCardLocalService bindCardLocalService;
    @Resource
    private SignDebitCardFeignClient signDebitCardFeignClient;
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private BizFlowStatelessClient bizFlowStatelessClient;
    @Resource
    private Configs configs;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private IVcodeService vcodeService;
    @Resource
    private ICardBasicService cardBasicService;
    @Resource
    private ICreditQueryService creditQueryService;
    @Resource
    private BindCardFeignClient bindCardFeignClient;
    @Resource
    private IBindCardService bindCardService;
    @Resource
    private ValidationFeignClient validationFeignClient;
    @Autowired
    private PaymentDelegator paymentDelegator;
    @Autowired
    private BizFlowExeService bizFlowExeService;
    @Autowired
    private PaymentEngineDelegator paymentEngineDelegator;
    @Autowired
    private CardBasicServiceImpl cardBasicServiceImpl;

    @Override
    public BizflowResp<BizContext> startBindCardBizFlow(String channel, Map<String, Object> facts, BizContext bizContext) {
        JSONObject channelParams=configs.getChannelParams().get(channel);
        if(null==channelParams){
            log.warn("绑卡渠道:{}不存在..",channel);
            throw new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR);
        }
        String bizKey=channelParams.getString("bindCardBizFlowNo");

        return bizFlowExeService.runBizFlowStateless(bizKey,UuidUtil.randomUUID(),bizContext,facts);
    }

    @Override
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager")
    public String idempCompelBindCard(BindCardInBo cardInBo) {

        // 判断是否切换调用新接口
        boolean idempCompelBindCardV2 = configsUtil.commonInGray(CommonGraySwitch.IDEMP_COMPEL_BIND_CARD_V2, cardInBo.getChannel(), cardInBo.getUid());
        if(BooleanUtils.isTrue(idempCompelBindCardV2)){
            // 如果满足条件，调用新接口并返回结果
            return idempCompelBindCardV2(cardInBo);
        }

    	boolean verifyCard = false ;
    	try {
			verifyCard = this.verifyCard(cardInBo);
		} catch (Exception e) {
			log.warn("验卡失败,payment服务异常", e);
			throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(),"验证卡异常,请重试!",e);
		}
		if (!verifyCard) throw new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(),"四要素验证不通过");
		BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardNo(cardInBo.getCuid(),cardInBo.getChannel(),cardInBo.getCardNo());
		boolean isSign = null != bindCard && StringUtils.equals(CardSignStatusEnum.Y.name() , bindCard.getSignStatus());
		if (isSign) {
			log.info( "bindCard用户ID:{}查询已经签约..", bindCard.getCuid());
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
        List<Function> functions=Lists.newArrayList();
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
            log.warn("绑卡错误:"+errorResponse.getMessage(),ce);
            throw new ServiceException(ChannelBusinessErrorEnum.BIND_CARD_ERROR.getCode(),"绑卡异常,请重试");
        }catch (Exception e){
            log.warn("绑卡异常..",e);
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
                log.warn("绑卡保存代扣协议号异常..", e);
                throw new ServiceException(ChannelBusinessErrorEnum.SAVE_AGREENO_ERROR);
            }
        }
        saveCardAndUpdateUserInfo(cardInBo,cardResp.getCardId());
        return cardResp.getCardId();
    }

    /**
     * 根据用户信息尝试绑定银行卡。
     * 此方法通过调用银行的无验证码绑定接口来绑定银行卡。它首先检查用户是否已经绑定了银行卡，
     * 如果已经绑定，则直接返回绑定信息。如果没有绑定，则构造必要的请求参数，
     * 调用银行接口进行绑定，并保存绑定结果。
     *
     * @param cardInBo 包含用户绑定银行卡所需信息的对象。
     * @return 绑定银行卡后返回的卡ID。
     */
    @Override
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager")
    public String idempCompelBindCardV2(BindCardInBo cardInBo) {

        // 是否去除卡校验
        boolean removeVerifyCard = configsUtil.commonInGray(CommonGraySwitch.REMOVE_VERIFY_CARD, cardInBo.getChannel(), cardInBo.getUid());
        // 非true则校验
        if(BooleanUtils.isNotTrue(removeVerifyCard)){
            boolean verifyCard = false ;
            try {
                verifyCard = this.verifyCard(cardInBo);
            } catch (Exception e) {
                log.warn("验卡失败,payment服务异常", e);
                throw new ServiceException(ChannelBusinessErrorEnum.CARD_VALID_ERROR.getCode(),ChannelBusinessErrorEnum.CARD_VALID_ERROR.getMsg(),e);
            }
            if (!verifyCard) throw new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(),"四要素验证不通过");
        }

        // 查询当前用户是否已绑定银行卡
        BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardNo(cardInBo.getCuid(), cardInBo.getChannel(), cardInBo.getCardNo());
        // 判断用户是否已经签约
        boolean isSign = null != bindCard && StringUtils.equals(CardSignStatusEnum.Y.name() , bindCard.getSignStatus());
        if (isSign) {
            // 如果已签约，记录日志并返回银行卡ID
            log.info("bindCard用户ID:{}查询已经签约..", bindCard.getCuid());
            return bindCard.getCardId() ;
        }

        // 构建无验证码绑定银行卡的请求对象
        NoCodeBindCardReq noCodeBindCardReq = NoCodeBindCardReq.builder()
                .bizSerial(UuidUtil.randomUUID()) // 生成唯一业务序列号
                .uid(cardInBo.getUid()) // 用户ID
                .userName(cardInBo.getName()) // 用户姓名
                .bankMobile(cardInBo.getMobile()) // 银行预留手机号
                .cardNo(cardInBo.getCardNo()) // 银行卡号
                .cardType(CardTypeEnum.valueOf(StringUtils.defaultIfBlank(cardInBo.getCardType(), CardTypeEnum.DEBIT.name()))) // 卡类型，默认为借记卡
                .certificateNo(cardInBo.getCertificateNo()) // 证件号码
                .build();
        // 获取渠道参数
        JSONObject channelParam = configsUtil.getChannelParam(cardInBo.getChannel());
        // 根据渠道参数设置银行卡功能
        if(channelParam.containsKey("cardFunction") && StringUtils.isNotBlank(channelParam.getString("cardFunction"))){
            noCodeBindCardReq.setCardChannel(Function.valueOf(channelParam.getString("cardFunction")).name());
        } else {
            noCodeBindCardReq.setCardChannel(Function.BALANCE_TRANSFER.name());
        }

        // 处理协议信息，如果存在协议号
        if(StringUtils.isNotBlank(cardInBo.getAgreementNo())) {
            List<NoCodeBindCardReq.ContractInfo> contractInfoList = Lists.newArrayList();
            NoCodeBindCardReq.ContractInfo contractInfo = NoCodeBindCardReq.ContractInfo.builder()
                    .shareFund(cardInBo.getChannel()) // 渠道
                    .bankName(cardInBo.getBankName()) // 银行名称
                    .contractNo(cardInBo.getAgreementNo()) // 协议号
                    .thirdPartyChannel(cardInBo.getThirdPartyChannel()) // 第三方渠道
                    .needCheckContractNo(true) // 是否需要校验协议号
                    .merchId(channelParam.getString("merchId")) // 商户ID
                    .build();
            contractInfoList.add(contractInfo);
            noCodeBindCardReq.setContractInfoList(contractInfoList);
        }

        ConfirmNoCodeBindCardResp confirmNoCodeBindCardResp;

        try {
            // 调用银行接口进行无验证码绑定银行卡操作
            confirmNoCodeBindCardResp = bindCardFeignClient.noCodeBindCard(noCodeBindCardReq);
        } catch (Exception e) {
            log.warn("绑卡保存代扣协议号异常..", e);
            throw new ServiceException(ChannelBusinessErrorEnum.SAVE_AGREENO_ERROR);
        }

        if (Objects.isNull(confirmNoCodeBindCardResp) || !confirmNoCodeBindCardResp.getHbCode().equals(HBCode.HBCODE_SUCCESS_CODE.getCode())) {
            String msg = Optional.ofNullable(confirmNoCodeBindCardResp).map(BaseResp::getMessage).orElse(ChannelBusinessErrorEnum.SAVE_AGREENO_ERROR.getMsg());
            throw new ServiceException(ChannelBusinessErrorEnum.SAVE_AGREENO_ERROR.getCode(), msg);
        }

        // 保存银行卡信息并更新用户信息
        saveCardAndUpdateUserInfo(cardInBo, confirmNoCodeBindCardResp.getCardId());

        // 返回银行卡ID
        return confirmNoCodeBindCardResp.getCardId();
    }

    /**
     * 保存银行卡信息并更新用户信息
     *
     * @param cardInBo 银行卡绑定信息输入对象，包含银行卡绑定所需的各项信息
     * @param cardId 银行卡唯一标识，用于在系统内部标识银行卡
     */
    private void saveCardAndUpdateUserInfo(BindCardInBo cardInBo,String cardId){
        // 构建持久层实体BindCard，用于保存银行卡绑定信息
        BindCard card=new BindCard();
        card.setSerial(cardInBo.getSerial());
        card.setChannel(cardInBo.getChannel());
        card.setCuid(cardInBo.getCuid());
        card.setUid(cardInBo.getUid());
        card.setIdNo(cardInBo.getCertificateNo());
        card.setMobile(cardInBo.getMobile());
        card.setName(cardInBo.getName());
        card.setBankCardNo(cardInBo.getCardNo());
        card.setCardId(cardId);
        card.setCardType(cardInBo.getCardType());
        card.setBankCode(cardInBo.getBankCode());
        card.setBankName(cardInBo.getBankName());
        card.setBankAddress(cardInBo.getBankAddress());

        // 如果是信用卡类型，则额外保存信用卡额度信息，并设置签约状态为已签约
        if(StringUtils.equals(CardType.CREDIT.name(),cardInBo.getCardType())) {
            JSONObject extInfo=new JSONObject();
            extInfo.put("creditLimit",cardInBo.getCreditLimit());
            card.setExtInfo(extInfo.toJSONString());
            card.setSignStatus(CardSignStatusEnum.Y.name());
        }

        // 设置签约状态为已签约，此处默认所有银行卡绑定都视为已签约
        card.setSignStatus(CardSignStatusEnum.Y.name());
        card.setCreatedAt(new Date());
        card.setUpdatedAt(card.getCreatedAt());

        // 将银行卡绑定信息插入数据库
        bindCardLocalService.insertSelective(card);

        // 查询并获取用户信息，以便更新用户的默认借贷卡和还款卡信息
        UserInfo userInfo = userInfoWrapMapper
                .queryByUidAndChannel(card.getUid(),card.getChannel());

        // 构建更新用的UserInfo对象，设置需要更新的字段
        UserInfo update=new UserInfo();
        update.setId(userInfo.getId());
        update.setDefaultLendCard(cardInBo.getCardNo());
        update.setDefaultRepayCard(cardInBo.getCardNo());

        // 更新用户信息
        userInfoWrapMapper.updateByPrimaryKeySelective(update);
    }

    @Override
    public boolean setDefaultCard(String cuid,String channel,String cardNo) {

        UserInfo userInfo =userInfoWrapMapper.queryByCuidAndChannel(cuid,channel);
        if(null==userInfo){
            log.info("设置默认卡，渠道用户id:{} channel:{}未查询到..",cuid,channel);
            throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST);
        }
        UserInfo update=new UserInfo();
        update.setId(userInfo.getId());
        update.setDefaultLendCard(cardNo);
        update.setDefaultRepayCard(cardNo);
        int result=userInfoLocalService.updateByPrimaryKeySelective(update);

        return result>0;
    }

    @Override
    public boolean bindCard(BindCardInBo cardInBo) {
        String cuid=cardInBo.getCuid();
        String channel=cardInBo.getChannel();
        String cardNo=cardInBo.getCardNo();

        JSONObject channelParam=configsUtil.getChannelParam(channel);

        BindCard bindCard;
        //传递资方，根据资方获取绑卡
        if (StringUtils.isNotBlank(cardInBo.getAssetBank())) {
            bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardNoAndAssetBank(cuid, channel, cardNo, cardInBo.getAssetBank());
        } else {
            bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardNo(cuid, channel, cardNo);
        }

        boolean isSign=null!=bindCard&&StringUtils.equals(CardSignStatusEnum.Y.name(),bindCard.getSignStatus());
        log.info("绑卡用户id:{}渠道:{} 卡号:{} 签约:{}..", cuid,channel,cardNo,isSign);
        //查询签约状态，如果已经签约，提示已经绑定
        if (isSign) {
            log.info("bindCard用户ID:{}查询已经签约..", cuid);
            throw new ServiceException(ChannelBusinessErrorEnum.CARD_HAVE_SIGN);
        }
        String cardType=cardInBo.getCardType();
        final boolean skipPreBindCard = configsUtil.commonInGray(CommonGraySwitch.SKIP_PRE_BIND_CARD, channel, cardInBo.getSerial());
        PutCardResp cardResp = null;
        if (!skipPreBindCard) {
            CardForm cardForm = new CardForm();
            cardForm.setUid(cardInBo.getUid());
            if (StringUtils.equals(CardType.CREDIT.name(),cardType)) {
                cardForm.setCreditLimit(cardInBo.getCreditLimit());
            }
            cardForm.setCardNo(cardInBo.getCardNo());
            cardForm.setCardType(CardType.valueOf(cardInBo.getCardType()));
            cardForm.setFromAppName(cardInBo.getChannel());
            cardForm.setCertificateNo(cardInBo.getCertificateNo());
            cardForm.setCertificateType(1);
            cardForm.setMobile(cardInBo.getMobile());
            //2021-5-27新增，绑卡协议区分导致
            List<Function> functions=Lists.newArrayList();
            if(channelParam.containsKey("cardFunction") &&StringUtils.isNotBlank(channelParam.getString("cardFunction"))){
                functions.add(Function.valueOf(channelParam.getString("cardFunction")));
            }else{
                functions.add(Function.BALANCE_TRANSFER);
            }
            cardForm.setFunctions(functions);
            cardForm.setUname(cardInBo.getName());
            try {
                cardResp=cardFeignClient.putCard(cardForm);
            }catch (HttpClientException ce){
                ErrorResponse errorResponse =ce.getErrorResponse();
                log.warn("绑卡错误:{}..",errorResponse.getMessage(),ce);
                throw new ServiceException(ChannelBusinessErrorEnum.BIND_CARD_ERROR.getCode(),errorResponse.getMessage());
            }catch (Exception e){
                log.warn("绑卡异常..",e);
                throw new ServiceException(ChannelBusinessErrorEnum.BIND_CARD_ERROR);
            }
            if(null==cardResp|| StringUtils.isBlank(cardResp.getCardId())){
                return false;
            }
        }
        BindCard card=new BindCard();
        card.setSerial(cardInBo.getSerial());
        card.setChannel(cardInBo.getChannel());
        card.setCuid(cardInBo.getCuid());
        card.setUid(cardInBo.getUid());
        card.setIdNo(cardInBo.getCertificateNo());
        card.setMobile(cardInBo.getMobile());
        card.setName(cardInBo.getName());
        card.setBankCardNo(cardInBo.getCardNo());
        card.setCardId(Optional.ofNullable(cardResp).map(PutCardResp::getCardId).orElse(null));
        card.setCardType(cardType);
        card.setBankCode(cardInBo.getBankCode());
        card.setBankName(cardInBo.getBankName());
        card.setBankAddress(cardInBo.getBankAddress());
        //保存businessType
        card.setBusType(cardInBo.getBusinessType());
        if(StringUtils.equals(CardType.CREDIT.name(),cardType)) {
            JSONObject extInfo=new JSONObject();
            extInfo.put("creditLimit",cardInBo.getCreditLimit());
            card.setExtInfo(extInfo.toJSONString());
            card.setSignStatus(CardSignStatusEnum.Y.name());
        }else {
            card.setSignStatus(CardSignStatusEnum.N.name());
        }
        Date cur = new Date();
        card.setUpdatedAt(cur);
        if( null != bindCard ){
            card.setId(bindCard.getId());
            bindCardLocalService.updateByPrimaryKeySelective(card);
        } else {
            log.info("开始插入绑卡记录：{},时间是：{}",JSON.toJSON(card),System.currentTimeMillis());
            card.setCreatedAt(cur);
            bindCardLocalService.insertSelective(card);
        }
        return true;
    }

    @Override
    public boolean bindCardV2(BindCardInBo cardInBo) {
        String cuid=cardInBo.getCuid();
        String channel=cardInBo.getChannel();
        String cardNo=cardInBo.getCardNo();
        String assetBank = cardInBo.getAssetBank();
        String uid = cardInBo.getUid();
        ChannelConfig channelConfig = configsUtil.fetchChannelConfig(channel, uid, CommonGraySwitch.BINDING_CARD_CONFIG);
        CardConfig cardConfig = channelConfig.getCardConfig();
        // 兼容上游不传assetBank
        if (StringUtils.isBlank(assetBank) && !SystemChannel.contain(channel) && !SecondBindCardChannel.contain(channel)) {
            //传递资方，根据资方获取绑卡
            List<LendOrder> lendOrderSuccess = lendBasicService.findAllByLendingOrderASC(uid, channel);
            if (CollectionUtils.isNotEmpty(lendOrderSuccess)) {
                LendOrder lendOrder = lendOrderSuccess.get(0);
                LendOrderExt lendOrderExt = lendBasicService.queryExtBySerialAndChannel(lendOrder.getSerial(), lendOrder.getChannel());
                assetBank = lendOrderExt.getBank();
            }
        }

        //传递资方，根据资方获取绑卡
        BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardNoAndAssetBank(cuid, channel, cardNo, StringUtils.defaultString(assetBank, CommonConsts.PAYMENT_BIND_CARD));
        boolean isSign = null != bindCard && StringUtils.equals(CardSignStatusEnum.Y.name(), bindCard.getSignStatus());
        log.info("绑卡用户id:{}渠道:{} 卡号:{} 签约:{}..", cuid,channel,cardNo,isSign);
        //查询签约状态，如果已经签约，提示已经绑定,支持渠道通知配置跳过校验
        boolean signedAndSendCode = cardConfig.isSignedAndSendCode();
        if (isSign && !signedAndSendCode) {
            log.info("bindCard用户ID:{}查询已经签约..", cuid);
            throw new ServiceException(ChannelBusinessErrorEnum.CARD_HAVE_SIGN);
        }
        // 未签约才通知card绑卡
        final boolean skipPreBindCard = configsUtil.commonInGray(CommonGraySwitch.SKIP_PRE_BIND_CARD, channel, cardInBo.getSerial());
        String cardType = cardInBo.getCardType();
        PutCardResp cardResp=null;
        if (!isSign && !skipPreBindCard) {
            CardForm cardForm = new CardForm();
            cardForm.setUid(cardInBo.getUid());
            if (StringUtils.equals(CardType.CREDIT.name(),cardType)) {
                cardForm.setCreditLimit(cardInBo.getCreditLimit());
            }
            cardForm.setCardNo(cardInBo.getCardNo());
            cardForm.setCardType(CardType.valueOf(cardInBo.getCardType()));
            cardForm.setFromAppName(cardInBo.getChannel());
            cardForm.setCertificateNo(cardInBo.getCertificateNo());
            cardForm.setCertificateType(1);
            cardForm.setMobile(cardInBo.getMobile());
            //2021-5-27新增，绑卡协议区分导致
            List<Function> functions=Lists.newArrayList();
            if(StringUtils.isNotBlank(cardConfig.getCardFunction())){
                functions.add(Function.valueOf(cardConfig.getCardFunction()));
            }else{
                functions.add(Function.BALANCE_TRANSFER);
            }
            cardForm.setFunctions(functions);
            cardForm.setUname(cardInBo.getName());
            try {
                cardResp=cardFeignClient.putCard(cardForm);
            }catch (HttpClientException ce){
                ErrorResponse errorResponse =ce.getErrorResponse();
                log.warn("绑卡错误:{}..",errorResponse.getMessage(),ce);
                throw new ServiceException(ChannelBusinessErrorEnum.BIND_CARD_ERROR.getCode(),errorResponse.getMessage());
            }catch (Exception e){
                log.warn("绑卡异常..",e);
                throw new ServiceException(ChannelBusinessErrorEnum.BIND_CARD_ERROR);
            }
            if(null==cardResp|| StringUtils.isBlank(cardResp.getCardId())){
                return false;
            }
        }
        BindCard card=new BindCard();
        card.setSerial(cardInBo.getSerial());
        card.setChannel(cardInBo.getChannel());
        card.setCuid(cardInBo.getCuid());
        card.setUid(cardInBo.getUid());
        card.setIdNo(cardInBo.getCertificateNo());
        card.setMobile(cardInBo.getMobile());
        card.setName(cardInBo.getName());
        card.setBankCardNo(cardInBo.getCardNo());
        card.setCardId(Optional.ofNullable(cardResp).map(PutCardResp::getCardId).orElse(null));
        card.setCardType(cardType);
        card.setBankCode(cardInBo.getBankCode());
        card.setBankName(cardInBo.getBankName());
        card.setBankAddress(cardInBo.getBankAddress());
        //保存businessType
        card.setBusType(cardInBo.getBusinessType());
        if(StringUtils.equals(CardType.CREDIT.name(),cardType)) {
            JSONObject extInfo=new JSONObject();
            extInfo.put("creditLimit",cardInBo.getCreditLimit());
            card.setExtInfo(extInfo.toJSONString());
            card.setSignStatus(CardSignStatusEnum.Y.name());
        }else {
            card.setSignStatus(CardSignStatusEnum.N.name());
        }
        Date cur = new Date();
        card.setUpdatedAt(cur);
        card.setAssetBank(StringUtils.defaultString(assetBank, CommonConsts.PAYMENT_BIND_CARD));
        card.setThirdOrderNo(cardInBo.getThirdOrderNo());
        card.setRepaySerial(cardInBo.getRepaySerial());
        if( null != bindCard ){
            card.setId(bindCard.getId());
            card.setCardId(bindCard.getCardId());
            card.setSignStatus(bindCard.getSignStatus());
            bindCardLocalService.updateByPrimaryKeySelective(card);
        } else {
            log.info("开始插入绑卡记录：{},时间是：{}",JSON.toJSON(card),System.currentTimeMillis());
            card.setCreatedAt(cur);
            if (!skipPreBindCard) {
                PreconditionUtil.checkArgument(StringUtils.isNotBlank(card.getCardId()),
                        () -> new ServiceException(ChannelBusinessErrorEnum.BIND_CARD_ERROR.getCode(), "cardId is null"));
            }
            bindCardLocalService.insertSelective(card);
        }
        // 是否灰度
        boolean isSupportVerifyCardInfo = configsUtil.commonInGray(CommonGraySwitch.VERIFY_SUPPORT_CARD_INFO, channel, card.getBankCardNo());
        if (isSupportVerifyCardInfo) {
            BindCardInfoBo binSupportBo = cardBasicServiceImpl.verifySupportBankInfo(new BindCardInfoBo().
                    setCardNo(card.getBankCardNo())
                    .setAssetBank(card.getAssetBank()));
            card.setExtInfo(JSON.toJSONString(binSupportBo));
            bindCardLocalService.updateByPrimaryKeySelective(card);
            if (!binSupportBo.isVerifySupport()) {
                log.warn("绑卡用户ID:{}查询不支持的银行:{}..", cuid, binSupportBo.getMsg());
                throw new ServiceException(ChannelBusinessErrorEnum.NOT_SUPPORT_BANK.getCode(), binSupportBo.getMsg());
            }
        }
        return true;
    }

    @Override
    public boolean bindCardWithoutUid(BindCardInBo cardInBo) {
        String cuid = cardInBo.getCuid();
        String channel = cardInBo.getChannel();
        String cardNo = cardInBo.getCardNo();
        String cardType = cardInBo.getCardType();

        // 根据资方获取绑卡,无uid绑卡时默认绑定payment
        BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardNoAndAssetBank(cuid, channel, cardNo, CommonConsts.PAYMENT_BIND_CARD);
        boolean isSign = null != bindCard && StringUtils.equals(CardSignStatusEnum.Y.name(), bindCard.getSignStatus());
        log.info("绑卡用户id:{}渠道:{} 卡号:{} 签约:{}..", cuid, channel, cardNo, isSign);
        // 查询签约状态，如果已经签约，提示已经绑定,支持渠道通知配置跳过校验
        ChannelConfig channelConfig = configsUtil.fetchChannelConfig(channel, null, CommonGraySwitch.BINDING_CARD_CONFIG);
        final CardConfig cardConfig = channelConfig.getCardConfig();
        boolean signedAndSendCode = cardConfig.isSignedAndSendCode();
        if (isSign && !signedAndSendCode) {
            log.info("bindCard用户ID:{}查询已经签约..", cuid);
            throw new ServiceException(ChannelBusinessErrorEnum.CARD_HAVE_SIGN);
        }
        // 保存绑卡记录
        BindCard card = new BindCard();
        card.setSerial(cardInBo.getSerial());
        card.setChannel(cardInBo.getChannel());
        card.setCuid(cardInBo.getCuid());
        card.setUid(cardInBo.getUid());
        card.setIdNo(cardInBo.getCertificateNo());
        card.setMobile(cardInBo.getMobile());
        card.setName(cardInBo.getName());
        card.setBankCardNo(cardInBo.getCardNo());
        card.setCardType(cardType);
        card.setBankCode(cardInBo.getBankCode());
        card.setBankName(cardInBo.getBankName());
        card.setBankAddress(cardInBo.getBankAddress());
        card.setBusType(cardInBo.getBusinessType());
        card.setSignStatus(CardSignStatusEnum.N.name());
        Date cur = new Date();
        card.setUpdatedAt(cur);
        card.setAssetBank(CommonConsts.PAYMENT_BIND_CARD);
        card.setThirdOrderNo(cardInBo.getThirdOrderNo());
        card.setRepaySerial(cardInBo.getRepaySerial());
        card.setLendScene(LendScene.PRE_LEND.name());
        card.setSignNum(0);
        if (null != bindCard) {
            card.setId(bindCard.getId());
            card.setCardId(null);
            card.setCreatedAt(bindCard.getCreatedAt() != null ? bindCard.getCreatedAt() : cur);
            card.setSignStatus(bindCard.getSignStatus());
            card.setSignNum(bindCard.getSignNum());
            card.setExtInfo(bindCard.getExtInfo());
            bindCardLocalService.updateByPrimaryKey(card);
        } else {
            log.info("开始插入绑卡记录：{},时间是：{}", JSON.toJSON(card), System.currentTimeMillis());
            card.setCreatedAt(cur);
            bindCardLocalService.insertSelective(card);
        }
        return true;
    }


    /**
     * 无uid验码，验码成功将验码流水号放入当前绑卡记录extInfo
     *
     * @param thisBindCard 当前绑卡记录
     */
    private void saveVerifyBizSerialWhenNoUidSign(BindCard thisBindCard) {
        // 绑卡对象不存在 or 绑卡ID不存在 or 验证流水号不存在，不做处理
        if (thisBindCard == null || thisBindCard.getId() == null|| StringUtils.isBlank(thisBindCard.getVerifySerial())) {
            return;
        }
        // 源绑卡纪录中，包含的无cardId验码流水号
        List<String> noCardIdVerifySerials = new ArrayList<>();

        // 获取源绑卡纪录中拓展参数保存的无cardId验码流水号
        String extInfo = thisBindCard.getExtInfo();
        List<String> extInfoNoCardIdVerifySerials = getNoCardIdVerifySerial(extInfo);
        if (CollectionUtils.isNotEmpty(extInfoNoCardIdVerifySerials)) {
            noCardIdVerifySerials.addAll(extInfoNoCardIdVerifySerials);
        }
        noCardIdVerifySerials.add(thisBindCard.getVerifySerial());
        noCardIdVerifySerials = noCardIdVerifySerials.stream().distinct().collect(Collectors.toList());

        JSONObject thisExtInfoJson = null;
        if (StringUtils.isNotBlank(extInfo)) {
            thisExtInfoJson = JSON.parseObject(extInfo);
        }
        if (thisExtInfoJson == null) {
            thisExtInfoJson = new JSONObject();
        }

        // 添加无cardId验码流水号到当前绑卡纪录拓展参数中
        thisExtInfoJson.put(NO_CARD_ID_VERIFY_SERIALS, String.join(",", noCardIdVerifySerials));
        thisBindCard.setExtInfo(thisExtInfoJson.toJSONString());

        // 更新拓展字段
        BindCard updateCard = new BindCard();
        updateCard.setId(thisBindCard.getId());
        updateCard.setExtInfo(thisBindCard.getExtInfo());
        bindCardWrapMapper.updateByPrimaryKeySelective(updateCard);
    }

    /**
     * 从绑卡拓展信息中获取无cardId的验码流水号
     *
     * @param extInfo 绑卡拓展信息
     * @return 无cardId的验码流水号
     */
    private List<String> getNoCardIdVerifySerial(String extInfo) {
        if (StringUtils.isBlank(extInfo)) {
            return Collections.emptyList();
        }
        JSONObject extInfoJson = JSON.parseObject(extInfo);
        if (extInfoJson == null) {
            return Collections.emptyList();
        }
        String noCardIdVerifySerial = extInfoJson.getString(NO_CARD_ID_VERIFY_SERIALS);
        if (StringUtils.isBlank(noCardIdVerifySerial)) {
            return Collections.emptyList();
        }
        return Arrays.asList(noCardIdVerifySerial.split(","));
    }

    @Override
    public boolean verifyCard(BindCardInBo cardInBo) {
        String cardType=cardInBo.getCardType();

        if(StringUtils.equals(CardType.CREDIT.name(),cardType)){
            boolean isVerify=verifyCreditCard(cardInBo.getCardNo());
            log.info("信用卡校验卡号:{} 结果:{}..", cardInBo.getCardNo(),isVerify);
            if(!isVerify){
                throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_CARD_ERROR);
            }
        }
        ValidationReq validationReq = ValidationReq.builder()
                .uid(cardInBo.getUid())
                .name(cardInBo.getName())
                .bizCode(VALID_CARD_BIZ_CODE)
                .cardType(cardType)
                .cardNo(cardInBo.getCardNo())
                .certificateNo(cardInBo.getCertificateNo())
                .certificateType(cardInBo.getCertificateType())
                .mobile(cardInBo.getMobile()).build();
        log.info("绑卡 cardValidationNotException validationReq={}",JSONObject.toJSONString(validationReq));
        ValidationResultResp validateCardResult = paymentFeignClient.cardValidationNotException(validationReq);

        log.info("绑卡用户id:{} 卡号:{} 结果:{}..", cardInBo.getUid(),cardInBo.getCardNo(),JSONObject.toJSONString(validateCardResult));

        return null!=validateCardResult&&ValidationResultStatus.SUCCESS.equals(validateCardResult.getStatus());
    }

    @Override
    public ValidationResultResp verifyCardV2(BindCardInBo cardInBo) {
        String cardType=cardInBo.getCardType();
        if(StringUtils.equals(CardType.CREDIT.name(),cardType)){
            boolean isVerify=verifyCreditCard(cardInBo.getCardNo());
            log.info("信用卡校验卡号:{} 结果:{}..", cardInBo.getCardNo(),isVerify);
            if(!isVerify){
                throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_CARD_ERROR);
            }
        }
        ValidationReq validationReq = ValidationReq.builder()
                .uid(cardInBo.getUid())
                .name(cardInBo.getName())
                .bizCode(VALID_CARD_BIZ_CODE)
                .cardType(cardType)
                .cardNo(cardInBo.getCardNo())
                .certificateNo(cardInBo.getCertificateNo())
                .certificateType(cardInBo.getCertificateType())
                .mobile(cardInBo.getMobile()).build();
        log.info("绑卡 cardValidationNotException validationReq={}",JSONObject.toJSONString(validationReq));
        ValidationResultResp validateCardResult = paymentFeignClient.cardValidationNotException(validationReq);
        log.info("绑卡用户id:{} 卡号:{} 结果:{}..", cardInBo.getUid(),cardInBo.getCardNo(),JSONObject.toJSONString(validateCardResult));
        return validateCardResult;
    }

    /**获取银行名称**/
    public boolean  verifyCreditCard(String cardNo) {
        try {
            Map<String,String> result=paymentFeignClient.bankName(cardNo, CardType.CREDIT.name());
            if(MapUtils.isEmpty(result)||StringUtils.isBlank(result.get("bankName"))){
                return false;
            }
        } catch (Exception e) {
            log.error("信用卡银行名称获取失败，cardNo is {}",cardNo,e);
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_CARD_ERROR);
        }

        return true;
    }


    @Override
    public String sendCardSigningCode(BindCardInBo bindCardInBo){
        String channel =bindCardInBo.getChannel();
        JSONObject channelParam=configsUtil.getChannelParam(channel);
        String uid=bindCardInBo.getUid();
        String assetBank = null ;
        //传递资方，根据资方获取绑卡
        if (StringUtils.isNotBlank(bindCardInBo.getAssetBank())) {
            assetBank = bindCardInBo.getAssetBank();
        } else {
            ///////20211110修改逻辑，贷后绑卡无需调用 lendroute接口
            List<LendOrder> lendOrderSuccess = lendBasicService.findAllByLendingOrderASC(uid, channel);
            if (lendOrderSuccess.isEmpty()) {
                //没有在贷订单，资方为空，指定vCodeChannel为PAYMENT
            } else {
                LendOrder lendOrder = lendOrderSuccess.get(0);
                LendOrderExt lendOrderExt = lendBasicService
                        .queryExtBySerialAndChannel(lendOrder.getSerial(), lendOrder.getChannel());
                assetBank = lendOrderExt.getBank();
            }
        }

        //调用cardEngine绑定协议支持自动扣款
        PreBindDebitCardReq preBindDebitCardReq = new PreBindDebitCardReq();

        if(StringUtils.isBlank(assetBank)){
            preBindDebitCardReq.setVCodeChannel(SignCardChannelCode.PAYMENT);
        }

        preBindDebitCardReq.setUid(uid);
        preBindDebitCardReq.setRequestSource(channel);
        preBindDebitCardReq.setCardNo(bindCardInBo.getCardNo());
        preBindDebitCardReq.setIdNo(bindCardInBo.getCertificateNo());
        preBindDebitCardReq.setMobile(bindCardInBo.getMobile());
        preBindDebitCardReq.setUserName(bindCardInBo.getName());
        preBindDebitCardReq.setDefaultCard(true);
        preBindDebitCardReq.setVCodeLength(6);
        preBindDebitCardReq.setAssetBank(assetBank);
        preBindDebitCardReq.setBizType(BizTypeCode.valueOf(configsUtil.getChannelBusinessType(channel)));

        preBindDebitCardReq.setMustSendVCode(true);
        //2020-5-14 默认卡隔离新增systemNocode参数
        if(channelParam.containsKey("cardSystemCode") && StringUtils.isNotBlank(channelParam.getString("cardSystemCode"))){
            String cardSystemCode=channelParam.getString("cardSystemCode");
            preBindDebitCardReq.setSystemNo(SystemNoCode.valueOf(cardSystemCode));
        }
        String scene = StringUtils.defaultIfBlank(bindCardInBo.getScene(), "LEND_SUBMIT");
        List<String> repaymentList = CollectionUtils.isEmpty(bindCardInBo.getRepaymentList()) ? new ArrayList<String>() : bindCardInBo.getRepaymentList();
        //如果资方不为空，资方签约需要传递扩展信息
        Map<String, Object> extend = new HashMap<>();
        extend.put("repaymentList", repaymentList);
        extend.put("scene", scene);
        preBindDebitCardReq.setExtend(extend);
        PreBindDebitCardResp preBindDebitCardResp = signDebitCardFeignClient.preBindDebitCard(preBindDebitCardReq);
        log.info("发送签约短信->用户id:{} 卡号:{} ", bindCardInBo.getUid(),bindCardInBo.getCardNo(),JSONObject.toJSONString(preBindDebitCardResp));
        if (preBindDebitCardResp == null || SignCardResultCode.SUCCESS != preBindDebitCardResp.getStatus()) {
            log.info("bincard->用户ID:{}签约失败..", uid);
            String errMsg = StringUtils.defaultString((preBindDebitCardResp == null)?"":preBindDebitCardResp.getMessage(),
            		ChannelBusinessErrorEnum.SINGING_ERROR.getMsg());
            throw new ServiceException(ChannelBusinessErrorEnum.SINGING_ERROR.getCode(),errMsg);
        }
        List<BindCard> bindCards = bindCardLocalService.findAllByBankCnAndChannelAndSerialOrderByUpDesc(channel,
        		bindCardInBo.getCardNo() , bindCardInBo.getSerial());
        if (null == bindCards || bindCards.isEmpty())
        	throw new ServiceException(ChannelBusinessErrorEnum.SINGING_ERROR.getCode(),"参数非法");
        BindCard bindCardPer = bindCards.get(0);
        //发送短信成功后，插入vcode表，如果渠道需要校验短信发送间隔即可直接校验
        vcodeService.saveSeqNo(bindCardInBo.getMobile(), preBindDebitCardResp.getSeqNo(), VcodeTemplateEnum.BIND_DEBIT.name(),
        		String.valueOf(bindCardPer.getId()),channel);
        BindCard bindCard = new BindCard();
        bindCard.setId(bindCardPer.getId());
        bindCard.setAssetBank(StringUtils.defaultIfBlank(assetBank, "PAYMENT"));
        bindCard.setUpdatedAt(new Date());
        bindCardLocalService.updateByPrimaryKeySelective(bindCard);
        return preBindDebitCardResp.getSeqNo();
    }

    /**
     * 发送签约绑卡动码V2
     * 绑卡从cardengine切换到paymentengine
     * 不再区分轻重资产
     *
     * @param bindCardInBo
     * @return
     */
    @Override
    public String sendCardSigningCodeV2(BindCardInBo bindCardInBo) {
        String channel = bindCardInBo.getChannel();
        String uid = bindCardInBo.getUid();
        String cardNo = bindCardInBo.getCardNo();
        String assetBank = bindCardInBo.getAssetBank();
        String assetId = bindCardInBo.getAssetId();
        String cuid = bindCardInBo.getCuid();

        // 兼容上游不传assetBank
        if (StringUtils.isBlank(assetBank) && !SystemChannel.contain(channel) && !SecondBindCardChannel.contain(channel)) {
            //传递资方，根据资方获取绑卡
            List<LendOrder> lendOrderSuccess = lendBasicService.findAllByLendingOrderASC(uid, channel);
            if (CollectionUtils.isNotEmpty(lendOrderSuccess)) {
                LendOrder lendOrder = lendOrderSuccess.get(0);
                LendOrderExt lendOrderExt = lendBasicService.queryExtBySerialAndChannel(lendOrder.getSerial(), lendOrder.getChannel());
                assetBank = lendOrderExt.getBank();
                assetId = lendOrderExt.getAssetId();
            }
        }

        //调用paymentengine发送短信验证码
        TryBindCardReq tryBindCardReq = new TryBindCardReq();
        tryBindCardReq.setBizSerial(this.getBindCardSerial(bindCardInBo.getSerial(), channel));
        tryBindCardReq.setUid(bindCardInBo.getUid());
        tryBindCardReq.setCardNo(cardNo);
        tryBindCardReq.setCertificateType(CertificateType.ID_CARD);
        tryBindCardReq.setCertificateNo(bindCardInBo.getCertificateNo());
        tryBindCardReq.setBankMobile(bindCardInBo.getMobile());
        tryBindCardReq.setTransType(TransTypeEnum.BIND_CARD);
        tryBindCardReq.setSubTransType(SignCardTypeEnum.AGREEMENT);
        tryBindCardReq.setSceneCode(SceneCodeEnum.LEND);
        tryBindCardReq.setCardChannel(Function.valueOf(channel));
        tryBindCardReq.setBusiType(getBusinessType(channel, bindCardInBo.getBusinessType()));
        // 兼容VIVO二次绑卡和其他二次绑卡,assetBank和assetId不传表示指定绑定PAYMENT
        if (!CommonConsts.PAYMENT_BIND_CARD.equals(assetBank) && StringUtils.isNotBlank(assetBank)) {
            tryBindCardReq.setAssetBank(BankEnum.valueOf(assetBank));
            PreconditionUtil.checkArgument(StringUtils.isNotBlank(assetId), () -> {
                log.info("assetId为空:{}渠道:{}", cuid, channel);
                return new ServiceException(ChannelBusinessErrorEnum.SINGING_ERROR.getCode(), "参数非法");
            });
            tryBindCardReq.setAssetId(assetId);
        }
        tryBindCardReq.setRequestSource(CommonConsts.REQUEST_SOURCE);
        tryBindCardReq.setVerifyType(VerifyTypeEnum.SMS_TEXT);
        tryBindCardReq.setUserName(bindCardInBo.getName());
        TryBindCardResp tryBindCardResp;
        log.info("发送payment签约短信->用户id:{} 卡号:{}  资方 {} ", tryBindCardReq.getUid(), tryBindCardReq.getCardNo(), tryBindCardReq.getAssetBank());
        tryBindCardResp = paymentDelegator.tryBindCard(tryBindCardReq);
        // 银行卡绑定申请提交失败
        PreconditionUtil.checkArgument(tryBindCardResp != null, () -> new ServiceException(ChannelBusinessErrorEnum.SINGING_ERROR));
        PreconditionUtil.checkArgument(!PaymentBindCardCode.paymentBindCardSystemError(tryBindCardResp.getHbCode()),
                () -> new ServiceException(ChannelBusinessErrorEnum.BIND_CARD_SYSTEM_ERROR.getCode(), tryBindCardResp.getMessage()));
        PreconditionUtil.checkArgument(PaymentBindCardCode.paymentBindCardSuccess(tryBindCardResp.getHbCode()),
                () -> new ServiceException(ChannelBusinessErrorEnum.SINGING_ERROR.getCode(), tryBindCardResp.getMessage()));
        // 获取绑卡记录
        List<BindCard> bindCards = bindCardLocalService.findAllByBankCnAndChannelAndSerialOrderByUpDesc(channel,
                bindCardInBo.getCardNo(), bindCardInBo.getSerial());
        PreconditionUtil.checkArgument(CollectionUtils.isNotEmpty(bindCards), () -> new ServiceException(ChannelBusinessErrorEnum.SINGING_ERROR.getCode(), "参数非法"));
        BindCard bindCardPer = bindCards.get(0);
        String seqNo;
        if (PaymentBindCardCode.BIND_CARD_TRY_BOUND.getHbCode().equals(tryBindCardResp.getHbCode())) {
            // 调用vcode兜底发码
            seqNo = vcodeService.sendCodeV2(bindCardInBo.getMobile(), VcodeTemplateEnum.BIND_DEBIT, Meta.SmsType.SMS.name(), String.valueOf(bindCardPer.getId()));
        } else {
            PreconditionUtil.checkArgument(StringUtils.isNotBlank(tryBindCardResp.getVerifySerial()), () -> new ServiceException(ChannelBusinessErrorEnum.SINGING_ERROR.getCode(), "动码序列号为空"));
            seqNo = VcodePreFix.PAYMENT.getPrefix() + tryBindCardResp.getVerifySerial();
            vcodeService.saveSeqNo(bindCardInBo.getMobile(), seqNo, VcodeTemplateEnum.BIND_DEBIT.name(),String.valueOf(bindCardPer.getId()), channel);
        }
        BindCard bindCard = new BindCard();
        bindCard.setId(bindCardPer.getId());
        bindCard.setAssetBank(StringUtils.defaultString(assetBank, CommonConsts.PAYMENT_BIND_CARD));
        bindCard.setUpdatedAt(new Date());
        bindCard.setTransSerial(StringUtils.isNotBlank(tryBindCardResp.getTransSerial())?tryBindCardResp.getTransSerial():tryBindCardResp.getBizSerial());
        bindCard.setVerifySerial(tryBindCardResp.getVerifySerial());
        bindCard.setVerifyToken(tryBindCardResp.getVerifyToken());
        bindCardLocalService.updateByPrimaryKeySelective(bindCard);
        return seqNo;
    }

    private BusinessTypeEnum getBusinessType(String channel, String businessType) {
        try {
            if (StringUtils.isNotBlank(businessType)) {
                return BusinessTypeEnum.valueOf(businessType);
            }
            JSONObject channelParams = configs.getChannelParams().get(channel);
            if (channelParams == null) {
                log.warn("渠道:{}不存在渠道参数", channel);
                throw new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "渠道参数不存在");
            }
            if (!channelParams.containsKey(BUSINESS_TYPE)) {
                log.warn("渠道:{}未配置资产类型参数", channel);
                throw new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "渠道未配置资产类型参数");
            }
            JSONArray businessTypeArray = channelParams.getJSONArray(BUSINESS_TYPE);
            if (businessTypeArray == null || businessTypeArray.isEmpty()) {
                log.warn("渠道:{}资产类型参数配置为空", channel);
                throw new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "渠道资产类型参数配置为空");
            }
            String channelBusinessType = businessTypeArray.getString(0);
            if (StringUtils.isBlank(channelBusinessType)) {
                log.warn("渠道:{}资产类型参数配置错误，不能为空", channel);
                throw new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "渠道资产类型参数配置错误");
            }
            return BusinessTypeEnum.valueOf(channelBusinessType);
        } catch (Exception e) {
            log.error("获取资产类型失败，渠道:{}， businessType:{}", channel, businessType, e);
            throw new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "获取资产类型失败");
        }
    }

    @Override
    public String sendCardSigningCodeWithoutUid(BindCardInBo bindCardInBo) {
        String channel = bindCardInBo.getChannel();
        String cardNo = bindCardInBo.getCardNo();
        String cuid = bindCardInBo.getCuid();
        log.info("发送paymentEngine无uid签约短信->用户id:{} 卡号:{}  渠道 {} ", cuid, cardNo, channel);
        //调用paymentengine发送短信验证码
        final String bizSerial = UuidUtil.uuid();
        TrySignContractReq trySignContractReq = new TrySignContractReq();
        trySignContractReq.setBizSerial(bizSerial);
        trySignContractReq.setCardNo(cardNo);
        trySignContractReq.setCertificateType(CertificateType.ID_CARD);
        trySignContractReq.setCertificateNo(bindCardInBo.getCertificateNo());
        trySignContractReq.setUserName(bindCardInBo.getName());
        trySignContractReq.setBankMobile(bindCardInBo.getMobile());
        trySignContractReq.setSceneCode(SceneCodeEnum.LEND);
        trySignContractReq.setCardChannel(channel);
        trySignContractReq.setBusiType(BusinessTypeEnum.valueOf(bindCardInBo.getBusinessType()));
        trySignContractReq.setRequestSource(CommonConsts.REQUEST_SOURCE);
        final TrySignContractResp trySignContractResp = paymentEngineDelegator.trySignContract(trySignContractReq);
        // 绑定结果判断
        PreconditionUtil.checkArgument(trySignContractResp != null, () -> new ServiceException(ChannelBusinessErrorEnum.SINGING_ERROR));
        PreconditionUtil.checkArgument(PaymentBindCardCode.paymentBindCardSuccess(trySignContractResp.getHbCode()),
                () -> new ServiceException(ChannelBusinessErrorEnum.SINGING_ERROR.getCode(), trySignContractResp.getMessage()));
        PreconditionUtil.checkArgument(TransStatus.INIT.name().equals(trySignContractResp.getTransStatus()) || TransStatus.PROCESSING.name().equals(trySignContractResp.getTransStatus()),
                () -> new ServiceException(ChannelBusinessErrorEnum.SINGING_ERROR.getCode(), trySignContractResp.getMessage()));
        // 获取绑卡记录
        List<BindCard> bindCards = bindCardLocalService.findAllByBankCnAndChannelAndSerialOrderByUpDesc(channel,
                bindCardInBo.getCardNo(), bindCardInBo.getSerial());
        PreconditionUtil.checkArgument(CollectionUtils.isNotEmpty(bindCards), () -> new ServiceException(ChannelBusinessErrorEnum.SINGING_ERROR.getCode(), "参数非法"));
        BindCard bindCardPer = bindCards.get(0);
        String seqNo;
        if (PaymentBindCardCode.BIND_CARD_TRY_BOUND.getHbCode().equals(trySignContractResp.getHbCode())) {
            // 调用vcode兜底发码
            seqNo = vcodeService.sendCodeV2(bindCardInBo.getMobile(), VcodeTemplateEnum.BIND_DEBIT, Meta.SmsType.SMS.name(), String.valueOf(bindCardPer.getId()));
        } else {
            PreconditionUtil.checkArgument(StringUtils.isNotBlank(trySignContractResp.getTransSerial()), () -> new ServiceException(ChannelBusinessErrorEnum.SINGING_ERROR.getCode(), "动码序列号为空"));
            seqNo = VcodePreFix.PAYMENT.getPrefix() + trySignContractResp.getTransSerial();
            vcodeService.saveSeqNo(bindCardInBo.getMobile(), seqNo, VcodeTemplateEnum.BIND_DEBIT.name(), String.valueOf(bindCardPer.getId()), channel);
        }
        BindCard bindCard = new BindCard();
        bindCard.setId(bindCardPer.getId());
        bindCard.setAssetBank(CommonConsts.PAYMENT_BIND_CARD);
        bindCard.setUpdatedAt(new Date());
        bindCard.setTransSerial(seqNo);
        bindCard.setVerifySerial(bizSerial);
        bindCardLocalService.updateByPrimaryKeySelective(bindCard);
        return seqNo;
    }

    /**
     * 获取发送短信业务流水号
     * @param serial
     * @param channel
     * @return
     */
    private String getBindCardSerial(String serial, String channel) {
        final boolean inGray = configsUtil.commonInGray(CommonGraySwitch.LEND_BIND_CARD_SERIAL_GUID, channel, serial);
        if (inGray) {
            return UuidUtil.uuid();
        }
        return serial;
    }


    /**
     * 轻资产发送短信验证码
     */
    @Override
    public String sendLightCardSigningCode(BindCardInBo cardInBo) {
        String cuid = cardInBo.getCuid();
        String channel = cardInBo.getChannel();
        String cardNo = cardInBo.getCardNo();

        JSONObject channelParam = configsUtil.getChannelParam(channel);

        BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardNo(cuid, channel, cardNo);
        //查找轻资产卡片是否已经签约，目前只考虑轻资产一家的情况，不区分轻资产资方
        boolean isSign = (null != bindCard && CardSignStatusEnum.Y.name().equals(bindCard.getSignStatus()));
        log.info("绑卡用户id:{}渠道:{} 卡号:{} 签约:{}..", cuid, channel, cardNo, isSign);
        //查询签约状态，如果已经签约，提示已经绑定
        if (isSign) {
            log.info("bindCard用户ID:{}查询已经签约..", cuid);
            throw new ServiceException(ChannelBusinessErrorEnum.CARD_HAVE_SIGN);
        }

        //调用paymentengine发送短信验证码
        TryBindCardReq tryBindCardReq = new TryBindCardReq();
        tryBindCardReq.setBizSerial(cardInBo.getSerial());
        tryBindCardReq.setUid(cardInBo.getUid());
        tryBindCardReq.setCardNo(cardNo);
        tryBindCardReq.setCertificateType(CertificateType.ID_CARD);
        tryBindCardReq.setCertificateNo(cardInBo.getCertificateNo());
        tryBindCardReq.setBankMobile(cardInBo.getMobile());
        tryBindCardReq.setTransType(TransTypeEnum.BIND_CARD);
        tryBindCardReq.setSubTransType(SignCardTypeEnum.AGREEMENT);
        tryBindCardReq.setSceneCode(SceneCodeEnum.LEND);
        //轻资产子场景码支持配置
        tryBindCardReq.setSubSceneCode(StringUtils.defaultIfBlank(channelParam.getString("subSceneCode"),"API_L"));
        tryBindCardReq.setCardChannel(Function.valueOf(channel));
        tryBindCardReq.setBusiType(BusinessTypeEnum.valueOf(cardInBo.getBusinessType()));
        tryBindCardReq.setAssetBank(BankEnum.valueOf(cardInBo.getAssetBank()));
        tryBindCardReq.setAssetId(cardInBo.getAssetId());
        tryBindCardReq.setRequestSource("channelcore");
        tryBindCardReq.setVerifyType(VerifyTypeEnum.SMS_TEXT);

        TryBindCardResp tryBindCardResp;
        try {
            log.info("轻资产发送签约短信->用户id:{} 卡号:{} ", cardInBo.getUid(), cardInBo.getCardNo());
            tryBindCardResp = bindCardFeignClient.tryBindCard(tryBindCardReq);
        } catch (Exception e) {
            log.warn("轻资产绑卡发送验证码异常", e);
            throw new ServiceException(ChannelBusinessErrorEnum.SINGING_ERROR.getCode(), ChannelBusinessErrorEnum.SINGING_ERROR.getMsg());
        }
        //如果轻资产不需要第二次短信签约认证，直接刷新签约状态并且抛出特定异常
        if (tryBindCardResp != null && TransStatus.ABORT.name().equals(tryBindCardResp.getTransStatus())&&tryBindCardResp.getMessage().contains("P130010")) {
            log.warn("轻资产不需要第二次发送验证码:{}", JSON.toJSON(tryBindCardResp));
            bindCard.setSignStatus(CardSignStatusEnum.Y.name());
            bindCard.setUpdatedAt(new Date());
            bindCardLocalService.updateByPrimaryKeySelective(bindCard);
            throw new ServiceException(ChannelBusinessErrorEnum.VCODE_NOT_NEED_REPEAT_SEND.getCode(), ChannelBusinessErrorEnum.VCODE_NOT_NEED_REPEAT_SEND.getMsg());
        }

        if (tryBindCardResp == null || !TransStatus.PROCESSING.name().equals(tryBindCardResp.getTransStatus())) {
            log.warn("轻资产签约发送验证码失败:{}", JSON.toJSON(tryBindCardResp));
            String errMsg = (tryBindCardResp != null ? tryBindCardResp.getMessage() : ChannelBusinessErrorEnum.SINGING_ERROR.getMsg());
            throw new ServiceException(ChannelBusinessErrorEnum.SINGING_ERROR.getCode(), errMsg);
        }

        //发送短信成功以后插入轻资产绑卡记录表
        BindCard card = new BindCard();
        card.setSerial(cardInBo.getSerial());
        card.setChannel(cardInBo.getChannel());
        card.setCuid(cardInBo.getCuid());
        card.setUid(cardInBo.getUid());
        card.setIdNo(cardInBo.getCertificateNo());
        card.setMobile(cardInBo.getMobile());
        card.setName(cardInBo.getName());
        card.setBankCardNo(cardInBo.getCardNo());
        //轻资产签约成功后会返回cardId
        //card.setCardId(cardResp.getCardId());
        card.setCardType(cardInBo.getCardType());
        card.setBankCode(cardInBo.getBankCode());
        card.setBankName(cardInBo.getBankName());
        card.setBankAddress(cardInBo.getBankAddress());
        //保存businessType
        card.setBusType(cardInBo.getBusinessType());
        card.setSignStatus(CardSignStatusEnum.N.name());
        card.setSignNum(0);
        //保存tryBind的响应流水字段，以便验卡接口使用
        card.setTransSerial(tryBindCardResp.getTransSerial());
        card.setVerifySerial(tryBindCardResp.getVerifySerial());
        card.setVerifyToken(tryBindCardResp.getVerifyToken());

        Date cur = new Date();
        card.setUpdatedAt(cur);
        card.setAssetBank(cardInBo.getAssetBank());
        if (null != bindCard) {
            card.setId(bindCard.getId());
            //如果不为空，需要把签约次数带过来
            card.setSignNum(bindCard.getSignNum());
            bindCardLocalService.updateByPrimaryKeySelective(card);
        } else {
            log.info("开始插入绑卡记录：{},时间是：{}", JSON.toJSON(card), System.currentTimeMillis());
            card.setCreatedAt(cur);
            bindCardLocalService.insertSelective(card);
        }

        //根据更新时间获取最新卡片（由于要获取生成的id，所以重新读取出来）
        List<BindCard> bindCards = bindCardLocalService.findAllByBankCnAndChannelAndSerialOrderByUpDesc(channel,
                cardInBo.getCardNo() , cardInBo.getSerial());
        if (null == bindCards || bindCards.isEmpty())
            throw new ServiceException(ChannelBusinessErrorEnum.SINGING_ERROR.getCode(),"参数非法");
        BindCard bindCardPer = bindCards.get(0);
        //发送短信成功后，插入vcode表，如果渠道c需要校验短信发送间隔即可直接校验
        vcodeService.saveSeqNo(cardInBo.getMobile(), tryBindCardResp.getVerifySerial(), VcodeTemplateEnum.BIND_DEBIT.name(),
                String.valueOf(bindCardPer.getId()),channel);

        //返回渠道一定返回的verifySerial
        return tryBindCardResp.getVerifySerial();
    }


    @Override
    public boolean cardSigning(CardSigningInBo signingInBo) {
        String cuid=signingInBo.getUserId();
        String channel=signingInBo.getChannel();
        String cardNo=signingInBo.getCardNo();
        BindCard bindCard = null ;
        Vcode vcode = vcodeService.getLastVcode(signingInBo.getSeqNo(), VcodeTemplateEnum.BIND_DEBIT.name(),channel);
        if ( null != vcode) { /// 要求获取Vcode关联BindCard , findOneByChanAndCidAndBankCnIsNotSignOrderByUpDesc方法待删除
        	do {
				if (StringUtils.isBlank(vcode.getBindCardId())) {
					log.info("警告,Vcode未获取到BindCardId seqNo:{}",signingInBo.getSeqNo());
					break ;
				}
				bindCard = bindCardWrapMapper.selectByPrimaryKey(Long.valueOf(vcode.getBindCardId()));
			} while (false);
        	if ( null == bindCard) bindCard = bindCardWrapMapper
        			.findOneByChanAndCidAndBankCnIsNotSignOrderByUpDesc(channel,cuid,cardNo);
        } else {
        	log.info("警告,Vcode未获取到BindCardId seqNo:{}",signingInBo.getSeqNo());
        	bindCard = bindCardWrapMapper.findOneByChanAndCidAndBankCnIsNotSignOrderByUpDesc(channel,cuid,cardNo);
        }
        HttpReqContextLocal.getArgs().put("bindCard",bindCard);
        if(null==bindCard){
            log.info("卡签约信息不存在，uid:{} cardNo:{}..",cuid,cardNo);
            throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST);
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(bindCard).map(BindCard::getUid).orElse(""));
        //如果是轻资产签约，调用新的绑卡签约接口
        ConfirmBindCardResp confirmBindCardResp=null;
        if(ApiBusinessTypeEnum.API_LIGHT.name().equals(bindCard.getBusType())){
            ConfirmBindCardReq confirmBindCardReq = new ConfirmBindCardReq();
            confirmBindCardReq.setTransSerial(bindCard.getTransSerial());
            confirmBindCardReq.setVerifySerial(bindCard.getVerifySerial());
            confirmBindCardReq.setVerifyToken(bindCard.getVerifyToken());
            confirmBindCardReq.setVerifyValue(signingInBo.getVerifyCode());

            try {
                log.info("轻资产签约验证->用户id:{} 卡号:{} ", bindCard.getUid(), signingInBo.getCardNo());
                confirmBindCardResp = bindCardFeignClient.confirmBindCard(confirmBindCardReq);
            } catch (Exception e) {
                log.warn("轻资产签约验证异常", e);
                throw new ServiceException(ChannelBusinessErrorEnum.SINGN_CARD_ERROR.getCode(), ChannelBusinessErrorEnum.SINGN_CARD_ERROR.getMsg());
            }

            if (confirmBindCardResp == null || !TransStatus.SUCCESS.name().equals(confirmBindCardResp.getTransStatus())) {
                log.warn("轻资产签约验证失败:{}", JSON.toJSON(confirmBindCardResp));
                String errMsg = StringUtils.defaultString((confirmBindCardResp == null) ? "" : confirmBindCardResp.getMessage(),
                        ChannelBusinessErrorEnum.SINGING_ERROR.getMsg());
                throw new ServiceException(ChannelBusinessErrorEnum.SINGING_ERROR.getCode(), errMsg);
            }
        }else{
            //调用cardEngine动码校验，完成协议支付绑卡
            ResumeBindDebitCardReq resumeBindDebitCardReq = new ResumeBindDebitCardReq();
            resumeBindDebitCardReq.setUid(bindCard.getUid());
            resumeBindDebitCardReq.setRequestSource(channel);
            resumeBindDebitCardReq.setSeqNo(signingInBo.getSeqNo());
            resumeBindDebitCardReq.setVcode(signingInBo.getVerifyCode());
            try {
                ResumeBindDebitCardResp resumeBindDebitCardResp = signDebitCardFeignClient.resumeBindDebitCard(resumeBindDebitCardReq);
                if (resumeBindDebitCardResp == null || SignCardResultCode.SUCCESS != resumeBindDebitCardResp.getStatus()) {
                    log.info("cardSigning->用户ID:{} 卡签约失败..", cuid);
                    String errMsg = StringUtils.defaultString(
                            (resumeBindDebitCardResp == null)?"":resumeBindDebitCardResp.getMessage(),
                            ChannelBusinessErrorEnum.SINGING_ERROR.getMsg());
                    throw new ServiceException(ChannelBusinessErrorEnum.SINGN_CARD_ERROR.getCode(),errMsg);
                }
            }catch (HttpClientException hce){
                log.error("验卡异常",hce);
                throw new ServiceException(ChannelBusinessErrorEnum.SINGN_CARD_ERROR.getCode(),"服务繁忙,请稍后再试",
                        hce);
            }
        }

        //签约成功以后更新签约次数
        BindCard update=new BindCard();
        update.setId(bindCard.getId());
        update.setSignNum(bindCard.getSignNum()+1);
        //轻资产更新cardId
        if(confirmBindCardResp!=null){
            update.setCardId(confirmBindCardResp.getCardId());
        }
        update.setUpdatedAt(new Date());
        bindCardLocalService.updateByPrimaryKeySelective(update);

        //签约成功以后获取资方签约次数判断是否需要走多次签约
        List<Map<String, String>> channelcoreBindcardSignNum = configs.getChannelcoreBindcardSignNum();
        BindCard finalBindCard = bindCard;
        Optional<Map<String, String>> optional = channelcoreBindcardSignNum.stream().filter(assetBank -> assetBank.get("assetBank").equals(finalBindCard.getAssetBank())).findFirst();
        if (optional.isPresent()) {
            Map<String, String> assetBankNum = optional.get();
            //配置了资方签约次数并且签约次数小于资方需要签约次数抛需要重新签约的异常
            if (StringUtils.isNotBlank(assetBankNum.get("signNum")) && update.getSignNum() < Integer.parseInt(assetBankNum.get("signNum"))) {
                throw new ServiceException(ChannelBusinessErrorEnum.VCODE_NEED_REPEAT_SEND.getCode(), ChannelBusinessErrorEnum.VCODE_NEED_REPEAT_SEND.getMsg());
            }
        }
        //更新默认和签约状态，使用事务
        bindCardService.setDefaultAndSignStatus(bindCard,signingInBo);

        return true;
    }

    /**
     * 绑卡签约V2
     * 绑卡从cardengine切换到paymentengine
     * 不再区分轻重资产
     *
     * @param signingInBo
     * @return
     */
    @Override
    public boolean cardSigningV2(CardSigningInBo signingInBo) {
        String cuid = signingInBo.getUserId();
        String channel = signingInBo.getChannel();
        String cardNo = signingInBo.getCardNo();
        BindCard bindCard = null;
        Vcode vcode = vcodeService.getLastVcode(signingInBo.getSeqNo(), VcodeTemplateEnum.BIND_DEBIT.name(), channel);
        PreconditionUtil.checkArgument(vcode != null, () -> new ServiceException(ChannelBusinessErrorEnum.SINGN_CARD_ERROR.getCode(), "vcode is null"));
        // 要求获取Vcode关联BindCard
        if (StringUtils.isNotBlank(vcode.getBindCardId())) {
            bindCard = bindCardWrapMapper.selectByPrimaryKey(Long.valueOf(vcode.getBindCardId()));
        }
        if (bindCard == null) {
            log.info("警告,Vcode未获取到BindCardId seqNo:{}", signingInBo.getSeqNo());
            bindCard = bindCardWrapMapper.findOneByChanAndCidAndBankCnIsNotSignOrderByUpDesc(channel, cuid, cardNo);
        }
        HttpReqContextLocal.getArgs().put("bindCard", bindCard);
        PreconditionUtil.checkArgument(bindCard != null, () -> new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST));
        // 埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER, bindCard.getUid());
        // 绑卡签约or验动码
        String cardId = null;
        // 根据seqNo前缀判断签约验证接口
        String seqNo = vcode.getSeqNo();
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(seqNo), () -> new ServiceException(ChannelBusinessErrorEnum.SINGN_CARD_ERROR.getCode(), "seqNo is blank"));
        if (seqNo.startsWith(VcodePreFix.PAYMENT.getPrefix())) {
            // 调用payment绑卡签约接口
            ConfirmBindCardReq confirmBindCardReq = new ConfirmBindCardReq();
            confirmBindCardReq.setTransSerial(bindCard.getTransSerial());
            confirmBindCardReq.setVerifySerial(bindCard.getVerifySerial());
            confirmBindCardReq.setVerifyToken(bindCard.getVerifyToken());
            confirmBindCardReq.setVerifyValue(signingInBo.getVerifyCode());
            log.info("签约验证->用户id:{} 卡号:{} ", bindCard.getUid(), signingInBo.getCardNo());
            ConfirmBindCardResp confirmBindCardResp = paymentDelegator.confirmBindCard(confirmBindCardReq);
            PreconditionUtil.checkArgument(confirmBindCardResp != null, () -> new ServiceException(ChannelBusinessErrorEnum.SINGN_CARD_ERROR));
            PreconditionUtil.checkArgument(TransStatus.SUCCESS.name().equals(confirmBindCardResp.getTransStatus()),
                    () -> new ServiceException(ChannelBusinessErrorEnum.SINGN_CARD_ERROR.getCode(), confirmBindCardResp.getMessage()));
            cardId = confirmBindCardResp.getCardId();

        } else if (seqNo.startsWith(VcodePreFix.VCODE.getPrefix())) {
            // 已签约,调用vode验动码即可
            final boolean verifyCode = vcodeService.verifyCodeV2(signingInBo.getVerifyCode(), vcode.getMobile(), VcodeTemplateEnum.BIND_DEBIT.name());
            PreconditionUtil.checkArgument(Boolean.TRUE.equals(verifyCode), () -> new ServiceException(ChannelBusinessErrorEnum.SINGN_CARD_ERROR));
            // 无码绑卡获取cardId
            cardId = confirmNoCodeBindCard(bindCard);
        } else {
            // 走原绑卡签约逻辑
            cardId = confirmBindCard(signingInBo, channel, bindCard);
        }
        // 更新验证码校验通过
        vcodeService.updateCheckPassById(vcode.getId(),true);

        //签约成功以后更新签约次数
        if (!CardSignStatusEnum.Y.name().equals(bindCard.getSignStatus())) {
            BindCard update = new BindCard();
            update.setId(bindCard.getId());
            update.setSignNum(bindCard.getSignNum() + 1);
            update.setCardId(cardId);
            update.setUpdatedAt(new Date());
            bindCardLocalService.updateByPrimaryKeySelective(update);
            //签约成功以后获取资方签约次数判断是否需要走多次签约
            List<Map<String, String>> channelcoreBindcardSignNum = configs.getChannelcoreBindcardSignNum();
            BindCard finalBindCard = bindCard;
            Optional<Map<String, String>> optional = channelcoreBindcardSignNum.stream().filter(assetBank -> assetBank.get("assetBank").equals(finalBindCard.getAssetBank())).findFirst();
            if (optional.isPresent()) {
                Map<String, String> assetBankNum = optional.get();
                //配置了资方签约次数并且签约次数小于资方需要签约次数抛需要重新签约的异常
                if (StringUtils.isNotBlank(assetBankNum.get("signNum")) && update.getSignNum() < Integer.parseInt(assetBankNum.get("signNum"))) {
                    throw new ServiceException(ChannelBusinessErrorEnum.VCODE_NEED_REPEAT_SEND.getCode(), ChannelBusinessErrorEnum.VCODE_NEED_REPEAT_SEND.getMsg());
                }
            }
        }

        //更新默认和签约状态，使用事务
        bindCardService.setDefaultAndSignStatus(bindCard, signingInBo);
        return true;
    }

    @Override
    public boolean cardSigningWithoutUid(CardSigningInBo signingInBo) {
        String cuid = signingInBo.getUserId();
        String channel = signingInBo.getChannel();
        String cardNo = signingInBo.getCardNo();
        String seqNo = signingInBo.getSeqNo();
        String requestNo = signingInBo.getRequestNo();
        String verifyCode = signingInBo.getVerifyCode();
        // 查询绑卡记录
        BindCard bindCard = null;
        if (StringUtils.isNotBlank(requestNo)) {
            bindCard = bindCardWrapMapper.getCardBySerial(channel, cuid, requestNo);
        }
        if (StringUtils.isNotBlank(seqNo) && bindCard == null) {
            bindCard = bindCardWrapMapper.findOneByChanAndCidAndBankNoAndTransSerial(channel, cuid, cardNo, seqNo);
        }
        PreconditionUtil.checkArgument(bindCard != null, () -> new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST));
        HttpReqContextLocal.getArgs().put("bindCard", bindCard);
        // 兼容渠道不传seqNo只传绑卡流水号场景
        if (StringUtils.isBlank(seqNo)) {
            seqNo = bindCard.getTransSerial();
        }
        // 绑卡签约or验动码
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(seqNo), () -> new ServiceException(ChannelBusinessErrorEnum.SINGN_CARD_ERROR.getCode(), "seqNo is blank"));
        if (seqNo.startsWith(VcodePreFix.PAYMENT.getPrefix())) {
            // 调用paymentengine绑卡签约接口
            ComfirmSignContractReq confirmSignContractReq = new ComfirmSignContractReq();
            confirmSignContractReq.setBizSerial(bindCard.getVerifySerial());
            confirmSignContractReq.setVerifyValue(verifyCode);
            final ComfirmSignContractResp comfirmSignContractResp = paymentEngineDelegator.confirmSignContract(confirmSignContractReq);

            PreconditionUtil.checkArgument(comfirmSignContractResp != null, () -> new ServiceException(ChannelBusinessErrorEnum.SINGN_CARD_ERROR));
            PreconditionUtil.checkArgument(VerifyStatusEnum.VERIFIED_SUCCESS.name().equals(comfirmSignContractResp.getVerifyStatus()),
                    () -> new ServiceException(ChannelBusinessErrorEnum.SINGN_CARD_ERROR.getCode(), comfirmSignContractResp.getMessage()));
            // 保存验证流水
            saveVerifyBizSerialWhenNoUidSign(bindCard);
        } else if (seqNo.startsWith(VcodePreFix.VCODE.getPrefix())) {
            // 已签约,调用vode验动码即可
            final boolean verifyResult = vcodeService.verifyCodeV3(verifyCode, bindCard.getMobile(), requestNo);
            PreconditionUtil.checkArgument(Boolean.TRUE.equals(verifyResult), () -> new ServiceException(ChannelBusinessErrorEnum.SINGN_CARD_ERROR));
        } else {
            throw new ServiceException(ChannelBusinessErrorEnum.BIND_CARD_SYSTEM_ERROR);
        }
        // 更新验证码校验通过
        Vcode vcode = vcodeService.getLastVcode(signingInBo.getSeqNo(), VcodeTemplateEnum.BIND_DEBIT.name(), channel);
        vcodeService.updateCheckPassById(vcode.getId(), true);

        //签约成功以后更新签约次数
        if (!CardSignStatusEnum.Y.name().equals(bindCard.getSignStatus())) {
            BindCard update = new BindCard();
            update.setId(bindCard.getId());
            update.setSignNum(bindCard.getSignNum() + 1);
            update.setUpdatedAt(new Date());
            bindCardLocalService.updateByPrimaryKeySelective(update);
            //签约成功以后获取资方签约次数判断是否需要走多次签约
            List<Map<String, String>> channelcoreBindcardSignNum = configs.getChannelcoreBindcardSignNum();
            BindCard finalBindCard = bindCard;
            Optional<Map<String, String>> optional = channelcoreBindcardSignNum.stream().filter(assetBank -> assetBank.get("assetBank").equals(finalBindCard.getAssetBank())).findFirst();
            if (optional.isPresent()) {
                Map<String, String> assetBankNum = optional.get();
                //配置了资方签约次数并且签约次数小于资方需要签约次数抛需要重新签约的异常
                if (StringUtils.isNotBlank(assetBankNum.get("signNum")) && update.getSignNum() < Integer.parseInt(assetBankNum.get("signNum"))) {
                    throw new ServiceException(ChannelBusinessErrorEnum.VCODE_NEED_REPEAT_SEND.getCode(), ChannelBusinessErrorEnum.VCODE_NEED_REPEAT_SEND.getMsg());
                }
            }
        }
        //更新默认和签约状态，使用事务
        bindCardService.setDefaultAndSignStatus(bindCard, signingInBo);
        return true;
    }

    /**
     * 无验证码确认绑卡
     *
     * @param bindCard 绑卡请求对象，包含绑卡所需的信息如交易序列号
     * @return 绑定的卡的标识ID
     * @throws ServiceException 如果绑卡确认失败，则抛出服务异常，包含错误代码和描述
     */
    private String confirmNoCodeBindCard(BindCard bindCard){
        ConfirmNoCodeBindCardReq confirmNoCodeBindCardReq = new ConfirmNoCodeBindCardReq();
        confirmNoCodeBindCardReq.setBizSerial(bindCard.getTransSerial());
        ConfirmNoCodeBindCardResp confirmNoCodeBindCardResp = paymentDelegator.confirmNoCodeBindCard(confirmNoCodeBindCardReq);
        PreconditionUtil.checkArgument(confirmNoCodeBindCardResp != null, () -> new ServiceException(ChannelBusinessErrorEnum.SINGN_CARD_ERROR));
        PreconditionUtil.checkArgument(HBCode.HBCODE_SUCCESS_CODE.getCode() == confirmNoCodeBindCardResp.getHbCode(),
                () -> new ServiceException(ChannelBusinessErrorEnum.SINGN_CARD_ERROR.getCode(), confirmNoCodeBindCardResp.getMessage()));
        return confirmNoCodeBindCardResp.getCardId();
    }

    /**
     * 无验证码确认绑卡
     *
     * @param bindCard 绑卡请求对象，包含绑卡所需的信息如交易序列号
     * @return 绑定的卡的标识ID
     * @throws ServiceException 如果绑卡确认失败，则抛出服务异常，包含错误代码和描述
     */
    private String noCodeBindCard(BindCard bindCard){
        NoCodeBindCardReq noCodeBindCardReq = new NoCodeBindCardReq();
        noCodeBindCardReq.setBizSerial(UuidUtil.uuid());
        noCodeBindCardReq.setUid(bindCard.getUid());
        noCodeBindCardReq.setUserName(bindCard.getName());
        noCodeBindCardReq.setBankMobile(bindCard.getMobile());
        noCodeBindCardReq.setCardNo(bindCard.getBankCardNo());
        noCodeBindCardReq.setCardType(Optional.ofNullable(bindCard.getCardType()).map(CardTypeEnum::valueOf).orElse(CardTypeEnum.DEBIT));
        noCodeBindCardReq.setCertificateNo(bindCard.getIdNo());
        noCodeBindCardReq.setCardChannel(bindCard.getChannel());
        ConfirmNoCodeBindCardResp confirmNoCodeBindCardResp = paymentEngineDelegator.noCodeBindCard(noCodeBindCardReq);
        PreconditionUtil.checkArgument(confirmNoCodeBindCardResp != null, () -> new ServiceException(ChannelBusinessErrorEnum.SINGN_CARD_ERROR));
        PreconditionUtil.checkArgument(HBCode.HBCODE_SUCCESS_CODE.getCode() == confirmNoCodeBindCardResp.getHbCode(),
                () -> new ServiceException(ChannelBusinessErrorEnum.SINGN_CARD_ERROR.getCode(), confirmNoCodeBindCardResp.getMessage()));
        return confirmNoCodeBindCardResp.getCardId();
    }

    /**
     * 原绑卡签约逻辑
     * 轻资产(paymentengine)
     * 重资产(cardengine)签约
     *
     * @param signingInBo
     * @param channel
     * @param bindCard
     * @return
     */
    private String confirmBindCard(CardSigningInBo signingInBo, String channel, BindCard bindCard) {
        if (ApiBusinessTypeEnum.API_LIGHT.name().equals(bindCard.getBusType())) {
            ConfirmBindCardReq confirmBindCardReq = new ConfirmBindCardReq();
            confirmBindCardReq.setTransSerial(bindCard.getTransSerial());
            confirmBindCardReq.setVerifySerial(bindCard.getVerifySerial());
            confirmBindCardReq.setVerifyToken(bindCard.getVerifyToken());
            confirmBindCardReq.setVerifyValue(signingInBo.getVerifyCode());
            log.info("轻资产签约验证->用户id:{} 卡号:{} ", bindCard.getUid(), signingInBo.getCardNo());
            ConfirmBindCardResp confirmBindCardResp = paymentDelegator.confirmBindCard(confirmBindCardReq);
            PreconditionUtil.checkArgument(confirmBindCardResp != null, () -> new ServiceException(ChannelBusinessErrorEnum.SINGING_ERROR));
            PreconditionUtil.checkArgument(TransStatus.SUCCESS.name().equals(confirmBindCardResp.getTransStatus()),
                    () -> new ServiceException(ChannelBusinessErrorEnum.SINGING_ERROR.getCode(), ChannelBusinessErrorEnum.SINGING_ERROR.getMsg()));
            return confirmBindCardResp.getCardId();
        } else {
            //调用cardEngine动码校验，完成协议支付绑卡
            ResumeBindDebitCardReq resumeBindDebitCardReq = new ResumeBindDebitCardReq();
            resumeBindDebitCardReq.setUid(bindCard.getUid());
            resumeBindDebitCardReq.setRequestSource(channel);
            resumeBindDebitCardReq.setSeqNo(signingInBo.getSeqNo());
            resumeBindDebitCardReq.setVcode(signingInBo.getVerifyCode());
            try {
                ResumeBindDebitCardResp resumeBindDebitCardResp = signDebitCardFeignClient.resumeBindDebitCard(resumeBindDebitCardReq);
                PreconditionUtil.checkArgument(resumeBindDebitCardResp != null, () -> new ServiceException(ChannelBusinessErrorEnum.SINGING_ERROR));
                PreconditionUtil.checkArgument(SignCardResultCode.SUCCESS.equals(resumeBindDebitCardResp.getStatus()),
                        () -> new ServiceException(ChannelBusinessErrorEnum.SINGING_ERROR.getCode(), ChannelBusinessErrorEnum.SINGING_ERROR.getMsg()));
                return resumeBindDebitCardResp.getCardId();
            } catch (HttpClientException hce) {
                log.error("验卡异常", hce);
                throw new ServiceException(ChannelBusinessErrorEnum.SINGN_CARD_ERROR.getCode(), "服务繁忙,请稍后再试", hce);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager")
    public void setDefaultAndSignStatus(BindCard bindCard, CardSigningInBo signingInBo) {
        final boolean supportPreLendModel = configsUtil.commonInGray(CommonGraySwitch.SUPPORT_PRE_LEND_MODEL, bindCard.getChannel(), bindCard.getCuid());
        if (!supportPreLendModel) {
            //设置默认卡
            boolean rs=setDefaultCard(signingInBo.getUserId(),signingInBo.getChannel(),signingInBo.getCardNo());
            if(!rs){
                log.info("短信签约，设置默认卡异常");
                throw new ServiceException(ChannelBusinessErrorEnum.SINGN_CARD_ERROR);
            }
        }
        BindCard update=new BindCard();
        update.setId(bindCard.getId());
        update.setSignStatus(CardSignStatusEnum.Y.name());
        //// 20241120 融担渠道进来签约成功后+1
        if (StringUtils.isNotEmpty(bindCard.getChannel()) && bindCard.getChannel().startsWith("RD_")) {
        	update.setSignNum(bindCard.getSignNum() + 1);
        }
        update.setUpdatedAt(new Date());
        //修改状态为成功update时间
        bindCardLocalService.updateByPrimaryKeySelective(update);
        log.info("cardSigning->用户ID:{} 签约卡:{}成功..",bindCard.getCuid(),bindCard.getCardId());

    }

    @Override
    public String getBankName(String bankName, String bankCode) {
        if (StringUtils.isNotBlank(bankName)) {
            return bankName;
        }
        if (StringUtils.isBlank(bankCode)) {
            return null;
        }
        BankConfig bankConfig = configsUtil.fetchBankConfig();
        Map<String, String> banks = bankConfig.getBanks();
        if (banks != null && !banks.isEmpty()) {
            return banks.entrySet().stream()
                    .filter(entry -> entry.getKey().equals(bankCode))
                    .findFirst()
                    .map(Map.Entry::getValue)
                    .orElse(null);
        }
        return null;
    }

    /**
     * 检查卡是否已签约资金包任一支付通道
     * 1. 查询paymentengine获取卡迁移明细和资金包需要签约支付通道明细
     * 2. 验证是否已签约
     * 发生异常时不处理,仍然走原二次绑卡流程,不影响主流程
     *
     * @param uid     用户id
     * @param cardNo  银行卡号(首次绑卡时可能没有cardId,要用卡号)
     * @param bank    银行
     * @param assetId 资金包
     * @return 是否签约
     */
    @Override
    public boolean checkCardSignAnyContract(String uid, String cardNo, String bank, String assetId) {
        try {
            ContractChannelReq contractChannelReq = new ContractChannelReq();
            contractChannelReq.setUid(uid);
            contractChannelReq.setCardNo(cardNo);
            contractChannelReq.setAssetBank(BankEnum.valueOf(bank));
            contractChannelReq.setAssetId(assetId);
            final ContractChannelResp contractChannelResp = paymentDelegator.queryContractChannel(contractChannelReq);
            final List<ContractChannelVo> contractChannelVoList = Optional.ofNullable(contractChannelResp).map(ContractChannelResp::getContractChannelVoList).orElse(Lists.newArrayList());
            final List<String> fundSignChannelList = Optional.ofNullable(contractChannelResp).map(ContractChannelResp::getFundSignChannelList).orElse(Lists.newArrayList());
            final boolean cardSignAnyContract = contractChannelVoList.stream().anyMatch(contractChannelVo -> fundSignChannelList.contains(contractChannelVo.getThirdPartyContractChannel())
                    || fundSignChannelList.contains(contractChannelVo.getThirdPartyChannel()));
            log.info("checkCardSignAnyContract->用户ID:{} 银行卡:{} 资金包:{} 是否已签约任一支付通道:{}", uid, cardNo, assetId, cardSignAnyContract);
            return cardSignAnyContract;
        } catch (Exception e) {
            log.error("checkCardSignAnyContract error", e);
            return false;
        }
    }

    @Override
    public void updateCardWithoutUid(String channel, String uid, String cuid) {
        final boolean supportPreLendModel = configsUtil.commonInGray(CommonGraySwitch.SUPPORT_PRE_LEND_MODEL, channel, cuid);
        if (!supportPreLendModel) {
            return;
        }
        if (StringUtils.isAnyBlank(channel, uid, cuid)) {
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), String.format("updateCardWithoutUid异常:参数为空,channel:%s,uid:%s,cuid:%s", channel, uid, cuid));
        }
        UserInfo userInfo = userInfoWrapMapper.queryByCuidAndChannel(cuid, channel);
        if (userInfo == null || !userInfo.getUid().equals(uid)) {
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), String.format("updateCardWithoutUid异常:uid不匹配,channel:%s,uid:%s,cuid:%s", channel, uid, cuid));
        }
        // 查询预借款绑卡记录
        final List<BindCard> preLendBindCardList = bindCardWrapMapper.findListByChanAndCidAndLendScene(channel, cuid, LendScene.PRE_LEND.name());
        if (CollectionUtils.isNotEmpty(preLendBindCardList)) {
            final List<BindCard> needHandlePreLendBindCardList = preLendBindCardList.stream()
                    .filter(bindCard -> StringUtils.isBlank(bindCard.getUid()) || StringUtils.isBlank(bindCard.getCardId())).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(needHandlePreLendBindCardList)) {
                log.info("updateCardWithoutUid:{}无待处理绑卡记录", cuid);
                return;
            }
            needHandlePreLendBindCardList.forEach(bindCard -> bindCard.setUid(uid));
            // payment绑卡记录赋值卡id
            this.fillPreLendCardIdByPayment(uid, needHandlePreLendBindCardList);
            // vcode绑卡记录赋值卡id
            this.fillPreLendCardIdByVcode(needHandlePreLendBindCardList);
            // 校验卡id是否都已赋值
            final boolean cardIdEmpty = needHandlePreLendBindCardList.stream().anyMatch(it -> StringUtils.isBlank(it.getCardId()));
            if (cardIdEmpty) {
                throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), String.format("updateCardWithoutUid异常:cardId存在为空,channel:%s,uid:%s,cuid:%s", channel, uid, cuid));
            }
            // 更新绑卡记录
            needHandlePreLendBindCardList.forEach(bindCardWrapMapper::updateByPrimaryKey);
        }
    }

    /**
     * vcode绑卡记录赋值卡id
     *
     * @param preLendBindCardList 预借款绑卡记录
     */
    private void fillPreLendCardIdByVcode(List<BindCard> preLendBindCardList) {
        preLendBindCardList.stream()
                .filter(it -> StringUtils.isNotBlank(it.getTransSerial()) && it.getTransSerial().startsWith(VcodePreFix.VCODE.getPrefix()))
                .filter(it -> StringUtils.isBlank(it.getCardId()))
                .forEach(bindCard -> {
                    final String cardId = this.noCodeBindCard(bindCard);
                    bindCard.setCardId(cardId);
                });
    }

    /**
     * payment绑卡记录赋值卡id
     *
     * @param uid                 用户id
     * @param preLendBindCardList 预借款绑卡记录
     */
    private void fillPreLendCardIdByPayment(String uid, List<BindCard> preLendBindCardList) {
        final List<BindCard> bindCardByPaymentList = preLendBindCardList.stream()
                .filter(it -> StringUtils.isNotBlank(it.getTransSerial()) && it.getTransSerial().startsWith(VcodePreFix.PAYMENT.getPrefix()))
                .filter(it -> StringUtils.isBlank(it.getCardId()))
                .collect(Collectors.toList());
        List<String> bizSerialList = bindCardByPaymentList.stream().map(BindCard::getVerifySerial).collect(Collectors.toList());
        for (BindCard bindCard : bindCardByPaymentList) {
            List<String> noCardIdVerifySerials = getNoCardIdVerifySerial(bindCard.getExtInfo());
            if (CollectionUtils.isNotEmpty(noCardIdVerifySerials)) {
                bizSerialList.addAll(noCardIdVerifySerials);
            }
        }
        bizSerialList = bizSerialList.stream().distinct().collect(Collectors.toList());
        RefreshSignCardReq refreshSignCardReq = new RefreshSignCardReq();
        refreshSignCardReq.setUid(uid);
        refreshSignCardReq.setBizSerialList(bizSerialList);
        final RefreshSignCardResp refreshSignCardResp = paymentEngineDelegator.refreshSignCard(refreshSignCardReq);
        if (refreshSignCardResp != null && CollectionUtils.isNotEmpty(refreshSignCardResp.getSignCardVoList())) {
            final Map<String, List<SignCardVo>> signCardMap = refreshSignCardResp.getSignCardVoList().stream().collect(Collectors.groupingBy(SignCardVo::getBizSerial));
            bindCardByPaymentList.forEach(bindCard -> {
                final String verifySerial = bindCard.getVerifySerial();
                if (signCardMap.containsKey(verifySerial)) {
                    bindCard.setCardId(signCardMap.get(verifySerial).get(0).getCardId());
                }
            });
        }
    }
}
