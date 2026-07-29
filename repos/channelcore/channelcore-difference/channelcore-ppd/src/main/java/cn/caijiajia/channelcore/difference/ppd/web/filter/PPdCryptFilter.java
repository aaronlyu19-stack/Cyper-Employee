package cn.caijiajia.channelcore.difference.ppd.web.filter;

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

public class PPdCryptFilter extends OncePerRequestFilter{
	private PPdCryptServiceUtilsImpl ppdCryptServiceUtilsImpl;
	
	public PPdCryptServiceUtilsImpl getPpdCryptServiceUtilsImpl() {
		return ppdCryptServiceUtilsImpl;
	}

	public void setPpdCryptServiceUtilsImpl(PPdCryptServiceUtilsImpl ppdCryptServiceUtilsImpl) {
		this.ppdCryptServiceUtilsImpl = ppdCryptServiceUtilsImpl;
	}

	public PPdCryptFilter(PPdCryptServiceUtilsImpl ppdCryptServiceUtilsImpl) {
		this.ppdCryptServiceUtilsImpl = ppdCryptServiceUtilsImpl ;
	} ;
	
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException  {
		PPdDecryptRequestWrapper decryptRequestWrapper = 
				new PPdDecryptRequestWrapper(request,ppdCryptServiceUtilsImpl);
		PPdEncryptResponseWrapper encryptResponseWrapper = 
				new PPdEncryptResponseWrapper(response,ppdCryptServiceUtilsImpl);
		String channel = StringUtils.substringBeforeLast(
				StringUtils.substringAfter(request.getRequestURI(), "api_ppd/"), "/") ;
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
