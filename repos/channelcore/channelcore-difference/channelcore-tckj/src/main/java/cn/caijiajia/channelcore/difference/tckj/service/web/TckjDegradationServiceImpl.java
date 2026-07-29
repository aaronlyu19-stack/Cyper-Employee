package cn.caijiajia.channelcore.difference.tckj.service.web;

import cn.caijiajia.channelcore.difference.tckj.constants.ResCode;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.TckjResponseWrapper;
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
public class TckjDegradationServiceImpl implements IApiDegradationService {

    /**
     * API渠道接口正则
     */
    private static final String API_REGEX = "^/channelcore/api_tckj/";

    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public String channel() {
        return SystemChannel.TCKJ.getChannel();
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
                    throw new TerminationException(TckjResponseWrapper.builder()
                            .code(ResCode.SYSTEM_ERROR.getCode())
                            .msg("服务降级").build());
                }
            }
        } catch (TerminationException e) {
            throw e;
        } catch (Exception e) {
            log.error("api degradation error", e);
        }
    }
}
