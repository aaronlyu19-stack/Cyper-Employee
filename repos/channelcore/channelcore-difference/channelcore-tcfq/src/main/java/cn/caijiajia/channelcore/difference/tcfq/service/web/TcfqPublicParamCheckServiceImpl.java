package cn.caijiajia.channelcore.difference.tcfq.service.web;

import cn.caijiajia.channelcore.entity.config.ChannelBaseConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.RequestWrapper;
import cn.caijiajia.channelcore.entity.webvo.ResponseWrapper;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.http.IPublicParamCheckService;
import cn.hutool.json.JSONUtil;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * <pre>
 * 公参校验
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/3
 */
@Service
public class TcfqPublicParamCheckServiceImpl implements IPublicParamCheckService {

    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public String channel() {
        return SystemChannel.TCFQ.getChannel();
    }

    @Override
    public void checkPublicParam(String requestBody) {
        RequestWrapper requestWrapper = JSONUtil.toBean(requestBody, RequestWrapper.class);
        String appId = requestWrapper.getPartner();
        Long t = requestWrapper.getRequestTime();
        // 公参非空校验
        if (StringUtils.isBlank(appId) || t == null) {
            throw new TerminationException(ResponseWrapper.builder()
                    .code(RespChannelCoreCode.STATUS_400.getCode())
                    .msg("合作方编码为空")
                    .build());
        }
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigV1(SystemChannel.TCFQ.getChannel());
        ChannelBaseConfig channelBaseConfig = channelConfig.getChannelBaseConfig();
        // 检查appId
        if (channelBaseConfig == null || !appId.equals(channelBaseConfig.getProductId())) {
            throw new TerminationException(ResponseWrapper.builder()
                    .code(RespChannelCoreCode.STATUS_400.getCode())
                    .msg("合作方编码非法")
                    .build());
        }
        // 检查时间戳
        boolean before = new Date(t).before(new DateTime().minusMinutes(30).toDate());
        if (before) {
            throw new TerminationException(ResponseWrapper.builder()
                    .code(RespChannelCoreCode.STATUS_400.getCode())
                    .msg("请求时间过期")
                    .build());
        }
    }
}
