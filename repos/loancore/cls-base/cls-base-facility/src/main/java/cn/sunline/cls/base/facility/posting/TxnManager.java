package cn.sunline.cls.base.facility.posting;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.Date;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.util.KcDateUtils;
import cn.sunline.cls.base.facility.util.SimpleUUIDUtils;
import cn.sunline.cls.infrastructure.server.repos.RClsTxn;
import cn.sunline.cls.infrastructure.server.repos.RClsTxnGl;
import cn.sunline.cls.infrastructure.shared.model.ClsFundCompenOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermFee;
import cn.sunline.cls.infrastructure.shared.model.ClsTxn;
import cn.sunline.cls.infrastructure.shared.model.ClsTxnGl;
import cn.sunline.cls.infrastructure.shared.model.QClsTxnGl;
import cn.sunline.cls.param.constants.BucketConstants;
import cn.sunline.cls.param.enums.BalSheet;
import cn.sunline.cls.param.enums.CompenType;
import cn.sunline.cls.param.enums.DbCrInd;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.enums.PostGlInd;
import cn.sunline.cls.param.enums.TermType;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.cls.param.enums.TxnGroup;
import cn.sunline.cls.param.enums.UnmemoStatus;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.yer.dictionary.enums.OrderType;

import com.querydsl.jpa.impl.JPAQueryFactory;

/**
 * 交易管理者
 * 
 * @author yuyang
 */
@Component
public class TxnManager {
	
	@Autowired
	private Posting posting;
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Autowired
	private RClsTxn rClsTxn;
	@Autowired
	private RClsTxnGl rClsTxnGl;
	
	/**
	 * 创建交易 所有交易创建的记录
	 * @param loan
	 * @param txnCode
	 * @param termNo
	 * @param loanFeeDesc
	 * @param postAmt
	 * @param orderId
	 * @param txnAdjId
	 * @param bankFlowNo
	 * @param txnDate
	 * @param txnTime
	 * @param processDate
	 * @param processTime
	 * @return
	 */
	private ClsTxn newTxn(ClsLoan loan, TxnCode txnCode, Integer termNo, String loanFeeDesc, BigDecimal postAmt, String orderId, String txnAdjId, String bankFlowNo, Date txnDate, Date txnTime, Date processDate, Date processTime){
		ClsTxn txn = new ClsTxn();
		
		txn.setOrg(loan.getOrg());
		txn.setUid(loan.getUid());
		txn.setTxnSeq(SimpleUUIDUtils.generator());
		txn.setLoanAcctNo(loan.getLoanAcctNo());
		txn.setBillNo(loan.getBillNo());
		txn.setOrderId(orderId==null? SimpleUUIDUtils.generator():orderId);
		txn.setTxnAdjId(txnAdjId);
		txn.setBankFlowNo(bankFlowNo);
		txn.setProductCd(loan.getProductCd());
//		txn.setTermNo(termNo==null?loan.getTermNo():termNo);
		txn.setTxnCode(txnCode);
		txn.setTxnGroup(txnCode.getTxnGroup());
		txn.setTxnDesc(txnCode.getDesc());
		txn.setTxnStmtDesc(makeTxnDescOnStmt(txnCode, termNo, loanFeeDesc));
		txn.setDbCrInd(txnCode.getDbCrInd());
		txn.setPostAmt(postAmt);
		txn.setPostDate(processDate);
		txn.setTxnAmt(postAmt);
		txn.setTxnDate(txnDate);
		txn.setTxnTime(txnTime);
		txn.setBlockCode(loan.getBlockCode());
		txn.setCustId(loan.getCustId());
		
		return txn;
	}
	
	/**
	 * 构建交易描述
	 * @param txnCode
	 * @param termNo
	 * @param loanFeeDesc
	 * @return
	 */
	private String makeTxnDescOnStmt(TxnCode txnCode, Integer termNo, String loanFeeDesc){
		String termNoStr = termNo==null ? "" : termNo.toString();
		return MessageFormat.format(txnCode.getDescOnStmt(), termNoStr, StringUtils.stripToEmpty(loanFeeDesc)); 
	}
	
	
	/**
	 * 创建交易
	 * 根据订单、loanInfo中loan
	 * @param order
	 * @param info
	 * @return
	 */
	public ClsTxn newTxn(ClsOrder order, LoanInfo info){
		if(order.getDealAmt().compareTo(BigDecimal.ZERO) <=0) return null;
		TxnCode txnCode = getTxnCode(order.getOrderType());
		ClsTxn txn = newTxn(info.getLoan(), txnCode, null, null, order.getDealAmt(), order.getOrderId(), null, null, order.getSetupDate(), KcDateUtils.joinTime(order.getSetupDate(), order.getCreatedAt()), info.getProcessDate(), info.getProcessTime());
		return txn;
	}
	
