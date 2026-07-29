package cn.caijiajia.channelcore.web;

import javax.servlet.ServletRequestEvent;

import org.springframework.web.context.request.RequestContextListener;

import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;

public class RequestContextListenerProcess extends RequestContextListener {

	public RequestContextListenerProcess() {
		super();
	} ;
	
	@Override
	public void requestInitialized(ServletRequestEvent requestEvent) {
		super.requestInitialized(requestEvent);
	} ;
	
	
	@Override
	public void requestDestroyed(ServletRequestEvent requestEvent) {
		super.requestDestroyed(requestEvent);
		HttpReqContextLocal.clear();
	} ;
	
}
