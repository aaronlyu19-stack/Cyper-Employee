package cn.caijiajia.channelcore.difference.hello.web.filter;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import javax.servlet.ServletOutputStream;
import javax.servlet.ServletResponse;
import javax.servlet.WriteListener;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpServletResponseWrapper;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import com.alibaba.fastjson.JSON;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.HelloOutDTO;
import cn.caijiajia.channelcore.service.utils.CryptServiceUtils;
import cn.caijiajia.framework.global.GlobalConstants;

public class HelloEncryptResponseWrapper extends HttpServletResponseWrapper {
	protected final Logger logger = LoggerFactory.getLogger(getClass());
	private CryptServiceUtils cryptServiceUtils ;
	private ByteArrayOutputStream outputStream ;
	public HelloEncryptResponseWrapper(HttpServletResponse response , CryptServiceUtils cryptServiceUtils) {
		super(response);
		this.cryptServiceUtils = cryptServiceUtils ;
		this.outputStream = new ByteArrayOutputStream(1024);
	} ;
    @Override
    public ServletOutputStream getOutputStream() throws IOException {
        return new EncryptServletOutputStream(getResponse().getOutputStream());
    } ;
    String getResponseBody() throws UnsupportedEncodingException {
        return outputStream.toString(GlobalConstants.UTF_8);
    } ;
    void transmit (String errorRespBody) {
    	String respBody = null ;
    	HelloOutDTO response = null ;
    	try {
    		respBody = StringUtils.defaultIfBlank(errorRespBody, this.getResponseBody()) ;
    		response = JSON.parseObject(respBody, HelloOutDTO.class);
    		response = (HelloOutDTO)cryptServiceUtils.encrypt(response);
		} catch (Exception e) {
			logger.error("获取数据流str对象异常",e);
			respBody = "{\"code\":2,\"msg\":\"稍后再试\"}";
		} ;
    	byte[] respBytes = JSON.toJSONBytes(response);
    	ServletResponse servletResponse = getResponse();
    	servletResponse.setContentType(MediaType.APPLICATION_JSON_VALUE);
    	servletResponse.setContentLength(respBytes.length);
    	PrintWriter writer = null;
    	try {
    		writer = servletResponse.getWriter() ;
    		writer.write(new String(respBytes));
    		writer.flush();
			servletResponse.flushBuffer();
		} catch (IOException e) {
			logger.error("获取流异常",e);
		} finally {
			if(writer!=null) {
			    writer.close();
		    } ;
		}
    } ;
	private class EncryptServletOutputStream extends ServletOutputStream {
        private ServletOutputStream servletOutputStream;
        public EncryptServletOutputStream(ServletOutputStream servletOutputStream) {
            this.servletOutputStream = servletOutputStream;
        } ;
        @Override
        public boolean isReady() {
            return servletOutputStream.isReady();
        } ;
        @Override
        public void setWriteListener(WriteListener writeListener) {
            servletOutputStream.setWriteListener(writeListener);
        } ;
        @Override
        public void write(int b) throws IOException {
            outputStream.write(b);
        } ;
	}
}
