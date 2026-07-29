package cn.caijiajia.channelcore.service.processor.bizflow.card;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.channelcore.constants.enums.LendBizActionCode;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.card.BindCardInBo;
import cn.caijiajia.channelcore.service.common.card.IBindCardService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.channelcore.service.processor.bizflow.ChannelCoreBizflowProcess;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;

/**
 * @author xun.wang
 * @description SendSigningCodeProcess
 * @date 2020/7/16 4:36 下午
 */
@Component("sendSigningCodeProcess")
public class SendSigningCodeProcess extends ChannelCoreBizflowProcess {
    @Resource
    private IBindCardService bindCardService;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private LendTrackingService lendTrackingService;
    @Override
    public boolean doProcessing(ProcessContext<BizContext> processContext, BizContext request) {
        Map<String,Object> facts= processContext.getFacts();
        BindCardInBo bindCardInBo = request.getBindCardInBo();

        //执行发送动码并埋点
        String seqNo = lendTrackingService.tracking(bindCardInBo,this::sendCardSigningCode,
                LendBizActionCode.TRADE_APILEND_CARD_BIND,
                bindCardInBo.getUid(),bindCardInBo.getChannel(),bindCardInBo.getLoanLifeToken());

        //协议支付序列号
        facts.put("seqNo",seqNo);
        return true;
    }

    private String sendCardSigningCode(BindCardInBo bindCardInBo){
        String channel =bindCardInBo.getChannel();
        String cuid = bindCardInBo.getUid();
        String seqNo;
        if (configsUtil.inCardSignGrayNew(channel, cuid)) {
            log.info("sendCardSigningCode switch to V2 by uid {} and channel {}", cuid, channel);
            seqNo = bindCardService.sendCardSigningCodeV2(bindCardInBo);
        } else {
            seqNo= bindCardService.sendCardSigningCode(bindCardInBo);
        }
        return seqNo;
    }

    @Override
    public ChannelBusinessErrorEnum defaultResponseResult() {
        return ChannelBusinessErrorEnum.SEND_SING_CODE_ERROR;
    }


    @Override
    public String getName() {
        return "sendSigningCodeProcess";
    }
}
