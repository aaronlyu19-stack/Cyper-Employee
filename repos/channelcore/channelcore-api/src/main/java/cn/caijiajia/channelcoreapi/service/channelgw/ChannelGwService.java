package cn.caijiajia.channelcoreapi.service.channelgw;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.creditcore.ChannelGwStatus;
import cn.caijiajia.channelcoreapi.domain.channelgw.ChannelGwResponseBO;
import cn.caijiajia.channelcoreapi.domain.channelgw.ChannelGwSendMsgBO;
import cn.caijiajia.channelcoreapi.domain.channelgw.IChannelGwBaseResult;
import cn.caijiajia.channelcoreapi.domain.imagedata.ImageDataDownloadRequest;
import cn.caijiajia.channelcoreapi.domain.imagedata.ImageDataDownloadResponse;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.channelgw.IChannelGwDelegator;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

/**
 * 渠道报文网关 相关服务
 *
 * @author liuchenglong
 * @date 2025-02-26 19:06
 */
@Slf4j
@Service("apiChannelGwService")
public class ChannelGwService {

    @Value("${spring.application.name}")
    private String applicationName;

    @Autowired
    private DelegatorFactory delegatorFactory;

    /**
     * 请求channelgw报文网关
     *
     * @param channel       渠道
     * @param interfaceId   接口id
     * @param message       消息对象
     * @param responseClazz 响应对象类型
     * @param <T>           响应对象类型
     * @return 响应结果
     */
    public <T extends IChannelGwBaseResult> T sendMsg(@NonNull String channel,
                                                      @NonNull String interfaceId,
                                                      @NonNull Object message,
                                                      @NonNull Class<T> responseClazz) {
        // 组装请求报文
        String messageJsonStr = JSON.toJSONString(message);
        String appId = (applicationName + "." + channel).toLowerCase();
        ChannelGwSendMsgBO msgBO = new ChannelGwSendMsgBO()
                .setInterfaceId(interfaceId)
                .setAppId(appId)
                .setMessage(messageJsonStr);
        // 推送报文网关
        try {
            IChannelGwDelegator channelGwDelegator = delegatorFactory.getDelegator(IChannelGwDelegator.class);
            ChannelGwResponseBO responseBO = channelGwDelegator.sendMsg(msgBO);
            return JSON.parseObject(responseBO.getMessageBody(), responseClazz);
        } catch (Exception e) {
            log.warn("调用报文网关异常，channel:{}, interfaceId:{}, message:{}", channel, interfaceId, messageJsonStr, e);
            throw new ApiBizException(ResponseEnum.CALL_EXTERNAL_ERROR.getCode(), "调用报文网关异常", e.getCause());
        }
    }

    /**
     * 通过报文网关下载文件
     *
     * @param channel     渠道
     * @param downloadUrl 文件下载地址
     * @param interfaceId 报文网关地址
     * @return 文件base64
     */
    public String downloadFile(String channel, String downloadUrl, String interfaceId) {
        ImageDataDownloadRequest imageDataDownloadRequest = new ImageDataDownloadRequest();
        imageDataDownloadRequest.setUrl(downloadUrl);
        final ImageDataDownloadResponse imageDataDownloadResponse = this.sendMsg(channel, interfaceId, imageDataDownloadRequest, ImageDataDownloadResponse.class);
        ValidateUtil.checkArgument(imageDataDownloadResponse != null && ChannelGwStatus.SUCCESS.equals(imageDataDownloadResponse.getStatus()), ResponseEnum.CREDIT_APPLY_IMAGE_DATA_ERROR);
        ValidateUtil.checkArgument(StringUtils.isNotBlank(imageDataDownloadResponse.getImageBase64()), ResponseEnum.CREDIT_APPLY_IMAGE_DATA_ERROR);
        return imageDataDownloadResponse.getImageBase64();
    }

}
