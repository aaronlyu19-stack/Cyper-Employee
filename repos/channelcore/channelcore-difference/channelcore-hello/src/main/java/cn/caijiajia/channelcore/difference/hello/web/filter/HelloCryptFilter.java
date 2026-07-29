package cn.caijiajia.channelcore.difference.hello.web.filter;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import com.alibaba.fastjson.JSON;

import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;

public class HelloCryptFilter extends OncePerRequestFilter{
	private HelloCryptServiceUtilsImpl helloCryptServiceUtilsImpl;
	
	public HelloCryptServiceUtilsImpl getHelloCryptServiceUtilsImpl() {
		return helloCryptServiceUtilsImpl;
	}
	public void setHelloCryptServiceUtilsImpl(HelloCryptServiceUtilsImpl helloCryptServiceUtilsImpl) {
		this.helloCryptServiceUtilsImpl = helloCryptServiceUtilsImpl;
	}
	
	public HelloCryptFilter(HelloCryptServiceUtilsImpl helloCryptServiceUtilsImpl) {
		this.helloCryptServiceUtilsImpl = helloCryptServiceUtilsImpl ;
	} ;
	
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException  {
		HelloDecryptRequestWrapper decryptRequestWrapper = 
				new HelloDecryptRequestWrapper(request,helloCryptServiceUtilsImpl);
		HelloEncryptResponseWrapper encryptResponseWrapper = 
				new HelloEncryptResponseWrapper(response,helloCryptServiceUtilsImpl);
		String channel = StringUtils.substringBeforeLast(
				StringUtils.substringAfter(request.getRequestURI(), "api_hello/"), "/") ;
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
