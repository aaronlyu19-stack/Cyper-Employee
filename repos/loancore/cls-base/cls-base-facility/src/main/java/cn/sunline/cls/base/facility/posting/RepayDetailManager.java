package cn.sunline.cls.base.facility.posting;

import static cn.sunline.cls.param.constants.BucketConstants.LOAN_SERV_FEE;
import static cn.sunline.cls.param.constants.BucketConstants.MULCT_FEE;
import static cn.sunline.cls.param.constants.BucketConstants.TERM_SERV_FEE;
import static cn.sunline.cls.param.constants.ShuHeBucketConstants.COMPOUND_INTEREST;
import static cn.sunline.cls.param.constants.ShuHeBucketConstants.EARLY_SETTLE_FEE;
import static cn.sunline.cls.param.constants.ShuHeBucketConstants.INTEREST;
import static cn.sunline.cls.param.constants.ShuHeBucketConstants.LATE_FEE;
import static cn.sunline.cls.param.constants.ShuHeBucketConstants.PRINCIPAL;
import static cn.sunline.cls.param.constants.ShuHeBucketConstants.WARRANTY_FEE;

import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.infrastructure.server.repos.RClsRepayDetail;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsRepayDetail;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTxn;
import cn.sunline.cls.param.enums.TermType;
import cn.sunline.cls.param.enums.TxnCode;


/**
 * 还款明细管理员
 */
@Service
public class RepayDetailManager {

	@PersistenceContext(unitName = "default")
	private EntityManager em;
	@Autowired
	private RClsRepayDetail rClsRepayDetail;


	public String getRepayDetailKey(ClsLoan loan, ClsTerm term){
		return new StringBuilder(loan.getBillNo()).append("|").append(term.getTermNo()).toString();
	}

	public ClsRepayDetail saveClsRepayDetail(ClsLoan loan, ClsTerm term, ClsTxn txn, ClsOrder order, Date processDate, String bnp, BigDecimal bnpAmt){
		ClsRepayDetail detail = new ClsRepayDetail();
		detail.fillDefaultValues();
		detail.setId(null);
		detail.setBillNo(loan.getBillNo());
		detail.setLoanAcctNo(loan.getLoanAcctNo());
		detail.setProductCd(loan.getProductCd());
		detail.setProductSubCd(loan.getProductSubCd());
		detail.setCustId(loan.getCustId());
		detail.setPostDate(processDate);
		detail.setProductCd(loan.getProductCd());
		detail.setProductSubCd(loan.getProductSubCd());
		if(term != null){
			// 还款分配到溢缴款时，无term
			detail.setTermNo(term.getTermNo());
			detail.setTermType(term.getTermType());
		} else {
			detail.setTermNo(-1);
			detail.setTermType(TermType.D);
		}

		if(txn == null){
			// 应该所以还款都有交易了，先保险
			detail.setTxnDate(processDate);
			detail.setTxnCode(TxnCode.G900);
			detail.setTxnDesc("贷款溢缴款分配");
		} else {
			detail.setTxnDate(txn.getTxnDate());
			detail.setTxnSeq(txn.getTxnSeq());
			detail.setTxnCode(txn.getTxnCode());
			detail.setTxnDesc(txn.getTxnDesc());
		}

		if(order != null){
			detail.setOrderAmt(order.getOrderAmt());
			detail.setOrderId(order.getOrderId());
			detail.setOrderType(order.getOrderType());
		}
		detail.setUid(loan.getUid());
		this.setRepayAmt(detail, bnp, bnpAmt);
//		em.persist(detail);
		rClsRepayDetail.save(detail);
		return detail ;
	}

	public void setRepayAmt(ClsRepayDetail detail, String bnp, BigDecimal bnpAmt){
//		String bnpType = bnpManager.getBnpType(bnp);
		switch (bnp) {
			case PRINCIPAL:			detail.setPrinAmt(detail.getPrinAmt().add(bnpAmt));			break;
			case WARRANTY_FEE:		detail.setGuaranteeFee(detail.getGuaranteeFee().add(bnpAmt));	break;
			case LATE_FEE:			detail.setLateFee(detail.getLateFee().add(bnpAmt));		break;
			case INTEREST:			detail.setPenAmt(detail.getPenAmt().add(bnpAmt));			break;
			case EARLY_SETTLE_FEE:	detail.setTxnFee(detail.getTxnFee().add(bnpAmt));			break;
			case COMPOUND_INTEREST:	detail.setCompAmt(detail.getCompAmt().add(bnpAmt));		break;
			case MULCT_FEE:			detail.setMulctFee(detail.getMulctFee().add(bnpAmt));	break;

			case LOAN_SERV_FEE:		detail.setLoanServFee(detail.getLoanServFee().add(bnpAmt));	break;
			case TERM_SERV_FEE:		detail.setTermServFee(detail.getTermServFee().add(bnpAmt));	break;
			default:
				// 更新term上CtdFee
				detail.setTermFee(detail.getTermFee().add(bnpAmt));
				break;
		}
	}
}
