package cn.sunline.cls.own.batch.dataclean;

import java.util.Collection;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.infrastructure.server.repos.RClsAcct;
import cn.sunline.cls.infrastructure.server.repos.RClsAcctFlow;
import cn.sunline.cls.infrastructure.server.repos.RClsCustStmtUpdate;
import cn.sunline.cls.infrastructure.server.repos.RClsFiveCheck;
import cn.sunline.cls.infrastructure.server.repos.RClsLoan;
import cn.sunline.cls.infrastructure.server.repos.RClsLoanAcct;
import cn.sunline.cls.infrastructure.server.repos.RClsLoanAgeHst;
import cn.sunline.cls.infrastructure.server.repos.RClsLoanDef;
import cn.sunline.cls.infrastructure.server.repos.RClsLoanEvent;
import cn.sunline.cls.infrastructure.server.repos.RClsLoanFeeDef;
import cn.sunline.cls.infrastructure.server.repos.RClsLoanLog;
import cn.sunline.cls.infrastructure.server.repos.RClsLoanReg;
import cn.sunline.cls.infrastructure.server.repos.RClsLoanTag;
import cn.sunline.cls.infrastructure.server.repos.RClsOrder;
import cn.sunline.cls.infrastructure.server.repos.RClsRefundFlow;
import cn.sunline.cls.infrastructure.server.repos.RClsRepayDetail;
import cn.sunline.cls.infrastructure.server.repos.RClsRepayReg;
import cn.sunline.cls.infrastructure.server.repos.RClsReturnFlow;
import cn.sunline.cls.infrastructure.server.repos.RClsStmt;
import cn.sunline.cls.infrastructure.server.repos.RClsTerm;
import cn.sunline.cls.infrastructure.server.repos.RClsTermFee;
import cn.sunline.cls.infrastructure.server.repos.RClsTermFeeHst;
import cn.sunline.cls.infrastructure.server.repos.RClsTermHst;
import cn.sunline.cls.infrastructure.server.repos.RClsTermLog;
import cn.sunline.cls.infrastructure.server.repos.RClsTermTag;
import cn.sunline.cls.infrastructure.server.repos.RClsTxn;
import cn.sunline.cls.infrastructure.server.repos.RClsTxnAdjReg;
import cn.sunline.cls.infrastructure.server.repos.RClsTxnGl;
import cn.sunline.cls.infrastructure.shared.model.CarrierMigrateLockDirtyUids;
import cn.sunline.cls.infrastructure.shared.model.ClsAcct;
import cn.sunline.cls.infrastructure.shared.model.ClsAcctFlow;
import cn.sunline.cls.infrastructure.shared.model.ClsCustStmtUpdate;
import cn.sunline.cls.infrastructure.shared.model.ClsFiveCheck;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAgeHst;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanDef;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanEvent;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanFeeDef;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanLog;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanTag;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsRefundFlow;
import cn.sunline.cls.infrastructure.shared.model.ClsRepayDetail;
import cn.sunline.cls.infrastructure.shared.model.ClsRepayReg;
import cn.sunline.cls.infrastructure.shared.model.ClsReturnFlow;
import cn.sunline.cls.infrastructure.shared.model.ClsStmt;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermFee;
import cn.sunline.cls.infrastructure.shared.model.ClsTermFeeHst;
import cn.sunline.cls.infrastructure.shared.model.ClsTermHst;
import cn.sunline.cls.infrastructure.shared.model.ClsTermLog;
import cn.sunline.cls.infrastructure.shared.model.ClsTermTag;
import cn.sunline.cls.infrastructure.shared.model.ClsTxn;
import cn.sunline.cls.infrastructure.shared.model.ClsTxnAdjReg;
import cn.sunline.cls.infrastructure.shared.model.ClsTxnGl;
import cn.sunline.cls.infrastructure.shared.model.QClsAcct;
import cn.sunline.cls.infrastructure.shared.model.QClsAcctFlow;
import cn.sunline.cls.infrastructure.shared.model.QClsCustStmtUpdate;
import cn.sunline.cls.infrastructure.shared.model.QClsFiveCheck;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanAgeHst;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanDef;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanEvent;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanFeeDef;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanLog;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanTag;
import cn.sunline.cls.infrastructure.shared.model.QClsOrder;
import cn.sunline.cls.infrastructure.shared.model.QClsRefundFlow;
import cn.sunline.cls.infrastructure.shared.model.QClsRepayDetail;
import cn.sunline.cls.infrastructure.shared.model.QClsRepayReg;
import cn.sunline.cls.infrastructure.shared.model.QClsReturnFlow;
import cn.sunline.cls.infrastructure.shared.model.QClsStmt;
import cn.sunline.cls.infrastructure.shared.model.QClsTerm;
import cn.sunline.cls.infrastructure.shared.model.QClsTermFee;
import cn.sunline.cls.infrastructure.shared.model.QClsTermFeeHst;
import cn.sunline.cls.infrastructure.shared.model.QClsTermHst;
import cn.sunline.cls.infrastructure.shared.model.QClsTermLog;
import cn.sunline.cls.infrastructure.shared.model.QClsTermTag;
import cn.sunline.cls.infrastructure.shared.model.QClsTxn;
import cn.sunline.cls.infrastructure.shared.model.QClsTxnAdjReg;
import cn.sunline.cls.infrastructure.shared.model.QClsTxnGl;
import cn.sunline.cls.param.enums.ProductGroupType;

