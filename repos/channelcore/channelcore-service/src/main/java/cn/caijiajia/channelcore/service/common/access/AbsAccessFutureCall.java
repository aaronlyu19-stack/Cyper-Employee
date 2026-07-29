package cn.caijiajia.channelcore.service.common.access;

import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class AbsAccessFutureCall implements AccessTargetInterface{

	protected final Logger logger = LoggerFactory
                                               .getLogger(getClass());
	
	public String call(Map<String,Object> fact){
		Boolean isRun = when (fact) ;
		logger.info("规则:{},是否准入:{}", getTargeKey() , isRun);
		if (isRun) {
			try {
				return then (fact) ;
			} catch (Exception e) {
				logger.error("规则:"+getTargeKey()+",执行异常",e);
				return AccessTargetInterface
						.ACCESS_TARGE_DEFAULT;
			} 
		} ;		
		return AccessTargetInterface
				.ACCESS_TARGE_DEFAULT;
	} ;
}
