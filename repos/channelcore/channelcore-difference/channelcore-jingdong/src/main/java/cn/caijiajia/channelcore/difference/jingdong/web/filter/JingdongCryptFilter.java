package cn.caijiajia.channelcore.difference.jingdong.web.filter;

import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * <strong>加解密拦截器</strong>
 * @author lzb
 */
public class JingdongCryptFilter extends OncePerRequestFilter {
	private JingdongCryptServiceUtilsImpl defaultCryptServiceUtilsImpl;
	public JingdongCryptServiceUtilsImpl getJingdongCryptServiceUtilsImpl() {
		return defaultCryptServiceUtilsImpl;
	} ;
	public void setJingdongCryptServiceUtilsImpl(JingdongCryptServiceUtilsImpl defaultCryptServiceUtilsImpl) {
		this.defaultCryptServiceUtilsImpl = defaultCryptServiceUtilsImpl;
	} ;
	public JingdongCryptFilter(JingdongCryptServiceUtilsImpl defaultCryptServiceUtilsImpl) {
		this.defaultCryptServiceUtilsImpl = defaultCryptServiceUtilsImpl ;
	} ;
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException  {
		JingdongDecryptRequestWrapper decryptRequestWrapper =
				new JingdongDecryptRequestWrapper(request,defaultCryptServiceUtilsImpl);
		JingdongEncryptResponseWrapper encryptResponseWrapper =
				new JingdongEncryptResponseWrapper(response,defaultCryptServiceUtilsImpl);
		String channel = StringUtils.substringBeforeLast(
				StringUtils.substringAfter(request.getRequestURI(), "api_jdjq/"), "/") ;
		HttpReqContextLocal.creation() ;
		HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, channel);
		try {
			decryptRequestWrapper.getInputStream();
		} catch (TerminationException e) {
			///// 中断返回
			encryptResponseWrapper.transmit(JSON.toJSON(e.getResponse()).toString()); 
			return ;
		} ;
		filterChain.doFilter(decryptRequestWrapper,encryptResponseWrapper);
        encryptResponseWrapper.transmit(null);
	} ;
}
