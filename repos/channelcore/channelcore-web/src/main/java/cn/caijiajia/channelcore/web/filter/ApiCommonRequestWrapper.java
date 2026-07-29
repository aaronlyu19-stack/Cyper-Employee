package cn.caijiajia.channelcore.web.filter;

import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.degradation.ApiDegradationRequest;
import cn.caijiajia.channelcore.service.difference.BaseRestFulService;
import cn.caijiajia.channelcore.service.difference.RestFulServiceContext;
import cn.caijiajia.channelcore.service.difference.constants.RestFulServices;
import cn.caijiajia.channelcore.service.difference.http.IApiDegradationService;
import cn.caijiajia.channelcore.service.difference.http.ICryptRequestService;
import cn.caijiajia.channelcore.service.difference.http.IPublicParamCheckService;
import cn.caijiajia.framework.global.GlobalConstants;
import org.springframework.util.StreamUtils;

import javax.servlet.ReadListener;
import javax.servlet.ServletInputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import java.io.ByteArrayInputStream;
import java.io.IOException;

/**
 * 通用过滤器请求包装
 * 1. 参数解密
 * 2. 服务降级
 *
 * @author wangtaotao
 */
public class ApiCommonRequestWrapper extends HttpServletRequestWrapper {

    private ServletInputStream thisInputStream;
    private String channel;
    private RestFulServiceContext restFulServiceContext;

    public ApiCommonRequestWrapper(HttpServletRequest request, String channel, RestFulServiceContext restFulServiceContext) {
        super(request);
        this.channel = channel;
        this.restFulServiceContext = restFulServiceContext;
    }

    @Override
    public ServletInputStream getInputStream() throws IOException {
        ServletInputStream servletInputStream = super.getInputStream();
        if (thisInputStream == null) {
            byte[] bodyByte = StreamUtils.copyToByteArray(servletInputStream);
            String requestBody = new String(bodyByte, GlobalConstants.DEFAULT_CHARSET);
            HttpReqContextLocal.get().getArguments().put("requestBody", requestBody);
            // 公参校验
            this.checkPublicParam(requestBody);
            // 检查是否降级
            this.checkDegradation(requestBody);
            // 参数解密
            requestBody = this.decrypt(requestBody);
            ByteArrayInputStream inputStream = new ByteArrayInputStream(requestBody.getBytes(GlobalConstants.DEFAULT_CHARSET));
            thisInputStream = new CommonServletInputStream(inputStream);
        }
        return thisInputStream;
    }

    /**
     * 公参校验
     *
     * @param requestBody
     */
    private void checkPublicParam(String requestBody) {
        BaseRestFulService baseRestFulService = restFulServiceContext.fetchRestFulService(channel, RestFulServices.PUBLIC_PARAM_CHECK.getServiceId());
        if (baseRestFulService != null) {
            IPublicParamCheckService publicParamCheckService = (IPublicParamCheckService) baseRestFulService;
            publicParamCheckService.checkPublicParam(requestBody);
        }
    }

    /**
     * 参数解密
     *
     * @param requestBody
     * @return
     */
    private String decrypt(String requestBody) {
        BaseRestFulService baseRestFulService = restFulServiceContext.fetchRestFulService(channel, RestFulServices.CRYPT_REQUEST.getServiceId());
        if (baseRestFulService != null) {
            ICryptRequestService cryptRequestService = (ICryptRequestService) baseRestFulService;
            requestBody = cryptRequestService.decrypt(requestBody);
        }
        return requestBody;
    }

    /**
     * 检查是否降级
     *
     * @param requestBody
     */
    private void checkDegradation(String requestBody) {
        BaseRestFulService baseRestFulService = restFulServiceContext.fetchRestFulService(channel, RestFulServices.SERVICE_DEGRADATION.getServiceId());
        if (baseRestFulService != null) {
            IApiDegradationService apiDegradationService = (IApiDegradationService) baseRestFulService;
            ApiDegradationRequest apiDegradationRequest = new ApiDegradationRequest();
            apiDegradationRequest.setRequestUri(super.getRequestURI());
            apiDegradationRequest.setRequestContextType(super.getContentType());
            apiDegradationRequest.setRequestBody(requestBody);
            apiDegradationService.checkDegradation(apiDegradationRequest);
        }
    }


    private static class CommonServletInputStream extends ServletInputStream {

        private ByteArrayInputStream inputStream;

        public CommonServletInputStream(ByteArrayInputStream inputStream) {
            this.inputStream = inputStream;
        }

        @Override
        public boolean isFinished() {
            return inputStream.available() == 0;
        }

        @Override
        public boolean isReady() {
            return true;
        }

        @Override
        public void setReadListener(ReadListener listener) {
        }

        @Override
        public int read() throws IOException {
            return inputStream.read();
        }


    }

}
