package cn.sunline.cls.base.surface.impl;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.base.facility.util.Calculator;
import cn.sunline.cls.base.surface.api.loanInq.LoanInqSurface;
import cn.sunline.cls.base.surface.api.loanInq.protocol.ClsCurrentCupplyResp;
import cn.sunline.cls.base.surface.api.loanInq.protocol.ClsLoanDetailResp;
import cn.sunline.cls.base.surface.api.loanInq.protocol.ClsTermRepayPlanResp;
import cn.sunline.cls.infrastructure.model.bo.BClsLoan;
import cn.sunline.cls.infrastructure.model.bo.BClsLoanAcct;
import cn.sunline.cls.infrastructure.server.repos.RClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAgeHst;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanEvent;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermFee;
import cn.sunline.cls.infrastructure.shared.model.ClsTermFeeHst;
import cn.sunline.cls.infrastructure.shared.model.ClsTermHst;
import cn.sunline.cls.infrastructure.shared.model.ClsTxn;
import cn.sunline.cls.infrastructure.shared.model.ClsTxnGl;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanAgeHst;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanEvent;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.QClsOrder;
import cn.sunline.cls.infrastructure.shared.model.QClsTerm;
import cn.sunline.cls.infrastructure.shared.model.QClsTermFee;
import cn.sunline.cls.infrastructure.shared.model.QClsTermFeeHst;
import cn.sunline.cls.infrastructure.shared.model.QClsTermHst;
import cn.sunline.cls.infrastructure.shared.model.QClsTxn;
import cn.sunline.cls.infrastructure.shared.model.QClsTxnGl;
import cn.sunline.cls.param.enums.DbCrInd;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.common.KC;
import cn.sunline.common.constant.DateTimePatternConstant;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;
import cn.sunline.dbs.KD;
import cn.sunline.web.core.query.JPAQueryFetchResponseBuilder;
import cn.sunline.yer.dictionary.enums.InstructionType;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;

/** 
 * <p>
 * CLS_LOAN : 借据信息表 Surface 实现类
 * 
 * </p>
 * @version 1.0 2019-06-19 修改内容:初版
 */
@Service
public class LoanInqSurfaceImpl implements LoanInqSurface {

