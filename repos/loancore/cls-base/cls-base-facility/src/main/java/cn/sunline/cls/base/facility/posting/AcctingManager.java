package cn.sunline.cls.base.facility.posting;

import static cn.sunline.cls.base.facility.constants.Constants.RESULT_SCALE;
import static cn.sunline.cls.base.facility.constants.Constants.ROUNDING_MODE;
import static cn.sunline.cls.param.constants.BucketConstants.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.google.common.collect.Maps;

import cn.sunline.cls.base.facility.constants.Constants;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.util.Calculator;
import cn.sunline.cls.base.facility.util.DateUtils;
import cn.sunline.cls.base.facility.util.KcDateUtils;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.param.enums.BalSheet;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.common.KC;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.yer.dictionary.enums.RespCode;

@Component
public class AcctingManager {
	private Logger logger = LoggerFactory.getLogger(getClass());
	//逾期0天（不逾期）
	public static final Integer OVERDUE_DAYS_0=0;
	//逾期90天转表外
	public static final Integer OVERDUE_DAYS_90=90;
	//逾期180天核销
	public static final Integer OVERDUE_DAYS_180=180;

	@Autowired
	private TxnManager txnManager;
	

	/**
	 * 利息计提
	 * @param info
	 * @param term
	 * @param acctingAmt
	 * @param acctingBal
	 */
	public void acctingInt(LoanInfo info, ClsTerm term, TxnCode txnCode, BigDecimal acctingAmt, BigDecimal acctingBal) {
		logger.debug("借据[{}]，第[{}]期利息计提金额[{}], 计提后余额[{}]", term.getBillNo(), term.getTermNo(), acctingAmt, acctingBal);
		term.setAcctingInt(acctingBal);
		if(Constants.isDailyAccting.getBooleanValue()){
			txnManager.saveTxnGl(info.getLoan(), term, INTEREST, acctingAmt, txnCode, BalSheet.N, info.getProcessDate());
		} else {
			logger.debug("非按日计提不执行每日计提");
		}
	}
	
	/**
	 * 利息计提补记
	 * 不考虑跨账单日情况
	 * @param info
	 * @param startDate 开始补记日期 即lastBatchDate + 1
	 * @param endDate 补记结束日期 即batchDate -1
	 */
	public void acctingIntFillup(LoanInfo info, Date startDate, Date endDate) {
		ClsLoan loan = info.getLoan();
		ClsTerm term = info.getCurrTerm();
		Date makeUpDate = KC.date.addDays(loan.getNextCycleDate(), -1);
		

		BigDecimal acctingAmt = BigDecimal.ZERO;
		BigDecimal acctingBal = term.getSchdInt();
		if(KcDateUtils.containsDateBetween(makeUpDate, startDate, endDate)){
			// 补记中跨期末前一天
			// 补差
			acctingAmt = term.getSchdInt().subtract(term.getAcctingInt()).setScale(Constants.RESULT_SCALE, Constants.ROUNDING_MODE);
			// 且清零acctingAmt
			
		} else {
			acctingBal = this.calcAcctingBal(loan, endDate);
			if(acctingBal.compareTo(term.getSchdInt()) > 0) {
				// 超过schdInt则使用schdInt
				acctingBal = term.getSchdInt();
			}
			acctingAmt = acctingBal.subtract(term.getAcctingInt());
		}
		this.acctingInt(info, term, TxnCode.G991, acctingAmt, acctingBal);
	}
	
	/**
	 * 计算到按日计提 当天应计提余额
	 * @param loan
	 * @return
	 */
	public BigDecimal calcAcctingBal(ClsLoan loan, Date acctingDate) {
		BigDecimal acctingBal = BigDecimal.ZERO;
		Date startDate = loan.getLastCycleDate()==null?loan.getSetupDate():loan.getLastCycleDate();
		int days = KC.date.daysBetween(startDate, acctingDate) + 1;
		BigDecimal dayIntRt = Calculator.calcDayIntRt(loan.getIntRate(), loan.getIntRatePeriod());
		
		// 放款当天需要计提计息
		acctingBal = loan.getXfrOutPrin().multiply(dayIntRt).multiply(BigDecimal.valueOf(days)).setScale(RESULT_SCALE, ROUNDING_MODE);
		logger.debug("日期[{}]-[{}]计息间隔天数[{}]，日利率[{}]", KC.date.format(startDate,KC.datetimePattern.DATE), KC.date.format(acctingDate,KC.datetimePattern.DATE), days, dayIntRt);
		return acctingBal;
	}
	
	/**
	 * 根据逾期天数获取表内外标识
	 * 
	 * @param overDueDays
	 * @return
	 */
	public BalSheet getBalSheet(Integer overDueDays){
		if(overDueDays==null || overDueDays <= OVERDUE_DAYS_0){
			return BalSheet.N;
		}else if(overDueDays<=OVERDUE_DAYS_90){
			return BalSheet.I;
		}else{
			return BalSheet.O;
		}
	}
	
	
	public Map<Integer, BalSheet> loadBalSheet(LoanInfo info) {
		Map<Integer, BalSheet> map = info.getBalSheetMap();
		// 记录交易前balSheet
		if(map == null){
			map = Maps.newHashMap();
			info.setBalSheetMap(map);
			for (ClsTerm term : info.getTermMap().values()) {
				map.put(term.getTermNo(), this.getBalSheet(term, info.getProcessDate(), info.isBatch()));
			}
		}
		return map;
	}
	
	/**
	 * 根据term取表内外标识
	 * 
	 * @param term
	 * @return
	 */
	public BalSheet getBalSheet(ClsTerm term, Date processDate, boolean isBatch){
		if(term == null || !term.getTermStatus().isOverDue()){
			return BalSheet.N;
		}else if(DateUtils.getOverDueDays(term.getPmtDueDate(), processDate, isBatch) <= OVERDUE_DAYS_90){
			return BalSheet.I;
		}else{
			return BalSheet.O;
		}
	}
	
	public TxnCode getAcctingTxnCode(String bnp){
		switch (bnp) {
		case ACRU_INT:
			return TxnCode.G931;
		case ACRU_INT_DELAY:
			return TxnCode.G933;
		case ACRU_PEN:
			return TxnCode.G935;
		case ACRU_PEN_PURPOSE:
			return TxnCode.G937;
		case ACRU_COMP:
			return TxnCode.G939;
		default:
			throw new ProcessException(RespCode.E_001.name(), bnp + "不能获取息费累计交易码");
		}
	}
	public TxnCode getAcctingBackdateTxnCode(String bnp){
		switch (bnp) {
		case ACRU_INT:
			return TxnCode.G932;
		case ACRU_INT_DELAY:
			return TxnCode.G934;
		case ACRU_PEN:
			return TxnCode.G936;
		case ACRU_PEN_PURPOSE:
			return TxnCode.G938;
		case ACRU_COMP:
			return TxnCode.G940;
		default:
			throw new ProcessException(RespCode.E_001.name(), bnp + "不能获取息费冲正交易码");
		}
	}


	public void acctingPen(ClsTerm term) {
		// 统计应计罚息 = 累计罚息 + 已还罚息
		term.setAcctingPen(term.getAcruPen().setScale(RESULT_SCALE, ROUNDING_MODE).add(term.getPaidPen()));
		logger.debug("借据[{}]，第[{}]期罚息计提后余额[{}]", term.getBillNo(), term.getTermNo(), term.getAcctingPen());
	}
}
