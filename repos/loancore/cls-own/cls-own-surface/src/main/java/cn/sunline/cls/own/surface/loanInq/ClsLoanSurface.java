package cn.sunline.cls.own.surface.loanInq;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.Tuple;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.base.facility.util.Calculator;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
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
import cn.sunline.cls.own.surface.api.loanInq.IClsLoanSurface;
import cn.sunline.cls.own.surface.api.loanInq.protocol.ClsLoanInqReq;
import cn.sunline.cls.own.surface.api.loanInq.protocol.ClsOrderReq;
import cn.sunline.cls.own.surface.api.loanInq.protocol.ClsTxnReq;
import cn.sunline.cls.own.surface.api.loanInq.protocol.item.ClsCurrentCupplyResp;
import cn.sunline.cls.own.surface.api.loanInq.protocol.item.ClsLoanDetailResp;
import cn.sunline.cls.own.surface.api.loanInq.protocol.item.ClsLoanInqResp;
import cn.sunline.cls.own.surface.api.loanInq.protocol.item.ClsLoanQueryContractResp;
import cn.sunline.cls.own.surface.api.loanInq.protocol.item.ClsTermRepayPlanResp;
import cn.sunline.cls.own.surface.api.loanInq.protocol.item.ClsTxnGlDetailResp;
import cn.sunline.cls.param.constants.BucketConstants;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.enums.DbCrInd;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.cls.param.service.ParameterFacility;
import cn.sunline.common.KC;
import cn.sunline.common.constant.DateTimePatternConstant;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.dbs.BaseQueryUtils;
import cn.sunline.dbs.PageInfo;
import cn.sunline.dbs.querydsl.QueryDslJpaBuilder;
import cn.sunline.dbs.querydsl.abs.IResultMapper;
import cn.sunline.yer.dictionary.enums.InstructionType;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;

/**
 * @author 侯华兵
 */
@Service
@Transactional
public class ClsLoanSurface implements IClsLoanSurface {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private SystemStatusService globalManagementService;

	@Autowired
	private ParameterFacility parameterFacility;
	@Autowired
	private UnifiedParameterFacility unifiedParameterFacility;

	@Value("#{env['productionEnv']?:true}")
	private boolean productionEnv;


	@PersistenceContext(unitName = "default")
	private EntityManager em;

	QClsLoan qClsLoan = QClsLoan.clsLoan;

	// QClsLoanReg
	QClsLoanReg qClsLoanReg = QClsLoanReg.clsLoanReg;
	// 期供信息
	QClsTerm qClsTerm = QClsTerm.clsTerm;
	// 账龄信息
	QClsLoanAgeHst qLoanAgeHst = QClsLoanAgeHst.clsLoanAgeHst;
	// 期供信息历史
	QClsTermHst qClsTermHst = QClsTermHst.clsTermHst;
	// 订单信息表
	QClsOrder qClsOrder = QClsOrder.clsOrder;
	// 交易总账流水
	QClsTxnGl qClsTxnGl = QClsTxnGl.clsTxnGl;
	// 交易流水
	QClsTxn qClsTxn = QClsTxn.clsTxn;
	// 合同信息
	QClsLoanAcct qClsContract = QClsLoanAcct.clsLoanAcct;
	// 贷款事件
	QClsLoanEvent qClsLoanEvent = QClsLoanEvent.clsLoanEvent;
	// 期供费用
	QClsTermFee qClsTermFee = QClsTermFee.clsTermFee;
	// 期供历史费用
	QClsTermFeeHst qclsTermFeeHst = QClsTermFeeHst.clsTermFeeHst;

	/**
	 * 加载借据信息数据
	 */
	@Override
	public PageInfo<ClsLoanInqResp> queryClsLoanInqList(ClsLoanInqReq queryParam, PageInfo<ClsLoanInqResp> pageInfo) {
		logger.debug("查询借据数据开始...");

		// 多表分页查询例子
		return QueryDslJpaBuilder.getBuilder(em).selectFrom(qClsLoan, qClsLoanReg)
				.where(getBooleanBuilder(queryParam)).order(qClsLoan.createdAt.desc())
				.fetchPage(pageInfo, new IResultMapper<Tuple, ClsLoanInqResp>() {
					@Override
					public ClsLoanInqResp mapper(Tuple resource) {
						ClsLoanInqResp resultClsLoanInqResp = new ClsLoanInqResp();
						resultClsLoanInqResp.setClsLoan(resource.get(qClsLoan));
						resultClsLoanInqResp.setClsLoanReg(resource.get(qClsLoanReg));
						Product product = unifiedParameterFacility.retrieveParameterObject(
								resultClsLoanInqResp.getClsLoan().getProductCd(), Product.class);
						if (product != null)
							resultClsLoanInqResp.setProductName(product.productName);
						return resultClsLoanInqResp;
					}
				});
	}

