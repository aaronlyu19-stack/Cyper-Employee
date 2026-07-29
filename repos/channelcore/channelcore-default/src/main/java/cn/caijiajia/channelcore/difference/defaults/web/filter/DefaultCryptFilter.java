package cn.caijiajia.channelcore.difference.defaults.web.filter;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.web.filter.OncePerRequestFilter;

import com.alibaba.fastjson.JSON;

import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;

/**
 * <strong>加解密拦截器</strong>
 * @author shaowei.duan
 */
public class DefaultCryptFilter extends OncePerRequestFilter {
	private DefaultCryptServiceUtilsImpl defaultCryptServiceUtilsImpl;
	public DefaultCryptServiceUtilsImpl getDefaultCryptServiceUtilsImpl() {
		return defaultCryptServiceUtilsImpl;
	} ;
	public void setDefaultCryptServiceUtilsImpl(DefaultCryptServiceUtilsImpl defaultCryptServiceUtilsImpl) {
		this.defaultCryptServiceUtilsImpl = defaultCryptServiceUtilsImpl;
	} ;
	public DefaultCryptFilter(DefaultCryptServiceUtilsImpl defaultCryptServiceUtilsImpl) {
		this.defaultCryptServiceUtilsImpl = defaultCryptServiceUtilsImpl ;
	} ;
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException  {
		DefaultDecryptRequestWrapper decryptRequestWrapper = 
				new DefaultDecryptRequestWrapper(request,defaultCryptServiceUtilsImpl);
		DefaultEncryptResponseWrapper encryptResponseWrapper = 
				new DefaultEncryptResponseWrapper(response,defaultCryptServiceUtilsImpl);
		HttpReqContextLocal.creation() ;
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
