package cn.caijiajia.channelcore.service.common.card.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import javax.annotation.Resource;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.channelcore.constants.enums.CardOperateTypeEnum;
import cn.caijiajia.channelcore.constants.enums.CardTypeEnum;
import cn.caijiajia.channelcore.dal.mybatis.dao.CardOperationLogMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.CardOperationLog;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderExtStatusEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.RepayModeEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.payment.PaymentDelegator;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.card.BindCardInfoBo;
import cn.caijiajia.channelcore.service.bo.card.CardBinInfoBo;
import cn.caijiajia.channelcore.service.bo.card.SupportBankInfoBo;
import cn.caijiajia.channelcore.service.bo.lend.LendRouteOutBo;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.gray.CustomerCenterGrayService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.BindCardScene;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.consts.BizFlowKey;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.service.consts.SwitchEnum;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.paymentengine.common.response.BankInfoQueryResp;
import cn.caijiajia.paymentengine.common.response.CardBinResp;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * @Classname CardBasicServiceImpl
 * @Description 提供基础的卡片相关的逻辑
 * @Date 2020/7/10 17:26
 * @Created by LZB
 */
@Slf4j
@Service
public class CardBasicServiceImpl implements ICardBasicService {

    @Resource
    private BindCardWrapMapper bindCardWrapMapper;

    @Resource
    private CustomerCenterGrayService customerCenterGrayService;

    @Autowired
    private ILendBasicService lendBasicService;

    @Resource
    private IRepayBasicService repayBasicService;

    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private CardOperationLogMapper cardOperationLogMapper;
    @Autowired
    private PaymentDelegator paymentDelegator;

    /*
     * 根据渠道用户号和channel和银行卡号查询绑卡
     * */
    @Override
    public BindCard queryByCuidAndChannelAndCardNo(String cuid, String channel, String bankCardNo) {
        return bindCardWrapMapper.queryByCuidAndChannelAndCardNo(cuid, channel, bankCardNo);
    }

    @Override
    public BindCard queryByCuidAndChannelAndCardNoAndAssetBank(String cuid, String channel, String bankCardNo, String assetBank) {
        return bindCardWrapMapper.queryByCuidAndChannelAndCardNoAndAssetBank(cuid, channel, bankCardNo, assetBank);
    }


