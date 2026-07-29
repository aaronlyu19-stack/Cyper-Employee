package cn.caijiajia.channelcore.service.processor.bizflow.card;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.card.BindCardInBo;
import cn.caijiajia.channelcore.service.common.card.IBindCardService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.processor.bizflow.ChannelCoreBizflowProcess;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author xun.wang
 * @description VerifyCardProcess
 * @date 2020/7/16 4:35 下午
 */
@Slf4j
@Component("verifyCardProcess")
public class VerifyCardProcess extends ChannelCoreBizflowProcess {
    @Resource
    private IBindCardService bindCardService;

    @Resource
    private ConfigsUtil configsUtil;

    @Override
    public boolean doProcessing(ProcessContext<BizContext> processContext, BizContext request) {
        BindCardInBo bindCardInBo = request.getBindCardInBo();

        // 是否去除卡校验
        boolean removeVerifyCard = configsUtil.commonInGray(CommonGraySwitch.REMOVE_VERIFY_CARD, bindCardInBo.getChannel(), bindCardInBo.getUid());
        // true则不校验
        if(BooleanUtils.isTrue(removeVerifyCard)){
            return true;
        }

        return  bindCardService.verifyCard(bindCardInBo);
    }

    @Override
    public ChannelBusinessErrorEnum defaultResponseResult() {
        return ChannelBusinessErrorEnum.CARD_VALID_ERROR;
    }

    @Override
    public String getName() {
        return "verifyCardProcess";
    }
}
