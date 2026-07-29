package cn.sunline.cls.base.service.tnq.deposit;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.base.service.api.tnq.proto.TNQDepositReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQDepositResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.base.service.deposit.DepositAccount;
import cn.sunline.cls.infrastructure.shared.model.ClsAcct;
import cn.sunline.common.StringUtils;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 溢缴款查询业务逻辑
 * 
 * @author gaomeiling
 *
 */
@Service
public class TNQDepositProcBizFliter extends AbstractProcessFilter<ClsTxnContext<TNQDepositReq, TNQDepositResp>> {

	@Autowired
	private DepositAccount depositAccount;

	@Override
	public ExecuteStatus process(ClsTxnContext<TNQDepositReq, TNQDepositResp> context) {
		Map<String,String> paramMap = new HashMap<>();
		TNQDepositReq req = context.getReqInfo();
		TNQDepositResp resp = context.getRespInfo();
		if (StringUtils.isNotBlank(req.getAcctNo())) {
			paramMap.put("acctNo", req.getAcctNo());
		}else{
			paramMap.put("uid", req.getUid());
		}
		ClsAcct	clsAcct = depositAccount.selectClsAcct(paramMap);
		if(null==clsAcct){
			RespCode.E_999.exception("客户号/溢缴款账号有误");
		}
		resp.setUid(clsAcct.getUid());
		resp.setAcctNo(clsAcct.getAcctNo());
		resp.setCurrBal(clsAcct.getCurrBal());
		context.setRespInfo(resp);
		return ExecuteStatus.CONTINUE;
	}

}
