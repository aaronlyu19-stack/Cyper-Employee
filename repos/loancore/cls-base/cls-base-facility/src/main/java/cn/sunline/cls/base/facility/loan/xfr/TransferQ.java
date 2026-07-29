package cn.sunline.cls.base.facility.loan.xfr;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanFeeDef;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermFee;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.cls.param.enums.TxnCode;

import java.math.BigDecimal;
import java.util.Objects;

import static cn.sunline.cls.base.facility.constants.Constants.*;

/**
 * 固定期限的转入
 * 当期期供结转本息费并交易入账
 * 
 * @author yuyang
 */
@Component
public class TransferQ extends Transfer {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private TermManager termManager;
	@Autowired
	private TxnManager txnManager;
	
	
	@Override
	public boolean cycleDayXfr(LoanInfo info, ClsTerm xfrTerm) {
		logger.debug("固定期限转入");
		ClsLoan loan = info.getLoan();
		
//		ClsLoan loan = info.getLoan();
//		ClsTerm currTerm = info.getCurrTerm();
		
		if (xfrTerm.getTermStatus() == TermStatus.X) {
			// 期供状态更新
			xfrTerm.setTermStatus(TermStatus.O);
			info.getTermList().add(xfrTerm);
			return false;
		}
		if(xfrTerm.getTermStatus().isXfr()){
			// 如果term已结转返回
			return false;
		}
		info.getTermList().add(xfrTerm);
		
		// 本金转出
//		txnManager.postingTxn(info, TxnCode.G103, xfrTerm.getSchdPrin(), xfrTerm);
		
		// 本金结转
		loan.setXfrOutPrin(loan.getXfrOutPrin().subtract(xfrTerm.getSchdPrin()));
		xfrTerm.setCtdPrin(xfrTerm.getSchdPrin());
		xfrTerm.setDueBal(xfrTerm.getDueBal().add(xfrTerm.getSchdPrin()));
		txnManager.postingTxn(info, info.getOrder(), xfrTerm, TxnCode.G104, xfrTerm.getSchdPrin());
		
		// 利息入账
		txnManager.postingTxn(info, info.getOrder(), xfrTerm, TxnCode.G201, xfrTerm.getSchdInt());
		
		// 贷款服务费入账
		txnManager.postingTxn(info, info.getOrder(), xfrTerm, TxnCode.G521, xfrTerm.getSchdLoanServFee());
		
		// 分期服务费入账
		txnManager.postingTxn(info, info.getOrder(), xfrTerm, TxnCode.G531, xfrTerm.getSchdTermServFee());
		
		// 担保费入账
		txnManager.postingTxn(info, info.getOrder(), xfrTerm, TxnCode.G541, xfrTerm.getSchdGuaranteeFee());

		// 资产管理咨询费入账
		txnManager.postingTxn(info, info.getOrder(), xfrTerm, TxnCode.G565, xfrTerm.getSchdAmcFee());
		
		// 费用入账
		for(ClsLoanFeeDef loanFeeDef : info.getLoanFeeDefList()){
			ClsTermFee xfrTermFee = info.getTermFeeMap().get(termManager.getTermFeeKey(xfrTerm.getTermNo(), loanFeeDef.getLoanFeeCd()));
			if (xfrTermFee != null) {
				txnManager.postingTxn(info, TxnCode.G511, xfrTermFee.getSchdFeeAmt(), xfrTerm, xfrTermFee);
			}
		}
		
		// 期供状态更新
		xfrTerm.setTermStatus(TermStatus.O);
		return true;
	}

