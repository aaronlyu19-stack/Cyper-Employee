package cn.caijiajia.channelcore.difference.defaults.bizflow.process.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.VcodeTemplateEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.card.BindCardInBo;
import cn.caijiajia.channelcore.service.bo.card.CardSigningInBo;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.BindCardScene;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2022/11/7 14:12
 */
@Slf4j
@Component("repayBindCardPreHandleProcess002")
public class RepayBindCardPreHandleProcess002 extends BaseChannelProcess {

    @Resource
    private IUserService userService;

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

        RepaySubmitRequest request = bizContext.getRepaySubmitRequest();
        String channel = FactsUtils.getFactsString(processContext.getFacts(), BizFact.CHANNEL.getCode());
        UserInfo userInfo = userService.queryByCuidAndChannel(request.getUserId(), channel);
        LendOrderExt lendOrderExt = bizContext.getLendOrderExt();

        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);

        // 不需要绑定资方
        if (BooleanUtils.isTrue(channelConfig.getCardConfig().isCardNoNeedBindAsset()) &&
                configs.getNoNeedBindAssetBankList().contains(lendOrderExt.getBank())) {
            BindCard bindCardPayment = cardBasicService.queryByCuidAndChannelAndCardNoAndAssetBank(request.getUserId(), channel,
                    request.getCardNo(),"PAYMENT");
            if (Objects.isNull(bindCardPayment) || !CardSignStatusEnum.Y.name().equals(bindCardPayment.getSignStatus())) {
                throw new ServiceException(ChannelBusinessErrorEnum.CARD_NOT_BIND.getCode(), ChannelBusinessErrorEnum.CARD_NOT_BIND.getMsg());
            }
            processContext.getRequestParam().setBindCard(bindCardPayment);
            processContext.getFacts().put(BizFact.NEED_BIND_CARD.getCode(), "N");
            return createSuccessProcessResult();
        }

        BindCard bindCard = cardBasicService.queryByCuidAndChannelAndCardNoAndAssetBank(request.getUserId(), channel,
                request.getCardNo(), lendOrderExt.getBank());

        if(Objects.nonNull(bindCard) && CardSignStatusEnum.Y.name().equals(bindCard.getSignStatus())){
            processContext.getRequestParam().setBindCard(bindCard);
            processContext.getFacts().put(BizFact.NEED_BIND_CARD.getCode(),"N");
        }else{
            processContext.getFacts().put(BizFact.NEED_BIND_CARD.getCode(),"Y");

            //绑卡参数准备
            BindCardInBo bindCardInBo = BindCardInBo.builder()
                    .cardNo(request.getCardNo())
                    .serial(UuidUtil.randomUUID())
                    .uid(userInfo.getUid())
                    .cuid(userInfo.getCuid())
                    .name(userInfo.getName())
                    .mobile(StringUtils.isNotBlank(request.getMobile())?request.getMobile():userInfo.getMobile())
                    .channel(userInfo.getChannel())
                    .cardType(CardType.DEBIT.name())
                    .assetBank(lendOrderExt.getBank())
                    .scene(BindCardScene.REPAY_BIND_CARD.name())
                    .businessType(lendOrderExt.getBusinessType())
                    .assetId(lendOrderExt.getAssetId())
                    .certificateNo(request.getCertificateNo())
                    .repaySerial(request.getRepaymentId())
                    .bankCode(request.getBankCode())
                    .bankName(request.getBankName())
                    .build();

            if(StringUtils.isNotBlank(request.getVerifyCode())){
                bindCardInBo.setScene(BindCardScene.REPAY_CARD_SIGN.name());
                Vcode vcode = vcodeService.findLastVcodeByMobile(StringUtils.defaultString(request.getMobile(),userInfo.getMobile()),
                        VcodeTemplateEnum.BIND_DEBIT.name(),userInfo.getChannel());
                CardSigningInBo cardSigningInBo = CardSigningInBo.builder()
                        .userId(request.getUserId())
                        .requestNo(request.getThirdOrderNo())

                        .cardNo(request.getCardNo())
                        .seqNo(vcode.getSeqNo())
                        .verifyCode(request.getVerifyCode())
                        .channel(vcode.getChannel())
                        .build();
                processContext.getFacts().put(BizFact.CARD_SIGNING_IN_BO.getCode(),cardSigningInBo);
            }
            processContext.getRequestParam().setBindCardInBo(bindCardInBo);
            processContext.getFacts().put(BizFact.BIND_CARD_SCENE.getCode(), bindCardInBo.getScene());
        }

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "还款绑卡前置";
    }
}
