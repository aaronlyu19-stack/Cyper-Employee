package cn.caijiajia.channelcore.difference.liantong.web.filter;

import cn.caijiajia.channelcore.difference.liantong.entity.webvo.LiantongInDTO;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.degradation.ApiDegradationRequest;
import cn.caijiajia.channelcore.service.common.degradation.IApiDegradationService;
import cn.caijiajia.channelcore.service.utils.CryptServiceUtils;
import cn.caijiajia.framework.global.GlobalConstants;
import com.alibaba.fastjson.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StreamUtils;

import javax.servlet.ReadListener;
import javax.servlet.ServletInputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import java.io.ByteArrayInputStream;
import java.io.IOException;

/**
 * <strong>解密Req包装类</strong>
 * @author lzb
 */
public class LiantongDecryptRequestWrapper extends HttpServletRequestWrapper {
	protected final Logger logger = LoggerFactory
            .getLogger(getClass());
	private CryptServiceUtils cryptServiceUtils ;
	private ServletInputStream thisInputStream ;
	private IApiDegradationService apiDegradationService;
	
	public LiantongDecryptRequestWrapper(HttpServletRequest request,CryptServiceUtils cryptServiceUtils,IApiDegradationService apiDegradationService) {
		super(request);
		this.cryptServiceUtils = cryptServiceUtils;
		this.apiDegradationService = apiDegradationService;
	} ;
	
	@Override
	public ServletInputStream getInputStream() throws IOException {
		ServletInputStream servletInputStream = super.getInputStream();
		if (thisInputStream == null) {
			byte[] bodyByte = StreamUtils.copyToByteArray(servletInputStream);
			logger.info("收到请求实际报文大小:{}",bodyByte.length);
		    String requestBody = new String(bodyByte, GlobalConstants.DEFAULT_CHARSET);
			// 检查是否降级
			checkDegradation(requestBody);
			LiantongInDTO request = JSON.parseObject(requestBody, LiantongInDTO.class);
		    HttpReqContextLocal.get().refreshRequest(request);
		    request = (LiantongInDTO)cryptServiceUtils.decrypt(request);
			ByteArrayInputStream inputStream = new ByteArrayInputStream(JSON.toJSONString(request).getBytes(GlobalConstants.DEFAULT_CHARSET));
			thisInputStream = new DecryptServletInputStream(inputStream);
		} ;
		return thisInputStream;
	}

	/**
	 * 检查是否降级
	 * @param requestBody
	 */
	private void checkDegradation(String requestBody) {
		ApiDegradationRequest apiDegradationRequest = new ApiDegradationRequest();
		apiDegradationRequest.setRequestUri(super.getRequestURI());
		apiDegradationRequest.setRequestContextType(super.getContentType());
		apiDegradationRequest.setRequestBody(requestBody);
		apiDegradationService.checkDegradation(apiDegradationRequest);
	}

	
	private class DecryptServletInputStream extends ServletInputStream  {
        private ByteArrayInputStream inputStream;

        public DecryptServletInputStream(ByteArrayInputStream inputStream) {
            this.inputStream = inputStream;
        } ;
		@Override
		public boolean isFinished() {
			return inputStream.available() == 0;
		} ;
		@Override
		public boolean isReady() {
			return true;
		} ;
		@Override
		public void setReadListener(ReadListener listener) {
		} ;
		@Override
		public int read() throws IOException {
			return inputStream.read();
		}
		
		
	}
}
