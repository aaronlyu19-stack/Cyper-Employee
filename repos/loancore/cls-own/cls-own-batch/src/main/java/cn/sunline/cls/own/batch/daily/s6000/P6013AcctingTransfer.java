package cn.sunline.cls.own.batch.daily.s6000;

import static cn.sunline.cls.base.facility.posting.AcctingManager.OVERDUE_DAYS_90;
import static cn.sunline.cls.param.constants.BucketConstants.ACRU_PEN;
import static cn.sunline.cls.param.constants.BucketConstants.PRINCIPAL;

import java.util.ArrayList;
import java.util.List;

import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.own.batch.utils.P6000EntityUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.BnpManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.posting.AcctingManager;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.base.facility.util.DateUtils;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanFeeDef;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermFee;
import cn.sunline.cls.own.batch.common.DataProcUtils;
import cn.sunline.cls.param.constants.BucketConstants;
import cn.sunline.cls.param.enums.BalSheet;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.cls.param.enums.UnmemoStatus;
import cn.sunline.common.KC;

/**
 * 形态结转计提
 * 
 * @author yuyang
 */
public class P6013AcctingTransfer implements ItemProcessor<LineItem<List<LoanInfo>>, LineItem<List<LoanInfo>>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private BatchStatusFacility batchFacility;
	@Autowired
	private AcctingManager acctingManager;
	@Autowired
	private TermManager termManager;
	@Autowired
	private BnpManager bnpManager;
	@Autowired
	private TxnManager txnManager;

	@Autowired
	private LoanCoreAppConfig loanCoreAppConfig;
	@Autowired
	private P6000EntityUtil p6000EntityUtil;
	
	@Override
	public LineItem<List<LoanInfo>> process(LineItem<List<LoanInfo>> line) throws Exception {
		List<LoanInfo> infos = line.getLineObject();
		List<Long> billNos = new ArrayList<>();
		List<Long> procBillNos = new ArrayList<>();
		for (LoanInfo info : infos) {
			if(logger.isDebugEnabled()) {
				logger.debug("形态结转计提作业, billNo[{}]", info.getLoan().getBillNo());
			}
			
			try{
				ClsLoan loan = info.getLoan();
				billNos.add(loan.getId());
				
				if(loan.getOverDueDate()==null) continue;
//				if(isAcctingXfr(info, loan)) return info;
				
				//核销后的借据不做形态结转
				if(loan.getLoanStatus() == LoanStatus.W) continue;
				
				for(ClsTerm term : info.getTermMap().values()){
					if(!term.getTermStatus().isOverDue()) continue;
					
					int origOverDueDays = DateUtils.getOverDueDays(term.getPmtDueDate(), batchFacility.getLastBatchDate(), true);
					int overDueDays = DateUtils.getOverDueDays(term.getPmtDueDate(), info.getProcessDate(), true);
					BalSheet origBalSheet = acctingManager.getBalSheet(origOverDueDays);
					BalSheet balSheet = acctingManager.getBalSheet(overDueDays);
					
					//正常转逾期（考虑跳批，故原逾期天数可能小于0）
					if((origBalSheet == BalSheet.N && balSheet == BalSheet.I) ||
							//逾期1-90天转逾期90天以上
							(origBalSheet == BalSheet.I && balSheet == BalSheet.O)){
						logger.debug("形态结转, 逾期天数[{}]->[{}], 期数[{}]", origOverDueDays, overDueDays,term.getTermNo());
						//更新balSheetMap
						info.getBalSheetMap().put(term.getTermNo(), balSheet);
						
						for(String bnp : BucketConstants.bnps){
							String bnpType = bnpManager.getBnpType(bnp);
							//非应计贷款的期供即使到期，此处也不再进行本金的结转（因为已经结转过）
							if (PRINCIPAL.equals(bnpType) && UnmemoStatus.Y == loan.getUnmemoStatus()) continue;
							//del by whn 2019-9-10  经与吴国俊沟通，G903不需要输出，全部注释。非应计贷款的期供即使到期，不需要进行本金的结转（前面已经结转）
							//txnManager.saveTxnGl(loan, term, bnpManager.getBnpType(bnp), bnpManager.getDueBnpBal(term, null, bnp), TxnCode.G903, origBalSheet, info.getProcessDate());
							txnManager.saveTxnGl(loan, term, bnpManager.getBnpType(bnp), bnpManager.getDueBnpBal(term, null, bnp), TxnCode.G904, balSheet, info.getProcessDate());
						}
						for(ClsLoanFeeDef fee : info.getLoanFeeDefList()){
							ClsTermFee termFee = info.getTermFeeMap().get(termManager.getTermFeeKey(term.getTermNo(), fee.getLoanFeeCd()));
							if(null!=termFee){
								//txnManager.saveTxnGl(loan, term, termFee.getLoanFeeCd(), termFee.getCtdFeeAmt(), TxnCode.G903, origBalSheet, info.getProcessDate());
								txnManager.saveTxnGl(loan, term, termFee.getLoanFeeCd(), termFee.getCtdFeeAmt(), TxnCode.G904, balSheet, info.getProcessDate());
							}
						}
						
						//逾期90天时，已累计罚息也应转表外
						//暂不考虑利息计提转表外，因为利息计提在到期还款日当天截止；此时不可能逾期90天
						if(overDueDays>OVERDUE_DAYS_90 && origOverDueDays<=OVERDUE_DAYS_90){
							//txnManager.saveTxnGl(loan, term, ACRU_PEN, term.getAcruPen(), TxnCode.G903, origBalSheet, info.getProcessDate());
							txnManager.saveTxnGl(loan, term, ACRU_PEN, term.getAcruPen(), TxnCode.G904, balSheet, info.getProcessDate());
							//逾期90天以上的借据（非应计贷款），未到期期供全部要进行本金的形态结转，转换为对应的逾期本金
							//备注：未到期的期供状态不会做任何变化
							if (loan.getUnmemoStatus() != UnmemoStatus.Y) {
								loan.setUnmemoStatus(UnmemoStatus.Y);
								logger.debug("转为非应计贷款");
								for (ClsTerm futureTerm : info.getTermMap().values()) {
									logger.debug("第[{}]期处理，状态[{}]",futureTerm.getTermNo(), futureTerm.getTermStatus());
									if (TermStatus.U == futureTerm.getTermStatus()
											|| (TermStatus.O == futureTerm.getTermStatus() && KC.date.isSameDay(futureTerm.getPmtDueDate(), info.isBatch() ? info.getProcessDate() : KC.date.addDays(info.getProcessDate(), -1)))) {
										// 转非应计时是账单日当天或未到期的期供
										txnManager.saveTxnGl(loan, futureTerm, PRINCIPAL, futureTerm.getSchdPrin(), TxnCode.G904, BalSheet.I, info.getProcessDate());
									}
								}
							}
						}
					}
				}
				procBillNos.add(loan.getId());
			}catch (Exception e) {
				logger.error("形态结转计提作业异常, 合同号{}", info.getLoan().getLoanAcctNo());
				throw e;
			}
		}
		if(loanCoreAppConfig.getDailyJobCfgBo().isP6013AcctingTransferLogSwitch()){
			logger.info("P6013AcctingTransfer数据处理,本次循环全部借据号为:{},处理的loanId为:{}",
					DataProcUtils.append(billNos), DataProcUtils.append(procBillNos));
		}
		p6000EntityUtil.flushEntity();
		return line;
	}


	/**
	 * 是否形态结转决策
	 * 
	 * @param info
	 * @param loan
	 * @return
	 */
//	private boolean isAcctingXfr(LoanInfo info, ClsLoan loan) {
//		// 正常转表内
//		if(!batchFacility.shouldProcess(loan.getNextCycleDate()) 
//				|| KC.date.truncatedCompareTo(loan.getNextCycleDate(), loan.getExpireDate(), Calendar.DATE) >0){
//			logger.debug("正常转表内, 结转日期[{}]", loan.getNextCycleDate());
//			return true;
//		}
//		// 表内转表外
//		else{
//			int overDueDays = DateEvaluator.getOverDueDays(loan.getOverDueDate(), info.getProcessDate(), true);
//			int origOverDueDays = DateEvaluator.getOverDueDays(loan.getOverDueDate(), batchFacility.getLastBatchDate(), true);
//			if(overDueDays>=OFF_BAL_SHEET_DAYS && origOverDueDays<OFF_BAL_SHEET_DAYS){
//				logger.debug("表内转表外, 逾期天数[{}]->[{}]", origOverDueDays, overDueDays);
//				return true;
//			}
//		}
//		return false;
//	}
	
}
