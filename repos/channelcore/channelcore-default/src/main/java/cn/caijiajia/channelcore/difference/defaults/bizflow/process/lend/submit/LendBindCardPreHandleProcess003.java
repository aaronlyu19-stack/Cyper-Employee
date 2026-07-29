package cn.caijiajia.channelcore.difference.defaults.bizflow.process.lend.submit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.channelcore.constants.Constants;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.LendConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.enums.SecondBindCardMode;
import cn.caijiajia.channelcore.enums.VcodeTemplateEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.SpringContextHelper;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.card.BindCardInBo;
import cn.caijiajia.channelcore.service.bo.card.CardSigningInBo;
import cn.caijiajia.channelcore.service.bo.lend.LendRouteOutBo;
import cn.caijiajia.channelcore.service.common.card.IBindCardService;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.BindCardScene;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;
import java.util.Optional;

/**
 * @author wuxiaoxing
 * @date 2022/11/7 13:59
 */
@Slf4j
@Component("lendBindCardPreHandleProcess003")
public class LendBindCardPreHandleProcess003 extends BaseChannelProcess {

    @Resource
    private IVcodeService vcodeService;

    @Resource
    private ICardBasicService cardBasicService;

    @Autowired
    private ConfigsUtil configsUtil;

    @Autowired
    private Configs configs;

    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {

        LendSubmitRequest request = bizContext.getLendSubmitRequest();
        UserInfo userInfo = bizContext.getUserInfo();
        LendRouteOutBo lendRouteOutBo = bizContext.getLendRouteOutBo();
        String channel = FactsUtils.getFactsString(processContext.getFacts(), BizFact.CHANNEL.getCode());

        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);

        // 渠道是否需要资方绑卡校验
        final String notNeedLendBindAsset = Optional.ofNullable(channelConfig).map(ChannelConfig::getLendConfig).map(LendConfig::getNotNeedLendBindAsset).orElse(Indicator.N.name());
        if (Indicator.Y.name().equals(notNeedLendBindAsset)) {
            return this.withoutSecondBindResult(processContext, request, channel);
        }

        // 不需要绑定资方
        if (BooleanUtils.isTrue(channelConfig.getCardConfig().isCardNoNeedBindAsset()) &&
                configs.getNoNeedBindAssetBankList().contains(lendRouteOutBo.getAssetBank())) {
            return this.withoutSecondBindResult(processContext, request, channel);
        }

        BindCard bindCard = cardBasicService.queryByCuidAndChannelAndCardNoAndAssetBank(request.getUserId(), channel,
                request.getBankCard(), lendRouteOutBo.getAssetBank());