	/**
	 * 代偿-创建交易
	 * 根据订单、loanInfo中loan
	 * @param compenOrder
	 * @param info
	 * @return
	 */
	public ClsTxn newTxn(ClsFundCompenOrder compenOrder, LoanInfo info){
		if(compenOrder.getCompenAmt().compareTo(BigDecimal.ZERO) <=0) return null;
		TxnCode txnCode = getCompenTxnCode(compenOrder.getCompenType());
		ClsTxn txn = newTxn(info.getLoan(), txnCode, null, null, compenOrder.getCompenAmt(), compenOrder.getFundCompenId(), "-1", "-1", compenOrder.getSetupDate(), KcDateUtils.joinTime(compenOrder.getSetupDate(), compenOrder.getCreatedAt()), info.getProcessDate(), info.getProcessTime());
		return txn;
	}
	
	/**
	 * 创建交易 
	 * @param loan
	 * @param order 提供订单id
	 * @param txnCode
	 * @param postAmt
	 * @param processDate
	 * @param processTime
	 * @return
	 */
	public ClsTxn newTxn(ClsLoan loan, ClsOrder order, TxnCode txnCode, BigDecimal postAmt, Date processDate, Date processTime){
		if(postAmt.compareTo(BigDecimal.ZERO) <=0) return null;
		
		return newTxn(loan, txnCode, null, null, postAmt, order == null ? null : order.getOrderId(), null, null, processDate, processTime, processDate, processTime);
	}
	
	
	/**
	 * 创建指定term交易
	 * 
	 * @param loan
	 * @param txnCode
	 * @param postAmt
	 * @param processDate
	 * @param term
	 * @return
	 */
	public ClsTxn newTxn(ClsLoan loan, ClsOrder order, ClsTerm term, TxnCode txnCode, BigDecimal postAmt, Date processDate, Date processTime){
		//数禾无借贷标识借调， 金额传负值；贷调，金额传正值，故不校验金额小于0
//		if(postAmt.compareTo(BigDecimal.ZERO) <=0) return null;
		return newTxn(loan, txnCode, term==null ? null : term.getTermNo(), null, postAmt, order == null ? null : order.getOrderId(), null, null, processDate, processTime, processDate, processTime);
	}
	
	

	
	/**
	 * 创建指定termFee交易
	 * 
	 * @param loan
	 * @param txnCode
	 * @param postAmt
	 * @param processDate
	 * @param termFee
	 * @return
	 */
	public ClsTxn newTxn(ClsLoan loan, ClsOrder order, TxnCode txnCode, BigDecimal postAmt, Date processDate, Date processTime, ClsTermFee termFee){
		if(postAmt.compareTo(BigDecimal.ZERO) <=0) return null;
		return newTxn(loan, txnCode, termFee.getTermNo(), termFee.getLoanFeeName(), postAmt, order == null ? null : order.getOrderId(), null, null, processDate, processTime, processDate, processTime);
	}
	
	/**
	 * 创建并保存交易
	 * 根据订单、loanInfo中loan
	 * @param order
	 * @param info
	 * @return
	 */
	public ClsTxn saveTxn(ClsOrder order, LoanInfo info){
		ClsTxn txn = newTxn(order, info);
		rClsTxn.save(txn);
		return txn;
	}
	
	/**
	 * 代偿-创建并保存交易
	 * 根据订单、loanInfo中loan
	 * @param compenOrder
	 * @param info
	 * @return
	 */
	public ClsTxn saveTxn(ClsFundCompenOrder compenOrder, LoanInfo info){
		ClsTxn txn = newTxn(compenOrder, info);
		em.persist(txn);
		return txn;
	}
	

