package cn.sunline.cls.base.surface.impl.rpc;

import java.util.Properties;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import cn.sunline.cls.param.enums.AcctingMode;
import cn.sunline.rpc.common.txn.process.RPCHandler;
import cn.sunline.yer.dictionary.api.pp.protocol.PushReq;
import cn.sunline.yer.dictionary.api.pp.protocol.PushResp;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * rpc客户端调用公共类
 * 
 * @author mengfs
 *
 */
@Service
public class RpcClient {

	@Autowired
	private RPCHandler rpcHandler;

	@Value("#{env}")
	private Properties env;

	@Value("#{env['clsOwnServiceHandler']?:'clsOwnServiceHandler'}")
	private String clsOwnServiceHandler;
	@Value("#{env['clsOwnPushProcess']?:'tfbReposting'}")
	private String clsOwnPushProcess;
	@Value("#{env['clsTrustServiceHandler']?:'clsTrustServiceHandler'}")
	private String clsTrustServiceHandler;
	@Value("#{env['clsTrustPushProcess']?:'tfbReposting'}")
	private String clsTrustPushProcess;

	public void rePosting(PushReq req, AcctingMode acctingMode) {
		if (acctingMode != null) {
			switch (acctingMode) {
			case I:
				rpcHandler.handler(clsOwnServiceHandler, clsOwnPushProcess, req, PushResp.class);
				break;
			case P:
				rpcHandler.handler(clsTrustServiceHandler, clsTrustPushProcess, req, PushResp.class);
				break;
			default:
				RespCode.E_002.name();
				break;
			}
		}
	}
	public void revisit(PushReq req, AcctingMode acctingMode) {
		switch (acctingMode) {
		case I:
			rpcHandler.handler(clsOwnServiceHandler, clsOwnPushProcess, req, PushResp.class);
			break;
		case P:
			rpcHandler.handler(clsTrustServiceHandler, clsTrustPushProcess, req, PushResp.class);
			break;
		default:
			RespCode.E_002.name();
			break;
		}
	}
}
