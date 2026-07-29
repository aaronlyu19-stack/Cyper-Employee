package cn.sunline.cls.own.service.tnq.billday;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import cn.sunline.cls.base.facility.manager.ContractManager;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillDayReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillDayResp;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 账单日查询
 * 
 * @author gaomeiling
 */
public class TNQBillDayProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TNQBillDayReq, TNQBillDayResp>> {
	Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private LoadService loadService;
	@Autowired
	private ContractManager contractManager;

	@Transactional
	@Override
	public ExecuteStatus process(ClsTxnContext<TNQBillDayReq, TNQBillDayResp> context) {
		TNQBillDayReq req = context.getReqInfo();
		TNQBillDayResp resp = context.getRespInfo();
		logger.info("**********客户uid:{}开始进行账单日查询**********",req.getUid());
		
		ClsLoanAcct clsContract = loadService.loadContractByUid(req.getUid());
		Map<String, Integer> map = contractManager.updateContrStmtDay(clsContract, ProductGroupType.Z, req.getUid(), req.isUpdateFlag());
		if (clsContract != null) {
			//合同号
			resp.setContrNo(clsContract.getLoanAcctNo());
			//更新时间
			resp.setUpdatedAt(clsContract.getUpdatedAt());
			//更新人
			resp.setUpdatedBy(clsContract.getUpdatedBy());
		}
		//还款日
		resp.setPmtDay(map.get(ClsLoanAcct.P_PMT_DAY));
		//账单日
		resp.setStmtDay(map.get(ClsLoanAcct.P_STMT_DAY));
		//客户uid
		resp.setUid(req.getUid());
		resp.setRespCode(RespCode.S_000.name());
		resp.setRespDesc("账单日查询成功");
		context.setRespInfo(resp);
		
		logger.info("根据uid={}查询出的账单日StmtDay={},还款日PmtDay={}",
				req.getUid(),resp.getStmtDay(),resp.getPmtDay());
		
		return ExecuteStatus.CONTINUE;
	}

}