	/**
	 * 保存交易
	 * 
	 * @param loan
	 * @param txnCode
	 * @param postAmt
	 * @param processDate
	 * @return
	 */
	public ClsTxn saveTxn(ClsLoan loan, ClsOrder order, TxnCode txnCode, BigDecimal postAmt, Date processDate, Date processTime){
		if(postAmt.compareTo(BigDecimal.ZERO) <=0) return null;
		
		ClsTxn txn = newTxn(loan, order, txnCode, postAmt, processDate, processTime);
		em.persist(txn);
		
		return txn;
	}
	

	
	/**
	 * 保存指定term交易
	 * 
	 * @param loan
	 * @param txnCode
	 * @param postAmt
	 * @param processDate
	 * @param term
	 * @return
	 */
	public ClsTxn saveTxn(ClsLoan loan, ClsOrder order, ClsTerm term, TxnCode txnCode, BigDecimal postAmt, Date processDate, Date processTime){
		//数禾无借贷标识借调， 金额传负值；贷调，金额传正值，故不校验金额小于0
//		if(postAmt.compareTo(BigDecimal.ZERO) <=0) return null;
		
		ClsTxn txn = newTxn(loan, order, term, txnCode, postAmt, processDate, processTime);
//		em.persist(txn);
		rClsTxn.save(txn);
		return txn;
	}

	
	/**
	 * 保存指定termFee交易
	 * 
	 * @param loan
	 * @param txnCode
	 * @param postAmt
	 * @param processDate
	 * @param termFee
	 * @return
	 */
	public ClsTxn saveTxn(ClsLoan loan, ClsOrder order, TxnCode txnCode, BigDecimal postAmt, Date processDate, Date processTime, ClsTermFee termFee){
		if(postAmt.compareTo(BigDecimal.ZERO) <=0) return null;
		
		ClsTxn txn = newTxn(loan, order, txnCode, postAmt, processDate, processTime, termFee);
		em.persist(txn);
		
		return txn;
	}
	
	/**
	 * 内部交易入账到term
	 * 
	 * @param info
	 * @param txnCode
	 * @param postAmt
	 * @param processTerm
	 */
	public void postingTxn(LoanInfo info, ClsOrder order, ClsTerm processTerm, TxnCode txnCode, BigDecimal postAmt){
		if(postAmt.compareTo(BigDecimal.ZERO) <=0) return;

		ClsTxn txn = saveTxn(info.getLoan(), order, processTerm, txnCode, postAmt, info.getProcessDate(), info.getProcessTime());

		posting.txnPosting(info, txn, processTerm,null);
	}
	
	/**
	 *
	 * @param info
	 * @param order
	 * @param processTerm
	 */
	public void postingTxn(LoanInfo info, ClsOrder order, ClsTerm processTerm){
		ClsTxn txn = saveTxn(order, info);
		posting.txnPosting(info, txn, processTerm,null);
	}

	/**
	 * 数禾
	 * @param info
	 * @param order
	 * @param repayInfo 入账明细
	 */
	public void postingTxnSH(LoanInfo info, ClsOrder order, String repayInfo){
		ClsTxn txn = saveTxn(order, info);
		posting.txnSPosting(info, txn, null, repayInfo);
	}
	/**
	 * 数禾还款撤销
	 * @param info
	 * @param order
	 * @param repayInfo 入账明细
	 */
	public void postingTxnSHRevoke(LoanInfo info, ClsOrder order, String repayInfo){
		ClsTxn txn = saveTxn(order, info);
		posting.txnSPostingRevoke(info, txn, null, repayInfo);
	}

