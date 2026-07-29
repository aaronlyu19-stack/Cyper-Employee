//package cn.sunline.cls.own.facility.logicMod;
//
//import java.math.BigDecimal;
//
//import cn.sunline.cls.base.facility.context.LoanInfo;
//import cn.sunline.cls.base.facility.posting.LogicModuleExecutor;
//import cn.sunline.cls.own.facility.tool.ObjectPrintTools;
//import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
//import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
//import cn.sunline.cls.infrastructure.shared.model.ClsTermFee;
//import cn.sunline.cls.infrastructure.shared.model.ClsTxn;
//import cn.sunline.cls.param.enums.TxnCode;
//
///**
// * @author Lisy
// * @date 2017年5月31日
// * @version 1.0
// */
//public class LogicModTest {
//	//祖传的单元测试方式...请勿直接使用
//	public static void main(String[] args){
//		LogicModuleExecutor bean = new LogicModuleExecutor();
//
//		LoanInfo info = new LoanInfo();
//
//		ClsLoan loan = new ClsLoan();
//		loan.setTermFee(BigDecimal.ZERO);
//		loan.setLoanServFee(BigDecimal.ZERO);
//		loan.setDepositBal(BigDecimal.ZERO);
//		loan.setPaidAmt(BigDecimal.ZERO);
//
//		info.setLoan(loan);
//
//		ClsTxn txn = new ClsTxn();
//		txn.setTxnCode(TxnCode.G527);
//		txn.setPostAmt(new BigDecimal(500));
//		txn.setDbCrInd(TxnCode.G527.getDbCrInd());
//
//		ClsTerm term = new ClsTerm();
//		term.setCtdLoanServFee(new BigDecimal(300));
//		term.setSchdLoanServFee(new BigDecimal(0));
//		term.setPaidLoanServFee(new BigDecimal(0));
//		term.setWavAmt(BigDecimal.ZERO);
//		term.setWavTermFee(BigDecimal.ZERO);
//		term.setWavLoanServFee(BigDecimal.ZERO);
//		term.setSchdTermFee(BigDecimal.ZERO);
//		term.setTermNo(2);
//		term.setDueBal(new BigDecimal(400));
//		term.setCtdTermFee(new BigDecimal(300));
//
//		info.getTermList().add(term);
//
//		ClsTermFee termFee = new ClsTermFee();
//		termFee.setLoanFeeCd("CUSTOM_FEE");
//		termFee.setTermNo(2);
//		termFee.setCtdFeeAmt(new BigDecimal(300));
//		termFee.setSchdFeeAmt(new BigDecimal(0));
//		termFee.setPaidFeeAmt(new BigDecimal(0));
//		termFee.setWavFeeAmt(BigDecimal.ZERO);
//
//		info.getTermFeeMap().put("2|CUSTOM_FEE", termFee);
//
//		bean.executeLogicModule(info, txn, term, termFee);
//
//		System.out.println("TERM:");
//		ObjectPrintTools.printObject(term);
//		System.out.println("LOAN:");
//		ObjectPrintTools.printObject(loan);
//		System.out.println("TERM_FEE:");
//		ObjectPrintTools.printObject(info.getTermFeeMap().get("2|CUSTOM_FEE"));
//
//	}
//}