/**
 * 表数据清理（单写，账单制处理）
 * @author admin
 *
 */
public class PBillSingleDtDirtyDataUid implements ItemProcessor<LineItem<CarrierMigrateLockDirtyUids>, CarrierMigrateLockDirtyUids> {
	private final Logger logger = LoggerFactory.getLogger(getClass());
	@PersistenceContext(unitName = "default") 
	private EntityManager clsEm;
	
	@Autowired
	private RClsLoan rClsLoan;
	
	@Autowired
	private RClsAcct rClsAcct;
	
	@Autowired
	private RClsAcctFlow rClsAcctFlow;
	
	@Autowired
	private RClsCustStmtUpdate rClsCustStmtUpdate;
	
	@Autowired
	private RClsFiveCheck rClsFiveCheck;
	
	@Autowired
	private RClsLoanAcct rClsLoanAcct;
	
	@Autowired
	private RClsLoanAgeHst rClsLoanAgeHst;
	
	@Autowired
	private RClsLoanDef rClsLoanDef;
	
	@Autowired
	private RClsLoanEvent rClsLoanEvent;
	
	@Autowired
	private RClsLoanFeeDef rClsLoanFeeDef;
	
	@Autowired
	private RClsLoanReg rClsLoanReg;
	
	@Autowired
	private RClsOrder rClsOrder;
	
	@Autowired
	private RClsRepayDetail rClsRepayDetail;
	
	@Autowired
	private RClsRepayReg rClsRepayReg;
	
	@Autowired
	private RClsStmt rClsStmt;
	
	@Autowired
	private RClsTerm rClsTerm;
	
	@Autowired
	private RClsTermFee rClsTermFee;
	
	@Autowired
	private RClsTermFeeHst rClsTermFeeHst;
	
	@Autowired
	private RClsTermHst rClsTermHst;
	
	@Autowired
	private RClsTxn rClsTxn;
	
	@Autowired
	private RClsTxnGl rClsTxnGl;
	
	@Autowired
	private RClsLoanLog rClsLoanLog;
	
	@Autowired
	private RClsLoanTag rClsLoanTag;
	
	@Autowired
	private RClsReturnFlow rClsReturnFlow;
	
	@Autowired
	private RClsTxnAdjReg rClsTxnAdjReg;
	
	@Autowired
	private RClsTermLog rClsTermLog;
	
	@Autowired
	private RClsTermTag rClsTermTag;
	
	@Autowired
	private RClsRefundFlow rClsRefundFlow;

