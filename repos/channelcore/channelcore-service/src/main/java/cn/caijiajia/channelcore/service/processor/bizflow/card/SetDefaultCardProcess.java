package cn.caijiajia.channelcore.service.processor.bizflow.card;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.card.BindCardInBo;
import cn.caijiajia.channelcore.service.common.card.IBindCardService;
import cn.caijiajia.channelcore.service.processor.bizflow.ChannelCoreBizflowProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;

/**
 * @author xun.wang
 * @description SetDefaultCardProcess
 * @date 2020/7/16 4:36 下午
 */
@Slf4j
@Component("setDefaultCardProcess")
public class SetDefaultCardProcess extends ChannelCoreBizflowProcess {
    @Resource
    private IBindCardService bindCardService;

    @Override
    public boolean doProcessing(ProcessContext<BizContext> processContext, BizContext request) {

        BindCardInBo bindCardInBo = request.getBindCardInBo();

        return bindCardService.setDefaultCard(bindCardInBo.getCuid(),bindCardInBo.getChannel(),bindCardInBo.getCardNo());
    }

    @Override
    public ChannelBusinessErrorEnum defaultResponseResult() {
        return ChannelBusinessErrorEnum.SET_DEFAULT_CARD_ERROR;
    }

    @Override
    public String getName() {
        return "setDefaultCardProcess";
    }
}
