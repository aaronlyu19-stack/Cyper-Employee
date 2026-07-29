package cn.caijiajia.channelcore.web.filter;

import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.difference.RestFulServiceContext;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * <strong>通用拦截器</strong>
 * 1. 加解密
 * 2. 服务降级
 *
 * @author lzb
 */
public class ApiCommonFilter extends OncePerRequestFilter {

    /**
     * API渠道接口正则
     */
    private static final String API_REGEX = "^/channelcore/api_(.+?)/";

    private RestFulServiceContext restFulServiceContext;

    public ApiCommonFilter(RestFulServiceContext restFulServiceContext) {
        this.restFulServiceContext = restFulServiceContext;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        // 根据请求URL解析渠道
        String requestUri = this.substringAfter(request.getRequestURI(), API_REGEX);
        String channel = StringUtils.substringBefore(requestUri, "/");
        HttpReqContextLocal.creation();
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, channel);
        // 构建filter请求和响应的包装类
        ApiCommonRequestWrapper requestWrapper = new ApiCommonRequestWrapper(request, channel, restFulServiceContext);
        ApiCommonResponseWrapper responseWrapper = new ApiCommonResponseWrapper(response, channel, restFulServiceContext);

        try {
            requestWrapper.getInputStream();
        } catch (TerminationException e) {
            // 中断返回
            responseWrapper.transmit(JSON.toJSON(e.getResponse()).toString());
            return;
        }
        filterChain.doFilter(requestWrapper, responseWrapper);
        responseWrapper.transmit(null);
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
}
