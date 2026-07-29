package cn.caijiajia.channelcore.difference.fql.service.web;

import cn.caijiajia.channelcore.difference.fql.constants.ResCode;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.FqlRequestWrapper;
import cn.caijiajia.channelcore.entity.config.ChannelBaseConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.RequestWrapper;
import cn.caijiajia.channelcore.entity.webvo.ResponseWrapper;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.http.IPublicParamCheckService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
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
@Slf4j
@Service
public class FqlPublicParamCheckServiceImpl implements IPublicParamCheckService {

    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public String channel() {
        return SystemChannel.FQL.getChannel();
    }

    @Autowired
    private FqlResponseService responseService;

    @Override
    public void checkPublicParam(String requestBody) {
        FqlRequestWrapper requestWrapper = JSONUtil.toBean(requestBody, FqlRequestWrapper.class);
        try {
            ValidateUtil.validate(requestWrapper);
        } catch (BizException e) {
            log.warn("FqlRequestWrapper param validate not pass by req {}", requestBody);
            throw new TerminationException(responseService.buildResponse(ResCode.FAIL,e.getErrorMessage()));
        }

        ChannelConfig channelConfig = configsUtil.fetchChannelConfigV1(SystemChannel.FQL.getChannel());
        ChannelBaseConfig channelBaseConfig = channelConfig.getChannelBaseConfig();
        // 检查appId
        if (channelBaseConfig == null || !requestWrapper.getPartner_id().equals(channelBaseConfig.getAppId())) {
            throw new TerminationException(responseService.buildResponse(ResCode.FAIL,"合作方编码非法"));
        }

        // 检查时间戳
//        boolean before = new Date(Long.parseLong(requestWrapper.getTimestamp())).before(new DateTime().minusMinutes(30).toDate());
//        if (before) {
//            throw new TerminationException(responseService.buildResponse(ResCode.FAIL,"req over time"));
//        }

    }
}
