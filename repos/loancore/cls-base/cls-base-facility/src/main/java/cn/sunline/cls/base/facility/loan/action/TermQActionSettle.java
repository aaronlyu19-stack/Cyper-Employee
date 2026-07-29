package cn.sunline.cls.base.facility.loan.action;

import static cn.sunline.cls.param.constants.BucketConstants.*;

import java.math.BigDecimal;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.base.facility.loan.action.BaseAction;
import cn.sunline.cls.base.facility.util.KcNumberUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.base.facility.constants.LoanEventConstants;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.BnpManager;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.loan.WaiveManager;
import cn.sunline.cls.base.facility.loan.action.term.BuildInfo;
import cn.sunline.cls.base.facility.loan.action.term.BuilderHelper;
import cn.sunline.cls.base.facility.loan.action.term.ITermBuilder;
import cn.sunline.cls.base.facility.attach.SettleItem;
import cn.sunline.cls.base.facility.loan.xfr.TransferFactory;
import cn.sunline.cls.base.facility.posting.AcctingManager;
import cn.sunline.cls.base.facility.posting.PaymentHier;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.base.facility.trial.LoanSettleTrialItem;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanFeeDef;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermFee;
import cn.sunline.cls.param.enums.BalSheet;
import cn.sunline.cls.param.enums.DepositPostMethod;
import cn.sunline.cls.param.enums.LoanAction;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.common.KC;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 固定期限提前结清
 * @author liruilin
 *
 */
@Service("termQActionSettle")
public class TermQActionSettle extends BaseAction {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private TransferFactory transferFactory;
	@Autowired
	private AcctingManager acctingManager;
	@Autowired
	private BuilderHelper buildHelper;
	@Autowired
	private WaiveManager waiveManager;
	@Autowired
	private PaymentHier paymentHier;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private TermManager termManager;
	@Autowired
	private TxnManager txnManager;
	@Autowired
	private BnpManager bnpManager;
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Override
	protected void process(LoanInfo info, ITermBuilder builder, boolean isTrial) {
		ClsLoan loan = info.getLoan();
		
		// 记录term balSheet值
		acctingManager.loadBalSheet(info);

		ClsTerm origUnXfrTerm = buildHelper.refreshTerm(info, isTrial);

		SettleItem attachInfo = (SettleItem) info.getAttachInfo();
		LoanSettleTrialItem trialItem = attachInfo.getItem();
		// 贷记：减免息费入账
		waiveManager.waive(info, attachInfo.getWaivedMap());
		
		//提前结清入账的期供
		//当借据未到期，则它是新生成的期供，期数=未来期的第一个期供期数
		//当借据已到期，则它是最后一期
		ClsTerm unXfrTerm = null;
		
		if(origUnXfrTerm != null) {
			builder.build(info, BuildInfo.buildInfo(trialItem.getUnStmtPrin(), trialItem.getCurrTermInt(), info.getProcessDate(), origUnXfrTerm.getTermNo()), isTrial);
			unXfrTerm = info.getTermMap().get(origUnXfrTerm.getTermNo());
			
			if(loan.getTermNo() == origUnXfrTerm.getTermNo()) {
				// 是当期
				unXfrTerm.setAcctingInt(origUnXfrTerm.getAcctingInt());
				
				// 更新固定费
				if( trialItem.getCurrLoanServFee() !=null && KcNumberUtils.gtZero(trialItem.getCurrLoanServFee())) {
					bnpManager.setSchdServFeeBal(loan, unXfrTerm, null, LOAN_SERV_FEE, trialItem.getCurrLoanServFee());
				}
				if(trialItem.getCurrTermServFee() != null && KcNumberUtils.gtZero(trialItem.getCurrTermServFee())) {
					bnpManager.setSchdServFeeBal(loan, unXfrTerm, null, TERM_SERV_FEE, trialItem.getCurrTermServFee());
				}
				if(trialItem.getCurrGuaranteeFee() != null && KcNumberUtils.gtZero(trialItem.getCurrGuaranteeFee())) {
					bnpManager.setSchdServFeeBal(loan, unXfrTerm, null, GUARANTEE_FEE, trialItem.getCurrGuaranteeFee());
				}
				
				for (ClsLoanFeeDef loanFeeDef : info.getLoanFeeDefList()){
					ClsTermFee termFee = info.getTermFeeMap().get(termManager.getTermFeeKey(unXfrTerm.getTermNo(),loanFeeDef.getLoanFeeCd()));
					BigDecimal feeAmt = trialItem.getCurrCustomFeeMap().get(loanFeeDef.getLoanFeeCd());
					if(feeAmt != null && KcNumberUtils.gtZero(feeAmt)){
						// 更新应还
						bnpManager.setSchdServFeeBal(loan, unXfrTerm, termFee, loanFeeDef.getLoanFeeCd(), feeAmt);
					}
				}
				
				//延迟回盘时，利息计提回溯
				if(!KC.date.isSameDay(info.getProcessDate(), info.getLoanReg().getSetupDate())){
					//注意是负数 
					txnManager.saveTxnGl(loan, unXfrTerm, INTEREST, trialItem.getCurrTermInt().subtract(unXfrTerm.getAcctingInt()), TxnCode.G991, BalSheet.N, info.getProcessDate());
				}
			}
			
			buildHelper.statFee(info, loan);
			
			// 结转新建期
			transferFactory.defineXfr(loan.getRepayMethod().getXfrIn()).cycleDayXfr(info, unXfrTerm);
		}else {
			unXfrTerm = info.getTermMap().get(loan.getTermNo());
		}
		
		// 借记：提前结清手续费入账
		txnManager.postingTxn(info, info.getOrder(), unXfrTerm, getFeeTxnCode(info.getLoanReg().getLoanAction()), trialItem.getCurrTxnFee());
		
		info.setPostMethod(DepositPostMethod.A);
		if(info.getOrder() != null) {
			txnManager.postingTxn(info, info.getOrder(), null);
		} else {
			// 使用溢缴款
			logger.debug("提前结清使用溢缴款还款分配开始");
			//溢缴款还款分配
			paymentHier.depositHier(info);
		}
		
		// 更新loan
		loanManager.statLoan(info);
		
		loan.setLoanTerm(loan.getTermNo());
		loan.setXfrOutPrin(BigDecimal.ZERO);
		loan.setExpireDate(info.getProcessDate());
		
		// 事件记录
		if(!isTrial) {
			loanManager.saveLoanEvent(loan, getEventType(info.getLoanReg().getLoanAction()), info.getProcessTime(), getEventDesc(info.getLoanReg().getLoanAction()));
		}
		
		
	}
	
	public TxnCode getFeeTxnCode(LoanAction action) {
		switch (action) {
		case S:
			return TxnCode.T416;
		case P:
			return TxnCode.T418;
		default:
			RespCode.E_010.exception();
			return null;
		}
	}
	
	public String getEventType(LoanAction action) {
		switch (action) {
		case S:
			return LoanEventConstants.ADV_SETTLE;
		case P:
			return LoanEventConstants.COMPEN;
		default:
			RespCode.E_010.exception();
			return null;
		}
	}
	
	public String getEventDesc(LoanAction action) {
		switch (action) {
		case S:
			return "提前结清成功";
		case P:
			return "代偿结清成功";
		default:
			RespCode.E_010.exception();
			return null;
		}
	}


}
