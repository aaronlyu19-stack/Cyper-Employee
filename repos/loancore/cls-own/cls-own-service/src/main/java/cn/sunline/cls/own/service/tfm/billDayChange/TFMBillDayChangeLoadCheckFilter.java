package cn.sunline.cls.own.service.tfm.billDayChange;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.own.service.api.tfm.proto.TFMBillDayChangeReq;
import cn.sunline.cls.own.service.api.tfm.proto.TFMBillDayChangeResp;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/** 
 * 修改账单日数据校验
 * 
 * @author gaomeiling
 */
public class TFMBillDayChangeLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<TFMBillDayChangeReq,TFMBillDayChangeResp>>{
	private Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private LoadService loadService;

	@Override
	public ExecuteStatus process(ClsTxnContext<TFMBillDayChangeReq, TFMBillDayChangeResp> context) {
		TFMBillDayChangeReq req = context.getReqInfo();
		TFMBillDayChangeResp resp = context.getRespInfo();
		logger.info("校验合同表是否存在该合同号的数据：",req.getContrNo());
		//根据合同号查合同表
		ClsLoanAcct contract = loadService.loadContractByNo(req.getContrNo());
		if(null==contract){
			resp.setRespCode(RespCode.E_400.name());
			resp.setRespDesc("不存在该合同号的合同表数据");
			context.setRespInfo(resp);
			return ExecuteStatus.STOP;
		}
		List<ClsLoan> clsLoanList = loadService.retrieveClsLoanByContrNo(req.getContrNo());
		
		for (ClsLoan clsLoan : clsLoanList) {
			if(null==clsLoan.getPaidOutDate()){
				resp.setRespCode(RespCode.E_400.name());
				resp.setRespDesc("该客户下有未结清的账单制产品借据，不可修改账单日还款日");
				context.setRespInfo(resp);
				return ExecuteStatus.STOP;
			}
		}
		//将此条合同放入上下文中
		context.setContract(contract);
		return ExecuteStatus.CONTINUE;
	}
}