	/**
	 * 内部交易入账到termFee
	 * 
	 * @param info
	 * @param txnCode
	 * @param postAmt
	 * @param term
	 * @param processTermFee
	 */
	public void postingTxn(LoanInfo info, TxnCode txnCode, BigDecimal postAmt, ClsTerm term, ClsTermFee processTermFee){
		if(postAmt.compareTo(BigDecimal.ZERO) <=0) return;
		
		ClsTxn txn = saveTxn(info.getLoan(), info.getOrder(), txnCode, postAmt, info.getProcessDate(), info.getProcessTime(), processTermFee);
		
		posting.txnPosting(info, txn, term, processTermFee);
	}
	

	
	/**
	 * 保存总账交易流水
	 * 
	 * @param order
	 * @param loan
	 * @param term
	 * @param txn
	 * @param bucketType
	 */
	public ClsTxnGl saveTxnGl(ClsOrder order, ClsLoan loan, ClsTerm term, ClsTxn txn, String bucketType, BigDecimal bnpAmt, BalSheet balSheet, Date processDate){
		if(bnpAmt.compareTo(BigDecimal.ZERO) ==0) return null;
		return this.saveTxnGlWithZero(order, loan, term, txn, bucketType, bnpAmt, balSheet, processDate);
	}
	
	
	/**
	 * 保存总账交易流水
	 * 
	 * @param order
	 * @param loan
	 * @param term
	 * @param txn
	 * @param bucketType
	 */
	public ClsTxnGl saveTxnGlWithZero(ClsOrder order, ClsLoan loan, ClsTerm term, ClsTxn txn, String bucketType, BigDecimal bnpAmt, BalSheet balSheet, Date processDate){
		ClsTxnGl txnGl = new ClsTxnGl();
		
		txnGl.setOrg(loan.getOrg());
//		txnGl.setId(null);
		txnGl.setUid(loan.getUid());
		txnGl.setLoanAcctNo(loan.getLoanAcctNo());
		txnGl.setBillNo(loan.getBillNo());
		txnGl.setProductCd(loan.getProductCd());
		txnGl.setProductSubCd(loan.getProductSubCd());
		txnGl.setBnpType(bucketType);
		txnGl.setBnpAmt(bnpAmt);
//		txnGl.setPostGlInd(PostGlInd.N);
		txnGl.setPostGlInd(loan.getLoanStatus()==LoanStatus.W ? PostGlInd.W : PostGlInd.N);
		txnGl.setOwningBranch(loan.getOwningBranch());
		txnGl.setCustId(loan.getCustId());
		txnGl.setBalSheet(balSheet);

		if(order!=null){
			txnGl.setOrderId(order.getOrderId());
			txnGl.setOrderType(order.getOrderType());
			txnGl.setOrderAmt(order.getOrderAmt());
			txnGl.setPayChannel(order.getPayChannel());
		}
		
		if(term != null){
			txnGl.setTermType(term.getTermType());
			txnGl.setTermNo(term.getTermNo());
		}else{
			txnGl.setTermType(loan.getRepayMethod().getXfrOut());
			txnGl.setTermNo(0);
		}
		if(txn != null){
			txnGl.setTxnSeq(txn.getTxnSeq());
			txnGl.setTxnCode(txn.getTxnCode());
			txnGl.setTxnGroup(txn.getTxnGroup());
			txnGl.setTxnDesc(txn.getTxnDesc());
			txnGl.setDbCrInd(txn.getDbCrInd());
			txnGl.setPostAmt(txn.getPostAmt());
			txnGl.setPostDate(txn.getPostDate());
			txnGl.setTxnAmt(txn.getTxnAmt());
			txnGl.setTxnDate(txn.getTxnDate());
		} else {
			// 没有交易发生，默认为溢缴款还款分配
			txnGl.setTxnSeq("-1");
			txnGl.setDbCrInd(DbCrInd.C);
			txnGl.setPostAmt(BigDecimal.ZERO);
			txnGl.setPostDate(processDate);
			txnGl.setTxnAmt(BigDecimal.ZERO);
			txnGl.setTxnDate(processDate);
		}
		// 逾期90天以上借据还本金标识处理（由于监管报送要求，逾期90天以上借据未到期的期供在核算层面要转为逾期本金，则还款时如果balSheet=N时，也要置为I,其他则保持不变）
		if (term != null && txn != null) {
			if (UnmemoStatus.Y.equals(loan.getUnmemoStatus()) && BucketConstants.PRINCIPAL.equals(bucketType)
					&& TxnGroup.REPAY.equals(txn.getTxnGroup())) {
				switch (balSheet) {
				case N:
				case I:
					txnGl.setBalSheet(BalSheet.I);
					break;
				case O:
					txnGl.setBalSheet(BalSheet.O);
					break;
				default:
					break;
				}
			}
		}
//		em.persist(txnGl);
		rClsTxnGl.save(txnGl);
		return txnGl;
	}
	
	/**
	 * 保存总账计提交易流水
	 * @param loan
	 * @param term
	 * @param bnpType
	 */
	public ClsTxnGl saveTxnGl(ClsLoan loan, ClsTerm term, String bnpType, BigDecimal bnpAmt, TxnCode txnCode,BalSheet balSheet, Date processDate){
		if(bnpAmt.compareTo(BigDecimal.ZERO) ==0) return null;
		
		return this.saveTxnGlWithZero(loan, term, bnpType, bnpAmt, txnCode, balSheet, processDate);
	}
	
