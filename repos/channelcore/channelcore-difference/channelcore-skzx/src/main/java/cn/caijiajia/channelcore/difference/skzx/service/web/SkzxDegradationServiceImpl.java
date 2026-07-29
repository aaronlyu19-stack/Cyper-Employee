package cn.caijiajia.channelcore.difference.skzx.service.web;

import cn.caijiajia.channelcore.difference.skzx.constants.ResCode;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.SkzxRequestWrapper;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.service.bo.degradation.ApiDegradationRequest;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.http.IApiDegradationService;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <pre>
 * 接口降级服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/3
 */
@Slf4j
@Service
public class SkzxDegradationServiceImpl implements IApiDegradationService {

    @Autowired
    private SkzxResponseService skzxResponseService;
    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public String channel() {
        return SystemChannel.SKZX.getChannel();
    }

    @Override
    public void checkDegradation(ApiDegradationRequest request) {
        try {
            String requestBody = request.getRequestBody();
            SkzxRequestWrapper requestWrapper = JSONUtil.toBean(requestBody, SkzxRequestWrapper.class);
            String routeName = SystemChannel.SKZX.getChannel();
            String routeKey = requestWrapper.getMethod();
            boolean degradation = configsUtil.isDegradation(routeName, routeKey);
            if (degradation) {
                log.info("api degradation by routeName {} and routeKey {}", routeName, routeKey);
                throw new TerminationException(skzxResponseService.buildResponse(ResCode.PARAM_ERROR, "服务降级"));
            }
        } catch (TerminationException e) {
            throw e;
        } catch (Exception e) {
            log.error("api degradation error", e);
        }
    }
}
