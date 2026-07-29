package cn.caijiajia.channelcore.service.common.degradation.impl;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.constants.FlowNodeConstants;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.bo.degradation.ApiDegradationRequest;
import cn.caijiajia.channelcore.service.common.degradation.IApiDegradationService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.difference.RestFulServiceContext;
import cn.caijiajia.channelcore.service.difference.credit.ICreditApplyNotifyService;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * <pre>
 * api服务下线相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/13
 */
@Slf4j
@Service
public class ApiDegradationServiceImpl implements IApiDegradationService {

    /**
     * API渠道接口正则
     */
    private static final String API_REGEX = "^/channelcore/api_(.+?)/";
    /**
     * 默认失败返回
     */
    private static final String DEFAULT_RES = "{\"code\":\"9999\",\"msg\":\"稍后再试\"}";

    @Autowired
    private ConfigsUtil configsUtil;

    @Autowired
    private RestFulServiceContext restFulServiceContext;

    /**
     * 检查是否降级
     *
     * @param request
     */
    @Override
    public void checkDegradation(ApiDegradationRequest request) {
        try {
            String uri = request.getRequestUri();
            String requestBody = request.getRequestBody();
            String requestUri = this.substringAfter(uri, API_REGEX);
            if (StringUtils.isNotBlank(requestUri)) {
                String routeName = StringUtils.substringBefore(requestUri, "/");
                String routeKey = StringUtils.substringAfter(requestUri, "/");
                if (CommonConsts.ROUTEKEY_GATEWAY.equals(routeKey) && MediaType.APPLICATION_JSON_VALUE.equals(request.getRequestContextType())) {
                    if (StringUtils.isNotBlank(requestBody)) {
                        JSONObject bodyJson = JSON.parseObject(requestBody);
                        if (bodyJson != null && bodyJson.containsKey(CommonConsts.ROUTEKEY_API)) {
                            routeKey = bodyJson.getString(CommonConsts.ROUTEKEY_API);
                        }
                    }
                }
                boolean degradation = configsUtil.isDegradation(routeName, routeKey);
                if (degradation) {
                    log.info("api degradation by routeName {} and routeKey {}", routeName, routeKey);
                    throw new TerminationException(ObjectUtils.defaultIfNull(configsUtil.degradationRes(), DEFAULT_RES));
                }
            }
        } catch (TerminationException e) {
            throw e;
        } catch (Exception e) {
            log.error("api degradation error", e);
        }
    }

    /**
     * 按正则截取字符串
     *
     * @param source
     * @param reg
     * @return
     */
    private String substringAfter(String source, String reg) {
        if (StringUtils.isNotBlank(source)) {
            Pattern pattern = Pattern.compile(reg);
            Matcher matcher = pattern.matcher(source);
            if (matcher.find()) {
                return StringUtils.substringAfter(source, matcher.group());
            }
        }
        return source;
    }

    /**
     * 通知渠道
     *
     * @param result              result
     * @param userApiAccountOutBo userApiAccountOutBo
     * @param ua                  ua
     * @param userApplylog        userApplylog
     * @param channel   channel
     * @param serviceId serviceId
     */
    @FlowNode(nodeId = FlowNodeConstants.CREDIT_APPLY_NOTIFY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void notify(String result, UserApiAccountOutBo userApiAccountOutBo, UserApply ua, UserApplyLog userApplylog, String channel, String serviceId) {
        ICreditApplyNotifyService creditApplyNotifyService = (ICreditApplyNotifyService) restFulServiceContext.fetchRestFulService(channel, serviceId);
        if (creditApplyNotifyService != null) {
            creditApplyNotifyService.notify(result, userApiAccountOutBo, ua, userApplylog);
        }
    }
}
