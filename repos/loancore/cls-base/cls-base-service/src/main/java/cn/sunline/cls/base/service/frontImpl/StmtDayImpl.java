package cn.sunline.cls.base.service.frontImpl;

import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.base.facility.manager.ContractManager;
import cn.sunline.cls.base.facility.manager.CustManager;
import cn.sunline.cls.base.service.api.frontInterfase.StmtDayInterfase;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.infrastructure.shared.model.ClsCustStmtUpdate;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.common.KC;
import cn.sunline.common.StringUtils;
import cn.sunline.feignReq.BillDayChangeReq;
import cn.sunline.feignReq.BillDayChangeResp;
import cn.sunline.feignReq.BillDayQueryReq;
import cn.sunline.feignReq.BillDayQueryResp;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 账单日实现
 * 
 * @author gaomeiling
 *
 */
@Service
public class StmtDayImpl implements StmtDayInterfase {
	Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private LoadService loadService;
	@Autowired
	private ContractManager contractManager;
	@Autowired
	private CustManager custManager;

	@Override
	public BillDayChangeResp tfmBillDayChangeGroup(BillDayChangeReq req) {
		BillDayChangeResp resp = new BillDayChangeResp();
		logger.info("校验合同表是否存在该合同号的数据：", req.getContrNo());
		// 根据合同号查合同表
		ClsLoanAcct contract = loadService.loadContractByNo(req.getContrNo());
		if (null == contract) {
			resp.setRespCode(RespCode.E_400.name());
			resp.setRespDesc("不存在该合同号的合同表数据");
			return resp;
		}
		List<ClsLoan> clsLoanList = loadService.retrieveClsLoanByContrNo(req.getContrNo());

		for (ClsLoan clsLoan : clsLoanList) {
			if (null == clsLoan.getPaidOutDate()) {
				resp.setRespCode(RespCode.E_400.name());
				resp.setRespDesc("该客户下有未结清的账单制产品借据，不可修改账单日还款日");
				return resp;
			}
		}
		logger.info("**********开始进行修改账单日业务处理**********");
		logger.info("合同号：", req.getContrNo());
		ClsCustStmtUpdate clsCustStmtUpdate = new ClsCustStmtUpdate();
		String stmtId = UUID.randomUUID().toString();
		// 账单编号
		clsCustStmtUpdate.setStmtId(stmtId);
		// 机构号
		clsCustStmtUpdate.setOrg(KC.threadLocal.getCurrentOrg());
		// 客服UID
		clsCustStmtUpdate.setUid(contract.getUid());
		// 合同号
		clsCustStmtUpdate.setLoanAcctNo(req.getContrNo());
		if (null != req.getNewCycleDay()) {
			// 变更后账单日
			clsCustStmtUpdate.setNewStmtDay(req.getNewCycleDay());
		}
		if (null != req.getNewPmtDay()) {
			// 变更后还款日
			clsCustStmtUpdate.setNewPmtDay(req.getNewPmtDay());
		}
		// 原账单日
		clsCustStmtUpdate.setOldStmtDay(contract.getStmtDay());
		// 原还款日
		clsCustStmtUpdate.setOldPmtDay(contract.getPmtDay());
		// 更新人
		if (StringUtils.isNotBlank(req.getUpdatedBy())) {
			clsCustStmtUpdate.setUpdatedBy(req.getUpdatedBy());
		}
		ClsCustStmtUpdate updateStmtUpdate = custManager.updateStmtUpdate(clsCustStmtUpdate);
		if (updateStmtUpdate == null) {
			resp.setRespCode(RespCode.E_400.name());
			resp.setRespDesc("客户账单更新表账单日和还款日更新失败");
			return resp;
		}
		if (null != req.getNewCycleDay()) {
			// 变更后账单日
			contract.setStmtDay(req.getNewCycleDay());
		}
		if (null != req.getNewPmtDay()) {
			// 变更后还款日
			contract.setPmtDay(req.getNewPmtDay());
		}
		// 更新人
		if (StringUtils.isNotBlank(req.getUpdatedBy())) {
			contract.setUpdatedBy(req.getUpdatedBy());
		}
		ClsLoanAcct clsContract = contractManager.updateContract(contract);
		if (clsContract == null) {
			resp.setRespCode(RespCode.E_400.name());
			resp.setRespDesc("合同表账单日和还款日更新失败");
			return resp;
		}
		resp.setContrNo(contract.getLoanAcctNo());
		resp.setRespCode(RespCode.E_200.name());
		resp.setRespDesc("账单日更新成功");
		return resp;
	}

	@Override
	public BillDayQueryResp tfmBillDayQueryGroup(BillDayQueryReq req) {
		logger.info("**********开始进行账单日查询**********");
		BillDayQueryResp resp = new BillDayQueryResp();
		logger.info("客户uid：", req.getUid());
		ClsLoanAcct clsContract = loadService.loadContractByUid(req.getUid());
		if (null == clsContract) {
			resp.setRespCode(RespCode.E_400.name());
			resp.setRespDesc("账单日查询失败");
			return resp;
		}
		// 合同号
		resp.setContrNo(clsContract.getLoanAcctNo());
		// 还款日
		resp.setPmtDay(clsContract.getPmtDay());
		// 账单日
		resp.setStmtDay(clsContract.getStmtDay());
		// 客户uid
		resp.setUid(clsContract.getUid());
		if (null != clsContract.getUpdatedAt()) {
			String format = KC.date.format(clsContract.getUpdatedAt(), "yyyy-MM-dd HH:mm:ss");
			// 更新时间
			resp.setUpdatedAt(format);
		}
		// 更新人
		resp.setUpdatedBy(clsContract.getUpdatedBy());
		resp.setRespCode(RespCode.E_200.name());
		resp.setRespDesc("账单日查询成功");
		return resp;
	}

}