	Logger logger = LoggerFactory.getLogger(this.getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	@Autowired
	private SystemStatusService systemStatusService;
	
	
	QClsLoan qClsLoan = QClsLoan.clsLoan;
	// QClsLoanReg
	QClsLoanReg qClsLoanReg = QClsLoanReg.clsLoanReg;
	//合同信息
	QClsLoanAcct qClsContract = QClsLoanAcct.clsLoanAcct;
	
	// 账龄信息
	QClsLoanAgeHst qLoanAgeHst = QClsLoanAgeHst.clsLoanAgeHst;
	// 期供信息
	QClsTerm qClsTerm = QClsTerm.clsTerm;
	// 期供信息历史
	QClsTermHst qClsTermHst = QClsTermHst.clsTermHst;
	// 期供费用
	QClsTermFee qClsTermFee = QClsTermFee.clsTermFee;
	// 期供历史费用
	QClsTermFeeHst qclsTermFeeHst = QClsTermFeeHst.clsTermFeeHst;
	// 交易流水
	QClsTxn qClsTxn = QClsTxn.clsTxn;
	// 交易总账流水
	QClsTxnGl qClsTxnGl = QClsTxnGl.clsTxnGl;
	// 订单信息表
	QClsOrder qClsOrder = QClsOrder.clsOrder;
	QClsLoanEvent qClsLoanEvent = QClsLoanEvent.clsLoanEvent;
	
	@Autowired
	private RClsLoan rClsLoan;
	
	
	/*
	 * (non-Javadoc)
	 * @see cn.sunline.cls.base.controller.surface.LoanInqSurface#queryLoanInqList(cn.sunline.common.shared.query.FetchRequest)
	 */
	@Override
	public FetchResponse<?> queryLoanInqList(FetchRequest request) throws Exception {
		JPAQuery<?> query = new JPAQueryFactory(em).select(qClsLoan,qClsLoanReg).from(qClsLoan,qClsLoanReg)
										.where(this.getBooleanBuilder(request))
										.orderBy(qClsLoan.setupDate.desc());
		
		return new JPAQueryFetchResponseBuilder(request,query)
											.addFieldMapping("productCd", qClsLoan.productCd)
											.addFieldMapping("billNo", qClsLoan.billNo)
											.addFieldMapping("contrNo", qClsLoan.loanAcctNo)
											.addFieldMapping("loanRegId", qClsLoanReg.loanRegId)
											.addFieldMapping("custId", qClsLoan.custId)
											.addFieldMapping("loanTerm", qClsLoan.loanTerm)
											.addFieldMapping("loanPrin", qClsLoan.loanPrin)
											.addFieldMapping("loanStatus", qClsLoan.loanStatus)
											.addFieldMapping("setupDate", qClsLoan.setupDate)
											.build();
	}
	
	/**
	 * 获取借据信息查询项选择
	 * 
	 * @param request
	 * @return
	 * @throws UnsupportedEncodingException 
	 */
	private BooleanBuilder getBooleanBuilder(FetchRequest request) throws UnsupportedEncodingException {
		// 姓名，证件号码，合同号，借据号是否为空，为空增加一个不肯能条件，不显示数据
//		boolean isNull = true;
		BooleanBuilder bb = new BooleanBuilder();
		bb.and(qClsLoan.isNotNull().and(qClsLoan.loanRegId.eq(qClsLoanReg.loanRegId)));
		if (KC.string.isNotEmpty(request.getParameter(ClsLoan.P_BILL_NO))) {
			String billNo = URLDecoder.decode(request.getParameter(ClsLoan.P_BILL_NO),"UTF-8");
			bb.and(qClsLoan.billNo.eq(billNo));
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsLoan.P_LOAN_ACCT_NO))) {
			String contrNo = URLDecoder.decode(request.getParameter(ClsLoan.P_LOAN_ACCT_NO),"UTF-8");
			bb.and(qClsLoan.loanAcctNo.eq(contrNo));
		}
//		
//		if (isNull) {
//			bb.and(qClsCustInfo.certNo.eq("默认不显示数据"));
//		}
		return bb;
	}
	
	
	
	/*
	 * (non-Javadoc)
	 * @see cn.sunline.cls.base.controller.surface.LoanInqSurface#findAllLoanInq()
	 */
	@Override
	public List<BClsLoan> findAllLoanInq() throws Exception {
		return ClsLoan.convertToBOList(rClsLoan.findAll());
	}

	/*
	 * (non-Javadoc)
	 * @see cn.sunline.cls.base.controller.surface.LoanInqSurface#findLoanInqByBillNo(String billNo)
	 */
	@Override
	public BClsLoan findLoanInqByBillNo(String billNo) throws Exception {
		ClsLoan clsLoan = rClsLoan.findByBillNo(billNo);
		return clsLoan == null ? null : clsLoan.toBO();
	}
	


	/* (non-Javadoc)
	 * @see cn.sunline.cls.base.surface.api.loanInq.LoanInqSurface#getContractByContrNo(java.lang.String)
	 */
	@Override
	public BClsLoanAcct getContractByContrNo(String contrNo) {
		return KD.jpaQueryFactory(em).selectFrom(qClsContract).where(qClsContract.loanAcctNo.eq(contrNo)).fetchOne().toBO();
	}

	@Override
	public BClsLoanAcct queryClsContractByContrNo(String contrNo) {
		BClsLoanAcct contract = KD.jpaQueryFactory(em).select(qClsContract).from(qClsContract)
				.where(qClsContract.loanAcctNo.eq(contrNo)).fetchOne().toBO();
		return contract;
	}

	@Override
	public FetchResponse<?> queryClsLoanInqList(FetchRequest request) throws Exception {
		JPAQuery<?> query = new JPAQueryFactory(em).select(qClsLoan,qClsLoanReg).from(qClsLoan,qClsLoanReg)
				.where(this.getBooleanBuilder(request))
				.orderBy(qClsLoan.createdAt.desc());
		return new JPAQueryFetchResponseBuilder(request,query)
					.addFieldMapping("billNo", qClsLoan.billNo)
					.addFieldMapping("loanTerm", qClsLoan.loanTerm)
					.addFieldMapping("termNo", qClsLoan.termNo)
					.addFieldMapping("loanPrin", qClsLoan.loanPrin)
					.addFieldMapping("setupDate", qClsLoan.setupDate)
					.addFieldMapping("loanStatus", qClsLoan.loanStatus)
//					.addFieldMapping("contrNo", qClsLoan.loanAcctNo)
//					.addFieldMapping("loanRegId", qClsLoanReg.loanRegId)
//					.addFieldMapping("custName", qClsCustInfo.custName)
//					.addFieldMapping("custId", qClsLoan.custId)
					.build();
	}

	/* (non-Javadoc)
	 * @see cn.sunline.cls.base.surface.api.loanInq.LoanInqSurface#getClsLoanByBillNo(java.lang.String)
	 */
	@Override
	public ClsLoanDetailResp getClsLoanByBillNo(String billNo) throws Exception {
		ClsLoanDetailResp cdr = new ClsLoanDetailResp();
		Date busDate = systemStatusService.getSystemStatus().getBizDate();
		BClsLoan clsLoan = KD.jpaQueryFactory(em).select(qClsLoan).from(qClsLoan).where(qClsLoan.billNo.eq(billNo))
				.fetchOne().toBO();

		cdr.setClsLoan(clsLoan);
		cdr.setIntRate(clsLoan.getIntRate().multiply(BigDecimal.valueOf(100)));
		cdr.setPenRate(clsLoan.getPenRate().multiply(BigDecimal.valueOf(100)));
		cdr.setPenUpRate(clsLoan.getPenUpRate().multiply(BigDecimal.valueOf(100)));

		if (clsLoan.getOverDueDate() != null) {
			cdr.setOverDueDays(KC.date.daysBetween(clsLoan.getOverDueDate(), busDate));
		} else {
			cdr.setOverDueDays(0);
		}

//		if (clsLoan.getCpdDate() != null) {
//			cdr.setCpdDays(KC.date.daysBetween(clsLoan.getCpdDate(), busDate));
//		} else {
//			cdr.setCpdDays(0);
//		}
//		if (clsLoan.getDpdDate() != null) {
//			cdr.setDpdDays(KC.date.daysBetween(clsLoan.getDpdDate(), busDate));
//		} else {
//			cdr.setDpdDays(0);
//		}

		return cdr;
	}

	@Override
	public FetchResponse<?> getClsLoanAgeHstByBillNo(FetchRequest request) throws Exception{
		String billNo = URLDecoder.decode(request.getParameter(ClsLoanAgeHst.P_BILL_NO),"UTF-8");
		JPAQuery<ClsLoanAgeHst> query = new JPAQueryFactory(em).select(qLoanAgeHst).from(qLoanAgeHst)
										.where(qLoanAgeHst.billNo.eq(billNo));
		return new JPAQueryFetchResponseBuilder(request,query).addFieldMapping(qLoanAgeHst).build();
	}

	/* (non-Javadoc)
	 * @see cn.sunline.cls.base.surface.api.loanInq.LoanInqSurface#queryClsTermListByBillNo(java.lang.String)
	 */
	@Override
	public ClsTermRepayPlanResp queryClsTermListByBillNo(String billNo) throws Exception {
		ClsTermRepayPlanResp ctr = new ClsTermRepayPlanResp();
		ClsLoan clsLoan = KD.jpaQueryFactory(em).select(qClsLoan).from(qClsLoan).where(qClsLoan.billNo.eq(billNo))
				.fetchOne();
		List<ClsTerm> ermList = KD.jpaQueryFactory(em).select(qClsTerm).from(qClsTerm).where(qClsTerm.billNo.eq(billNo))
				.orderBy(qClsTerm.termNo.asc()).fetch();
		ctr.setColumnNameList(this.getColumnNameListTermRepay2(clsLoan, ermList));
		ctr.setColumnDataList(this.getColumnDataLsitTermRepay2(clsLoan, ermList));
		return ctr;
	}
	
	/* (non-Javadoc)
	 * @see cn.sunline.cls.base.surface.api.loanInq.LoanInqSurface#queryClsLoanRegListByBillNo(cn.sunline.common.shared.query.FetchRequest)
	 */
	@Override
	public FetchResponse<?> queryClsLoanRegListByBillNo(FetchRequest request) throws Exception {
		String billNo = URLDecoder.decode(request.getParameter(ClsLoanReg.P_BILL_NO),"UTF-8");
		JPAQuery<ClsLoanReg> query = new JPAQueryFactory(em).select(qClsLoanReg).from(qClsLoanReg)
										.where(qClsLoanReg.billNo.eq(billNo));
		return new JPAQueryFetchResponseBuilder(request,query).addFieldMapping(qClsLoanReg).build();
	}
	
	
	/* (non-Javadoc)
	 * @see cn.sunline.cls.base.surface.api.loanInq.LoanInqSurface#queryClsTermHstListByLoanRegId(java.lang.String, java.lang.String)
	 */
	@Override
	public ClsTermRepayPlanResp queryClsTermHstListByLoanRegId(String loanRegId, String billNo) throws Exception {
		ClsTermRepayPlanResp ctr = new ClsTermRepayPlanResp();
		ClsLoan clsLoan = KD.jpaQueryFactory(em).select(qClsLoan).from(qClsLoan).where(qClsLoan.billNo.eq(billNo))
				.fetchOne();
		List<ClsTermHst> ermList = KD.jpaQueryFactory(em).select(qClsTermHst).from(qClsTermHst)
				.where(qClsTermHst.loanRegId.eq(loanRegId)).orderBy(qClsTermHst.termNo.asc()).fetch();
		ctr.setColumnNameList(this.getColumnNameListTermRepay1(clsLoan, ermList));
		ctr.setColumnDataList(this.getColumnDataLsitTermRepay1(clsLoan, ermList));
		return ctr;
	}

	/* (non-Javadoc)
	 * @see cn.sunline.cls.base.surface.api.loanInq.LoanInqSurface#queryClsTermListByLoanRegId(java.lang.String, java.lang.String)
	 */
	@Override
	public ClsTermRepayPlanResp queryClsTermListByLoanRegId(String loanRegId, String billNo) throws Exception {
		ClsTermRepayPlanResp ctr = new ClsTermRepayPlanResp();
		ClsLoan clsLoan = KD.jpaQueryFactory(em).select(qClsLoan).from(qClsLoan).where(qClsLoan.billNo.eq(billNo))
				.fetchOne();
		List<ClsTerm> ermList = KD.jpaQueryFactory(em).select(qClsTerm).from(qClsTerm)
				.where(qClsTerm.loanRegId.eq(loanRegId)).orderBy(qClsTerm.termNo.asc()).fetch();
		ctr.setColumnNameList(this.getColumnNameListTermRepay2(clsLoan, ermList));
		ctr.setColumnDataList(this.getColumnDataLsitTermRepay2(clsLoan, ermList));
		return ctr;
	}
	
	/* (non-Javadoc)
	 * @see cn.sunline.cls.base.surface.api.loanInq.LoanInqSurface#queryClsTermAndTermFeeByBillNo(java.lang.String)
	 */
	@Override
	public List<ClsCurrentCupplyResp> queryClsTermAndTermFeeByBillNo(String billNo) {
		ClsLoan clsLoan = KD.jpaQueryFactory(em).select(qClsLoan).from(qClsLoan).where(qClsLoan.billNo.eq(billNo))
				.fetchOne();
		List<ClsTerm> termList = KD.jpaQueryFactory(em).select(qClsTerm).from(qClsTerm).where(qClsTerm.billNo.eq(billNo))
				.orderBy(qClsTerm.termNo.asc()).fetch();
		Date busDate = systemStatusService.getSystemStatus().getBizDate();
		List<ClsCurrentCupplyResp> list = new LinkedList<>();
		for (ClsTerm term : termList) {
			List<ClsTermFee> feeList = new LinkedList<>();
			if (clsLoan.getTermFee().compareTo(BigDecimal.ZERO) > 0) {
				feeList = KD.jpaQueryFactory(em).select(qClsTermFee).from(qClsTermFee)
						.where(qClsTermFee.billNo.eq(term.getBillNo()), qClsTermFee.termNo.eq(term.getTermNo())).orderBy(qClsTermFee.loanFeeCd.asc()).fetch();
			}
			if (!term.getTermStatus().isXfr()) {
				continue;
			}
			// 余额
			ClsCurrentCupplyResp bal = new ClsCurrentCupplyResp();
			if (BigDecimal.ZERO.compareTo(clsLoan.getLoanServFee()) == 0) {
				bal.setIsShowLoanSerFee(Indicator.N);
			} else {
				bal.setIsShowLoanSerFee(Indicator.Y);
			}
			if (BigDecimal.ZERO.compareTo(clsLoan.getTermServFee()) == 0) {
				bal.setIsShowTermSerFee(Indicator.N);
			} else {
				bal.setIsShowTermSerFee(Indicator.Y);
			}
			if (BigDecimal.ZERO.compareTo(clsLoan.getGuaranteeFee()) == 0) {
				bal.setIsShowFlexSerFee(Indicator.N);
			} else {
				bal.setIsShowFlexSerFee(Indicator.Y);
			}
			bal.setTermId(term.getId().toString());
			bal.setTerm(term.getTermNo().toString());
			bal.setDesc("余额");
			bal.setDueDate(term.getPmtDueDate());
			bal.setDaysOverDue(term.getPaidOutDate() == null ? (KC.date.daysBetween(term.getPmtDueDate(), busDate) < 0
					? 0 : KC.date.daysBetween(term.getPmtDueDate(), busDate)) : 0);// 待确认
			bal.setPrincipal(term.getCtdPrin().add(term.getPastPrin()));
			// 将利息类合并在一起 当期利息+当期逾期利息
			bal.setInterest(
					Calculator.calcGraceAmt(false, term.getGraceDate(), busDate, term.getCtdInt(), term.getAcruInt())
							.add(Calculator.calcGraceAmt(false, term.getGraceDate(), busDate, term.getCtdIntDelay(),
									term.getAcruIntDelay())));
			bal.setPendInt(
					Calculator.calcGraceAmt(false, term.getGraceDate(), busDate, term.getCtdPen(), term.getAcruPen())
							.add(Calculator.calcGraceAmt(false, term.getGraceDate(), busDate, term.getCtdPenPurpose(),
									term.getAcruPenPurpose())));
			bal.setMulctFee(term.getCtdMulctFee());
			bal.setLateFee(term.getCtdLateFee());
			bal.setLoanSerFee(term.getCtdLoanServFee());
			bal.setTermServFee(term.getCtdTermServFee());
			bal.setGuaranteeFee(term.getCtdGuaranteeFee());
			bal.setTxnFee(term.getCtdTxnFee());
			bal.setStatus(term.getTermStatus().name());
			List<String> columnNameList = new LinkedList<>();// 第一行数据记录列名
																// 其他可以不必记录
			List<BigDecimal> otherFeeList = new LinkedList<>();
			for (ClsTermFee termfee : feeList) {
				otherFeeList.add(termfee.getCtdFeeAmt());
				columnNameList.add(termfee.getLoanFeeName());
			}
			bal.setOtherFee(otherFeeList);
			bal.setColumnName(columnNameList);
			bal.setSubTotal(bal.CalculationSubTotal());
			// 应还
			ClsCurrentCupplyResp schd = new ClsCurrentCupplyResp();
			// 公共的
			// cupply2.setTerm(term.getTermNo().toString());
			// cupply2.setDueDate(term.getPmtDueDate());
			// cupply2.setStatus(term.getPaidOutDate()==null?"逾期":"已还");
			// cupply2.setDaysOverDue(term.getPaidOutDate()==null?KC.date.daysBetween(term.getPmtDueDate(),
			// busDate):0);

			schd.setTermId(term.getId().toString());
			schd.setTerm(term.getTermNo().toString());
			schd.setDesc("应还");
			schd.setPrincipal(term.getSchdPrin());
			// 将利息类合并在一起 应还利息+利息累计
			schd.setInterest(
					Calculator.calcGraceAmt(false, term.getGraceDate(), busDate, term.getTotInt(), term.getAcruInt())
							.add(Calculator.calcGraceAmt(false, term.getGraceDate(), busDate, BigDecimal.ZERO,
									term.getAcruIntDelay())));
			schd.setPendInt(
					Calculator.calcGraceAmt(false, term.getGraceDate(), busDate, term.getTotPen(), term.getAcruPen())
							.add(Calculator.calcGraceAmt(false, term.getGraceDate(), busDate, BigDecimal.ZERO,
									term.getAcruPenPurpose())));
			schd.setMulctFee(term.getTotMulctFee());
			schd.setLateFee(term.getTotLateFee());
			schd.setLoanSerFee(term.getSchdLoanServFee());
			schd.setTermServFee(term.getSchdTermServFee());
			schd.setGuaranteeFee(term.getSchdGuaranteeFee());
			schd.setTxnFee(term.getTotTxnFee());// ?????
			List<BigDecimal> otherFeeList2 = new ArrayList<>();
			for (ClsTermFee termfee : feeList) {
				otherFeeList2.add(termfee.getSchdFeeAmt());
			}
			schd.setOtherFee(otherFeeList2);
			schd.setSubTotal(schd.CalculationSubTotal());

			// 减免
			ClsCurrentCupplyResp wav = new ClsCurrentCupplyResp();
			wav.setTermId(term.getId().toString());
			wav.setTerm(term.getTermNo() + "");
			wav.setDesc("减免");
			wav.setPrincipal(BigDecimal.ZERO);
			wav.setInterest(term.getWavInt());
			wav.setPendInt(term.getWavPen());
			wav.setMulctFee(term.getWavMulctFee());
			wav.setLateFee(term.getWavLateFee());
			wav.setLoanSerFee(term.getWavLoanServFee());
			wav.setTermServFee(term.getWavTermServFee());
			wav.setGuaranteeFee(term.getWavGuaranteeFee());
			wav.setTxnFee(term.getWavTxnFee());
			List<BigDecimal> otherFeeList3 = new ArrayList<>();
			for (ClsTermFee termfee : feeList) {
				otherFeeList3.add(termfee.getWavFeeAmt());
			}
			wav.setOtherFee(otherFeeList3);
			wav.setSubTotal(wav.CalculationSubTotal());

			// 已还
			ClsCurrentCupplyResp paid = new ClsCurrentCupplyResp();
			paid.setTermId(term.getId().toString());
			paid.setTerm(term.getTermNo().toString());
			paid.setDesc("已还");

			paid.setPrincipal(term.getPaidPrin());
			paid.setInterest(term.getPaidInt());
			paid.setPendInt(term.getPaidPen());
			paid.setMulctFee(term.getPaidMulctFee());
			paid.setLateFee(term.getPaidLateFee());
			paid.setLoanSerFee(term.getPaidLoanServFee());
			paid.setTermServFee(term.getPaidTermServFee());
			paid.setGuaranteeFee(term.getPaidGuaranteeFee());
			paid.setTxnFee(term.getPaidTxnFee());
			List<BigDecimal> otherFeeList4 = new ArrayList<>();
			for (ClsTermFee termfee : feeList) {
				otherFeeList4.add(termfee.getPaidFeeAmt());
			}
			paid.setOtherFee(otherFeeList4);
			paid.setSubTotal(paid.CalculationSubTotal());

			// bal 余额 paid已还 wav减免 schd应还
			list.add(bal);
			list.add(paid);
			list.add(wav);
			list.add(schd);
		}
		// 计算合计
		if (list.size() == 4 && "0".equals(list.get(0).getTerm())) {
			// 此判断针对只有1期期供信息展示，且此期供信息期数为0期，不纳入合计的情况
		} else if (list.size() != 0) {
			// 余额
			ClsCurrentCupplyResp balTotal = getCalculationSubTotal(list, 0);
			// 已还
			ClsCurrentCupplyResp paidTotal = getCalculationSubTotal(list, 1);
			// 减免
			ClsCurrentCupplyResp wavTotal = getCalculationSubTotal(list, 2);
			// 应还
			ClsCurrentCupplyResp schdTotal = getCalculationSubTotal(list, 3);
			list.add(balTotal);
			list.add(paidTotal);
			list.add(wavTotal);
			list.add(schdTotal);
		}

		return list;
	}
	
	/**
	 * 合计金额
	 */
	private ClsCurrentCupplyResp getCalculationSubTotal(List<ClsCurrentCupplyResp> list, int n) {
		ClsCurrentCupplyResp cup1 = new ClsCurrentCupplyResp();
		cup1.setTerm("合计(不包括第0期)");
		if (n == 0) {
			cup1.setDesc("余额");
		} else if (n == 1) {
			cup1.setDesc("已还");
		} else if (n == 2) {
			cup1.setDesc("减免");
		} else if (n == 3) {
			cup1.setDesc("应还");
		}
		BigDecimal principal = BigDecimal.ZERO;
		BigDecimal Interest = BigDecimal.ZERO;
		BigDecimal PendInt = BigDecimal.ZERO;
		BigDecimal MulctFee = BigDecimal.ZERO;
		BigDecimal LateFee = BigDecimal.ZERO;
		BigDecimal LoanSerFee = BigDecimal.ZERO;
		BigDecimal TermServFee = BigDecimal.ZERO;
		BigDecimal GuaranteeFee = BigDecimal.ZERO;
		BigDecimal Fee = BigDecimal.ZERO;
		BigDecimal SubTotal = BigDecimal.ZERO;
		List<BigDecimal> otherList = new LinkedList<>();
		for (int i = 0; i < (list.size() / 4); i++) {
			if ("0".equals(list.get(i * 4 + n).getTerm())) {
				continue;
			}
			principal = principal.add(list.get(i * 4 + n).getPrincipal());
			Interest = Interest.add(list.get(i * 4 + n).getInterest());
			PendInt = PendInt.add(list.get(i * 4 + n).getPendInt());
			MulctFee = MulctFee.add(list.get(i * 4 + n).getMulctFee());
			LateFee = LateFee.add(list.get(i * 4 + n).getLateFee());
			LoanSerFee = LoanSerFee.add(list.get(i * 4 + n).getLoanSerFee());
			TermServFee = TermServFee.add(list.get(i * 4 + n).getTermServFee());
			GuaranteeFee = GuaranteeFee.add(list.get(i * 4 + n).getGuaranteeFee());
			Fee = Fee.add(list.get(i * 4 + n).getTxnFee());
			SubTotal = SubTotal.add(list.get(i * 4 + n).getSubTotal());
			for (int j = 0; j < list.get(i * 4 + n).getOtherFee().size(); j++) {
				if (otherList.size() != list.get(i * 4 + n).getOtherFee().size()) {
					otherList.add(BigDecimal.ZERO.add(list.get(i * 4 + n).getOtherFee().get(j)));
				} else {
					BigDecimal other = BigDecimal.ZERO.add(otherList.get(0))
							.add(list.get(i * 4 + n).getOtherFee().get(j));
					otherList.remove(0);
					otherList.add(other);
				}
			}
		}

		cup1.setPrincipal(principal);
		cup1.setInterest(Interest);
		cup1.setPendInt(PendInt);
		cup1.setMulctFee(MulctFee);
		cup1.setLateFee(LateFee);
		cup1.setLoanSerFee(LoanSerFee);
		cup1.setTermServFee(TermServFee);
		cup1.setGuaranteeFee(GuaranteeFee);
		cup1.setTxnFee(Fee);
		cup1.setSubTotal(SubTotal);
		cup1.setOtherFee(otherList);
		return cup1;
	}
	
	/* (non-Javadoc)
	 * @see cn.sunline.cls.base.surface.api.loanInq.LoanInqSurface#queryClsTxnListByBillNo(cn.sunline.common.shared.query.FetchRequest)
	 */
	@Override
	public FetchResponse<?> queryClsTxnListByBillNo(FetchRequest request) throws Exception{
		JPAQuery<ClsTxn> query = new JPAQueryFactory(em).select(qClsTxn).from(qClsTxn)
										.where(this.getClsTxnBooleanBuilder(request));
		return new JPAQueryFetchResponseBuilder(request,query).addFieldMapping(qClsTxn).build();
	}
	
	/* (non-Javadoc)
	 * @see cn.sunline.cls.base.surface.api.loanInq.LoanInqSurface#queryClsTxnGlListByTxnSeq(cn.sunline.common.shared.query.FetchRequest)
	 */
	@Override
	public FetchResponse<?> queryClsTxnGlListByTxnSeq(FetchRequest request) throws Exception {
		String txnSeq = request.getParameter(ClsTxnGl.P_TXN_SEQ);
		JPAQuery<ClsTxnGl> query = new JPAQueryFactory(em).select(qClsTxnGl).from(qClsTxnGl)
						.where(qClsTxnGl.txnSeq.eq(txnSeq));
		return new JPAQueryFetchResponseBuilder(request,query).addFieldMapping(qClsTxnGl).build();
	}

	/* (non-Javadoc)
	 * @see cn.sunline.cls.base.surface.api.loanInq.LoanInqSurface#queryClsOrderListByBillNo(cn.sunline.common.shared.query.FetchRequest)
	 */
	@Override
	public FetchResponse<?> queryClsOrderListByBillNo(FetchRequest request) throws Exception {
		JPAQuery<ClsOrder> query = new JPAQueryFactory(em).select(qClsOrder).from(qClsOrder)
						.where(this.getClsOrderBooleanBuilder(request));
		return new JPAQueryFetchResponseBuilder(request,query).addFieldMapping(qClsOrder).build();
	}
	
	/* (non-Javadoc)
	 * @see cn.sunline.cls.base.surface.api.loanInq.LoanInqSurface#queryClsLoanEventList(cn.sunline.common.shared.query.FetchRequest)
	 */
	@Override
	public FetchResponse<?> queryClsLoanEventList(FetchRequest request) throws Exception {
		String billNo = request.getParameter(ClsLoanEvent.P_BILL_NO);
		String contrNo = request.getParameter(ClsLoanEvent.P_LOAN_ACCT_NO);
		String custId = request.getParameter(ClsLoanEvent.P_CUST_ID);
		JPAQuery<ClsLoanEvent> query = new JPAQueryFactory(em).select(qClsLoanEvent).from(qClsLoanEvent)
				.where(qClsLoanEvent.billNo.eq(billNo),qClsLoanEvent.loanAcctNo.eq(contrNo),qClsLoanEvent.custId.eq(custId));
		return new JPAQueryFetchResponseBuilder(request,query).addFieldMapping(qClsLoanEvent).build();
	}

	
	//TODO
	
	/**
	 * 获取订单流水查询项选择
	 * 
	 * @param clsOrderReq
	 * @return
	 */
	private BooleanBuilder getClsOrderBooleanBuilder(FetchRequest request) throws Exception {
		String billNo = URLDecoder.decode(request.getParameter(ClsOrder.P_BILL_NO),"UTF-8");
		BooleanBuilder bb = new BooleanBuilder();
		bb.and(qClsOrder.isNotNull()).and(qClsOrder.billNo.eq(billNo));
		if (KC.string.isNotBlank(request.getParameter(ClsOrder.P_DEAL_TIME))) {
			String dealTime = request.getParameter(ClsOrder.P_DEAL_TIME);
			String[] dates = dealTime.split(",");
			String startStr = dates[0].trim();
			String endStr = dates[1].trim();
			Date startDate = KC.date.parse(startStr, "yyyy-MM-dd");
			Date endDate = KC.date.parse(endStr, "yyyy-MM-dd");
			bb.and(qClsOrder.dealTime.between(startDate, endDate));
		}
		if (KC.string.isNotBlank(request.getParameter(ClsOrder.P_INSTR_TYPE))) {
			String instrType = request.getParameter(ClsOrder.P_INSTR_TYPE);
			bb.and(qClsOrder.instrType.eq(InstructionType.valueOf(instrType)));
		}
		if (KC.string.isNotBlank(request.getParameter(ClsOrder.P_ORDER_ID))) {
			String orderId = request.getParameter(ClsOrder.P_ORDER_ID);
			bb.and(qClsOrder.orderId.eq(orderId));
		}
		if (KC.string.isNotBlank(request.getParameter(ClsOrder.P_ORDER_STATUS))) {
			String orderStatus = request.getParameter(ClsOrder.P_ORDER_STATUS);
			bb.and(qClsOrder.orderStatus.eq(OrderStatus.valueOf(orderStatus)));
		}
		if (KC.string.isNotBlank(request.getParameter(ClsOrder.P_ORDER_TYPE))) {
			String orderType = request.getParameter(ClsOrder.P_ORDER_TYPE);
			bb.and(qClsOrder.orderType.eq(OrderType.valueOf(orderType)));
		}
		if (KC.string.isNotBlank(request.getParameter(ClsOrder.P_RESP_CODE))) {
			String respCode = request.getParameter(ClsOrder.P_RESP_CODE);
			bb.and(qClsOrder.respCode.eq(respCode));
		}
		return bb;
	}
	
	/**
	 * 获取交易流水查询项选择
	 * 
	 * @param clsOrderReq
	 * @return
	 */
	private BooleanBuilder getClsTxnBooleanBuilder(FetchRequest request) throws Exception{
		BooleanBuilder bb = new BooleanBuilder();
		String billNo = URLDecoder.decode(request.getParameter(ClsTxn.P_BILL_NO),"UTF-8");
		bb.and(qClsTxn.isNotNull()).and(qClsTxn.billNo.eq(billNo));
		if (KC.string.isNotBlank(request.getParameter(ClsTxn.P_POST_DATE))) {
			String postDate = request.getParameter(ClsTxn.P_POST_DATE);
			String[] dates = postDate.split(",");
			String startStr = dates[0].trim();
			String endStr = dates[1].trim();
			Date startDate = KC.date.parse(startStr, "yyyy-MM-dd");
			Date endDate = KC.date.parse(endStr, "yyyy-MM-dd");
			bb.and(qClsTxn.postDate.between(startDate, endDate));
		}
//		if (KC.string.isNotBlank(request.getParameter(ClsTxn.P_TERM_NO))) {
//			String termNo = request.getParameter(ClsTxn.P_TERM_NO);
//			bb.and(qClsTxn.termNo.eq(Integer.parseInt(termNo)));
//		}
		if (KC.string.isNotBlank(request.getParameter(ClsTxn.P_DB_CR_IND))) {
			String dbCrInd = request.getParameter(ClsTxn.P_DB_CR_IND);
			bb.and(qClsTxn.dbCrInd.eq(DbCrInd.valueOf(dbCrInd)));
		}
		if (KC.string.isNotBlank(request.getParameter(ClsTxn.P_TXN_DATE))) {
			String txnDate = request.getParameter(ClsTxn.P_TXN_DATE);
			String[] dates = txnDate.split(",");
			String startStr = dates[0].trim();
			String endStr = dates[1].trim();
			Date startDate = KC.date.parse(startStr, "yyyy-MM-dd");
			Date endDate = KC.date.parse(endStr, "yyyy-MM-dd");
			bb.and(qClsTxn.txnDate.between(startDate, endDate));
		}
		if (KC.string.isNotBlank(request.getParameter(ClsTxn.P_TXN_CODE))) {
			String txnCode = request.getParameter(ClsTxn.P_TXN_CODE);
//			String[] code = clsTxnReq.getTxnCode().split(",");
//			List<TxnCode> list = new ArrayList<>();
//			for (String str : code) {
//				list.add(TxnCode.valueOf(str));
//			}
			bb.and(qClsTxn.txnCode.eq(TxnCode.valueOf(txnCode)));
		}
		return bb;
	}
	
	 
	
	
	/**
	 * 拼接标题
	 * @param clsLoan
	 * @param ermList
	 * @return
	 */
	private List<String> getColumnNameListTermRepay1(ClsLoan clsLoan, List<ClsTermHst> ermList) {
		List<String> columnNameList = new ArrayList<>();
		columnNameList.add("期数");
		columnNameList.add("到期还款日");
		columnNameList.add("剩余本金");
		columnNameList.add("当期本金");
		columnNameList.add("利息");
		if (BigDecimal.ZERO.compareTo(clsLoan.getLoanServFee()) != 0) {
			columnNameList.add("贷款服务费");
		}
		if (BigDecimal.ZERO.compareTo(clsLoan.getTermServFee()) != 0) {
			columnNameList.add("分期服务费");
		}
		if (BigDecimal.ZERO.compareTo(clsLoan.getGuaranteeFee()) != 0) {
			columnNameList.add("担保费");
		}
		if (ermList != null && ermList.size() > 0) {
			List<ClsTermFeeHst> feeList = KD.jpaQueryFactory(em).select(qclsTermFeeHst).from(qclsTermFeeHst)
					.where(qclsTermFeeHst.termNo.eq(ermList.get(0).getTermNo())
							.and(qclsTermFeeHst.loanRegId.eq(ermList.get(0).getLoanRegId())))
					.orderBy(qclsTermFeeHst.loanFeeCd.asc()).fetch();
			for (ClsTermFeeHst ctf : feeList) {
				columnNameList.add(ctf.getLoanFeeName());
			}
		}
		columnNameList.add("小计");
		return columnNameList;
	}

	/**
	 * 拼接内容
	 * @param clsLoan
	 * @param ermList
	 * @return
	 */
	private List<List<String>> getColumnDataLsitTermRepay1(ClsLoan clsLoan, List<ClsTermHst> ermList) {
		List<List<String>> list = new ArrayList<>();
		boolean loanserFeeFlag = false;
		boolean termserFeeFlag = false;
		boolean flexserFeeFlag = false;
		if (BigDecimal.ZERO.compareTo(clsLoan.getLoanServFee()) != 0) {
			loanserFeeFlag = true;
		}
		if (BigDecimal.ZERO.compareTo(clsLoan.getTermServFee()) != 0) {
			termserFeeFlag = true;
		}
		if (BigDecimal.ZERO.compareTo(clsLoan.getGuaranteeFee()) != 0) {
			flexserFeeFlag = true;
		}
		for (ClsTermHst term : ermList) {
			List<String> trDataList = new ArrayList<>();
			List<ClsTermFeeHst> feeList = KD.jpaQueryFactory(em).select(qclsTermFeeHst).from(qclsTermFeeHst)
					.where(qclsTermFeeHst.termNo.eq(term.getTermNo())
							.and(qclsTermFeeHst.loanRegId.eq(term.getLoanRegId())))
					.orderBy(qclsTermFeeHst.loanFeeCd.asc()).fetch();
			trDataList.add(term.getTermNo() + "");
			trDataList.add(KC.date.format(term.getPmtDueDate(), DateTimePatternConstant.DATE_LINE));
			trDataList.add(term.getSchdPrin() + "");
			trDataList.add(term.getSchdInt() + "");
			if (loanserFeeFlag) {
				trDataList.add(term.getSchdLoanServFee() + "");
			}
			if (termserFeeFlag) {
				trDataList.add(term.getSchdTermServFee() + "");
			}
			if (flexserFeeFlag) {
				trDataList.add(term.getSchdGuaranteeFee() + "");
			}
			// 自定义费项数据
			for (ClsTermFeeHst ctf : feeList) {
				trDataList.add(ctf.getSchdFeeAmt() + "");
			}
			// 小计
			trDataList.add(term.getSchdAmt() + "");
			list.add(trDataList);
		}

		return CalculateTheTotalData(list);
	}
	
	
	/**
	 * 拼接标题
	 * @param clsLoan
	 * @param ermList
	 * @return
	 */
	private List<String> getColumnNameListTermRepay2(ClsLoan clsLoan, List<ClsTerm> ermList) {
		List<String> columnNameList = new ArrayList<>();
		columnNameList.add("期数");
		columnNameList.add("到期还款日");
		columnNameList.add("剩余本金");
		columnNameList.add("当期本金");
		columnNameList.add("利息");
		if (BigDecimal.ZERO.compareTo(clsLoan.getLoanServFee()) != 0) {
			columnNameList.add("贷款服务费");
		}
		if (BigDecimal.ZERO.compareTo(clsLoan.getTermServFee()) != 0) {
			columnNameList.add("分期服务费");
		}
		if (BigDecimal.ZERO.compareTo(clsLoan.getGuaranteeFee()) != 0) {
			columnNameList.add("担保费");
		}
		if (ermList != null && ermList.size() > 0) {
			List<ClsTermFee> feeList = KD.jpaQueryFactory(em).select(qClsTermFee).from(qClsTermFee)
					.where(qClsTermFee.termNo.eq(ermList.get(0).getTermNo())
							.and(qClsTermFee.loanRegId.eq(ermList.get(0).getLoanRegId())))
					.orderBy(qClsTermFee.loanFeeCd.asc()).fetch();
			for (ClsTermFee ctf : feeList) {
				columnNameList.add(ctf.getLoanFeeName());
			}
		}
		columnNameList.add("小计");
		return columnNameList;
	}

	/**
	 * 拼接内容
	 * @param clsLoan
	 * @param ermList
	 * @return
	 */
	private List<List<String>> getColumnDataLsitTermRepay2(ClsLoan clsLoan, List<ClsTerm> ermList) {
		List<List<String>> list = new ArrayList<>();
		boolean loanserFeeFlag = false;
		boolean termserFeeFlag = false;
		boolean flexserFeeFlag = false;
		if (BigDecimal.ZERO.compareTo(clsLoan.getLoanServFee()) != 0) {
			loanserFeeFlag = true;
		}
		if (BigDecimal.ZERO.compareTo(clsLoan.getTermServFee()) != 0) {
			termserFeeFlag = true;
		}
		if (BigDecimal.ZERO.compareTo(clsLoan.getGuaranteeFee()) != 0) {
			flexserFeeFlag = true;
		}
		for (ClsTerm term : ermList) {
			List<String> trDataList = new ArrayList<>();
			List<ClsTermFee> feeList = KD.jpaQueryFactory(em).select(qClsTermFee).from(qClsTermFee)
					.where(qClsTermFee.termNo.eq(term.getTermNo()).and(qClsTermFee.loanRegId.eq(term.getLoanRegId())))
					.orderBy(qClsTermFee.loanFeeCd.asc()).fetch();
			trDataList.add(term.getTermNo() + "");
			trDataList.add(KC.date.format(term.getPmtDueDate(), DateTimePatternConstant.DATE_LINE));
			trDataList.add(term.getSchdPrin() + "");
			trDataList.add(term.getSchdInt() + "");
			if (loanserFeeFlag) {
				trDataList.add(term.getSchdLoanServFee() + "");
			}
			if (termserFeeFlag) {
				trDataList.add(term.getSchdTermServFee() + "");
			}
			if (flexserFeeFlag) {
				trDataList.add(term.getSchdGuaranteeFee() + "");
			}
			// 自定义费项数据
			for (ClsTermFee ctf : feeList) {
				trDataList.add(ctf.getSchdFeeAmt() + "");
			}
			// 小计
			trDataList.add(term.getSchdAmt() + "");
			list.add(trDataList);
		}
		return CalculateTheTotalData(list);
	}
	
	/**
	 * 计算合计
	 * 
	 * @param list
	 * @return
	 */
	private List<List<String>> CalculateTheTotalData(List<List<String>> list) {
		// 计算合计
		if (list.size() <= 1) {
			// 此判断针对只有1期还款计划信息展示不纳入合计的情况
		} else if (list.size() == 2 && "1".equals(list.get(1))) {
			// 此判断针对只有2期期供信息展示，且第二期还款计划信息期数为1期，不纳入合计的情况
		} else {
			List<String> totalList = new ArrayList<>();
			totalList.add("合计(不包括第0期)");
			totalList.add(""); // 还款日
			totalList.add(""); // 剩余本金不纳入合计
			if ("1".equals(list.get(1).get(0))) {
				for (int j = 3; j < list.get(1).size(); j++) {
					totalList.add(list.get(1).get(j));
				}
				for (int i = 2; i < list.size(); i++) {
					for (int j = 3; j < list.get(i).size(); j++) {
						totalList.set(j, new BigDecimal(totalList.get(j)).add(new BigDecimal(list.get(i).get(j))) + "");
					}
				}
			} else {
				for (int j = 3; j < list.get(0).size(); j++) {
					totalList.add(list.get(0).get(j));
				}
				for (int i = 1; i < list.size(); i++) {
					for (int j = 3; j < list.get(i).size(); j++) {
						totalList.set(j, new BigDecimal(totalList.get(j)).add(new BigDecimal(list.get(i).get(j))) + "");
					}
				}
			}
			list.add(totalList);
		}
		return list;
	}

	
}
