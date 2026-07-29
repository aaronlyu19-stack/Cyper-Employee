package cn.sunline.cls.own.surface.loanManage;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.Tuple;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.base.facility.attach.WriteOffItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.loan.action.ActionHandler;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.posting.AcctingManager;
import cn.sunline.cls.base.facility.query.ContrInquirer;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.infrastructure.server.repos.RClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanFeeDef;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermFee;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.QClsTerm;
import cn.sunline.cls.own.surface.api.loanManage.IWriteOffSurface;
import cn.sunline.cls.own.surface.api.loanManage.protocol.WriteOffReq;
import cn.sunline.cls.own.surface.api.loanManage.protocol.WriteOffResp;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.enums.BalSheet;
import cn.sunline.cls.param.enums.LoanAction;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.dbs.BaseQueryUtils;
import cn.sunline.dbs.PageInfo;
import cn.sunline.dbs.querydsl.QueryDslJpaBuilder;
import cn.sunline.dbs.querydsl.abs.IResultMapper;

@Transactional
@Service
public class WriteOffSuface implements IWriteOffSurface {

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Autowired
	private SystemStatusService globalManagementService;

	@Autowired
	private ActionHandler actionHandler;

	@Autowired
	private LoanManager loanManager;

	@Autowired
	private RClsLoanReg rClsLoanReg;

	@Autowired
	private OrderManager orderManager;

	@Autowired
	private AcctingManager acctingManager;

	@Autowired
	private LoanInquirer loanInquirer;

	@Autowired
	private ContrInquirer contrInquiere;

	@Autowired
	private UnifiedParameterFacility parameterFacility;

	@Autowired
	private ParamManager paramManager;

	private static final String WRITE_OFF_REASON = "WriteOff";

	QClsLoanAcct qClsContract = QClsLoanAcct.clsLoanAcct;
	QClsLoan qClsLoan = QClsLoan.clsLoan;
	QClsTerm qClsTerm = QClsTerm.clsTerm;

	@Override
	public PageInfo<WriteOffResp> findLoanMessage(WriteOffReq param, PageInfo<WriteOffResp> pageInfo) {

		return QueryDslJpaBuilder.getBuilder(em).selectFrom(qClsLoan, qClsContract).where(getBooleanBuilder(param))
				.fetchPage(pageInfo, new IResultMapper<Tuple, WriteOffResp>() {
					@Override
					public WriteOffResp mapper(Tuple resource) {
						WriteOffResp resultFiveTierResp = new WriteOffResp();
						resultFiveTierResp.setClsLoan(resource.get(qClsLoan));
						if (resultFiveTierResp.getClsLoan().getOverDueDate() != null) {
							resultFiveTierResp.setOverDueDays(
									String.valueOf(KC.date.daysBetween(resultFiveTierResp.getClsLoan().getOverDueDate(),
											globalManagementService.getSystemStatus().getBizDate())));
						}
						return resultFiveTierResp;
					}
				});
	}

	private BooleanBuilder getBooleanBuilder(WriteOffReq queryParam) {
		BooleanBuilder bb = new BooleanBuilder();
		bb.and(qClsLoan.isNotNull().and(qClsLoan.custId.eq(qClsContract.custId)));
		if (StringUtils.isNotBlank(queryParam.getContrNo())) {
			bb.and(qClsLoan.loanAcctNo.like(BaseQueryUtils.like(queryParam.getContrNo())));
		}
		if (StringUtils.isNotBlank(queryParam.getqBillNo())) {
			bb.and(qClsLoan.billNo.like(BaseQueryUtils.like(queryParam.getqBillNo())));
		}
		bb.and(qClsLoan.loanStatus.in(LoanStatus.O).or(qClsLoan.loanStatus.in(LoanStatus.N))
				.or(qClsLoan.loanStatus.in(LoanStatus.T)));
		return bb;
	}

	/**
	 * 获取调整页面数据
	 */
	@Override
	public WriteOffResp getWriteTier(String billNo) {

		Tuple tuple = new JPAQueryFactory(em).select(qClsLoan, qClsContract).from(qClsLoan, qClsContract)
				.where(qClsLoan.isNotNull(), qClsLoan.custId.eq(qClsContract.custId), qClsLoan.billNo.eq(billNo))
				.fetchOne();
		WriteOffResp resultFiveTierResp = new WriteOffResp();
		resultFiveTierResp.setClsLoan(tuple.get(qClsLoan));
		return resultFiveTierResp;
	}