	@Override
	public ClsTerm cycleDayXfrClsTerm(LoanInfo info, ClsTerm xfrTerm) {
		logger.debug("固定期限转入");
		ClsLoan loan = info.getLoan();

//		ClsLoan loan = info.getLoan();
//		ClsTerm currTerm = info.getCurrTerm();

		if(xfrTerm.getTermStatus().isXfr()){
			// 如果term已结转返回
			return xfrTerm;
		}
//		info.getTermList().add(xfrTerm);

		// 本金转出
//		txnManager.postingTxn(info, TxnCode.G103, xfrTerm.getSchdPrin(), xfrTerm);

		// 本金结转
		loan.setXfrOutPrin(loan.getXfrOutPrin().subtract(xfrTerm.getSchdPrin()));
		xfrTerm.setCtdPrin(xfrTerm.getSchdPrin());
		xfrTerm.setDueBal(xfrTerm.getDueBal().add(xfrTerm.getSchdPrin()));
		txnManager.postingTxn(info, info.getOrder(), xfrTerm, TxnCode.G104, xfrTerm.getSchdPrin());

		// 利息入账
		txnManager.postingTxn(info, info.getOrder(), xfrTerm, TxnCode.G201, xfrTerm.getSchdInt());
//		xfrTerm.setCtdInt(xfrTerm.getSchdInt());

		// 贷款服务费入账
		txnManager.postingTxn(info, info.getOrder(), xfrTerm, TxnCode.G521, xfrTerm.getSchdLoanServFee());

		// 分期服务费入账
		txnManager.postingTxn(info, info.getOrder(), xfrTerm, TxnCode.G531, xfrTerm.getSchdTermServFee());

		// 担保费入账
		txnManager.postingTxn(info, info.getOrder(), xfrTerm, TxnCode.G541, xfrTerm.getSchdGuaranteeFee());

		// 资产管理咨询费入账
		txnManager.postingTxn(info, info.getOrder(), xfrTerm, TxnCode.G565, xfrTerm.getSchdAmcFee());
//		xfrTerm.setCtdGuaranteeFee(xfrTerm.getSchdGuaranteeFee());

		/*// 费用入账
		for(ClsLoanFeeDef loanFeeDef : info.getLoanFeeDefList()){
			ClsTermFee xfrTermFee = info.getTermFeeMap().get(termManager.getTermFeeKey(xfrTerm.getTermNo(), loanFeeDef.getLoanFeeCd()));
			txnManager.postingTxn(info, TxnCode.G511, xfrTermFee.getSchdFeeAmt(), xfrTerm, xfrTermFee);
		}*/

		// 期供状态更新
		xfrTerm.setTermStatus(TermStatus.X);
		return xfrTerm;
	}

	@Override
	public ClsTerm overDayXfrClsTerm(LoanInfo info, ClsTerm overTerm) {
		//累计罚息转ctd
		BigDecimal acruPen = overTerm.getAcruPen().setScale(RESULT_SCALE_ZERO, ROUNDING_MODE);
		if(!Objects.isNull(acruPen) && acruPen.compareTo(BigDecimal.ZERO) != 0){
			BigDecimal ctdPen = overTerm.getCtdPen();
			overTerm.setCtdPen(acruPen.add(ctdPen));
			overTerm.setAcruPen(BigDecimal.ZERO);
			overTerm.setDueBal(acruPen.add(overTerm.getDueBal()));
		}
		/*//累计滞纳金ctd
		BigDecimal totLateFee = overTerm.getTotLateFee().setScale(RESULT_SCALE_ZERO, ROUNDING_MODE);
		if(!Objects.isNull(totLateFee) && totLateFee.compareTo(BigDecimal.ZERO) != 0) {
			BigDecimal ctdLateFee = overTerm.getCtdLateFee();
			overTerm.setCtdLateFee(ctdLateFee.add(totLateFee));
			overTerm.setTotLateFee(BigDecimal.ZERO);
			overTerm.setDueBal(totLateFee.add(overTerm.getDueBal()));
		}*/
		//累计复利转ctd
		BigDecimal acruComp = overTerm.getAcruComp().setScale(RESULT_SCALE_ZERO, ROUNDING_MODE);
		if(!Objects.isNull(acruComp) && acruComp.compareTo(BigDecimal.ZERO) != 0){
			//当期复利
			BigDecimal compAmt = overTerm.getCompAmt();
			overTerm.setCompAmt(compAmt.add(acruComp));
			overTerm.setAcruComp(BigDecimal.ZERO);
			overTerm.setDueBal(acruComp.add(overTerm.getDueBal()));
		}
		return overTerm;
	}
}