package cn.sunline.cls.base.service.frontend;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import cn.sunline.rpc.common.txn.process.RPCHandler;

public abstract class AbsClsFrontend {

	@Autowired
	protected RPCHandler handler;

	@Value("#{env['txnCommonHandler']?:'txnCommonHandler'}")
	protected final String SERVICE_ID = "txnCommonHandler";

}