	@Override
	public CarrierMigrateLockDirtyUids process(LineItem<CarrierMigrateLockDirtyUids> line) throws Exception {
		CarrierMigrateLockDirtyUids carrierMigrateLockDirtyUids = line.getLineObject();
		String uid = carrierMigrateLockDirtyUids.getUid();
		logger.info("单写清理，账单制，carrierMigrateLockDirtyUids --------------- " + uid);
		
		
		// 清理CLS_LOAN_ACCT表(查询账单制的借款账户信息)
		QClsLoanAcct qClsLoanAcct = QClsLoanAcct.clsLoanAcct;
		List<ClsLoanAcct> clsLoanAccts = new JPAQueryFactory(clsEm).select(qClsLoanAcct).from(qClsLoanAcct)
				.where(qClsLoanAcct.uid.eq(uid)
						.and(qClsLoanAcct.productGroupType.eq(ProductGroupType.Z.name()))).fetch();
		if (isNotEmpty(clsLoanAccts)) {
			logger.info("查询loanAcct,size[{}] ---------------",clsLoanAccts.size());
			for(ClsLoanAcct clsLoanAcct : clsLoanAccts){
				// 清理cls_loan表
				QClsLoan qClsLoan = QClsLoan.clsLoan;
				List<ClsLoan> clsLoans = new JPAQueryFactory(clsEm).select(qClsLoan).from(qClsLoan)
						.where(qClsLoan.uid.eq(uid)
								.and(qClsLoan.loanAcctNo.eq(clsLoanAcct.getLoanAcctNo()))).fetch();
				/**
				 * 循环loan，根据billno去删除数据
				 */
				if (isNotEmpty(clsLoans)) {
					logger.info("查询loan,size[{}] ---------------",clsLoans.size());
					for(ClsLoan loan : clsLoans){
						// 清理CLS_ACCT表
						QClsAcct qClsAcct = QClsAcct.clsAcct;
						List<ClsAcct> clsAcct = new JPAQueryFactory(clsEm).select(qClsAcct).from(qClsAcct).where(qClsAcct.uid.eq(uid)).fetch();
						if (isNotEmpty(clsAcct)) {
							logger.info("CLS_ACCT,size[{}] ---------------",clsAcct.size());
							rClsAcct.deleteAll(clsAcct);
							logger.info("清理CLS_ACCT表成功---------------");
						}

						// 清理CLS_ACCT_FLOW表
						QClsAcctFlow qClsAcctFlow = QClsAcctFlow.clsAcctFlow;
						List<ClsAcctFlow> clsAcctFlow = new JPAQueryFactory(clsEm).select(qClsAcctFlow).from(qClsAcctFlow).where(qClsAcctFlow.uid.eq(uid)).fetch();
						if (isNotEmpty(clsAcctFlow)) {
							logger.info("CLS_ACCT_FLOW ,size[{}] ---------------",clsAcctFlow.size());
							rClsAcctFlow.deleteAll(clsAcctFlow);
							logger.info("清理CLS_ACCT_FLOW表成功---------------");
						}
						// 清理CLS_CUST_STMT_UPDATE表
						QClsCustStmtUpdate qClsCustStmtUpdate = QClsCustStmtUpdate.clsCustStmtUpdate;
						List<ClsCustStmtUpdate> clsCustStmtUpdate = new JPAQueryFactory(clsEm).select(qClsCustStmtUpdate).from(qClsCustStmtUpdate).where(qClsCustStmtUpdate.uid.eq(uid)).fetch();
						if (isNotEmpty(clsCustStmtUpdate)) {
							logger.info("CLS_CUST_STMT_UPDATE,size[{}] ---------------",clsCustStmtUpdate.size());
							rClsCustStmtUpdate.deleteAll(clsCustStmtUpdate);
							logger.info("清理CLS_CUST_STMT_UPDATE表成功 ---------------");
						}



						// 清理CLS_FIVE_CHECK表
						QClsFiveCheck qClsFiveCheck = QClsFiveCheck.clsFiveCheck;
						List<ClsFiveCheck> clsFiveCheck = new JPAQueryFactory(clsEm).select(qClsFiveCheck).from(qClsFiveCheck)
								.where(qClsFiveCheck.uid.eq(uid)
										.and(qClsFiveCheck.billNo.eq(loan.getBillNo()))).fetch();
						if (isNotEmpty(clsFiveCheck)) {
							logger.info("CLS_FIVE_CHECK ,size[{}] ---------------",clsFiveCheck.size());
							rClsFiveCheck.deleteAll(clsFiveCheck);
							logger.info("清理CLS_FIVE_CHECK表成功  ---------------");
						}
						// 清理CLS_LOAN_AGE_HST表
						QClsLoanAgeHst qClsLoanAgeHst = QClsLoanAgeHst.clsLoanAgeHst;
						List<ClsLoanAgeHst> clsLoanAgeHst = new JPAQueryFactory(clsEm).select(qClsLoanAgeHst).from(qClsLoanAgeHst)
								.where(qClsLoanAgeHst.uid.eq(uid)
										.and(qClsLoanAgeHst.billNo.eq(loan.getBillNo()))).fetch();
						if (isNotEmpty(clsLoanAgeHst)) {
							logger.info("CLS_LOAN_AGE_HST,size[{}] ---------------",clsLoanAgeHst.size());
							rClsLoanAgeHst.deleteAll(clsLoanAgeHst);
							logger.info("清理CLS_LOAN_AGE_HST表成功---------------");
						}
						// 清理CLS_LOAN_DEF表
						QClsLoanDef qClsLoanDef = QClsLoanDef.clsLoanDef;
						List<ClsLoanDef> clsLoanDef = new JPAQueryFactory(clsEm).select(qClsLoanDef).from(qClsLoanDef)
								.where(qClsLoanDef.uid.eq(uid)
										.and(qClsLoanDef.billNo.eq(loan.getBillNo()))).fetch();
						if (isNotEmpty(clsLoanDef)) {
							logger.info("CLS_LOAN_DEF ,size[{}] ---------------",clsLoanDef.size());
							rClsLoanDef.deleteAll(clsLoanDef);
							logger.info("清理CLS_LOAN_DEF表成功---------------");
						}

						// 清理CLS_LOAN_EVENT表
						QClsLoanEvent qClsLoanEvent = QClsLoanEvent.clsLoanEvent;
						List<ClsLoanEvent> clsLoanEvent = new JPAQueryFactory(clsEm).select(qClsLoanEvent).from(qClsLoanEvent)
								.where(qClsLoanEvent.uid.eq(uid)
										.and(qClsLoanEvent.billNo.eq(loan.getBillNo()))).fetch();
						if (isNotEmpty(clsLoanEvent)) {
							logger.info("CLS_LOAN_EVENT ,size[{}] ---------------",clsLoanEvent.size());
							rClsLoanEvent.deleteAll(clsLoanEvent);
							logger.info("清理CLS_LOAN_EVENT表成功---------------");
						}
						// 清理CLS_LOAN_FEE_DEF表
						QClsLoanFeeDef qClsLoanFeeDef = QClsLoanFeeDef.clsLoanFeeDef;
						List<ClsLoanFeeDef> clsLoanFeeDef = new JPAQueryFactory(clsEm).select(qClsLoanFeeDef).from(qClsLoanFeeDef)
								.where(qClsLoanFeeDef.uid.eq(uid)
										.and(qClsLoanFeeDef.billNo.eq(loan.getBillNo()))).fetch();
						if (isNotEmpty(clsLoanFeeDef)) {
							logger.info("CLS_LOAN_FEE_DEF,size[{}] ---------------",clsLoanFeeDef.size());
							rClsLoanFeeDef.deleteAll(clsLoanFeeDef);
							logger.info("清理CLS_LOAN_FEE_DEF表成功 ---------------");
						}

						// 清理CLS_LOAN_REG表
						QClsLoanReg qClsLoanReg = QClsLoanReg.clsLoanReg;
						List<ClsLoanReg> clsLoanReg = new JPAQueryFactory(clsEm).select(qClsLoanReg).from(qClsLoanReg)
								.where(qClsLoanReg.uid.eq(uid)
										.and(qClsLoanReg.billNo.eq(loan.getBillNo()))).fetch();
						if (isNotEmpty(clsLoanReg)) {
							logger.info("CLS_LOAN_REG ,size[{}] ---------------",clsLoanReg.size());
							rClsLoanReg.deleteAll(clsLoanReg);
							logger.info("清理CLS_LOAN_REG表成功 ---------------");
						}

						// 清理CLS_ORDER表
						QClsOrder qClsOrder = QClsOrder.clsOrder;
						List<ClsOrder> clsOrder = new JPAQueryFactory(clsEm).select(qClsOrder).from(qClsOrder)
								.where(qClsOrder.uid.eq(uid)
										.and(qClsOrder.billNo.eq(loan.getBillNo()))).fetch();
						if (isNotEmpty(clsOrder)) {
							logger.info("CLS_ORDER,size[{}] ---------------",clsOrder.size());
							rClsOrder.deleteAll(clsOrder);
							logger.info("清理CLS_ORDER表成功---------------");
						}
						// 清理CLS_REPAY_DETAIL表
						QClsRepayDetail qClsRepayDetail = QClsRepayDetail.clsRepayDetail;
						List<ClsRepayDetail> clsRepayDetail = new JPAQueryFactory(clsEm).select(qClsRepayDetail).from(qClsRepayDetail)
								.where(qClsRepayDetail.uid.eq(uid)
										.and(qClsRepayDetail.billNo.eq(loan.getBillNo()))).fetch();
						if (isNotEmpty(clsRepayDetail)) {
							logger.info("CLS_REPAY_DETAIL ,size[{}] ---------------",clsRepayDetail.size());
							rClsRepayDetail.deleteAll(clsRepayDetail);
							logger.info("清理CLS_REPAY_DETAIL表成功 ---------------");
						}
						// 清理CLS_REPAY_REG表
						QClsRepayReg qClsRepayReg = QClsRepayReg.clsRepayReg;
						List<ClsRepayReg> clsRepayReg = new JPAQueryFactory(clsEm).select(qClsRepayReg).from(qClsRepayReg)
								.where(qClsRepayReg.uid.eq(uid)
										.and(qClsRepayReg.billNo.eq(loan.getBillNo()))).fetch();
						if (isNotEmpty(clsRepayReg)) {
							logger.info("CLS_REPAY_REG ,size[{}] ---------------",clsRepayReg.size());
							rClsRepayReg.deleteAll(clsRepayReg);
							logger.info("清理CLS_REPAY_REG表成功---------------");
						}




						// 清理CLS_STMT表
						QClsStmt qClsStmt = QClsStmt.clsStmt;
						List<ClsStmt> clsStmt = new JPAQueryFactory(clsEm).select(qClsStmt).from(qClsStmt)
								.where(qClsStmt.uid.eq(uid)).fetch();
						if (isNotEmpty(clsStmt)) {
							logger.info("CLS_STMT,size[{}] ---------------",clsStmt.size());
							rClsStmt.deleteAll(clsStmt);
							logger.info("清理CLS_STMT表成功---------------");
						}
						// 清理CLS_TERM表
						QClsTerm qClsTerm = QClsTerm.clsTerm;
						List<ClsTerm> clsTerm = new JPAQueryFactory(clsEm).select(qClsTerm).from(qClsTerm)
								.where(qClsTerm.uid.eq(uid)
										.and(qClsTerm.billNo.eq(loan.getBillNo()))).fetch();
						if (isNotEmpty(clsTerm)) {
							logger.info("CLS_TERM ,size[{}] ---------------",clsTerm.size());
							rClsTerm.deleteAll(clsTerm);
							logger.info("清理CLS_TERM表成功 ---------------");
						}
						// 清理CLS_TERM_FEE表
						QClsTermFee qClsTermFee = QClsTermFee.clsTermFee;
						List<ClsTermFee> clsTermFee = new JPAQueryFactory(clsEm).select(qClsTermFee).from(qClsTermFee)
								.where(qClsTermFee.uid.eq(uid)
										.and(qClsTermFee.billNo.eq(loan.getBillNo()))).fetch();
						if (isNotEmpty(clsTermFee)) {
							logger.info("CLS_TERM_FEE ,size[{}] ---------------",clsTermFee.size());
							rClsTermFee.deleteAll(clsTermFee);
							logger.info("清理CLS_TERM_FEE表成功 ---------------");
						}
						// 清理CLS_TERM_FEE_HST表
						QClsTermFeeHst qClsTermFeeHst = QClsTermFeeHst.clsTermFeeHst;
						List<ClsTermFeeHst> clsTermFeeHst = new JPAQueryFactory(clsEm).select(qClsTermFeeHst).from(qClsTermFeeHst)
								.where(qClsTermFeeHst.uid.eq(uid)
										.and(qClsTermFeeHst.billNo.eq(loan.getBillNo()))).fetch();
						if (isNotEmpty(clsTermFeeHst)) {
							logger.info("CLS_TERM_FEE_HST ,size[{}] ---------------",clsTermFeeHst.size());
							rClsTermFeeHst.deleteAll(clsTermFeeHst);
							logger.info("清理CLS_TERM_FEE_HST表成功---------------");
						}

						// 清理CLS_TERM_HST表
						QClsTermHst qClsTermHst = QClsTermHst.clsTermHst;
						List<ClsTermHst> clsTermHst = new JPAQueryFactory(clsEm).select(qClsTermHst).from(qClsTermHst)
								.where(qClsTermHst.uid.eq(uid)
										.and(qClsTermHst.billNo.eq(loan.getBillNo()))).fetch();

						if (isNotEmpty(clsTermHst)) {
							logger.info("CLS_TERM_HST ,size[{}] ---------------",clsTermHst.size());
							rClsTermHst.deleteAll(clsTermHst);
							logger.info("清理CLS_TERM_HST表成功 ---------------");
						}
						// 清理CLS_TXN表
						QClsTxn qClsTxn = QClsTxn.clsTxn;
						List<ClsTxn> clsTxn = new JPAQueryFactory(clsEm).select(qClsTxn).from(qClsTxn)
								.where(qClsTxn.uid.eq(uid)
										.and(qClsTxn.billNo.eq(loan.getBillNo()))).fetch();
						if (isNotEmpty(clsTxn)) {
							logger.info("CLS_TXN ,size[{}] ---------------",clsTxn.size());
							rClsTxn.deleteAll(clsTxn);
							logger.info("清理CLS_TXN表成功 ---------------");
						}
						// 清理CLS_TXN_GL表
						QClsTxnGl qClsTxnGl = QClsTxnGl.clsTxnGl;
						List<ClsTxnGl> clsTxnGl = new JPAQueryFactory(clsEm).select(qClsTxnGl).from(qClsTxnGl)
								.where(qClsTxnGl.uid.eq(uid)
										.and(qClsTxnGl.billNo.eq(loan.getBillNo()))).fetch();
						if (isNotEmpty(clsTxnGl)) {
							logger.info("CLS_TXN_GL ,size[{}] ---------------",clsTxnGl.size());
							rClsTxnGl.deleteAll(clsTxnGl);
							logger.info("清理CLS_TXN_GL表成功 ---------------");
						}


						QClsLoanLog qClsLoanLog = QClsLoanLog.clsLoanLog;
						List<ClsLoanLog> clsLoanLog = new JPAQueryFactory(clsEm).select(qClsLoanLog).from(qClsLoanLog).where(qClsLoanLog.billNo.eq(loan.getBillNo())).fetch();
						if(isNotEmpty(clsLoanLog)){
							logger.info("clsLoanLog,size[{}]",clsLoanLog.size());
							rClsLoanLog.deleteAll(clsLoanLog);
							logger.info("清理clsLoanLog表成功,billNo[{}]", loan.getBillNo());
						}

						QClsLoanTag qClsLoanTag = QClsLoanTag.clsLoanTag;
						List<ClsLoanTag> clsLoanTag = new JPAQueryFactory(clsEm).select(qClsLoanTag).from(qClsLoanTag).where(qClsLoanTag.billNo.eq(loan.getBillNo())).fetch();
						if(isNotEmpty(clsLoanTag)){
							logger.info("clsLoanTag,size[{}]",clsLoanTag.size());
							rClsLoanTag.deleteAll(clsLoanTag);
							logger.info("清理clsLoanTag表成功,billNo[{}]", loan.getBillNo());
						}
						QClsReturnFlow qClsReturnFlow = QClsReturnFlow.clsReturnFlow;
						List<ClsReturnFlow> clsReturnFlow = new JPAQueryFactory(clsEm).select(qClsReturnFlow).from(qClsReturnFlow).where(qClsReturnFlow.billNo.eq(loan.getBillNo())).fetch();
						if(isNotEmpty(clsReturnFlow)){
							logger.info("clsReturnFlow,size[{}]",clsReturnFlow.size());
							rClsReturnFlow.deleteAll(clsReturnFlow);
							logger.info("清理clsReturnFlow表成功,billNo[{}]", loan.getBillNo());
						}

						QClsTxnAdjReg qClsTxnAdjReg = QClsTxnAdjReg.clsTxnAdjReg;
						List<ClsTxnAdjReg> clsTxnAdjReg = new JPAQueryFactory(clsEm).select(qClsTxnAdjReg).from(qClsTxnAdjReg).where(qClsTxnAdjReg.billNo.eq(loan.getBillNo())).fetch();
						if(isNotEmpty(clsTxnAdjReg)){
							logger.info("clsTxnAdjReg,size[{}]",clsTxnAdjReg.size());
							rClsTxnAdjReg.deleteAll(clsTxnAdjReg);
							logger.info("清理clsTxnAdjReg表成功,billNo[{}]", loan.getBillNo());
						}

						QClsTermLog qClsTermLog = QClsTermLog.clsTermLog;
						List<ClsTermLog> clsTermLog = new JPAQueryFactory(clsEm).select(qClsTermLog).from(qClsTermLog).where(qClsTermLog.billNo.eq(loan.getBillNo())).fetch();
						if(isNotEmpty(clsTermLog)){
							logger.info("clsTermLog,size[{}]", clsTermLog.size());
							rClsTermLog.deleteAll(clsTermLog);
							logger.info("清理clsTermLog表成功,billNo[{}]", loan.getBillNo());
						}

						QClsTermTag qClsTermTag = QClsTermTag.clsTermTag;
						List<ClsTermTag> clsTermTag = new JPAQueryFactory(clsEm).select(qClsTermTag).from(qClsTermTag).where(qClsTermTag.billNo.eq(loan.getBillNo())).fetch();
						if(isNotEmpty(clsTermTag)){
							logger.info("clsTermTag,size[{}]", clsTermTag.size());
							rClsTermTag.deleteAll(clsTermTag);
							logger.info("清理clsTermTag表成功,billNo[{}]", loan.getBillNo());
						}

						QClsRefundFlow qClsRefundFlow = QClsRefundFlow.clsRefundFlow;
						List<ClsRefundFlow> clsRefundFlow = new JPAQueryFactory(clsEm).select(qClsRefundFlow).from(qClsRefundFlow).where(qClsRefundFlow.billNo.eq(loan.getBillNo())).fetch();
						if(isNotEmpty(clsRefundFlow)){
							logger.info("clsRefundFlow,size[{}]", clsRefundFlow.size());
							rClsRefundFlow.deleteAll(clsRefundFlow);
							logger.info("清理clsRefundFlow表成功,billNo[{}]", loan.getBillNo());
						}
					}

					/**
					 * loan循环都执行完，删除loan表的数据
					 */
					logger.info("clsLoan ,size[{}]--------------- " ,clsLoans.size());
					rClsLoan.deleteAll(clsLoans);
					logger.info("清理clsLoan表成功--------------- ");
				}
				
				
				
				// 清理完之后，考虑到风控拒绝的数据，需要再关联后再删除一次
				QClsLoanDef qClsLoanDef = QClsLoanDef.clsLoanDef;
				List<ClsLoanDef> clsLoanDefs = new JPAQueryFactory(clsEm).select(qClsLoanDef).from(qClsLoanDef)
						.where(qClsLoanDef.uid.eq(uid)
								.and(qClsLoanDef.loanAcctNo.eq(clsLoanAcct.getLoanAcctNo()))).fetch();
				logger.info("再次清理clsLoanDef ,size[{}]--------------- " ,clsLoanDefs.size());
				rClsLoanDef.deleteAll(clsLoanDefs);
				logger.info("再次清理clsLoanDef表成功--------------- ");
				
				// 再次删除ClsLoanReg
				QClsLoanReg qClsLoanReg = QClsLoanReg.clsLoanReg;
				List<ClsLoanReg> clsLoanRegs = new JPAQueryFactory(clsEm).select(qClsLoanReg).from(qClsLoanReg)
						.where(qClsLoanReg.uid.eq(uid)
								.and(qClsLoanReg.loanAcctNo.eq(clsLoanAcct.getLoanAcctNo()))).fetch();
				logger.info("再次清理clsLoanReg ,size[{}]--------------- " ,clsLoanRegs.size());
				rClsLoanReg.deleteAll(clsLoanRegs);
				logger.info("再次清理clsLoanReg表成功--------------- ");
				
				
			}


			/**
			 * 借款账户表的数据都执行完，删除loanAcct表的数据
			 */
			logger.info("CLS_LOAN_ACCT,size[{}] --------------- ", clsLoanAccts.size());
			rClsLoanAcct.deleteAll(clsLoanAccts);
			logger.info("清理CLS_LOAN_ACCT表成功--------------- ");
		}
		

		//TODO 清理CLS_BACKDATE_LOG表
		//TODO 清理CLS_BATCH_STATUS表
		//TODO 清理CLS_CUTDAY_REC表
		//TODO 清理CLS_FUND_COMPEN_ORDER表
		//TODO 清理CLS_LEDGER_SEQ表
		//TODO 清理CLS_FIVE_CATEGORIES表
		//TODO 清理CLS_BATCH_WARNING表
		//TODO 清理CLS_MESSAGE_REC表 

		return null;
	}

	private boolean isNotEmpty(Collection<?> collection) {
		if (!CollectionUtils.isEmpty(collection)) {
			return true;
		}
		return false;
	}
}
