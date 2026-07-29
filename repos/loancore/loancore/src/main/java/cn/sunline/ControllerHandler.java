package cn.sunline;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.sunline.common.KC;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.CommonResponseCode;
import cn.sunline.rpc.common.txn.process.RPCHandler;

@Component
public class ControllerHandler {
	
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	private final static String moduel = "txnCommonHandler";
	
	@Autowired
	private RPCHandler rpcHandler;
	
	public <T> T handler(String serviceId, Object req, Class<T> repClass) {
		if(logger.isDebugEnabled()) {
			logger.debug("收到请求{},请求入参{}", serviceId, KC.json.serializerNoNull(req));
		}
		try {
			return rpcHandler.handler(moduel, serviceId, req, repClass);
		}catch (ProcessException e) {
			if(CommonResponseCode.E_001.name().equals(e.getErrorCode()) ||
					CommonResponseCode.E_010.name().equals(e.getErrorCode())) {
				throw new CjjClientException(400, e.getMessage(), e);
			}else {
				throw new CjjServerException(500, e.getMessage(), e);
			}
		} catch (Exception e) {
			throw new CjjServerException(500, "处理异常", e);
		}
	}
}
