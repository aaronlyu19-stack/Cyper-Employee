package cn.sunline.cls.base.service.tfd.withdraw;

import java.util.List;

import cn.sunline.cls.base.service.comm.WithdrawService;
import cn.sunline.cls.base.service.comm.bo.RiskIntRateCheckResp;
import cn.sunline.cls.base.service.comm.bo.WithdrawAmtCheckResp;
import cn.sunline.cls.base.service.comm.respcode.WithdrawRespCode;
import com.alibaba.fastjson.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.posting.BlockCodeManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.service.api.comm.loan.proto.AgreementRateReq;
import cn.sunline.cls.base.service.api.comm.loan.proto.WithdrawReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDWithdrawReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDWithdrawResp;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 放款参数校验
 * 
 * @author yuyang
 */
public class TFDWithdrawLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<TFDWithdrawReq, TFDWithdrawResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private BlockCodeManager blockCodeManager;
	@Autowired
	private WithdrawService withdrawService;
	@Autowired
	private ParamManager paramService;
	@Autowired
	private LoanInquirer loanInquirer;
	@Autowired
	private LoadService loadService;
	
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TFDWithdrawReq, TFDWithdrawResp> context) {
		TFDWithdrawReq req = context.getReqInfo();
		WithdrawReq wd = req.getWithdrawReq();
		AgreementRateReq ag = req.getAgreementRateReq();
		LoanInfo info = context.getLoanInfo();
		
		if(wd == null){
			RespCode.E_001.exception("放款信息[withdrawReq]不能为空");
		}
		// 合同校验
		ClsLoanAcct contr = loadService.loadContr(info, req.getContrNo());
		logger.debug("合同编号: " +contr.getLoanAcctNo());
		if(!blockCodeManager.getWithdrawInd(contr.getBlockCode()).getBooleanValue()){
			RespCode.E_010.exception("锁定码拒绝放款: "+contr.getBlockCode());
		}
		
		// 加载校验产品
		paramService.loadProductGroup(contr.getProductGroupCd(), info);
		Product product = paramService.loadProduct(wd.getProductCd(), info);
		
		paramService.loadProductSub(wd.getRepayMethod() ,wd.getLoanTerm(), wd.getWithdrawAmt(), null, wd.getCycleInterval(), info);
		paramService.checkProductSub(context.getProcessDate(), info);

		// 校验放款请求
		withdrawService.checkWithdrawReq(wd, ag, info, product);
		
		// 校验周期间隔值
		Integer cycleInterval = CollectionUtils.isEmpty(product.cycleIntervalMap) ? null : product.cycleIntervalMap.get(wd.getRepayMethod());
		info.setCycleInterval(wd.getCycleInterval() == null ? cycleInterval : wd.getCycleInterval());
		
		// 提款最小金额
		if(product.withdrawingMinAmt!=null && wd.getWithdrawAmt().compareTo(product.withdrawingMinAmt) <0){
			logger.debug("提款金额: " +wd.getWithdrawAmt());
			logger.debug("提款最小金额: " +product.withdrawingMinAmt);
			RespCode.E_999.exception("提款金额不能低于提款最小金额");
		}

		// 提款额度上限校验
		WithdrawAmtCheckResp checkResp = withdrawService.checkWithdrawAmt(contr.getUid(), wd, product, ag);
		if (checkResp.isOverLimit()) {
			WithdrawRespCode.WDCS_001.putResp(context.getRespInfo(), JSONObject.toJSONString(checkResp));
			return ExecuteStatus.STOP;
		}
		// 校验借款定价利率限上限
		RiskIntRateCheckResp riskIntRateCheckResp = withdrawService.checkRiskIntRate(ag, product, info.getProductSub());
		if (riskIntRateCheckResp.isOverLimit()) {
			WithdrawRespCode.WDCS_002.putResp(context.getRespInfo(), JSONObject.toJSONString(riskIntRateCheckResp));
			return ExecuteStatus.STOP;
		}

		// 放款中的借据
		if (product.withdrawType != null) {
			switch (product.withdrawType) {
			// 单次用信
			case O:
				if(!loanInquirer.findLoanByContrNo(req.getContrNo()).isEmpty() 
						|| !loanInquirer.findLoanRegLendingOnJourney(req.getContrNo()).isEmpty()){
					RespCode.E_001.exception("单次提款产品, 已完成提款");
				}
				break;
			// 逐笔用信
			case S:
				if(!loanInquirer.findUnSettleLoanByContrNo(req.getContrNo()).isEmpty() 
						|| !loanInquirer.findLoanRegLendingOnJourney(req.getContrNo()).isEmpty()){
					RespCode.E_001.exception("逐笔提款产品, 存在未结清的借据");
				}
				break;
			// 多次用信
			case M:
				break;
			default:
				RespCode.E_003.exception("不存在的用信类型["+product.withdrawType+"}");
			}
		}
		
		// 随借随还 有效期内只能存在一个loan
		if(info.getProductSub().repayMethod == RepayMethod.AT){
			List<ClsLoan> unSettleloans = loanInquirer.findUnSettleLoanByContrNo(req.getContrNo());
			if(unSettleloans.size() >1){
				RespCode.E_999.exception("提款失败, 随借随还产品发现多笔借据");
			}else if(unSettleloans.size() == 1){
				ClsLoan loan = unSettleloans.get(0);
				info.setLoan(loan);
				
				// 检查原loan状态
				switch (loan.getLoanStatus()) {
				case N:
				case S:
					break;
				case O:
				case C:
				case T:
				case W:
					RespCode.E_010.exception("借据已逾期");//这里特意写逾期
					break;
				default:
					RespCode.E_998.exception("无效贷款状态: " +loan.getLoanStatus());
				}
			}
		}

		
		return ExecuteStatus.CONTINUE;
	}
}