	/**
	 * 通过借据编号加载期供信息数据(还款计划展示)
	 */
	@Override
	public ClsTermRepayPlanResp queryClsTermListByBillNo(String billNo) {
		ClsTermRepayPlanResp ctr = new ClsTermRepayPlanResp();
		ClsLoan clsLoan = new JPAQueryFactory(em).select(qClsLoan).from(qClsLoan).where(qClsLoan.billNo.eq(billNo))
				.fetchOne();
		List<ClsTerm> ermList = new JPAQueryFactory(em).select(qClsTerm).from(qClsTerm).where(qClsTerm.billNo.eq(billNo))
				.orderBy(qClsTerm.termNo.asc()).fetch();
		ctr.setColumnNameList(this.getColumnNameListTermRepay2(clsLoan, ermList));
		ctr.setColumnDataList(this.getColumnDataLsitTermRepay2(clsLoan, ermList));
		return ctr;
	}

	/**
	 * 通过借据编号查询期供历史信息（历史还款计划）
	 */
	@Override
	public PageInfo<ClsLoanReg> queryClsLoanRegListByBillNo(String billNo, PageInfo<ClsLoanReg> pageInfo) {
		return QueryDslJpaBuilder.getBuilder(em).selectFrom(qClsLoanReg)
				.where(qClsLoanReg.isNotNull(), qClsLoanReg.billNo.eq(billNo)).order(qClsLoanReg.billNo.asc())
				.fetchPage(pageInfo);
	}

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
			List<ClsTermFeeHst> feeList = new JPAQueryFactory(em).select(qclsTermFeeHst).from(qclsTermFeeHst)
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
			List<ClsTermFeeHst> feeList = new JPAQueryFactory(em).select(qclsTermFeeHst).from(qclsTermFeeHst)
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

	/**
	 * 通过贷款请求编号查询还款计划历史记录1
	 */
	@Override
	public ClsTermRepayPlanResp queryClsTermHstListByLoanRegId(String loanRegId, String billNo) {
		ClsTermRepayPlanResp ctr = new ClsTermRepayPlanResp();
		ClsLoan clsLoan = new JPAQueryFactory(em).select(qClsLoan).from(qClsLoan).where(qClsLoan.billNo.eq(billNo))
				.fetchOne();
		List<ClsTermHst> ermList = new JPAQueryFactory(em).select(qClsTermHst).from(qClsTermHst)
				.where(qClsTermHst.loanRegId.eq(loanRegId)).orderBy(qClsTermHst.termNo.asc()).fetch();
		ctr.setColumnNameList(this.getColumnNameListTermRepay1(clsLoan, ermList));
		ctr.setColumnDataList(this.getColumnDataLsitTermRepay1(clsLoan, ermList));
		return ctr;
	}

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
			List<ClsTermFee> feeList = new JPAQueryFactory(em).select(qClsTermFee).from(qClsTermFee)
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
			List<ClsTermFee> feeList = new JPAQueryFactory(em).select(qClsTermFee).from(qClsTermFee)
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
	 * 通过贷款请求编号查询还款计划历史记录2
	 *
	 * @param loanRegId
	 * @param billNo
	 * @return
	 */
	@Override
	public ClsTermRepayPlanResp queryClsTermListByLoanRegId(String loanRegId, String billNo) {
		ClsTermRepayPlanResp ctr = new ClsTermRepayPlanResp();
		ClsLoan clsLoan = new JPAQueryFactory(em).select(qClsLoan).from(qClsLoan).where(qClsLoan.billNo.eq(billNo))
				.fetchOne();
		List<ClsTerm> ermList = new JPAQueryFactory(em).select(qClsTerm).from(qClsTerm)
				.where(qClsTerm.loanRegId.eq(loanRegId)).orderBy(qClsTerm.termNo.asc()).fetch();
		ctr.setColumnNameList(this.getColumnNameListTermRepay2(clsLoan, ermList));
		ctr.setColumnDataList(this.getColumnDataLsitTermRepay2(clsLoan, ermList));
		return ctr;
	}

