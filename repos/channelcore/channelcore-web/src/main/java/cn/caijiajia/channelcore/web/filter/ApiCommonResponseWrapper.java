package cn.caijiajia.channelcore.web.filter;

import cn.caijiajia.channelcore.service.difference.RestFulServiceContext;
import cn.caijiajia.channelcore.service.difference.constants.RestFulServices;
import cn.caijiajia.channelcore.service.difference.http.ICryptRequestService;
import cn.caijiajia.framework.global.GlobalConstants;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;

import javax.servlet.ServletOutputStream;
import javax.servlet.ServletResponse;
import javax.servlet.WriteListener;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpServletResponseWrapper;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;

/**
 * 通用过滤器响应包装
 * 1. 参数加密
 *
 * @author wangtaotao
 */
public class ApiCommonResponseWrapper extends HttpServletResponseWrapper {
    protected final Logger logger = LoggerFactory.getLogger(getClass());

    private ByteArrayOutputStream outputStream;

    private String channel;
    private RestFulServiceContext restFulServiceContext;

    public ApiCommonResponseWrapper(HttpServletResponse response, String channel, RestFulServiceContext restFulServiceContext) {
        super(response);
        this.channel = channel;
        this.restFulServiceContext = restFulServiceContext;
        this.outputStream = new ByteArrayOutputStream(1024);
    }

    @Override
    public ServletOutputStream getOutputStream() throws IOException {
        return new CommonServletOutputStream(getResponse().getOutputStream());
    }

    String getResponseBody() throws UnsupportedEncodingException {
        return outputStream.toString(GlobalConstants.UTF_8);
    }

    void transmit(String errorRespBody) {
        String respBody;
        try {
            respBody = StringUtils.defaultIfBlank(errorRespBody, this.getResponseBody());
        } catch (Exception e) {
            logger.error("获取数据流str对象异常", e);
            respBody = "{\"code\":999,\"msg\":\"稍后再试\"}";
        }
        // 响应加密
        respBody = this.encrypt(respBody);
        byte[] respBytes = respBody.getBytes(StandardCharsets.UTF_8);
        ServletResponse servletResponse = getResponse();
        servletResponse.setContentType(MediaType.APPLICATION_JSON_VALUE);
        servletResponse.setContentLength(respBytes.length);
        PrintWriter writer = null;
        try {
            writer = servletResponse.getWriter();
            writer.write(new String(respBytes));
            writer.flush();
            servletResponse.flushBuffer();
        } catch (IOException e) {
            logger.error("获取流异常", e);
        } finally {
            if (writer != null) {
                writer.close();
            }
        }
    }

    /**
     * 响应加密
     *
     * @param respBody
     * @return
     */
    private String encrypt(String respBody) {
        ICryptRequestService cryptRequestService = (ICryptRequestService) restFulServiceContext.fetchRestFulService(channel, RestFulServices.CRYPT_REQUEST.getServiceId());
        if (cryptRequestService != null) {
            respBody = cryptRequestService.encrypt(respBody);
        }
        return respBody;
    }

    private class CommonServletOutputStream extends ServletOutputStream {
        private ServletOutputStream servletOutputStream;

        public CommonServletOutputStream(ServletOutputStream servletOutputStream) {
            this.servletOutputStream = servletOutputStream;
        }

        @Override
        public boolean isReady() {
            return servletOutputStream.isReady();
        }

        @Override
        public void setWriteListener(WriteListener writeListener) {
            servletOutputStream.setWriteListener(writeListener);
        }

        @Override
        public void write(int b) throws IOException {
            outputStream.write(b);
        }
    }
}