	/**
	 * 保存总账计提交易流水
	 * @param loan
	 * @param term
	 * @param bnpType
	 */
	public ClsTxnGl saveTxnGlWithZero(ClsLoan loan, ClsTerm term, String bnpType, BigDecimal bnpAmt, TxnCode txnCode, BalSheet balSheet, Date processDate){
		ClsTxn txn =  new ClsTxn();
		txn.setTxnSeq("-1");
		txn.setTxnCode(txnCode);
		txn.setTxnGroup(txnCode.getTxnGroup());
		txn.setTxnDesc(txnCode.getDesc());
		txn.setDbCrInd(txnCode.getDbCrInd());
		txn.setPostAmt(bnpAmt);
		txn.setPostDate(processDate);
		txn.setTxnAmt(bnpAmt);
		txn.setTxnDate(processDate);
		return this.saveTxnGlWithZero(null, loan, term, txn, bnpType, bnpAmt, balSheet, processDate);
	}
	
	/**
	 * 保存总账交易流水
	 * @param order
	 * @param loan
	 * @param txn
	 * @param bnpType
	 * @return
	 */
	public ClsTxnGl saveDepositTxnGl(ClsOrder order, ClsLoan loan, ClsTxn txn, String bnpType, BigDecimal bnpAmt, BalSheet balSheet){
		if(bnpAmt.compareTo(BigDecimal.ZERO) ==0) return null;
		if(txn == null) return null;
		
		
		ClsTxnGl txnGl = new ClsTxnGl();
		
		txnGl.setOrg(loan.getOrg());
		txnGl.setId(null);
		txnGl.setLoanAcctNo(loan.getLoanAcctNo());
		txnGl.setBillNo(loan.getBillNo());
		txnGl.setProductCd(loan.getProductCd());
		txnGl.setProductSubCd(loan.getProductSubCd());
		txnGl.setBnpType(bnpType);
		txnGl.setBnpAmt(bnpAmt);
		txnGl.setPostGlInd(PostGlInd.N);
		txnGl.setOwningBranch(loan.getOwningBranch());
		txnGl.setCustId(loan.getCustId());
		txnGl.setBalSheet(balSheet);

		if(order!=null){
			txnGl.setOrderId(order.getOrderId());
			txnGl.setOrderType(order.getOrderType());
			txnGl.setOrderAmt(order.getOrderAmt());
		}
		
		txnGl.setTermType(TermType.D);
		
		if(txn != null){
			txnGl.setTxnSeq(txn.getTxnSeq());
			txnGl.setTxnCode(txn.getTxnCode());
			txnGl.setTxnGroup(txn.getTxnGroup());
			txnGl.setTxnDesc(txn.getTxnDesc());
			txnGl.setDbCrInd(txn.getDbCrInd());
			txnGl.setPostAmt(txn.getPostAmt());
			txnGl.setPostDate(txn.getPostDate());
			txnGl.setTxnAmt(txn.getTxnAmt());
			txnGl.setTxnDate(txn.getTxnDate());
			
			txnGl.setPostGlInd(loan.getLoanStatus()==LoanStatus.W ? PostGlInd.W : PostGlInd.N);
		}
		
		em.persist(txnGl);
		return txnGl;
	}
	
