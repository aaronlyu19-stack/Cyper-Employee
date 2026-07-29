package cn.caijiajia.channelcore.difference.tckj.service.web;

import cn.caijiajia.channelcore.difference.tckj.constants.ResCode;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.TckjRequestWrapper;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.TckjResponseWrapper;
import cn.caijiajia.channelcore.entity.config.ChannelBaseConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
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
public class TckjPublicParamCheckServiceImpl implements IPublicParamCheckService {

    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public String channel() {
        return SystemChannel.TCKJ.getChannel();
    }

    @Override
    public void checkPublicParam(String requestBody) {
        TckjRequestWrapper requestWrapper = JSONUtil.toBean(requestBody, TckjRequestWrapper.class);
        String appId = requestWrapper.getAppId();
        Long t = requestWrapper.get_t();
        String uid = requestWrapper.getUid();
        // 公参非空校验
        if (StringUtils.isAnyBlank(appId, uid) || t == null) {
            throw new TerminationException(TckjResponseWrapper.builder()
                    .code(ResCode.PARAM_ERROR.getCode())
                    .msg(ResCode.PARAM_ERROR.getMsg()).build());
        }
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigV1(SystemChannel.TCKJ.getChannel());
        ChannelBaseConfig channelBaseConfig = channelConfig.getChannelBaseConfig();
        // 检查appId
        if (channelBaseConfig == null || !appId.equals(channelBaseConfig.getAppId())) {
            throw new TerminationException(TckjResponseWrapper.builder()
                    .code(ResCode.APPID_ERROR.getCode())
                    .msg(ResCode.APPID_ERROR.getMsg()).build());
        }
        // 检查时间戳
        boolean before = new Date(t).before(new DateTime().minusMinutes(30).toDate());
        if (before) {
            throw new TerminationException(TckjResponseWrapper.builder()
                    .code(ResCode.REQUEST_OVER_TIME.getCode())
                    .msg(ResCode.REQUEST_OVER_TIME.getMsg()).build());
        }
    }
}
