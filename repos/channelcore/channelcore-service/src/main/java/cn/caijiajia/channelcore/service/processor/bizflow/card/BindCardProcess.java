package cn.caijiajia.channelcore.service.processor.bizflow.card;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.card.BindCardInBo;
import cn.caijiajia.channelcore.service.common.card.IBindCardService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.processor.bizflow.ChannelCoreBizflowProcess;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;
/**
 * @author xun.wang
 * @description BindCardProcess
 * @date 2020/7/16 4:35 下午
 */
@Component("bindCardProcess")
public class BindCardProcess extends ChannelCoreBizflowProcess {
    @Resource
    private IBindCardService bindCardService;
    @Resource
    private ConfigsUtil configsUtil;

    @Override
    public boolean doProcessing(ProcessContext<BizContext> processContext, BizContext request) {
        BindCardInBo bindCardInBo = request.getBindCardInBo();
        String channel =bindCardInBo.getChannel();
        String uid = bindCardInBo.getUid();
        boolean bindCard;
        if (configsUtil.inCardSignGrayNew(channel, uid)) {
            log.info("bindCardProcess switch to V2 by uid {} and channel {}", uid, channel);
            bindCard = bindCardService.bindCardV2(bindCardInBo);
        } else {
            bindCard = bindCardService.bindCard(bindCardInBo);
        }
        return bindCard;
    }

    @Override
    public ChannelBusinessErrorEnum defaultResponseResult() {
        return ChannelBusinessErrorEnum.BIND_CARD_ERROR;
    }

    @Override
    public String getName() {
        return "bindCardProcess";
    }
}
