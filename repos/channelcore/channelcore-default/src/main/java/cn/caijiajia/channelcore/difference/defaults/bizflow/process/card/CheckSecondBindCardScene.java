package cn.caijiajia.channelcore.difference.defaults.bizflow.process.card;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.entity.config.CardConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.card.BindCardInBo;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.BindCardScene;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * <pre>
 * 判断二次绑卡场景
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/1
 */
@Service("checkSecondBindCardScene")
public class CheckSecondBindCardScene extends BaseChannelProcess {

    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        BindCardInBo bindCardInBo = bizContext.getBindCardInBo();
        PreconditionUtil.checkArgument(bindCardInBo != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        String scene = bindCardInBo.getScene();
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(scene), () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        // 判断是否签约
        BindCardScene bindCardScene = BindCardScene.valueOf(scene);
        if (bindCardScene.isSign()) {
            processContext.addFact(BizFact.BIND_CARD_SIGNING.getCode(), Indicator.Y.name());
        } else {
            // 判断是否立即绑卡
            String channel = bindCardInBo.getChannel();
            PreconditionUtil.checkArgument(StringUtils.isNotBlank(channel), () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
            ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
            CardConfig cardConfig = channelConfig.getCardConfig();
            if (BindCardScene.LEND_BIND_CARD.equals(bindCardScene)) {
                processContext.addFact(BizFact.BIND_CARD_IMMEDIATELY.getCode(), Boolean.TRUE.equals(cardConfig.isLendBindCardImmediately()) ? Indicator.Y.name() : Indicator.N.name());
            }
            if (BindCardScene.REPAY_BIND_CARD.equals(bindCardScene)) {
                processContext.addFact(BizFact.BIND_CARD_IMMEDIATELY.getCode(), Boolean.TRUE.equals(cardConfig.isRepayBindCardImmediately()) ? Indicator.Y.name() : Indicator.N.name());
            }
            // 判断产品类型
            String businessType = bindCardInBo.getBusinessType();
            PreconditionUtil.checkArgument(StringUtils.isNotBlank(businessType), () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
            processContext.addFact("businessType", businessType);
            // 判断卡类型
            String cardType = bindCardInBo.getCardType();
            PreconditionUtil.checkArgument(StringUtils.isNotBlank(cardType), () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
            processContext.addFact("cardType", cardType);
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "判断二次绑卡场景";
    }
}
