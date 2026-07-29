package cn.sunline.cls.base.facility.loan.action;

import cn.sunline.cls.base.facility.constants.LoanEventConstants;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.loan.action.term.BuilderHelper;
import cn.sunline.cls.base.facility.loan.action.term.ITermBuilder;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.base.facility.query.TxnInquirer;
import cn.sunline.cls.infrastructure.server.repos.RClsTxnGl;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTxn;
import cn.sunline.cls.infrastructure.shared.model.ClsTxnGl;
import cn.sunline.cls.param.constants.BucketConstants;
import cn.sunline.cls.param.enums.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * 放款撤销
 *
 * @author liruilin
 */
@Service("termQActionVoid")
public class TermQActionVoid extends BaseAction {
	@SuppressWarnings("unused")
    private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private BuilderHelper buildHelper;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private TxnManager txnManager;
	@Autowired
	private TxnInquirer txnInquirer;

	@Autowired
	private RClsTxnGl rClsTxnGl;

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Override
	public void process(LoanInfo info, ITermBuilder builder, boolean isTrial) {
		ClsLoan loan = info.getLoan();

		if (!isTrial) {
			em.persist(info.getLoanReg());
		}

		// 处理  借据期供信息term
		ClsTerm origUnXfrTerm = buildHelper.refreshTermReserveUnXfr(info, isTrial);
		
		//将期供信息表中CTD金额全部致为0
	    List<ClsTerm> term = info.getTermList();
	    for (ClsTerm clsTerm : term) {
            clsTerm.setCtdMulctFee(BigDecimal.ZERO);
            clsTerm.setCtdLateFee(BigDecimal.ZERO);
            clsTerm.setCtdTxnFee(BigDecimal.ZERO);
            clsTerm.setCtdLoanServFee(BigDecimal.ZERO);
            clsTerm.setCtdTermServFee(BigDecimal.ZERO);
            clsTerm.setCtdGuaranteeFee(BigDecimal.ZERO);
            clsTerm.setCtdTermFee(BigDecimal.ZERO);
            em.merge(clsTerm);
        }

		//生成撤销交易流水
		ClsTxn txn = txnManager.newTxn(loan, info.getOrder(), TxnCode.V101, loan.getLoanPrin(), info.getProcessDate(), info.getProcessTime());
		if (!isTrial) {
			em.persist(txn);
		}
		
		//通过借据号查询放款交易总账流水 
		List<ClsTxnGl> txnGls = txnInquirer.findTxnGlByBillNo(info.getLoan().getBillNo());

		//定义放款撤销交易总账流水
		List<ClsTxnGl> voidTxnGls = new ArrayList<>();
		for (ClsTxnGl txnGl : txnGls) {
			if (txnGl.getTxnCode().isVoid()) continue;//
			
			ClsTxnGl gl = new ClsTxnGl();
			gl.updateFromMap(txnGl.convertToMap());
			gl.setTxnSeq(txn.getTxnSeq());
			gl.setOrderId(null);
			gl.setPostDate(info.getProcessDate());
			gl.setTxnDate(info.getProcessDate());

			TxnCode voidTxnCode = this.getVoidTxnCode(gl.getTxnCode());

			gl.setTxnGroup(voidTxnCode.getTxnGroup());
			gl.setTxnCode(voidTxnCode);
			gl.setTxnDesc(voidTxnCode.getDesc());
			gl.setDbCrInd(voidTxnCode.getDbCrInd());

			voidTxnGls.add(gl);
		}

		// 减值准备金=0
		ClsTxnGl g981TxnGl = txnManager.saveTxnGlWithZero(loan, origUnXfrTerm, BucketConstants.PRINCIPAL, BigDecimal.ZERO, TxnCode.G981, BalSheet.N, info.getProcessDate());
		voidTxnGls.add(g981TxnGl);

		loanManager.updateLoanStatusHst(loan);
		loanManager.updateLoanActionHst(loan);
		loan.setLoanStatus(LoanStatus.S);
		loan.setLastLoanAction(LoanAction.V);
		loan.setLastActionDate(info.getProcessDate());
		loan.setXfrOutPrin(BigDecimal.ZERO);

		if (!isTrial) {
			em.merge(loan);
			rClsTxnGl.saveAll(voidTxnGls);
			// 撤销事件记录
			loanManager.saveLoanEvent(info.getLoan(), LoanEventConstants.WITHDRAW_VOID, info.getProcessTime(), "放款撤销成功, 借款本金[" + loan.getLoanPrin() + "]");
		}
	}

	private TxnCode getVoidTxnCode(TxnCode txnCode) {
		return txnCode.getVoidTxnCode();
	}

	public static void main(String[] args) {
		for (TxnCode txnCode : TxnCode.values()) {

			String txncd = "V" + txnCode.name().substring(1);
			DbCrInd dbcr = txnCode.getDbCrInd() == DbCrInd.C ? DbCrInd.D : DbCrInd.C;
			String logic = txnCode.getLogicModule() == null ? null : "LogicModule." + txnCode.getLogicModule();
			if (logic != null) {
				if (logic.indexOf("_C_") > -1) {
					logic = logic.replace("_C_", "_D_");
				} else {
					logic = logic.replace("_D_", "_C_");
				}
			}

			System.out.println("/**");
			System.out.println(" * " + txnCode.getDesc() + "撤销");
			System.out.println(" */");
			System.out.println(MessageFormat.format("{0}(\"{1}撤销\", \"{2}撤销\", TxnGroup.{3}, DbCrInd.{4}, {5}, {6}, null),", txncd, txnCode.getDesc(), txnCode.getDescOnStmt(), txnCode.getTxnGroup(), dbcr, logic, txnCode.isStmtInd()));
		}
		for (TxnCode txnCode : TxnCode.values()) {

			String txncd = txnCode.name();
			String voidTxnCd = "V" + txnCode.name().substring(1);
			String logic = txnCode.getLogicModule() == null ? null : "LogicModule." + txnCode.getLogicModule().name();

			System.out.println("/**");
			System.out.println(" * " + txnCode.getDesc());
			System.out.println(" */");
			System.out.println(MessageFormat.format("{0}(\"{1}\", \"{2}\", TxnGroup.{3}, DbCrInd.{4}, {5}, {6}, TxnCode.{7}),", txncd, txnCode.getDesc(), txnCode.getDescOnStmt(), txnCode.getTxnGroup(), txnCode.getDbCrInd(), logic, txnCode.isStmtInd(), voidTxnCd));
		}

//		for (TxnCode txnCode : TxnCode.values()) {
//			System.out.println(MessageFormat.format("\"{0}|{1}\",", "V" + txnCode.name().substring(1), txnCode.getDesc()));
//		}
	}
}
