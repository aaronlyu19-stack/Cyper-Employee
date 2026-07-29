package cn.caijiajia.paymentengine.feign.impl;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.customercenter.base.bo.CardBindRelationBo;
import cn.caijiajia.customercenter.base.enums.*;
import cn.caijiajia.customercenter.base.req.card.*;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.card.CardPutResp;
import cn.caijiajia.customercenter.base.resp.card.CardWrapperResp;
import cn.caijiajia.customercenter.base.resp.card.DefaultCardQueryResp;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import cn.caijiajia.customercenter.base.vo.CardVo;
import cn.caijiajia.customercenter.feignclient.CustomerCardFeignClient;
import cn.caijiajia.customercenter.feignclient.CustomerFeignClient;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.paymentengine.common.bo.CardRelationBo;
import cn.caijiajia.paymentengine.common.bo.CreateCardBo;
import cn.caijiajia.paymentengine.common.bo.RemoveBindRelationBo;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.enums.SceneCodeEnum;
import cn.caijiajia.paymentengine.domain.bo.card.UnBindCardBo;
import cn.caijiajia.paymentengine.util.ConvertUtils;
import cn.caijiajia.paymentengine.util.FeatureKeyUtil;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import cn.caijiajia.paymentengine.wrapper.card.*;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.stream.Collectors;


/**
 * @description: 客户中心
 * @author: wuqingwu
 * @create: 2024/07/09 18:55
 */
@Component
@Slf4j
public class CustomerCenterFeignClient {

    public static final int STATUS_CODE = 200;

    @Autowired
    private CustomerCardFeignClient customerCardFeignClient;
    @Autowired
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;
    @Autowired
    private CustomerFeignClient customerFeignClient;
    @Autowired
    private FeatureKeyUtil featureKeyUtil;
    @Autowired
    private ModelMapper modelMapper;

