package cn.caijiajia.channelcore.difference.liantong.web.filter;

import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.degradation.IApiDegradationService;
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
public class LiantongCryptFilter extends OncePerRequestFilter {
	private LiantongCryptServiceUtilsImpl defaultCryptServiceUtilsImpl;
	private IApiDegradationService apiDegradationService;
	public LiantongCryptServiceUtilsImpl getLiantongCryptServiceUtilsImpl() {
		return defaultCryptServiceUtilsImpl;
	} ;
	public void setLiantongCryptServiceUtilsImpl(LiantongCryptServiceUtilsImpl defaultCryptServiceUtilsImpl) {
		this.defaultCryptServiceUtilsImpl = defaultCryptServiceUtilsImpl;
	} ;
	public LiantongCryptFilter(LiantongCryptServiceUtilsImpl defaultCryptServiceUtilsImpl, IApiDegradationService apiDegradationService) {
		this.defaultCryptServiceUtilsImpl = defaultCryptServiceUtilsImpl ;
		this.apiDegradationService = apiDegradationService;
	} ;
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException  {
		LiantongDecryptRequestWrapper decryptRequestWrapper =
				new LiantongDecryptRequestWrapper(request,defaultCryptServiceUtilsImpl,apiDegradationService);
		LiantongEncryptResponseWrapper encryptResponseWrapper =
				new LiantongEncryptResponseWrapper(response,defaultCryptServiceUtilsImpl);
		String channel = StringUtils.substringBeforeLast(
				StringUtils.substringAfter(request.getRequestURI(), "api_wyd/"), "/") ;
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
