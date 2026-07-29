package cn.caijiajia.payment.service.common.factory;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.service.annotation.SupportChannelService;
import cn.caijiajia.payment.service.common.channel.IChannelService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 根据 eventType 映射对应的 event handler
 *
 * @date 2021-09-15 15:04
 */
@Service
public class ChannelServiceFactory {

    @Autowired
    private List<IChannelService> channelServiceList;

    @Autowired
    private IChannelService defaultChannelServiceImpl;

    public IChannelService getThirdPartyChannelOrDefault(ThirdPartyChannel thirdPartyChannel) {
        Args.notNull(thirdPartyChannel, "thirdPartyChannel");

        List<IChannelService> channelServiceList = this.channelServiceList.stream()
                .filter(channelService -> {
                    Class<? extends IChannelService> aClass = channelService.getClass();

                    return aClass.isAnnotationPresent(SupportChannelService.class)
                            && aClass.getAnnotation(SupportChannelService.class).thirdPartyChannel().equals(thirdPartyChannel);
                })
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(channelServiceList)) {
            return defaultChannelServiceImpl;
        } else if (channelServiceList.size() > 1) {
            throw new CjjServerException(ErrorResponseConstants.SYSTEM_ERROR_MUL_SERVICE_IMPL_CODE, ErrorResponseConstants.SYSTEM_ERROR_MUL_SERVICE_IMPL_MSG);
        } else {
            return channelServiceList.get(0);
        }
    }

    public IChannelService getMerchPayThirdPartyChannelOrDefault(ThirdPartyChannel thirdPartyChannel) {
        Args.notNull(thirdPartyChannel, "thirdPartyChannel");

        List<IChannelService> channelServiceList = this.channelServiceList.stream()
                .filter(channelService -> {
                    Class<? extends IChannelService> aClass = channelService.getClass();

                    return aClass.isAnnotationPresent(SupportChannelService.class)
                            && aClass.getAnnotation(SupportChannelService.class).thirdPartyChannel().equals(thirdPartyChannel);
                })
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(channelServiceList)) {
            return defaultChannelServiceImpl;
        } else if (channelServiceList.size() > 1) {
            throw new CjjServerException(ErrorResponseConstants.SYSTEM_ERROR_MUL_SERVICE_IMPL_CODE, ErrorResponseConstants.SYSTEM_ERROR_MUL_SERVICE_IMPL_MSG);
        } else {
            return channelServiceList.get(0);
        }
    }
}
