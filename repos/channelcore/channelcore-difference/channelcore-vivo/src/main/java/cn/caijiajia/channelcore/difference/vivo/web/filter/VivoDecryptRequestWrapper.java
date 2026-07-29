package cn.caijiajia.channelcore.difference.vivo.web.filter;

import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoInDTO;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.utils.CryptServiceUtils;
import cn.caijiajia.framework.global.GlobalConstants;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StreamUtils;

import javax.servlet.ReadListener;
import javax.servlet.ServletInputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import java.io.ByteArrayInputStream;
import java.io.IOException;

public class VivoDecryptRequestWrapper extends HttpServletRequestWrapper {
	protected final Logger logger = LoggerFactory.getLogger(getClass());
	private CryptServiceUtils cryptServiceUtils ;
	
	private ServletInputStream thisInputStream ;
	
	public VivoDecryptRequestWrapper(HttpServletRequest request,CryptServiceUtils cryptServiceUtils) {
		super(request);
		this.cryptServiceUtils = cryptServiceUtils;
	}
	
	@Override
	public ServletInputStream getInputStream() throws IOException {
		ServletInputStream servletInputStream = super.getInputStream();
		if (thisInputStream == null) {
			byte[] bodyByte = StreamUtils.copyToByteArray(servletInputStream);
			logger.info("收到请求实际报文大小:{}",new Object[] {bodyByte.length});;
		    String requestBody = new String(bodyByte,GlobalConstants.DEFAULT_CHARSET);
		    VivoInDTO request = null ;
		    try {
		    	request = JSON.parseObject(requestBody, VivoInDTO.class);
			} catch (Exception e) {
				logger.warn("请求数据格式有误.", e);
			}
		    HttpReqContextLocal.get().refreshRequest(request);
		    request = (VivoInDTO)cryptServiceUtils.decrypt(request);
			ByteArrayInputStream inputStream = new ByteArrayInputStream(JSONObject.toJSONString(request).getBytes(GlobalConstants.DEFAULT_CHARSET));
			thisInputStream = new DecryptServletInputStream(inputStream);
		}
		return thisInputStream;
	}
	
	
	private class DecryptServletInputStream extends ServletInputStream  {
        private ByteArrayInputStream inputStream;

        public DecryptServletInputStream(ByteArrayInputStream inputStream) {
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