	/**
	 * 以实收利息代收渠道费会计
	 * 
	 * @param agentFeeAmt
	 * @param paidIntGl
	 * @param postDate
	 * @return
	 */
	public ClsTxnGl saveAgentFeeTxnGl(BigDecimal agentFeeAmt, ClsTxnGl paidIntGl, Date postDate) {
		ClsTxnGl txnGl = new ClsTxnGl();
		
		txnGl.setOrg(paidIntGl.getOrg());
		txnGl.setId(null);
		txnGl.setTxnSeq("-1");
		txnGl.setCustId(paidIntGl.getCustId());
		txnGl.setLoanAcctNo(paidIntGl.getLoanAcctNo());
		txnGl.setBillNo(paidIntGl.getBillNo());
		txnGl.setProductCd(paidIntGl.getProductCd());
		txnGl.setProductSubCd(paidIntGl.getProductSubCd());
		txnGl.setTermType(paidIntGl.getTermType());
		txnGl.setTermNo(paidIntGl.getTermNo());
		txnGl.setOrderId(paidIntGl.getOrderId());
		txnGl.setOrderType(paidIntGl.getOrderType());
		txnGl.setOrderAmt(paidIntGl.getOrderAmt());
		txnGl.setTxnCode(TxnCode.G921);
		txnGl.setTxnDesc(TxnCode.G921.getDesc());
		txnGl.setTxnGroup(TxnCode.G921.getTxnGroup());
		txnGl.setDbCrInd(TxnCode.G921.getDbCrInd());
		txnGl.setBnpType(BucketConstants.INTEREST);
		txnGl.setBnpAmt(agentFeeAmt);
		txnGl.setPostAmt(agentFeeAmt);
		txnGl.setPostDate(postDate);
		txnGl.setTxnAmt(agentFeeAmt);
		txnGl.setTxnDate(postDate);
		txnGl.setBalSheet(paidIntGl.getBalSheet());
		txnGl.setPostGlInd(paidIntGl.getPostGlInd());
		txnGl.setOwningBranch(paidIntGl.getOwningBranch());
		
		em.persist(txnGl);
		return txnGl;
	}
	
//	/**
//	 * 减免息费入账
//	 */
//	@SuppressWarnings("unused")
//	public void postingWaiveTxn(LoanInfo info,Map<String, BigDecimal> waivedMap){
//		TxnCode txnCd = null;
//		if(waivedMap == null) return;
//		for(String bucketType : waivedMap.keySet()){
//			if(bucketType.equals(BucketConstants.PENALTY)){
//				txnCd = TxnCode.G229;
//			}else if(bucketType.equals(BucketConstants.PENALTY_PURPOSE)){
//				txnCd = TxnCode.G239;
//			}else if(bucketType.equals(BucketConstants.COMPOUND)){
//				txnCd = TxnCode.G249;
//			}else if(bucketType.equals(BucketConstants.MULCT_FEE)){
//				txnCd = TxnCode.G309;
//			}else if(bucketType.equals(BucketConstants.LATE_FEE)){
//				txnCd = TxnCode.G319;
//			}else{
//				//自定义费用减免
//				//TODO
//			}
//			BigDecimal waiveAmt = waivedMap.get(bucketType);
//			
//		}
//	}
	
	/***********************************************************/
	
	/**
	 * 代偿入账
	 * @param info
	 * @param compenOrder
	 * @param processTerm
	 */
	public void postingTxn(LoanInfo info, ClsFundCompenOrder compenOrder, ClsTerm processTerm){
		ClsTxn txn = saveTxn(compenOrder, info);
		posting.txnPosting(info, txn, processTerm, null);
	}
	
	
	
	/**
	 * 获取交易码
	 *
	 * @param orderType
	 * @return
	 */
	public TxnCode getTxnCode(OrderType orderType){
		switch (orderType) {
		case WITHDRAW:			      return TxnCode.T101;
		case RETURN:			      return TxnCode.T102;
		case DEPOSIT:			      return TxnCode.G906;
		case REPAY_DEPOSIT:		      return TxnCode.T803;
		case REPAY_CURR:		      return TxnCode.T804;
		case REPAY_ALL:			      return TxnCode.T805;
		case DD_REPAY:			      return TxnCode.T801;
		case OVER_DUE_REPAY:	      return TxnCode.T802;
		case ADV_SETTLE:		      return TxnCode.T813;
		case SHRINK:			      return TxnCode.T812;
		case REPAY_REVOKE:            return TxnCode.T805;
		case MANUAL_REPAY:            return TxnCode.T805;
		case MANUAL_DEDUCT_ALL:       return TxnCode.T805;
		case MANUAL_PARTIAL_DEDUCT:   return TxnCode.T805;
		case OFFLINE_REPAY:           return TxnCode.T805;
		case AUTO_DEDUCT:             return TxnCode.T805;
		
		default:
			throw new ProcessException("订单类型异常: " + orderType);
		}
	}
	
	/**
	 * 获取交易码
	 *
	 * @param compenType
	 * @return
	 */
	public TxnCode getCompenTxnCode(CompenType compenType){
		switch (compenType) {
		case LC:			return TxnCode.T821;
		case LR:			return TxnCode.T821;
		case TC:			return TxnCode.T822;
		//case TR:			return TxnCode.T101;
		default:
			throw new ProcessException("代偿订单类型异常: " + compenType);
		}
	}
	//根据订单编号查询总账交易为本金的流水
	public List<ClsTxnGl> queryClsTxnGlByOrderId(String orderId){
		QClsTxnGl qClsTxnGl = QClsTxnGl.clsTxnGl;
		List<ClsTxnGl> fetch = new JPAQueryFactory(em).select(qClsTxnGl).from(qClsTxnGl)
				.where(qClsTxnGl.orderId.eq(orderId).and(qClsTxnGl.bnpType.eq(BucketConstants.PRINCIPAL))).fetch();
		return fetch;

	}
}