        if (Objects.nonNull(bindCard) && CardSignStatusEnum.Y.name().equals(bindCard.getSignStatus())) {
            processContext.getRequestParam().setBindCard(bindCard);
            processContext.getFacts().put(BizFact.NEED_BIND_CARD.getCode(), Indicator.N.name());
            if (BooleanUtils.isTrue(channelConfig.getLendConfig().getLendAgainSubmit()) &&
                    (Objects.isNull(request.getExtendInfoReq()) || Objects.isNull(request.getExtendInfoReq().getExtendFaceInfoReq()))) {
                throw new ServiceException(ChannelBusinessErrorEnum.LEND_NEED_FACE.getCode(), ChannelBusinessErrorEnum.LEND_NEED_FACE.getMsg());
            }
        } else {
            // 判断二次绑卡是否简易模式
            if (SecondBindCardMode.SIMPLE.name().equals(channelConfig.getCardConfig().getSecondBindCardMode()) &&
                    configsUtil.commonInGray(CommonGraySwitch.SECOND_BIND_CARD_SIMPLE, channel, userInfo.getUid())) {
                IBindCardService bindCardService = (IBindCardService) SpringContextHelper.getBean(Constants.BIND_CARD_SERVICE_IMPL, IBindCardService.class);
                final boolean cardSignAnyContract = bindCardService.checkCardSignAnyContract(userInfo.getUid(), request.getBankCard(), lendRouteOutBo.getAssetBank(), lendRouteOutBo.getAssetProductId());
                if (cardSignAnyContract) {
                    return this.withoutSecondBindResult(processContext, request, channel);
                }
            }
            processContext.getFacts().put(BizFact.NEED_BIND_CARD.getCode(), Indicator.Y.name());
            //绑卡参数准备
            BindCardInBo bindCardInBo = BindCardInBo.builder()
                    .cardNo(request.getBankCard())
                    .serial(UuidUtil.randomUUID())
                    .uid(userInfo.getUid())
                    .cuid(userInfo.getCuid())
                    .name(userInfo.getName())
                    .mobile(StringUtils.isNotBlank(request.getMobile()) ? request.getMobile() : userInfo.getMobile())
                    .channel(userInfo.getChannel())
                    .cardType(CardType.DEBIT.name())
                    .assetBank(lendRouteOutBo.getAssetBank())
                    .scene(BindCardScene.LEND_BIND_CARD.name())
                    .businessType(lendRouteOutBo.getLendAccountType())
                    .assetId(lendRouteOutBo.getAssetProductId())
                    .certificateNo(request.getCertificateNo())
                    .thirdOrderNo(request.getThirdOrderNo())
                    .bankCode(request.getBankCode())
                    .bankName(request.getBankName())
                    .build();
            if (StringUtils.isNotBlank(request.getVerifyCode())) {
                bindCardInBo.setScene(BindCardScene.LEND_CARD_SIGN.name());
                Vcode vcode = vcodeService.findLastVcodeByMobile(StringUtils.defaultString(request.getMobile(), userInfo.getMobile()),
                        VcodeTemplateEnum.BIND_DEBIT.name(), userInfo.getChannel());
                CardSigningInBo cardSigningInBo = CardSigningInBo.builder()
                        .userId(request.getUserId())
                        .requestNo(request.getThirdOrderNo())
                        .cardNo(request.getBankCard())
                        .seqNo(vcode.getSeqNo())
                        .verifyCode(request.getVerifyCode())
                        .channel(vcode.getChannel())
                        .build();
                processContext.getFacts().put(BizFact.CARD_SIGNING_IN_BO.getCode(), cardSigningInBo);
            }
            processContext.getRequestParam().setBindCardInBo(bindCardInBo);
            processContext.getFacts().put(BizFact.BIND_CARD_SCENE.getCode(), bindCardInBo.getScene());
        }
        return createSuccessProcessResult();
    }

    /**
     * 不需要二次绑卡场景,只需要已绑定数禾即可
     *
     * @param processContext 业务流上下文
     * @param request        借款申请请求
     * @param channel        渠道
     * @return ProcessResult
     */
    private ProcessResult withoutSecondBindResult(ProcessContext<BizContext> processContext, LendSubmitRequest request, String channel) {
        // 检查是否已绑定数禾
        BindCard bindCardPayment = cardBasicService.queryByCuidAndChannelAndCardNoAndAssetBank(request.getUserId(), channel,
                request.getBankCard(), Constants.BIND_CARD_DEFAULT_BANK);
        if (Objects.isNull(bindCardPayment) || !CardSignStatusEnum.Y.name().equals(bindCardPayment.getSignStatus())) {
            throw new ServiceException(ChannelBusinessErrorEnum.CARD_NOT_BIND.getCode(), ChannelBusinessErrorEnum.CARD_NOT_BIND.getMsg());
        }

        // 更新预绑卡cardId
        updateCardId(bindCardPayment,channel);

        processContext.getRequestParam().setBindCard(bindCardPayment);
        processContext.getFacts().put(BizFact.NEED_BIND_CARD.getCode(), Indicator.N.name());
        return createSuccessProcessResult();
    }

    /**
     * 更新预绑卡cardId
     * @param bindCardPayment
     */
    private void updateCardId(BindCard bindCardPayment,String channel) {
        if(bindCardPayment.getCardId().startsWith(Constants.PRE_BIND_CARD_ID_PREFIX)){
            CardWrapper cardWrapper = cardBasicService.getCardByCardNo(channel,bindCardPayment.getBankCardNo());
            cardBasicService.updateCardId(bindCardPayment.getId(),cardWrapper.getCard().getCardId());
            bindCardPayment.setCardId(cardWrapper.getCard().getCardId());
        }
    }

    @Override
    public String getName() {
        return "借款绑卡前置处理";
    }

    @Override
    protected ProcessResult exceptionCaught(ProcessContext<BizContext> processContext, BizContext bizContext, Exception e) {
        String errorCode = ChannelBusinessErrorEnum.LEND_SUBMIT_FAIL.getCode();
        String errorMsg = ChannelBusinessErrorEnum.LEND_SUBMIT_FAIL.getMsg();
        if (e instanceof BizException) {
            errorCode = ((BizException) e).getErrorCode();
            errorMsg = ((BizException) e).getErrorMessage();
        }
        if (e instanceof ServiceException) {
            errorCode = ((ServiceException) e).getErrorCode();
            errorMsg = ((ServiceException) e).getErrorMessage();
        }
        processContext.addFact(BizFact.ERROR_CODE.getCode(), errorCode);
        processContext.addFact(BizFact.ERROR_MSG.getCode(), errorMsg);
        return super.exceptionCaught(processContext, bizContext, e);
    }
}
