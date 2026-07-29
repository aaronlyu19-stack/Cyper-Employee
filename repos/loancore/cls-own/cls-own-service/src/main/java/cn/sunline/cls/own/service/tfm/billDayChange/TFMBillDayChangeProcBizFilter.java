package cn.sunline.cls.own.service.tfm.billDayChange;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.manager.ContractManager;
import cn.sunline.cls.base.facility.manager.CustManager;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsCustStmtUpdate;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.own.service.api.tfm.proto.TFMBillDayChangeReq;
import cn.sunline.cls.own.service.api.tfm.proto.TFMBillDayChangeResp;
import cn.sunline.common.KC;
import cn.sunline.common.StringUtils;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 修改账单日业务处理
 * 
 * @author gaomeiling
 */
public class TFMBillDayChangeProcBizFilter
		extends AbstractProcessFilter<ClsTxnContext<TFMBillDayChangeReq, TFMBillDayChangeResp>> {
	Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private ContractManager contractManager;
	@Autowired
	private CustManager custManager;

	@Override
	public ExecuteStatus process(ClsTxnContext<TFMBillDayChangeReq, TFMBillDayChangeResp> context) {
		logger.info("**********开始进行修改账单日业务处理**********");
		TFMBillDayChangeReq req = context.getReqInfo();
		TFMBillDayChangeResp resp = context.getRespInfo();
		logger.info("合同号：",req.getContrNo());
		ClsLoanAcct contract = context.getContract();
		ClsCustStmtUpdate clsCustStmtUpdate = new ClsCustStmtUpdate();
		String stmtId = UUID.randomUUID().toString();
		//账单编号
		clsCustStmtUpdate.setStmtId(stmtId);
		//机构号
		clsCustStmtUpdate.setOrg(KC.threadLocal.getCurrentOrg());
		//客服UID
		clsCustStmtUpdate.setUid(contract.getUid());
		//合同号
		clsCustStmtUpdate.setLoanAcctNo(req.getContrNo());
		//变更后账单日
		clsCustStmtUpdate.setNewStmtDay(req.getNewCycleDay());
		//变更后还款日
		clsCustStmtUpdate.setNewPmtDay(req.getNewPmtDay());
		//原账单日
		clsCustStmtUpdate.setOldStmtDay(contract.getStmtDay());
		//原还款日
		clsCustStmtUpdate.setOldPmtDay(contract.getPmtDay());
		//更新人
		if(StringUtils.isNotBlank(req.getUpdatedBy())){
			clsCustStmtUpdate.setUpdatedBy(req.getUpdatedBy());
		}
		ClsCustStmtUpdate updateStmtUpdate = custManager.updateStmtUpdate(clsCustStmtUpdate);
		if(updateStmtUpdate==null){
			resp.setRespCode(RespCode.E_400.name());
			resp.setRespDesc("客户账单更新表账单日和还款日更新失败");
			context.setRespInfo(resp);
			return ExecuteStatus.STOP;
		}
		//变更后账单日
		contract.setStmtDay(req.getNewCycleDay());
		//变更后还款日
		contract.setPmtDay(req.getNewPmtDay());
		//更新人
		if(StringUtils.isNotBlank(req.getUpdatedBy())){
			contract.setUpdatedBy(req.getUpdatedBy());
		}
		ClsLoanAcct clsContract = contractManager.updateContract(contract);
		if(clsContract==null){
			resp.setRespCode(RespCode.E_400.name());
			resp.setRespDesc("合同表账单日和还款日更新失败");
			context.setRespInfo(resp);
			return ExecuteStatus.STOP;
		}
		resp.setContrNo(contract.getLoanAcctNo());
		resp.setRespCode(RespCode.E_200.name());
		resp.setRespDesc("账单日更新成功");
		context.setRespInfo(resp);
		return ExecuteStatus.CONTINUE;
	}

}