    @Override
    public CardWrapper getCardByCardNo(String channel,String cardNo) {
        CardWrapper cardWrapper = customerCenterGrayService.getCardByCardNo(channel,cardNo, null, null);
        if (cardWrapper == null || cardWrapper.getCard() == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.CARD_NOT_BIND.getCode(), ChannelBusinessErrorEnum.CARD_NOT_BIND.getMsg());
        }
        return cardWrapper;
    }

    @Override
    public CardWrapper getCardByCardId(String channel,String cardId) {
        CardWrapper cardWrapper = customerCenterGrayService.getCardByCardId(channel,null,cardId);
        if (cardWrapper == null || cardWrapper.getCard() == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.CARD_NOT_BIND.getCode(), ChannelBusinessErrorEnum.CARD_NOT_BIND.getMsg());
        }
        return cardWrapper;
    }

    @Override
    public List<BindCard> getUserCards(String cuid, String channel, String bankCardType, CardSignStatusEnum signStatus) {
        return bindCardWrapMapper.getUserCards(cuid, channel, bankCardType, signStatus.name());
    }

    /**
     * 根据用户ID获取用户绑定的银行卡信息
     *
     * @param uid 用户ID，唯一标识用户
     * @param channel 渠道，表示用户绑定银行卡的渠道信息
     * @param bankCardType 银行卡类型，用于筛选特定类型的银行卡
     * @param signStatus 卡签名状态枚举，用于筛选银行卡的签名状态
     * @return 返回符合条件的用户绑定银行卡信息列表
     */
    @Override
    public List<BindCard> getUserCardsByUid(String uid, String channel, String bankCardType, CardSignStatusEnum signStatus) {
        return bindCardWrapMapper.getUserCardsByUid(uid, channel, bankCardType, signStatus.name());
    }

    @Override
    public List<BindCard> getUserCards(String cuid, String channel, String bankCardType) {
        return bindCardWrapMapper.findBindCardByCidAndChannelAndCardType(cuid, channel, bankCardType);
    }

    @Override
    public void dealBindCardResultFromBizFlow(ProcessContext<BizContext> processContext, BizContext bizContext) {
        String bindCardImmediately = FactsUtils.getFactsString(processContext.getFacts(), BizFact.BIND_CARD_IMMEDIATELY.getCode());
        String bizScene = FactsUtils.getFactsString(processContext.getFacts(), BizFact.BIZ_SCENE.getCode());
        //非立即绑卡报错
        if ("N".equals(bindCardImmediately)) {
            log.warn("{}，非立即绑卡，需要跳转绑卡页，innerSerial {}", processContext.getBizKey(), processContext.getBizSerial());
            saveCardNo(processContext, bizContext, bizScene, "非立即绑卡，需要跳转绑卡页");
            throw new ServiceException(ChannelBusinessErrorEnum.BIND_CARD_NO_IMMEDIATELY_SMS.getCode(), ChannelBusinessErrorEnum.BIND_CARD_NO_IMMEDIATELY_SMS.getMsg());
        }
        String bindCardScene = FactsUtils.getFactsString(processContext.getFacts(), BizFact.BIND_CARD_SCENE.getCode());
        if (BindCardScene.LEND_BIND_CARD.name().equals(bindCardScene) || BindCardScene.REPAY_BIND_CARD.name().equals(bindCardScene)) {
            String bindCardResult = FactsUtils.getFactsString(processContext.getFacts(), BizFact.BIND_CARD_RESULT.getCode());
            String seqNo = FactsUtils.getFactsString(processContext.getFacts(), "seqNo");
            if ("Y".equals(bindCardResult) && StringUtils.isNotBlank(seqNo)) {
                String channel = FactsUtils.getFactsString(processContext.getFacts(), BizFact.CHANNEL.getCode());
                if (configsUtil.getChannelCoreSwitch(channel, SwitchEnum.IMMEDIATELY_BIND_CARD_SAVE_CARD_NO)) {
                    saveCardNo(processContext, bizContext, bizScene, "立即绑卡，需要验证动码");
                }
                log.warn("{}，立即绑卡，需要验证动码，innerSerial {}", processContext.getBizKey(), processContext.getBizSerial());
                throw new ServiceException(ChannelBusinessErrorEnum.BIND_CARD_NEED_SIGN.getCode(), ChannelBusinessErrorEnum.BIND_CARD_NEED_SIGN.getMsg());
            } else {
                log.warn("{}，立即绑卡，未发送验证动码，innerSerial {}", processContext.getBizKey(), processContext.getBizSerial());
                throw new ServiceException(ChannelBusinessErrorEnum.BIND_CARD_ERROR.getCode(), ChannelBusinessErrorEnum.BIND_CARD_ERROR.getMsg());
            }
        } else {
            String bindCardSignResult = FactsUtils.getFactsString(processContext.getFacts(), BizFact.BIND_CARD_SIGN_RESULT.getCode());
            if (!"Y".equals(bindCardSignResult)) {
                log.warn("{}，绑卡签约失败，innerSerial {}", processContext.getBizKey(), processContext.getBizSerial());
                throw new ServiceException(ChannelBusinessErrorEnum.BIND_CARD_SIGN_ERR.getCode(), ChannelBusinessErrorEnum.BIND_CARD_SIGN_ERR.getMsg());
            }
        }
        String channel = FactsUtils.getFactsString(processContext.getFacts(), BizFact.CHANNEL.getCode());
        String cardNo;
        String userId;
        String assetBank;
        if (BizFlowKey.LEND_SUBMIT_PROCESS.getBizKey().equals(bizScene)) {
            LendRouteOutBo lendRouteOutBo = bizContext.getLendRouteOutBo();
            cardNo = bizContext.getLendSubmitRequest().getBankCard();
            assetBank = lendRouteOutBo.getAssetBank();
            userId = bizContext.getLendSubmitRequest().getUserId();
        } else {
            cardNo = bizContext.getRepaySubmitRequest().getCardNo();
            userId = bizContext.getRepaySubmitRequest().getUserId();
            assetBank = bizContext.getLendOrderExt().getBank();
        }

        //最终确认借款卡先根据资方获取，如果资方没有获取，根据最新的获取，兼容最新的一张卡片未和其他资方绑定且未签约状态，此流程走不下去
        BindCard bindCard = queryByCuidAndChannelAndCardNoAndAssetBank(userId, channel,
                cardNo, assetBank);
        if (bindCard == null) {
            bindCard = queryByCuidAndChannelAndCardNo(userId, channel, cardNo);
        }

        if (bindCard == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.CARD_NOT_BIND.getCode(), ChannelBusinessErrorEnum.CARD_NOT_BIND.getMsg());
        }
        if (!CardSignStatusEnum.Y.name().equals(bindCard.getSignStatus())) {
            throw new ServiceException(ChannelBusinessErrorEnum.CARD_NOT_SIGN.getCode(), ChannelBusinessErrorEnum.CARD_NOT_SIGN.getMsg());
        }
        processContext.getRequestParam().setBindCard(bindCard);
    }

    /**
     * 保存卡号
     *
     * @param processContext
     * @param bizContext
     * @param bizScene       场景
     */
    public void saveCardNo(ProcessContext<BizContext> processContext, BizContext bizContext, String bizScene, String message) {
        if (BizFlowKey.LEND_SUBMIT_PROCESS.getBizKey().equals(bizScene)) {
            saveLendOrderData(processContext, bizContext, message);
        } else {
            saveRepayOrder(processContext, bizContext, message);
        }
    }

    private void saveRepayOrder(ProcessContext<BizContext> processContext, BizContext bizContext, String message) {
        RepaySubmitRequest request = bizContext.getRepaySubmitRequest();
        LendOrderExt lendOrderExt = bizContext.getLendOrderExt();

        JSONObject extInfo = StringUtils.isBlank(request.getExtInfo()) ?
                new JSONObject() : JSON.parseObject(request.getExtInfo());
        extInfo.put("cardNo", request.getCardNo());
        extInfo.put("assetBank", lendOrderExt.getBank());
        extInfo.put("assetId", lendOrderExt.getAssetId());
        extInfo.put("repaySubmitRequest", JSONUtil.toJsonStr(request));
        RepayOrder repayOrder = repayBasicService.queryBySerialAndChannelAndOrderNo(request.getRepaymentId(), lendOrderExt.getChannel(), lendOrderExt.getOrderNo());
        if (Objects.nonNull(repayOrder)) {
            RepayOrderStatusEnum repayOrderStatus = RepayOrderStatusEnum.valueOf(repayOrder.getStatus());
            if (!RepayOrderStatusEnum.SUBMIT_FAIL.equals(repayOrderStatus) && !RepayOrderStatusEnum.CREATED.equals(repayOrderStatus)) {
                throw new ServiceException(ChannelBusinessErrorEnum.REPAY_STATUS_ERROR.getCode(), ChannelBusinessErrorEnum.REPAY_STATUS_ERROR.getMsg());
            }
        } else {
            repayOrder = new RepayOrder();
        }
        repayOrder.setSerial(request.getRepaymentId());
        repayOrder.setChannel(lendOrderExt.getChannel());
        repayOrder.setCuid(request.getUserId());
        repayOrder.setUid(lendOrderExt.getUid());
        repayOrder.setOrderNo(lendOrderExt.getOrderNo());
        repayOrder.setStatus(RepayOrderStatusEnum.SUBMIT_FAIL.name());
        //还款来源如果不传递默认主动还款
        repayOrder.setRepayFrom(request.getRepayFrom() != null ? request.getRepayFrom().name() : RepayWay.MANUAL_REPAY.name());
        repayOrder.setExtInfo(JSON.toJSONString(extInfo));
        repayOrder.setInnerSerial(processContext.getBizSerial());
        repayOrder.setMessage(message);
        repayOrder.setRepayType(convertRepayType(request.getPeriodNos()));
        repayBasicService.saveOrUpdateRepayOrder(repayOrder);
    }

    public String convertRepayType(String periodNos) {
        String[] split = periodNos.split(",");
        if (split.length > 1) {
            return RepayModeEnum.MULTI.name();
        } else {
            if ("all".equals(periodNos)) {
                return RepayModeEnum.PAYOFF.name();
            } else {
                return RepayModeEnum.SINGLE.name();
            }
        }
    }

    private void saveLendOrderData(ProcessContext<BizContext> processContext, BizContext bizContext, String message) {
        String channel = FactsUtils.getFactsString(processContext.getFacts(), BizFact.CHANNEL.getCode());
        LendSubmitRequest request = bizContext.getLendSubmitRequest();
        LendRouteOutBo lendRouteOutBo = bizContext.getLendRouteOutBo();
        UserInfo userInfo = bizContext.getUserInfo();
        LendOrderExt lendOrderExt = lendBasicService
                .queryExtBySerialAndChannel(request.getThirdOrderNo(), channel);
        if (Objects.nonNull(lendOrderExt)) {
            LendOrderExtStatusEnum lendOrderExtStatus = LendOrderExtStatusEnum.valueOf(lendOrderExt.getStatus());
            if (!LendOrderExtStatusEnum.INIT.equals(lendOrderExtStatus) && !LendOrderExtStatusEnum.FAIL.equals(lendOrderExtStatus)) {
                throw new ServiceException(ChannelBusinessErrorEnum.ORDER_STATUS_ERROR.getCode(), ChannelBusinessErrorEnum.ORDER_STATUS_ERROR.getMsg());
            }
        } else {
            lendOrderExt = new LendOrderExt();
        }
        lendOrderExt.setSerial(request.getThirdOrderNo());
        lendOrderExt.setChannel(channel);
        lendOrderExt.setUid(userInfo.getUid());
        lendOrderExt.setInnerSerial(processContext.getBizSerial());
        lendOrderExt.setBusinessType(lendRouteOutBo.getLendAccountType());
        lendOrderExt.setBank(lendRouteOutBo.getAssetBank());
        lendOrderExt.setAssetId(lendRouteOutBo.getAssetProductId());
        lendOrderExt.setStatus(LendOrderExtStatusEnum.FAIL.name());
        JSONObject extInfo = StringUtils.isBlank(request.getExtInfo()) ?
                new JSONObject() : JSON.parseObject(request.getExtInfo());
        extInfo.put("cardNo", request.getBankCard());
        extInfo.put("assetBank", lendOrderExt.getBank());
        extInfo.put("assetId", lendOrderExt.getAssetId());
        extInfo.put("lendSubmitRequest", JSONUtil.toJsonStr(request));
        lendOrderExt.setExtInfo(JSON.toJSONString(extInfo));
        lendOrderExt.setCouponId(lendRouteOutBo.getCouponId());
        lendOrderExt.setMessage(message);
        lendBasicService.saveOrUpdateExtById(lendOrderExt);
        LendOrder lendOrder = lendBasicService
                .queryBySerialAndChannel(request.getThirdOrderNo(), channel);
        if (Objects.nonNull(lendOrder)) {
            LendOrderStatusEnum lendOrderStatus = LendOrderStatusEnum.valueOf(lendOrder.getLoanStatus());
            if (!LendOrderStatusEnum.CREATED.equals(lendOrderStatus) && !LendOrderStatusEnum.SUBMIT_FAIL.equals(lendOrderStatus)) {
                throw new ServiceException(ChannelBusinessErrorEnum.ORDER_STATUS_ERROR.getCode(), ChannelBusinessErrorEnum.ORDER_STATUS_ERROR.getMsg());
            }
        } else {
            lendOrder = new LendOrder();

        }
        lendOrder.setSerial(request.getThirdOrderNo());
        lendOrder.setChannel(channel);
        lendOrder.setCuid(request.getUserId());
        lendOrder.setUid(userInfo.getUid());
        lendOrder.setAmount(Long.valueOf(request.getAmount()));
        lendOrder.setStage(request.getStage());
        lendOrder.setPurpose(request.getLoanPurpose());
        lendOrder.setLoanStatus(LendOrderStatusEnum.SUBMIT_FAIL.name());
        lendOrder.setMessage(message);
        lendOrder.setBankCardNo(request.getBankCard());
        lendOrder.setLendDate(DateUtil.getNewDate());
        lendOrder.setVcode(request.getVerifyCode());
        lendOrder.setUpdatedAt(new Date());
        lendOrder.setCreatedAt(new Date());
        //bus_end_order 存入标准信息 ，非标准信息统一存入bus_lend_order_ext
        lendBasicService.saveOrUpdateById(lendOrder);
    }

    @Override
    public BindCard queryByCuidAndChannelAndSerial(String cuid, String channel, String serial) {
        return bindCardWrapMapper.getCardBySerial(channel, cuid, serial);
    }

    @Override
    public BindCard queryByCuidAndChannelAndAssetBankAndSignStatus(String cuid, String channel, String assetBank, String signStatus) {
        return bindCardWrapMapper.queryByCuidAndChannelAndAssetBankAndSignStatus(channel, cuid, assetBank, signStatus);
    }

    @Override
    public BindCard queryByCuidAndChannelAndSignStatus(String cuid, String channel, String signStatus) {
        return bindCardWrapMapper.queryByCuidAndChannelAndSignStatus(channel, cuid, signStatus);
    }

    @Override
    public BindCard queryByCuidAndChannelAndCardId(String cuid, String channel, String cardId) {
        return bindCardWrapMapper.queryByCuidAndChannelAndCardId(cuid, channel, cardId);
    }

    @Override
    public QueryCardResponse getUserCards(String uid) {
        final List<BindCard> bindCards = bindCardWrapMapper.queryBindCardsByUid(uid);
        QueryCardResponse cardsResponse = new QueryCardResponse();
        cardsResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        if (CollectionUtils.isNotEmpty(bindCards)) {
            List<QueryCardResponse.CardResponse> cards = bindCards.stream().map(item -> {
                QueryCardResponse.CardResponse c = new QueryCardResponse.CardResponse();
                c.setBankNo(item.getBankCode());
                c.setBankName(item.getBankName());
                c.setCardType(item.getCardType());
                c.setSignStatus(StringUtils.equals(CardSignStatusEnum.Y.name(), item.getSignStatus()) ? 1 : 0);
                c.setCardNo(item.getBankCardNo());
                c.setMobile(item.getMobile());
                c.setCardId(item.getCardId());
                c.setUserName(item.getName());
                c.setIdNo(item.getIdNo());
                c.setAssetBank(item.getAssetBank());
                c.setUpdatedAt(item.getUpdatedAt());
                c.setSerial(item.getSerial());
                c.setChannel(item.getChannel());
                return c;
            }).collect(Collectors.toList());
            cardsResponse.setBankCardList(cards);
        }
        return cardsResponse;
    }

    @Override
    public void updateCardId(Long id, String cardId) {
        BindCard bindCard = new BindCard();
        bindCard.setCardId(cardId);
        bindCard.setId(id);
        bindCardWrapMapper.updateByPrimaryKeySelective(bindCard);
    }

    /**
     * 更新 用户姓名
     * @param id 主键id
     * @param name 姓名
     */
    @Override
    public void updateNameById(Long id, String name) {
        bindCardWrapMapper.updateNameById(id,name);
    }

    /**
     * 根据CUID、渠道、卡ID、资产银行和签约状态查询绑定卡信息。
     *
     * 本方法通过调用bindCardWrapMapper的相应方法，查询特定条件下的绑定卡信息。
     * 这些条件包括CUID（用户标识）、渠道、卡ID、资产银行和签约状态，以此来精确定位到特定的绑定卡。
     *
     * @param cuid 用户标识，用于查询绑定卡的用户身份。
     * @param channel 渠道标识，用于区分不同的业务渠道。
     * @param cardId 卡的唯一标识，用于查询特定的卡信息。
     * @param assetBank 资产银行标识，用于指定卡所关联的资产银行。
     * @param signStatus 签约状态，用于查询签约或未签约的卡信息。
     * @return 返回符合条件的绑定卡信息，如果不存在，则返回null。
     */
    @Override
    public BindCard queryByCuidAndChannelAndCardIdAndAsseBankAndSignStatus(String cuid, String channel, String cardId, String assetBank, String signStatus) {
        // 调用bindCardWrapMapper的查询方法，根据传入的参数查询绑定卡信息。
        return bindCardWrapMapper.queryByCuidAndChannelAndCardIdAndAsseBankAndSignStatus(cuid,channel,cardId,assetBank,signStatus);
    }

    @Override
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager")
    public void updateCardStatusAndSaveLog(String serial,String channel,String cuid,String cardNo) {
        List<BindCard> bindCards = bindCardWrapMapper.queryListByCuidAndChannelAndCardNo(cuid, channel, cardNo);
        BindCard record = bindCards.stream().filter(e -> CardSignStatusEnum.Y.name().equals(e.getSignStatus())).findFirst().get();
        bindCardWrapMapper.updateSignStatusByCardIdAndChannel(CardSignStatusEnum.N.name(),record.getCardId(),record.getChannel());

        CardOperationLog cardOperationLog = new CardOperationLog();
        cardOperationLog.setSerial(serial);
        cardOperationLog.setChannel(channel);
        cardOperationLog.setCuid(cuid);
        cardOperationLog.setUid(record.getUid());
        cardOperationLog.setCardId(record.getCardId());
        cardOperationLog.setCardType(CardTypeEnum.DEBIT.name());
        cardOperationLog.setOperateType(CardOperateTypeEnum.UNBIND.name());
        cardOperationLogMapper.insertSelective(cardOperationLog);
    }

    /**
     * 获取银行卡信息
     * @param cardNo 卡号
     * @return 卡Bin信息
     */
    public CardBinInfoBo getCardBinInfo(String cardNo) {
        CardBinInfoBo bo = new CardBinInfoBo();
        if (StrUtil.isBlank(cardNo)) {
            return bo;
        }
        try {
            CardBinResp resp =
                    paymentDelegator.getCardBinInfo(cardNo);
            return resp == null ? null: bo
                    .setBankCode(resp.getBankCode())
                    .setBankName(resp.getBankName())
                    .setBankShortName(resp.getBankShortName())
                    .setBankAbbr(resp.getBankAbbr())
                    .setCardBin(resp.getCardBin())
                    .setCardType(resp.getCardType())
                    .setCardNoLength(resp.getCardNoLength());
        } catch (Exception e) {
            log.warn("银行卡Bin查询异常",e);
            return bo;
        }
    }

    /**
     * 获取支持的银行信息
     * @param assetBank 资金
     * @param assetId 资金包
     * @return 支持的银行信息
     */
    public List<SupportBankInfoBo> getSupportBankInfo(String assetBank, String assetId) {
        try {
            List<BankInfoQueryResp> bankInfoQueryResps = paymentDelegator.getSupportBankInfo(assetBank,assetId);
                    ;
            if (CollectionUtils.isEmpty(bankInfoQueryResps)) {
                return new ArrayList<>();
            }
            return bankInfoQueryResps.stream().map(e -> new SupportBankInfoBo()
                    .setBankId(e.getBankId())
                    .setBankName(e.getBankName())
                    .setBankShortName(e.getBankShortName())
                    .setBankShortCode(e.getBankShortCode())
                    .setBankIconUrl(e.getBankIconUrl())
            ).collect(Collectors.toList());
        } catch ( Exception e) {
            log.warn("支持的银行卡列表异常",e);
            return new ArrayList<>();
        }
    }

    @Override
    public BindCardInfoBo verifySupportBankInfo(BindCardInfoBo verifyCardBinSupportBo) {
        verifyCardBinSupportBo
                .setMsg(ChannelBusinessErrorEnum.NOT_SUPPORT_BANK.getMsg())
                .setVerifySupport(Boolean.FALSE);
        CardBinInfoBo cardBininfoBo =  this.getCardBinInfo(verifyCardBinSupportBo.getCardNo());
        if (cardBininfoBo == null) {
            verifyCardBinSupportBo.setMsg("无法查询到卡Bin信息");
            return verifyCardBinSupportBo;
        }
        if (cardBininfoBo != null && StringUtils.isNotBlank(cardBininfoBo.getBankName())) {
            // assetBank 不传只返回数禾配置的卡列表
            List<SupportBankInfoBo>  listBo = this.getSupportBankInfo(null,null);
            if (CollectionUtils.isEmpty(listBo)) {
                return verifyCardBinSupportBo;
            }
            List<SupportBankInfoBo> filterBo =  listBo.stream().filter(supportBankInfoBo -> 
            (StrUtil.equals(supportBankInfoBo.getBankName(), cardBininfoBo.getBankName())
                    ||StrUtil.equals(supportBankInfoBo.getBankShortName(), cardBininfoBo.getBankShortName())
                    ||StrUtil.containsAny(supportBankInfoBo.getBankName(), cardBininfoBo.getBankShortName())))
                    .collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(filterBo)) {
                verifyCardBinSupportBo.setVerifySupport(Boolean.TRUE);
                verifyCardBinSupportBo.setMsg(StrUtil.EMPTY);
            }
        }
        return verifyCardBinSupportBo;
    }

}
