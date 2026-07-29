//package cn.sunline.cls.own.batch.export.s4000;
//
//
//import java.util.List;
//import java.util.Map;
//import java.util.stream.Collectors;
//
//import javax.persistence.EntityManager;
//import javax.persistence.PersistenceContext;
//
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//
//import com.querydsl.jpa.impl.JPAQuery;
//import com.querydsl.jpa.impl.JPAQueryFactory;
//
//import cn.sunline.batch.task.reader.db.DBLargeReader;
//import cn.sunline.batch.utils.BatchStatusFacility;
//import cn.sunline.cls.base.facility.query.LoanInquirer;
//import cn.sunline.cls.base.facility.query.OrderInquirer;
//import cn.sunline.cls.base.facility.query.RepayInquirer;
//import cn.sunline.cls.base.facility.query.TxnGlInquirer;
//import cn.sunline.cls.base.facility.rpccall.ParamManager;
//import cn.sunline.cls.infrastructure.server.repos.RClsContract;
//import cn.sunline.cls.infrastructure.server.repos.RClsCustInfo;
//import cn.sunline.cls.infrastructure.shared.model.ClsContract;
//import cn.sunline.cls.infrastructure.shared.model.ClsCustInfo;
//import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
//import cn.sunline.cls.infrastructure.shared.model.ClsLoanDef;
//import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
//import cn.sunline.cls.infrastructure.shared.model.ClsRepayDetail;
//import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
//import cn.sunline.cls.infrastructure.shared.model.ClsTermFee;
//import cn.sunline.cls.infrastructure.shared.model.ClsTxn;
//import cn.sunline.cls.infrastructure.shared.model.ClsTxnGl;
//import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
//import cn.sunline.cls.own.batch.context.Cls2FmpItemInfo;
//import cn.sunline.cls.param.enums.AcctingMode;
//import cn.sunline.cls.param.enums.LoanStatus;
//import cn.sunline.cls.param.enums.TermType;
//import cn.sunline.common.KC;
//import cn.sunline.common.enums.Indicator;
//
//public class R4000LoadLoanInfo  extends DBLargeReader<String, Cls2FmpItemInfo> {
//	private Logger logger = LoggerFactory.getLogger(getClass());
//
//	QClsLoan qLoan = QClsLoan.clsLoan;
//
//
//	@Autowired
//	private RClsCustInfo rCustInfo;
//	@Autowired
//	private RClsContract rContr;
//
//
//	@Autowired
//	private BatchStatusFacility batchFacility;
//	@Autowired
//	private LoanInquirer loanInquirer;
//	@Autowired
//	private OrderInquirer orderInquirer;
//	@Autowired
//	private ParamManager paramManager;
//	@Autowired
//	private TxnGlInquirer txnGlInquirer;
//	@Autowired
//	private RepayInquirer repayInquirer;
//
//	@PersistenceContext(unitName = "default")
//	protected EntityManager em;
//
//
//	@Override
//	protected JPAQuery<String> loadKeysJPAQuery() {
//		logger.debug("资管卸数开始，加载org[{}]的loan数据", KC.threadLocal.getCurrentOrg());
//		return new JPAQueryFactory(em).select(qLoan.billNo)
//				.from(qLoan)
//				.where(qLoan.isJointLoan.eq(Indicator.Y)//联合贷
//						.and(qLoan.loanStatus.in(LoanStatus.N, LoanStatus.O, LoanStatus.T).or(qLoan.loanStatus.eq(LoanStatus.S).and(qLoan.paidOutDate.eq(batchFacility.getBatchDate()))))
//						.and(qLoan.acctingMode.eq(AcctingMode.I))
//						.and(qLoan.org.eq(KC.threadLocal.getCurrentOrg()))
//						.and(qLoan.setupDate.loe(batchFacility.getBatchDate())))
//
//				;
//	}
//
//	@Override
//	protected Cls2FmpItemInfo loadItemByKey(String key) {
//		Cls2FmpItemInfo info = new Cls2FmpItemInfo();
//
//		// 借据信息
//		ClsLoan loan = em.find(ClsLoan.class, key);
//
//		if(loan==null){
//			logger.error("根据billno，找不到对应借据");
//			return null;
//		}
//		info.setLoan(loan);
//
//		KC.threadLocal.setCurrentOrg(loan.getOrg());
//		logger.debug("入账前数据收集");
//		logger.debug("org ------------------ " + loan.getOrg());
//		logger.debug("contractNo ----------- " + loan.getLoanAcctNo());
//		logger.debug("billNo --------------- " + loan.getBillNo());
//
//		info.setProcessDate(batchFacility.getBatchDate());
//
//		info.setProduct(paramManager.loadProduct(loan.getProductCd()));
//		info.setProductSub(paramManager.loadProductSub(loan.getProductSubCd()));
//
//		ClsCustInfo custInfo = rCustInfo.findByCustId(loan.getCustId());
//		info.setCustInfo(custInfo);
//
//		// 合同信息
//		ClsContract contr = rContr.findByContrNo(loan.getLoanAcctNo());
//		info.setContr(contr);
//
//		List<ClsTerm> allTerms = loanInquirer.findTermByBillNo(loan.getBillNo());
//		Map<Integer, ClsTerm> allTermMap = allTerms.stream()
//				.filter(term->term.getTermType()== TermType.Q)//只获取转入计划
//				.collect(Collectors.toMap(term->term.getTermNo(), term->term));//转为map
//		info.setTermMap(allTermMap);
//		//查询扣款交易
//		List<ClsOrder> orders = orderInquirer.findPostDateCreditOrderByBillNo(loan.getBillNo(), info.getProcessDate());
//		info.setCreditOrders(orders);
//
//        List<ClsTxnGl> txnGLsByOrders = txnGlInquirer.findTxnGls(key, info.getProcessDate());
//        info.setTxnGls(txnGLsByOrders);
//
//
//		Map<String, ClsTermFee> termFeeMap = loanInquirer.findTermFeeByBillNo(loan.getBillNo());
//		info.setTermFeeMap(termFeeMap);
//
//		ClsLoanDef loanDef = loanInquirer.findLoanDef(loan.getBillNo());
//		info.setLoanDef(loanDef);
//
//		List<ClsRepayDetail> repayDetails = repayInquirer.findRepayDetailsByBillNo(loan.getBillNo(), info.getProcessDate());
//		info.setRepayDetails(repayDetails);
//
//		List<ClsTxn> txns = txnGlInquirer.findTxn(key, info.getProcessDate());
//		info.setTxns(txns);
//
//		logger.debug("allTerms.size -------- " + allTerms.size());
//		return info;
//	}
//}