	/**
	 * 通过借据编号查询贷款信息注册
	 *
	 * @param billNo
	 * @return
	 */
	@Override
	public List<ClsLoanReg> queryClsLoanRegListByBillNo(String billNo) {
		return new JPAQueryFactory(em).select(qClsLoanReg).from(qClsLoanReg).where(qClsLoanReg.billNo.eq(billNo)).fetch();
	}

	/**
	 * 通过借据编号查询订单信息表
	 *
	 * @param clsOrderReq
	 * @return
	 */
	@Override
	public PageInfo<ClsOrder> queryClsOrderListByBillNo(ClsOrderReq clsOrderReq, PageInfo<ClsOrder> pageInfo) {
		return QueryDslJpaBuilder.getBuilder(em).selectFrom(qClsOrder).where(getClsOrderBooleanBuilder(clsOrderReq))
				.order(qClsOrder.createdAt.desc()).fetchPage(pageInfo);
	}

	/**
	 * 通过订单id查询交易总账流水
	 *
	 * @param txnSeq
	 * @param pageInfo
	 * @return
	 */
	@Override
	public PageInfo<ClsTxnGlDetailResp> queryClsTxnGlListByTxnSeq(String txnSeq, PageInfo<ClsTxnGlDetailResp> pageInfo) {
		return QueryDslJpaBuilder.getBuilder(em).selectFrom(qClsTxnGl)
				.where(qClsTxnGl.isNotNull(), qClsTxnGl.txnSeq.eq(txnSeq))
				.order(qClsTxnGl.postDate.desc(), qClsTxnGl.id.asc())
				.fetchPage(pageInfo, new IResultMapper<ClsTxnGl, ClsTxnGlDetailResp>() {
					@Override
					public ClsTxnGlDetailResp mapper(ClsTxnGl resource) {
						ClsTxnGlDetailResp resp = new ClsTxnGlDetailResp();
						resp.setClsTxnGl(resource);
						// 翻译综合查询下交易流水中弹出框交易流水信息余额成分BnpType
						logger.debug("翻译综合查询下交易流水中弹出框交易流水信息余额成分BnpType,交易总账流水号{0}", resource.getId());
						Product product = parameterFacility.retrieveParameterObject(resource.getProductCd(),
								Product.class);
						Map<String, String> map1 = BucketConstants.bnpNameMap;
						Map<String, String> map2 = product.serviceFeeDeclare;
						if (map1.containsKey(resource.getBnpType())) {
							resp.setBnpName(map1.get(resource.getBnpType()));
						} else if (map2.containsKey(resource.getBnpType())) {
							resp.setBnpName(map2.get(resource.getBnpType()));
						}
						return resp;
					}
				});
	}

	/**
	 * 通过借据编号查询交易流水
	 *
	 * @param clsTxnReq
	 * @param pageInfo
	 * @return
	 */
	@Override
	public PageInfo<ClsTxn> queryClsTxnListByBillNo(ClsTxnReq clsTxnReq, PageInfo<ClsTxn> pageInfo) {
		return QueryDslJpaBuilder.getBuilder(em).selectFrom(qClsTxn).where(getClsTxnBooleanBuilder(clsTxnReq))
				.order(qClsTxn.txnTime.desc(), qClsTxn.txnSeq.desc()).fetchPage(pageInfo);
	}

	/**
	 * 通过合同编号查询合同信息
	 *
	 * @param contrNo
	 * @return
	 */
	@Override
	public ClsLoanQueryContractResp queryClsContractByContrNo(String contrNo) {
		ClsLoanQueryContractResp cqcr = new ClsLoanQueryContractResp();
		ClsLoanAcct cct = new JPAQueryFactory(em).select(qClsContract).from(qClsContract)
				.where(qClsContract.loanAcctNo.eq(contrNo)).fetchOne();
		cqcr.setClsContract(cct);
		cqcr.setProductGroupName(parameterFacility.getParamName(ProductGroup.class.getName(), cct.getProductGroupCd()));
//		cqcr.setProductName(parameterFacility.getParamName(Product.class.getName(), cct.getProductCd()));
		return cqcr;
	}



