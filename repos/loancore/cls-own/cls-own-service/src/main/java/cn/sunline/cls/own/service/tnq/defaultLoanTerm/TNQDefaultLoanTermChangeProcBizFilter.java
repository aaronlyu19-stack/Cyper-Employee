package cn.sunline.cls.own.service.tnq.defaultLoanTerm;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import cn.sunline.cls.base.service.api.tnq.proto.TNQDefaultLoanTermChangeReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQDefaultLoanTermChangeResp;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.server.repos.RClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 默认分期期数修改
 * 
 * @author gaomeiling
 */
public class TNQDefaultLoanTermChangeProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TNQDefaultLoanTermChangeReq, TNQDefaultLoanTermChangeResp>> {
	Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private LoadService loadService;
	@Autowired
	private RClsLoanAcct rClsLoanAcct;

	@Transactional
	@Override
	public ExecuteStatus process(ClsTxnContext<TNQDefaultLoanTermChangeReq, TNQDefaultLoanTermChangeResp> context) {
		TNQDefaultLoanTermChangeReq req = context.getReqInfo();
		TNQDefaultLoanTermChangeResp resp = context.getRespInfo();
		resp.setUid(req.getUid());
		logger.info("**********客户uid:{}开始进行默认分期期数修改**********",req.getUid());
		Map<String,String> parmMap = new HashMap<>();
		parmMap.put("uid", req.getUid());
		if(null!=req.getProductGroupType()){
			parmMap.put("product", req.getProductGroupType().name());
		}else{
			parmMap.put("product", ProductGroupType.Z.name());
		}
		ClsLoanAcct clsContract = loadService.loadContractByParam(parmMap);
		if (clsContract == null) {
			resp.setRespCode(RespCode.E_001.name());
			resp.setRespDesc("该用户ID:{"+parmMap.get("uid")+"}产品类型:{"+parmMap.get("product")+"}不存在账户，无法修改");
			context.setRespInfo(resp);
			return ExecuteStatus.STOP;
		}
		clsContract.setDefaultTerm(Integer.valueOf(req.getDefaultLoanTerm()));
		rClsLoanAcct.save(clsContract);
		resp.setRespCode(RespCode.S_000.name());
		resp.setRespDesc("默认分期期数修改成功");
		context.setRespInfo(resp);
		return ExecuteStatus.CONTINUE;
	}

}
