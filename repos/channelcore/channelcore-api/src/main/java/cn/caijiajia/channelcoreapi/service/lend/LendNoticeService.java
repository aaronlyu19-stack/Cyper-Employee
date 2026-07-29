package cn.caijiajia.channelcoreapi.service.lend;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.channelgw.BaseChannelGwResult;
import cn.caijiajia.channelcoreapi.domain.lend.LendResultNoticeSendBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.service.channelgw.ChannelGwService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 借款通知服务
 *
 * @author liuchenglong
 * @date 2025-02-28 17:51
 */
@Slf4j
@Service("apiLendNoticeService")
public class LendNoticeService {

    @Autowired
    private ChannelGwService channelGwService;

    /**
     * 借款结果通知
     *
     * @param interfaceId            报文网关接口ID
     * @param lendResultNoticeSendBO 借款结果通知发送对象
     */
    public BaseChannelGwResult lendResultNotice(String interfaceId, LendResultNoticeSendBO lendResultNoticeSendBO) {
        try {
            return channelGwService.sendMsg(lendResultNoticeSendBO.getChannel(), interfaceId, lendResultNoticeSendBO, BaseChannelGwResult.class);
        } catch (Exception e) {
            log.warn("借款结果通知渠道异常, lendSerial:{}", lendResultNoticeSendBO.getLendSerial(), e);
            throw new ApiBizException(ResponseEnum.SYS_ERROR.getCode(), "借款结果通知渠道异常", e.getCause());
        }
    }

}
