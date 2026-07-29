package cn.caijiajia.channelcore.difference.bairong.web.filter;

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
public class BairongCryptFilter extends OncePerRequestFilter {
	private BairongCryptServiceUtilsImpl defaultCryptServiceUtilsImpl;
	public BairongCryptServiceUtilsImpl getBairongCryptServiceUtilsImpl() {
		return defaultCryptServiceUtilsImpl;
	} ;
	public void setBairongCryptServiceUtilsImpl(BairongCryptServiceUtilsImpl defaultCryptServiceUtilsImpl) {
		this.defaultCryptServiceUtilsImpl = defaultCryptServiceUtilsImpl;
	} ;
	public BairongCryptFilter(BairongCryptServiceUtilsImpl defaultCryptServiceUtilsImpl) {
		this.defaultCryptServiceUtilsImpl = defaultCryptServiceUtilsImpl ;
	} ;
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException  {
		BairongDecryptRequestWrapper decryptRequestWrapper =
				new BairongDecryptRequestWrapper(request,defaultCryptServiceUtilsImpl);
		BairongEncryptResponseWrapper encryptResponseWrapper =
				new BairongEncryptResponseWrapper(response,defaultCryptServiceUtilsImpl);
		String channel = StringUtils.substringBeforeLast(
				StringUtils.substringAfter(request.getRequestURI(), "api_bryc/"), "/") ;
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
