package cn.caijiajia.channelcore.difference.yzf.web.filter;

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
public class YzfCryptFilter extends OncePerRequestFilter {
	private YzfCryptServiceUtilsImpl defaultCryptServiceUtilsImpl;
	public YzfCryptServiceUtilsImpl getYzfCryptServiceUtilsImpl() {
		return defaultCryptServiceUtilsImpl;
	} ;
	public void setYzfCryptServiceUtilsImpl(YzfCryptServiceUtilsImpl defaultCryptServiceUtilsImpl) {
		this.defaultCryptServiceUtilsImpl = defaultCryptServiceUtilsImpl;
	} ;
	public YzfCryptFilter(YzfCryptServiceUtilsImpl defaultCryptServiceUtilsImpl) {
		this.defaultCryptServiceUtilsImpl = defaultCryptServiceUtilsImpl ;
	} ;
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException  {
		YzfDecryptRequestWrapper decryptRequestWrapper = 
				new YzfDecryptRequestWrapper(request,defaultCryptServiceUtilsImpl);
		YzfEncryptResponseWrapper encryptResponseWrapper = 
				new YzfEncryptResponseWrapper(response,defaultCryptServiceUtilsImpl);
		String channel = StringUtils.substringBeforeLast(
				StringUtils.substringAfter(request.getRequestURI(), "api_tcjr/"), "/") ;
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
