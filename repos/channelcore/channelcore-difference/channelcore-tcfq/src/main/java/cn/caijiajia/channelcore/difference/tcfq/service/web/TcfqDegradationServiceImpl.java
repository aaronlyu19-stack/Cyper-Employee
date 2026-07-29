package cn.caijiajia.channelcore.difference.tcfq.service.web;

import cn.caijiajia.channelcore.entity.webvo.ResponseWrapper;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.service.bo.degradation.ApiDegradationRequest;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.http.IApiDegradationService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * <pre>
 * 接口降级服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/3
 */
@Slf4j
public class TcfqDegradationServiceImpl implements IApiDegradationService {

    /**
     * API渠道接口正则
     */
    private static final String API_REGEX = "^/channelcore/api_tcfq/";

    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public String channel() {
        return SystemChannel.TCFQ.getChannel();
    }

    @Override
    public void checkDegradation(ApiDegradationRequest request) {
        try {
            String uri = request.getRequestUri();
            String requestUri = this.substringAfter(uri, API_REGEX);
            if (StringUtils.isNotBlank(requestUri)) {
                String routeName = StringUtils.substringBefore(requestUri, "/");
                String routeKey = StringUtils.substringAfter(requestUri, "/");
                boolean degradation = configsUtil.isDegradation(routeName, routeKey);
                if (degradation) {
                    log.info("api degradation by routeName {} and routeKey {}", routeName, routeKey);
                    throw new TerminationException(ResponseWrapper.builder()
                            .code(RespChannelCoreCode.STATUS_500.getCode())
                            .msg(RespChannelCoreCode.STATUS_500.getMsg())
                            .build());
                }
            }
        } catch (TerminationException e) {
            throw e;
        } catch (Exception e) {
            log.error("api degradation error", e);
        }
    }
}
