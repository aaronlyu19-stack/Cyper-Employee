package cn.sunline.cls.own.batch.daily.s6000;

import java.util.ArrayList;
import java.util.List;

import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.helper.TerminateValueHelper;
import cn.sunline.cls.own.batch.utils.P6000EntityUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.posting.BlockCodeManager;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.own.batch.common.DataProcUtils;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.enums.TerminateReason;
import cn.sunline.common.KC;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 贷款终止
 * 
 * @author yuyang
 */
public class P6023LoanTerminate implements ItemProcessor<LineItem<List<LoanInfo>>, LineItem<List<LoanInfo>>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private BlockCodeManager blockCodeManager;
//	@Autowired
//	private ActionHandler actionHandler;
	@Autowired
	private OrderManager orderManager;
	@Autowired
	private LoanManager loanManager;

	@Autowired
	private LoanCoreAppConfig loanCoreAppConfig;
	@Autowired
	private TerminateValueHelper terminateValueHelper;
	@Autowired
	private P6000EntityUtil p6000EntityUtil;
	
	
	@Override
	public LineItem<List<LoanInfo>> process(LineItem<List<LoanInfo>> line) throws Exception {
		List<LoanInfo> infos = line.getLineObject();
		List<Long> billNos = new ArrayList<>();
		List<Long> procBillNos = new ArrayList<>();
		for (LoanInfo info : infos) {
			if(logger.isDebugEnabled()) {
				logger.debug("贷款终止作业, billNo[{}]", info.getLoan().getBillNo());
			}
			billNos.add(info.getLoan().getId());
			try{
				ClsLoan loan = info.getLoan();
				if(loan.getOverDueDate()==null) continue;
				if (loan.getLoanStatus() == LoanStatus.T || loan.getLoanStatus() == LoanStatus.W) continue;
				
				TerminateReason reason = getLoanTerminateReason(info);
				if(reason==null){
					continue;
				}else{
					if(orderManager.hasJourneyOrder(loan.getBillNo())){
						logger.debug("存在在途支付订单, 不执行终止");
						continue;
					}
					
					if (loanManager.hasJourneyLoanReg(loan.getBillNo())) {
						logger.debug("存在未完成贷款变更，不执行终止");
						continue;
					}
				}
				
				// 终止
				loan.setTerminateReason(reason);
				loan.setTerminateDate(info.getProcessDate());
				
				// 贷款终止原因不为空或者到期后终止
				if(reason != null || KC.date.truncatedDateCompareTo(info.getProcessDate(), loan.getExpireDate()) >0){
					logger.debug("贷款到期后终止, 到期日期[{}]", loan.getExpireDate());
					
					loanManager.updateLoanStatusHst(loan);
					loan.setLoanStatus(LoanStatus.T);
					// 固化当前产品配置的停息停费天数阈值
					loan.setPenStopDays(info.getProduct().terminateValue);
				}
				// shuhe终止后还款计划不发生变化
//			else{
//				logger.debug("贷款到期前终止, 到期日期[{}]", loan.getExpireDate());
//				
//				//生成loanReg信息
//				info.setLoanReg(loanManager.saveLoanReg(info.getContr(), loan, LoanAction.T, BigDecimal.ZERO, null, null, reason.getDesc(), Indicator.N, null, info));
////				loanActionHandler.processAction(info, false);
//				actionHandler.excute(info);
//			}
				procBillNos.add(info.getLoan().getId());
			}catch (Exception e) {
				logger.error("期供结转作业异常, 合同号{}", info.getLoan().getLoanAcctNo());
				throw e;
			}
		}
		if(loanCoreAppConfig.getDailyJobCfgBo().isP6023LoanTerminateLogSwitch()){
			logger.info("P6023LoanTerminate数据处理,本次循环全部借据号为:{},处理 的loanId为:{}",
					DataProcUtils.append(billNos), DataProcUtils.append(procBillNos));
		}
		p6000EntityUtil.flushEntity();
		return line;
	}


	private TerminateReason getLoanTerminateReason(LoanInfo info) {
		ClsLoan loan = info.getLoan();
		
		// 锁定码终止
		if(blockCodeManager.getTerminalInd(loan.getBlockCode()).getBooleanValue()){
			logger.debug("借据锁定码终止, 锁定码[{}]", loan.getBlockCode());
			return TerminateReason.B;
		}
		
		
		// 逾期自动终止, 产品参数
		switch (info.getProduct().terminateInd) {
		case N: 
			break;
		case A:
			Integer ageCd = Integer.valueOf(loan.getAgeCd());
			if (ageCd >= info.getProduct().terminateValue) {
				logger.debug("逾期账龄终止, 账龄[{}]", loan.getAgeCd());
				return TerminateReason.O;
			}
			break;
		case D:
			Integer overDueDays = KC.date.daysBetween(loan.getOverDueDate(), info.getProcessDate()) +1;
			int effectiveTerminateValue = terminateValueHelper.getEffectiveTerminateValue(
					loan, info.getProduct().terminateValue);
			if(overDueDays >= effectiveTerminateValue){
				logger.debug("逾期天数终止, 逾期天数[{}], 逾期日期[{}], 有效终止阈值[{}]",
						overDueDays,
						KC.date.format(loan.getOverDueDate(), KC.datetimePattern.DATE),
						effectiveTerminateValue);
				return TerminateReason.O;
			}
			break;
		default:
			RespCode.E_003.exception("不存在的贷款终止标识["+info.getProduct().terminateInd+"]");
		}
		
		return null;
	}
}
