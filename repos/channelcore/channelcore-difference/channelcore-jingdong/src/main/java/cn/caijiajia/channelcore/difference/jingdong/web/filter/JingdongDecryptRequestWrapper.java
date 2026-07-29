package cn.caijiajia.channelcore.difference.jingdong.web.filter;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import javax.servlet.ReadListener;
import javax.servlet.ServletInputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StreamUtils;
import com.alibaba.fastjson.JSON;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongInDTO;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.utils.CryptServiceUtils;
import cn.caijiajia.framework.global.GlobalConstants;

/**
 * <strong>解密Req包装类</strong>
 * @author lzb
 */
public class JingdongDecryptRequestWrapper extends HttpServletRequestWrapper {
	protected final Logger logger = LoggerFactory
            .getLogger(getClass());
	private CryptServiceUtils cryptServiceUtils ;
	
	private ServletInputStream thisInputStream ;
	
	public JingdongDecryptRequestWrapper(HttpServletRequest request,CryptServiceUtils cryptServiceUtils) {
		super(request);
		this.cryptServiceUtils = cryptServiceUtils;
	}
	
	@Override
	public ServletInputStream getInputStream() throws IOException {
		ServletInputStream servletInputStream = super.getInputStream();
		if (thisInputStream == null) {
			byte[] bodyByte = StreamUtils.copyToByteArray(servletInputStream);
			logger.info("收到请求实际报文大小:{}",bodyByte.length);
		    String requestBody = new String(bodyByte, GlobalConstants.DEFAULT_CHARSET);
		    JingdongInDTO request = JSON.parseObject(requestBody, JingdongInDTO.class);
		    if (bodyByte.length > 0) {
		    	 request = (JingdongInDTO)cryptServiceUtils.decrypt(request);
		    }
		    HttpReqContextLocal.get().refreshRequest(request);
			ByteArrayInputStream inputStream = new ByteArrayInputStream(JSON.toJSONString(request).getBytes(GlobalConstants.DEFAULT_CHARSET));
			thisInputStream = new DecryptServletInputStream(inputStream);
		}
		return thisInputStream;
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