	@Override
	public ClsLoanDetailResp getClsLoanByBillNo(String billNo) {
		ClsLoanDetailResp cdr = new ClsLoanDetailResp();
		Date busDate = globalManagementService.getSystemStatus().getBizDate();
		ClsLoan clsLoan = new JPAQueryFactory(em).select(qClsLoan).from(qClsLoan).where(qClsLoan.billNo.eq(billNo))
				.fetchOne();

		cdr.setClsLoan(clsLoan);
		cdr.setIntRate(clsLoan.getIntRate().multiply(BigDecimal.valueOf(100)));
		cdr.setPenRate(clsLoan.getPenRate().multiply(BigDecimal.valueOf(100)));
		cdr.setPenUpRate(clsLoan.getPenUpRate().multiply(BigDecimal.valueOf(100)));

		if (clsLoan.getOverDueDate() != null) {
			cdr.setOverDueDays(KC.date.daysBetween(clsLoan.getOverDueDate(), busDate));
		} else {
			cdr.setOverDueDays(0);
		}
		cdr.setProductName(parameterFacility.getParamName(Product.class.getName(), clsLoan.getProductCd()));
		cdr.setProductGroupName(
				parameterFacility.getParamName(ProductGroup.class.getName(), clsLoan.getProductGroupCd()));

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

	/**
	 * 通过借据编码获取账龄历史信息
	 */
	@Override
	public PageInfo<ClsLoanAgeHst> getClsLoanAgeHstByBillNo(String billNo, PageInfo<ClsLoanAgeHst> pageInfo) {

		PageInfo<ClsLoanAgeHst> resultPageInfo = QueryDslJpaBuilder.getBuilder(em).selectFrom(qLoanAgeHst)
				.where(qLoanAgeHst.billNo.like(billNo)).fetchPage(pageInfo);

		return resultPageInfo;
	}

	/**
	 * 查询贷款事件列表
	 *
	 * @param billNo
	 * @param contrNo
	 * @param pageInfo
	 * @return
	 */
	@Override
	public PageInfo<ClsLoanEvent> queryClsLoanEventList(String billNo, String contrNo, String custId,
														PageInfo<ClsLoanEvent> pageInfo) {
		return QueryDslJpaBuilder.getBuilder(em).selectFrom(qClsLoanEvent)
				.where((qClsLoanEvent.loanAcctNo.eq(contrNo)).and(qClsLoanEvent.isNotNull())
						.and(qClsLoanEvent.billNo.eq(billNo)))
				.order(qClsLoanEvent.createdAt.asc()).fetchPage(pageInfo);
	}

	/**
	 * 通过借据编号查询当前期供信息
	 *
	 * @param billNo
	 * @return
	 */
	@Override
	public List<ClsCurrentCupplyResp> queryClsTermAndTermFeeByBillNo(String billNo) {
		ClsLoan clsLoan = new JPAQueryFactory(em).select(qClsLoan).from(qClsLoan).where(qClsLoan.billNo.eq(billNo))
				.fetchOne();
		List<ClsTerm> termList = new JPAQueryFactory(em).select(qClsTerm).from(qClsTerm).where(qClsTerm.billNo.eq(billNo))
				.orderBy(qClsTerm.termNo.asc()).fetch();
		Date busDate = globalManagementService.getSystemStatus().getBizDate();
		List<ClsCurrentCupplyResp> list = new LinkedList<>();
		for (ClsTerm term : termList) {
			List<ClsTermFee> feeList = new LinkedList<>();
			if (clsLoan.getTermFee().compareTo(BigDecimal.ZERO) > 0) {
				feeList = new JPAQueryFactory(em).select(qClsTermFee).from(qClsTermFee)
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

	/**
	 * 获取交易流水查询项选择
	 *
	 * @param clsTxnReq
	 * @return
	 */
	private BooleanBuilder getClsTxnBooleanBuilder(ClsTxnReq clsTxnReq) {
		BooleanBuilder bb = new BooleanBuilder();
		bb.and(qClsTxn.isNotNull()).and(qClsTxn.billNo.eq(clsTxnReq.getBillNo()));
		if (StringUtils.isNotBlank(clsTxnReq.getPostDate())) {
			String[] dates = clsTxnReq.getPostDate().split("~");
			String startStr = dates[0].trim();
			String endStr = dates[1].trim();
			Date startDate = KC.date.parse(startStr, "yyyy-MM-dd");
			Date endDate = KC.date.parse(endStr, "yyyy-MM-dd");
			bb.and(qClsTxn.postDate.between(startDate, endDate));
		}
//		if (StringUtils.isNotBlank(clsTxnReq.getTermNo())) {
//			bb.and(qClsTxn.termNo.eq(Integer.parseInt(clsTxnReq.getTermNo())));
//		}
		if (StringUtils.isNotBlank(clsTxnReq.getDbCrInd())) {
			bb.and(qClsTxn.dbCrInd.eq(DbCrInd.valueOf(clsTxnReq.getDbCrInd())));
		}
		if (StringUtils.isNotBlank(clsTxnReq.getTxnDate())) {
			String[] dates = clsTxnReq.getTxnDate().split("~");
			String startStr = dates[0].trim();
			String endStr = dates[1].trim();
			Date startDate = KC.date.parse(startStr, "yyyy-MM-dd");
			Date endDate = KC.date.parse(endStr, "yyyy-MM-dd");
			bb.and(qClsTxn.txnDate.between(startDate, endDate));
		}
		if (StringUtils.isNotBlank(clsTxnReq.getTxnCode())) {
			String[] code = clsTxnReq.getTxnCode().split(",");
			List<TxnCode> list = new ArrayList<>();
			for (String str : code) {
				list.add(TxnCode.valueOf(str));
			}
			bb.and(qClsTxn.txnCode.in(list));
		}
		return bb;
	}

	/**
	 * 获取订单流水查询项选择
	 *
	 * @param clsOrderReq
	 * @return
	 */
	private BooleanBuilder getClsOrderBooleanBuilder(ClsOrderReq clsOrderReq) {
		BooleanBuilder bb = new BooleanBuilder();
		bb.and(qClsOrder.isNotNull()).and(qClsOrder.billNo.eq(clsOrderReq.getBillNo()));
		if (StringUtils.isNotBlank(clsOrderReq.getDealTime())) {
			String[] dates = clsOrderReq.getDealTime().split("~");
			String startStr = dates[0].trim();
			String endStr = dates[1].trim();
			Date startDate = KC.date.parse(startStr, "yyyy-MM-dd");
			Date endDate = KC.date.parse(endStr, "yyyy-MM-dd");
			bb.and(qClsOrder.dealTime.between(startDate, endDate));
		}
		if (StringUtils.isNotBlank(clsOrderReq.getInstrType())) {
			bb.and(qClsOrder.instrType.eq(InstructionType.valueOf(clsOrderReq.getInstrType())));
		}
		if (StringUtils.isNotBlank(clsOrderReq.getOrderId())) {
			bb.and(qClsOrder.orderId.like(BaseQueryUtils.like(clsOrderReq.getOrderId())));
		}
		if (StringUtils.isNotBlank(clsOrderReq.getOrderStatus())) {
			bb.and(qClsOrder.orderStatus.eq(OrderStatus.valueOf(clsOrderReq.getOrderStatus())));
		}
		if (StringUtils.isNotBlank(clsOrderReq.getOrderType())) {
			bb.and(qClsOrder.orderType.eq(OrderType.valueOf(clsOrderReq.getOrderType())));
		}
		if (StringUtils.isNotBlank(clsOrderReq.getRespCode())) {
			bb.and(qClsOrder.respCode.like(BaseQueryUtils.like(clsOrderReq.getRespCode())));
		}
		return bb;
	}

	/**
	 * 获取借据信息查询项选择
	 *
	 * @param queryParam
	 * @return
	 */
	private BooleanBuilder getBooleanBuilder(ClsLoanInqReq queryParam) {
		BooleanBuilder bb = new BooleanBuilder();
		if (!productionEnv) {
			bb.and(qClsLoan.isNotNull().and(qClsLoan.loanRegId.eq(qClsLoanReg.loanRegId)));
			if (StringUtils.isNotBlank(queryParam.getContrNo())) {
				// bb.and(qClsLoan.loanAcctNo.like(BaseQueryUtils.like(queryParam.getContrNo())));
				bb.and(qClsLoan.loanAcctNo.eq(queryParam.getContrNo()));
			}
			if (StringUtils.isNotBlank(queryParam.getBillNo())) {
				// bb.and(qClsLoan.billNo.like(BaseQueryUtils.like(queryParam.getBillNo())));
				bb.and(qClsLoan.billNo.eq(queryParam.getBillNo()));
			}

		} else {
			boolean isNull = true;

			bb.and(qClsLoan.isNotNull().and(qClsLoan.loanRegId.eq(qClsLoanReg.loanRegId)));
			if (StringUtils.isNotBlank(queryParam.getContrNo())) {
				isNull = false;
				// bb.and(qClsLoan.loanAcctNo.like(BaseQueryUtils.like(queryParam.getContrNo())));
				bb.and(qClsLoan.loanAcctNo.eq(queryParam.getContrNo()));
			}
			if (StringUtils.isNotBlank(queryParam.getBillNo())) {
				isNull = false;
				// bb.and(qClsLoan.billNo.like(BaseQueryUtils.like(queryParam.getBillNo())));
				bb.and(qClsLoan.billNo.eq(queryParam.getBillNo()));
			}

		}

		return bb;
	}

}
