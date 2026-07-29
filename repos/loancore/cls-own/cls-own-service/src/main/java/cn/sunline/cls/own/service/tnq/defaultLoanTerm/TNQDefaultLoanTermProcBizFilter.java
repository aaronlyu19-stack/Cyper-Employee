package cn.sunline.cls.own.service.tnq.defaultLoanTerm;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import cn.sunline.cls.base.service.api.tnq.proto.TNQDefaultLoanTermReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQDefaultLoanTermResp;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 默认分期期数查询
 * 
 * @author gaomeiling
 */
public class TNQDefaultLoanTermProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TNQDefaultLoanTermReq, TNQDefaultLoanTermResp>> {
	Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private LoadService loadService;

	@Transactional
	@Override
	public ExecuteStatus process(ClsTxnContext<TNQDefaultLoanTermReq, TNQDefaultLoanTermResp> context) {
		TNQDefaultLoanTermReq req = context.getReqInfo();
		TNQDefaultLoanTermResp resp = context.getRespInfo();
		resp.setUid(req.getUid());
		resp.setRespCode(RespCode.S_000.name());
		resp.setRespDesc("默认分期期数查询成功");
		logger.info("**********客户uid:{}开始进行默认分期期数查询**********",req.getUid());
		Map<String,String> parmMap = new HashMap<>();
		parmMap.put("uid", req.getUid());
		if(null!=req.getProductGroupType()){
			parmMap.put("product", req.getProductGroupType().name());
		}else{
			parmMap.put("product", ProductGroupType.Z.name());
		}
		ClsLoanAcct clsContract = loadService.loadContractByParam(parmMap);
		if (clsContract == null) {
			resp.setRespDesc("该用户ID:{"+parmMap.get("uid")+"}产品类型:{"+parmMap.get("product")+"}未查询到数据");
			context.setRespInfo(resp);
			return ExecuteStatus.STOP;
		}
		resp.setLoanAcctNo(clsContract.getLoanAcctNo());
		resp.setDefaultLoanTerm(String.valueOf(clsContract.getDefaultTerm()));
		context.setRespInfo(resp);
		return ExecuteStatus.CONTINUE;
	}

}