    /**
     * 同步协议号至客户中心
     * @param contractSaveReq 同步协议号请求对象
     * @return
     */
    public Boolean syncContract(ContractSaveReq contractSaveReq){
        ResponseData<String> syncContract = customerCardFeignClient.syncContract(contractSaveReq);
        if(syncContract != null && CommonConst.SUCCESS.equals(syncContract.getData())){
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    /**
     * 更新手机号
     * @param cardMobileUpdateReq 请求对象
     */
    public void updateCardMobile(CardMobileUpdateReq cardMobileUpdateReq) {
        ResponseData<String> responseData = customerCardFeignClientProxy.updateCardMobile(cardMobileUpdateReq);
        //响应校验
        checkResp(responseData);
    }


    /**
     * 绑定卡
     * @param createCardBo 绑卡请求对象
     * @return 卡id
     */
    public CardPutResp createCard(CreateCardBo createCardBo){

        CardPutReq cardPutReq = CardPutReq.builder()
                .cardNo(createCardBo.getCardNo())
                .cardType(CardTypeEnum.valueOf(createCardBo.getCardType().name()))
                .certificateType(1)
                .certificateNo(createCardBo.getCertificateNo())
                .name(createCardBo.getUserName())
                .dataSource(StringUtils.isNotBlank(ParameterThreadLocal.getRequestChannel()) ? ParameterThreadLocal.getRequestChannel() : CommonConst.HB)
                .mobile(createCardBo.getBankMobile())
                .creditLimit(createCardBo.getCreditLimit())
                .bindChannel(createCardBo.getSystemNo() == null || Function.BALANCE_TRANSFER == createCardBo.getSystemNo() ? CommonConst.HB : createCardBo.getSystemNo().name())
                .repaymentDay(createCardBo.getRepaymentDay())
                .operationType(CardChangeTypeEnum.BIND)
                .createdAt(createCardBo.getCreatedAt())
                .build();
        cardPutReq.setUid(createCardBo.getUid());
        cardPutReq.setScene(calSceneCode(createCardBo.getSceneCode()));
        cardPutReq.setBizSerial(createCardBo.getTransSerial());
        cardPutReq.setChannel(cardPutReq.getBindChannel());
        ResponseData<CardPutResp> cardPutRespResponseData = customerCardFeignClientProxy.create(cardPutReq);
        //响应校验
        checkResp(cardPutRespResponseData);
        //返回卡id
        return cardPutRespResponseData.getData();

    }

    private SceneEnum calSceneCode(SceneCodeEnum sceneCode) {
        if(sceneCode == null){
            return SceneEnum.MY_PAGE_BIND_CARD;
        }
        switch (sceneCode){
            case HB_OPEN:
            case DCP_OPEN:
                return SceneEnum.DCP_OPEN_BIND_CARD;
            case APPLY:
            case CREDIT:
                return SceneEnum.APPLY_BIND_CARD;
            case LEND:
                return SceneEnum.LEND_BIND_CARD;
            case REPAY:
                return SceneEnum.REPAY_BIND_CARD;
            default:
                return SceneEnum.MY_PAGE_BIND_CARD;


        }
    }


    /**
     * 校验客户中心响应对象
     * @param responseData 响应对象
     */
    private void checkResp(ResponseData responseData) {
        if(responseData == null){
            throw PEExceptionUtils.newServerException(HBCode.CUSTOMER_CENTER_RESP_ERROR);
        }
        if(responseData.getCode() != STATUS_CODE){
            throw PEExceptionUtils.newServerException(responseData.getCode(),responseData.getMessage());
        }
    }


    /**
     * 更新卡绑定关系
     * 包括资方绑定卡、设置默认卡
     * @param cardRelationBo 请求对象
     */
    public void updateCardRelation(CardRelationBo cardRelationBo){
        DefaultCardSetReq defaultCardSetReq = DefaultCardSetReq.builder()
                .cardId(cardRelationBo.getCardId())
                .bindChannel(cardRelationBo.getSystemNo() == null || Function.BALANCE_TRANSFER == cardRelationBo.getSystemNo() ? CommonConst.HB : cardRelationBo.getSystemNo().name())
                .dataSource(StringUtils.isNotBlank(ParameterThreadLocal.getRequestChannel()) ? ParameterThreadLocal.getRequestChannel() : CommonConst.HB)
                .assetBank(cardRelationBo.getAssetBank() != null ? cardRelationBo.getAssetBank().name() : null)
                .assetId(cardRelationBo.getAssetId())
                .assetDefaultCard(cardRelationBo.getAssetDefaultCard())
                .businessDefaultCard(cardRelationBo.getBusinessDefaultCard())
                .build();
        if(cardRelationBo.getBusiType() != null){
            BusinessTypeEnum businessType = featureKeyUtil.mappingBusinessType(cardRelationBo.getBusiType());
            defaultCardSetReq.setBusinessType(BusinessTypeEnum.BALANCE_TRANSFER == businessType ? CommonConst.BT : businessType.name());
        }
        defaultCardSetReq.setUid(cardRelationBo.getUid());
        defaultCardSetReq.setScene(SceneEnum.UPDATE_CARD);
        defaultCardSetReq.setBizSerial(cardRelationBo.getTransSerial());
        defaultCardSetReq.setChannel(StringUtils.isNotBlank(ParameterThreadLocal.getRequestChannel()) ? ParameterThreadLocal.getRequestChannel() : defaultCardSetReq.getBindChannel());

        ResponseData<String> defaultCard = customerCardFeignClientProxy.defaultCard(defaultCardSetReq);
        //响应校验
        checkResp(defaultCard);
    }

    /**
     * 删除绑定关系
     * @param removeBindRelationbo 关系对象
     */
    public void removeBindRelation(RemoveBindRelationBo removeBindRelationbo){
        RemoveBindRelationReq removeBindRelationReq = RemoveBindRelationReq.builder()
                .businessType(removeBindRelationbo.getBusinessType())
                .bindChannel(removeBindRelationbo.getCardChannel())
                .bindRelations(Lists.newArrayList(BindRelationEnums.BIND_BUSINESS))
                .build();
        removeBindRelationReq.setBizSerial(removeBindRelationbo.getBizSerial());
        removeBindRelationReq.setUid(removeBindRelationbo.getUid());
        removeBindRelationReq.setScene(SceneEnum.UNBIND_CARD);
        removeBindRelationReq.setChannel(StringUtils.isNotBlank(ParameterThreadLocal.getRequestChannel()) ? ParameterThreadLocal.getRequestChannel() : removeBindRelationbo.getCardChannel());
        ResponseData<String> responseData = customerCardFeignClientProxy.removeBindRelation(removeBindRelationReq);
        //响应校验
        checkResp(responseData);
    }


    /**
     * 根据指定条件获取卡信息
     * @param uid 用户标识
     * @param cardChannel 卡渠道
     * @param busiTypeList 业务类型
     * @param bankAssetBoList 资方信息
     * @return 卡列表
     */
    public List<CardInfoWrapper> queryDefaultCard(String uid, Function cardChannel, List<BusinessTypeEnum> busiTypeList, List<BankAssetBo> bankAssetBoList){

        DefaultCardQueryReq defaultCardQueryReq = new DefaultCardQueryReq();
        defaultCardQueryReq.setUid(uid);
        defaultCardQueryReq.setBindChannel(featureKeyUtil.transferCardChannel(cardChannel));
        defaultCardQueryReq.setBusiTypeList(CollectionUtils.isEmpty(busiTypeList) ? null : busiTypeList.stream().map(featureKeyUtil::transferBusinessType).distinct().collect(Collectors.toList()));
        defaultCardQueryReq.setAssetBankList(buildBankList(bankAssetBoList));
        ResponseData<DefaultCardQueryResp> defaultCardQueryResp = customerCardFeignClient.defaultCard(defaultCardQueryReq);
        //响应校验
        checkResp(defaultCardQueryResp);
        DefaultCardQueryResp defaultCardResp = defaultCardQueryResp.getData();
        if(defaultCardResp == null || CollectionUtils.isEmpty(defaultCardResp.getDefaultCardList())){
            return Lists.newArrayList();
        }
        List<DefaultCardQueryResp.DefaultCard> defaultCardList = defaultCardResp.getDefaultCardList();
        return ConvertUtils.convertByMapper(defaultCardList, CardInfoWrapper.class, modelMapper);
    }

    /**
     * 构建资方信息
     * @param bankAssetBoList 资方对象
     * @return 资方列表
     */
    private List<DefaultCardQueryReq.AssetBank> buildBankList(List<BankAssetBo> bankAssetBoList) {
        if(CollectionUtils.isEmpty(bankAssetBoList)){
            return null;
        }
        List<DefaultCardQueryReq.AssetBank> bankList = Lists.newArrayList();
        bankAssetBoList.forEach(assetBo -> {
            bankList.add(DefaultCardQueryReq.AssetBank.builder()
                    .assetBank(assetBo.getAssetBank())
                    .assetId(assetBo.getAssetId())
                    .build());
        });
        return bankList;
    }


    /**
     * 查询用户支持卡列表
     * @param uid 用户表示
     * @param cardChannel 卡渠道
     * @param busiType 业务类型
     * @param assetBank 资方
     * @param assetId 资金包
     * @return 卡列表
     */
    public List<CardRelationInfoBo> queryUserCard(String uid, Function cardChannel, BusinessTypeEnum busiType, BankEnum assetBank, String assetId) {
        CardBindRelationQueryReq queryReq = CardBindRelationQueryReq.builder()
                .uid(uid)
                .bindChannel(featureKeyUtil.transferCardChannel(cardChannel))
                .busiType(featureKeyUtil.transferBusinessType(busiType))
                .assetBank(assetBank == null ? null : assetBank.name())
                .assetId(assetId)
                .build();
        ResponseData<List<CardBindRelationBo>> bindRelation = customerCardFeignClient.queryCardBindRelation(queryReq);
        //响应校验
        checkResp(bindRelation);
        List<CardBindRelationBo> relationBoList = bindRelation.getData();
        if(CollectionUtils.isEmpty(relationBoList)){
            return Lists.newArrayList();
        }
        return ConvertUtils.convertByMapper(relationBoList, CardRelationInfoBo.class, modelMapper);
    }


    /**
     * 根据卡Id获取卡信息。
     * @param cardId 卡Id
     * @return 卡信息
     */
    public CardVo getCardByCardId(String cardId){
        ResponseData<CardWrapperResp> responseData = this.customerCardFeignClient.getCardByCardId(cardId);
        //响应校验
        checkResp(responseData);

        CardWrapperResp wrapperResp = responseData.getData();
        if(wrapperResp == null || wrapperResp.getCardVo() == null){
            return null;
        }
        return wrapperResp.getCardVo();
    }

    /**
     * 根据卡号获取卡信息。
     * @param cardNo 卡号
     * @return 卡信息
     */
    public CardVo getCardByCardNo(String cardNo){
        ResponseData<CardWrapperResp> responseData = this.customerCardFeignClient.getCardByCardNo(cardNo,null,null,null,null);
        //响应校验
        checkResp(responseData);

        CardWrapperResp wrapperResp = responseData.getData();
        if(wrapperResp == null || wrapperResp.getCardVo() == null){
            return null;
        }
        return wrapperResp.getCardVo();
    }


    /**
     * 根据用户获取所有卡信息。
     * @param uid 用户标识
     * @return 卡信息
     */
    public List<CardVo> getCardByUid(String uid){
        ResponseData<List<CardWrapperResp>> responseData = customerCardFeignClient.getCardByUid(uid, null, null, null, null);
        //响应校验
        checkResp(responseData);

        List<CardWrapperResp> cards = responseData.getData();
        if(CollectionUtils.isEmpty(cards)){
            return Lists.newArrayList();
        }
        return cards.stream().map(CardWrapperResp::getCardVo).collect(Collectors.toList());
    }

    /**
     * 客户中心解绑卡
     * 指定渠道解绑
     * @param unBindCardBo 解绑卡参数
     */
    public void unBindCard(UnBindCardBo unBindCardBo){
        //渠道转换
        String cardChannel = Function.BALANCE_TRANSFER == unBindCardBo.getCardChannel()? CommonConst.HB : unBindCardBo.getCardChannel().name();
        CardPutReq cardPutReq = new CardPutReq();
        cardPutReq.setUid(unBindCardBo.getUid());
        cardPutReq.setOperationType(CardChangeTypeEnum.REMOVE_BIND_CHANNEL);
        cardPutReq.setScene(SceneEnum.UNBIND_CARD);
        cardPutReq.setBindChannel(cardChannel);
        cardPutReq.setBizSerial(unBindCardBo.getTransSerial());
        cardPutReq.setChannel(StringUtils.isNotBlank(ParameterThreadLocal.getRequestChannel()) ? ParameterThreadLocal.getRequestChannel() : cardChannel);
        ResponseData<String> responseData = customerCardFeignClient.updateCard(unBindCardBo.getCardId(), cardPutReq);
        //响应校验
        checkResp(responseData);
    }


    /**
     * 根据uid获取用户实名信息
     * @param uid 用户标识
     * @return 实名对象信息
     */
    public UserRealInfoBO getUserRealInfo(String uid){
        UserInfoBO userInfo = getUserInfo(uid);
        //响应校验
        if(userInfo == null){
            return null;
        }
        //实名状态验证
        if(BooleanUtils.isTrue(userInfo.getRealname()) && !StringUtils.equals(userInfo.getStatus(), CustomerStatusEnum.CLOSED.name())){
            return UserRealInfoBO.builder()
                    .uid(userInfo.getUid())
                    .mobile(userInfo.getLatestMobile())
                    .name(userInfo.getName())
                    .certificateNo(userInfo.getCertificateNo())
                    .build();
        }
        return null;
    }

    /**
     * 根据uid获取用户信息
     * @param uid 用户标识
     * @return 用户信息
     */
    public UserInfoBO getUserInfo(String uid){
        ResponseData<CustomerMainDto> customerMainDtoResponseData = customerFeignClient.queryMainInfo(uid);
        //响应校验
        if(customerMainDtoResponseData == null || customerMainDtoResponseData.getData() == null){
            return null;
        }
        CustomerMainDto customerMainDto = customerMainDtoResponseData.getData();
        return modelMapper.map(customerMainDto,UserInfoBO.class);
    }

}