	/**
	 * 执行核销操作
	 *
	 * @param billNo
	 */
	@Override
	public void writeOffProc(String billNo) {
		orderManager.checkJourneyOrder(billNo);
		loanManager.checkJourneyLoanReg(billNo);

		// 构建LoanInfo
		LoanInfo info = this.buildLoanInfo(billNo);
		ClsLoan loan = info.getLoan();
		int overDueDays = KC.date.daysBetween(loan.getOverDueDate(), info.getProcessDate());
		WriteOffItem attachInfo = new WriteOffItem();
		attachInfo.setOverDueDays(overDueDays);
		info.setAttachInfo(attachInfo);

		// 借据登记信息
		writeMessage(info, loan, attachInfo);
		// 核销
		actionHandler.excute(info);
	}

	/**
	 * 构建loanInfo
	 *
	 * @param billNo
	 * @return
	 */
	private LoanInfo buildLoanInfo(String billNo) {
		LoanInfo info = new LoanInfo();
		info.setProcessDate(globalManagementService.getSystemStatus().getBizDate());
		// 查找ClsLoan
		ClsLoan loan = loanInquirer.findLoanByBillNo(billNo);
		info.setLoan(loan);

		// 查找List<ClsLoanFeeDef>
		List<ClsLoanFeeDef> loanFeeDef = loanInquirer.findLoanFeeDefList(billNo);
		info.setLoanFeeDefList(loanFeeDef);

		// 查找ClsContract
		ClsLoanAcct contract = contrInquiere.findContrByContrNo(loan.getLoanAcctNo());
		info.setContr(contract);

		// 查找List<ClsTerm>
		List<ClsTerm> clsTerms = loanInquirer.findTermByBillNo(billNo);

		Map<Integer, BalSheet> balSheetMap = Maps.newHashMap();
		List<ClsTerm> termList = Lists.newArrayList();
		List<ClsTerm> paidOutTermList = new ArrayList<ClsTerm>();
		Map<Integer, ClsTerm> termMap = Maps.newLinkedHashMap();
		int currTerm = info.getLoan().getTermNo();

		for (ClsTerm term : clsTerms) {
			balSheetMap.put(term.getTermNo(), acctingManager.getBalSheet(term, info.getProcessDate(), info.isBatch()));

			termMap.put(term.getTermNo(), term);
			if (term.getTermNo() < currTerm) {
				termList.add(term);
			}

			if (term.getTermType().isXfrOut()) {
				info.setXfrOutTerm(term);
				continue;
			}

			if (term.getTermStatus().isEnd()) {
				paidOutTermList.add(term);
			}
		}

		termList.remove(info.getXfrOutTerm());
		termList.removeAll(paidOutTermList);

		if (termMap.get(currTerm).getTermStatus().isOverDue()) {
			// loan到期后，currTerm也需要计息等处理
			termList.add(termMap.get(currTerm));
		}

		info.setTermList(termList);
		info.setTermMap(termMap);
		info.setCurrTerm(termMap.get(currTerm));
		info.setBalSheetMap(balSheetMap);

		// 加载完整的termFeeMap
		Map<String, ClsTermFee> termFeeMap = loanInquirer.findTermFeeByBillNo(loan.getBillNo());
		info.setTermFeeMap(termFeeMap);

		// 查找Product
		Product product = parameterFacility.retrieveParameterObject(loan.getProductCd(), Product.class);
		info.setProduct(product);

		// 查找ProductSub
		ProductSub productSub = paramManager.loadProductSub(loan.getProductSubCd(), info);
		info.setProductSub(productSub);
		return info;
	}

	/**
	 * 生成并保存LoanReg信息
	 *
	 * @param info
	 * @param loan
	 * @param attachInfo
	 */
	private void writeMessage(LoanInfo info, ClsLoan loan, WriteOffItem attachInfo) {
		ClsLoanReg loanReg = loanManager.newLoanReg(info.getContr(), loan.getBillNo(), loan.getLoanPrin(),
				loan.getExBizOrderId(), loan.getRepayMethod(), LoanAction.W, BigDecimal.ZERO, null, null, null,
				Indicator.N, attachInfo, info);
		loanReg.setOptReason(WRITE_OFF_REASON);
		loanReg.setOptTime(info.getProcessTime());
		rClsLoanReg.save(loanReg);
	}

}
