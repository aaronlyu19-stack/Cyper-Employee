package cn.sunline.cls.base.surface.impl.loanInq;

import java.net.URLDecoder;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.base.facility.attach.WithdrawItem;
import cn.sunline.cls.base.facility.constants.LoanEventConstants;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.loan.action.ActionHandler;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.query.ContrInquirer;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.facility.rpccall.PayManager;
import cn.sunline.cls.base.surface.loanInq.ClsLoanRegSurface;
import cn.sunline.cls.infrastructure.model.bo.BClsLoanReg;
import cn.sunline.cls.infrastructure.server.repos.RClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanReg;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.AuditResult;
import cn.sunline.cls.param.enums.Auditing;
import cn.sunline.cls.param.enums.LoanAction;
import cn.sunline.cls.param.enums.LoanRegStatus;
import cn.sunline.common.KC;
import cn.sunline.common.StringUtils;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;
import cn.sunline.web.core.query.JPAQueryFetchResponseBuilder;
import cn.sunline.yer.dictionary.api.pp.protocol.PayResp;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * <p>
 * CLS_LOAN_REG : 借据登记表 Surface 实现类
 * </p>
 * 
 * @version 1.0 2019-07-05 修改内容:初版
 */
@Service
public class ClsLoanRegSurfaceImpl implements ClsLoanRegSurface {

	Logger logger = LoggerFactory.getLogger(this.getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;
	@Value("#{env['tfdQueueAddr']}")
	private String tfdQueueAddr;
//	@Autowired
//	private CardInquirer cardInquirer;
	@Autowired
	private ParamManager paramService;
	@Autowired
	private OrderManager orderManager;
	@Value("#{env['batchrecommitId']}")
	private String batchrecommitId;
	@Autowired
	private ActionHandler actionHandler;
	@Value("#{env['tnpQueueAddr']}")
	private String tnpQueueAddr;
//	@Autowired
//	private RPCHandler rpcHandler;
	@Autowired
	private RClsLoanReg rClsLoanReg;
//	@Autowired
//	private LimitInquirer limitInquirer;
//	@Autowired
//	private LimitManager limitManager;
	@Autowired
	private SystemStatusService systemStatusService;
	@Autowired
	private ContrInquirer contrInquirer;
	@Autowired
	private LoanInquirer loanInquirer;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private PayManager payManager;

	/*
	 * (non-Javadoc)
	 * 
	 * @see cn.sunline.cls.base.controller.loanInq.surface.ClsLoanRegSurface#
	 * queryClsLoanRegList(cn.sunline.common.shared.query.FetchRequest)
	 */
	@Override
	public FetchResponse<?> queryClsLoanRegList(FetchRequest request) throws Exception {
		QClsLoanReg qClsLoanReg = QClsLoanReg.clsLoanReg;
		QClsLoanAcct qClsContract = QClsLoanAcct.clsLoanAcct;

		JPAQuery<ClsLoanAcct> query = new JPAQuery<ClsLoanAcct>(em);
		query.from(qClsContract);
		query.leftJoin(qClsLoanReg).on(qClsLoanReg.custId.eq(qClsContract.custId)).orderBy(qClsLoanReg.createdAt.desc());
		// 合同号
		if (KC.string.isNotEmpty(request.getParameter(ClsLoanAcct.P_LOAN_ACCT_NO))) {
			String contrNo = URLDecoder.decode(request.getParameter(ClsLoanAcct.P_LOAN_ACCT_NO), "UTF-8");
			query.where(qClsContract.loanAcctNo.eq(contrNo));
		}
		// 申请状态
		if (KC.string.isNotEmpty(request.getParameter(ClsLoanReg.P_LOAN_REG_STATUS))) {
			String loanRegStatus = URLDecoder.decode(request.getParameter(ClsLoanReg.P_LOAN_REG_STATUS), "UTF-8");
			LoanRegStatus S = LoanRegStatus.valueOf(loanRegStatus);
			query.where(qClsLoanReg.loanRegStatus.eq(S));
		}
		return new JPAQueryFetchResponseBuilder(request, query).addFieldMapping("productCd", qClsLoanReg.productCd)
				.addFieldMapping("contrNo", qClsContract.loanAcctNo)
				.addFieldMapping("loanPrin", qClsLoanReg.loanPrin)
				.addFieldMapping("loanRegId", qClsLoanReg.loanRegId)
				.addFieldMapping("loanRegStatus", qClsLoanReg.loanRegStatus).build();
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see cn.sunline.cls.base.controller.loanInq.surface.ClsLoanRegSurface#
	 * findAllClsLoanReg()
	 */
	@Override
	public List<BClsLoanReg> findAllClsLoanReg() throws Exception {
		return ClsLoanReg.convertToBOList(rClsLoanReg.findAll());
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see cn.sunline.cls.base.controller.loanInq.surface.ClsLoanRegSurface#
	 * findClsLoanRegByLoanRegId(String loanRegId)
	 */
	@Override
	public BClsLoanReg findClsLoanRegByLoanRegId(String loanRegId) throws Exception {
		ClsLoanReg clsLoanReg = rClsLoanReg.findByLoanRegId(loanRegId);
		return clsLoanReg == null ? null : clsLoanReg.toBO();
	}

	

	/*
	 * (non-Javadoc)
	 * 
	 * @see cn.sunline.cls.base.controller.loanInq.surface.ClsLoanRegSurface#
	 * queryClsLoanRegList(cn.sunline.common.shared.query.FetchRequest)
	 */
	@Override
	public FetchResponse<?> queryClsLoanRegCreditList(FetchRequest request) throws Exception {
		QClsLoanReg qClsLoanReg = QClsLoanReg.clsLoanReg;
		QClsLoanAcct qClsContract = QClsLoanAcct.clsLoanAcct;
		
		JPAQuery<ClsLoanReg> query = new JPAQuery<ClsLoanReg>(em);
		query.from(qClsLoanReg);
		query.leftJoin(qClsContract).on(qClsLoanReg.custId.eq(qClsContract.custId));
		query.where(qClsLoanReg.auditResult.eq(AuditResult.U)
				.and(qClsLoanReg.loanRegStatus.eq(LoanRegStatus.U).and(qClsLoanReg.loanAction.eq(LoanAction.A))));
		// 合同号
		if (KC.string.isNotEmpty(request.getParameter(ClsLoanReg.P_LOAN_ACCT_NO))) {
			String contrNo = URLDecoder.decode(request.getParameter(ClsLoanReg.P_LOAN_ACCT_NO), "UTF-8");
			query.where(qClsLoanReg.loanAcctNo.eq(contrNo));
		}
		return new JPAQueryFetchResponseBuilder(request, query).addFieldMapping("loanRegId", qClsLoanReg.loanRegId)
				.addFieldMapping("billNo", qClsLoanReg.billNo).addFieldMapping("contrNo", qClsLoanReg.loanAcctNo)
				.addFieldMapping("productCd", qClsLoanReg.productCd).addFieldMapping("loanPrin", qClsLoanReg.loanPrin)
				.addFieldMapping("attachInfo", qClsLoanReg.attachInfo)
				.addFieldMapping("auditResult", qClsLoanReg.auditResult).build();
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see cn.sunline.cls.base.controller.loanInq.surface.ClsLoanRegSurface#
	 * queryClsLoanRegList(cn.sunline.common.shared.query.FetchRequest)
	 */
	@Override
	public FetchResponse<?> queryClsLoanRegCreditHisList(FetchRequest request) throws Exception {
		QClsLoanReg qClsLoanReg = QClsLoanReg.clsLoanReg;
		QClsLoanAcct qClsContract = QClsLoanAcct.clsLoanAcct;

		JPAQuery<ClsLoanReg> query = new JPAQuery<ClsLoanReg>(em);
		query.from(qClsLoanReg);
		query.leftJoin(qClsContract).on(qClsLoanReg.custId.eq(qClsContract.custId));
		query.where(qClsLoanReg.auditResult.in(AuditResult.F, AuditResult.S));
		query.where(qClsLoanReg.loanAction.eq(LoanAction.A));
		// 合同号
		if (KC.string.isNotEmpty(request.getParameter(ClsLoanReg.P_LOAN_ACCT_NO))) {
			String contrNo = URLDecoder.decode(request.getParameter(ClsLoanReg.P_LOAN_ACCT_NO), "UTF-8");
			query.where(qClsLoanReg.loanAcctNo.eq(contrNo));
		}
		// 审核人
		if (KC.string.isNotEmpty(request.getParameter(ClsLoanReg.P_AUDIT_USER_NAME))) {
			String auditUserName = URLDecoder.decode(request.getParameter(ClsLoanReg.P_AUDIT_USER_NAME), "UTF-8");
			query.where(qClsLoanReg.auditUserName.like("%" + auditUserName + "%"));
		}
		// 审核状态
		if (KC.string.isNotEmpty(request.getParameter(ClsLoanReg.P_AUDIT_RESULT))) {
			String auditResult = URLDecoder.decode(request.getParameter(ClsLoanReg.P_AUDIT_RESULT), "UTF-8");
			query.where(qClsLoanReg.auditResult.eq(AuditResult.valueOf(auditResult)));
		}
		return new JPAQueryFetchResponseBuilder(request, query)
				.addFieldMapping("contrNo", qClsLoanReg.loanAcctNo)
				.addFieldMapping("billNo", qClsLoanReg.billNo)
				.addFieldMapping("productCd", qClsLoanReg.productCd)
				.addFieldMapping("loanPrin", qClsLoanReg.loanPrin)
				.addFieldMapping("attachInfo", qClsLoanReg.attachInfo)
				.addFieldMapping("auditUserName", qClsLoanReg.auditUserName)
				.addFieldMapping("auditTime", qClsLoanReg.auditTime)
				.addFieldMapping("auditResult", qClsLoanReg.auditResult)
				.addFieldMapping("auditMemo", qClsLoanReg.auditMemo).build();
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see cn.sunline.cls.base.controller.loanInq.surface.ClsLoanRegSurface#
	 * queryClsLoanRegList(cn.sunline.common.shared.query.FetchRequest)
	 */
//	@Override
//	public LetterAuditResp queryCheckPaymentButtonPage(String billNo, String loanRegId) throws Exception {
//		QClsLoan qClsLoan = QClsLoan.clsLoan;
//		ClsLoanReg clsLoanReg = rClsLoanReg.findByLoanRegId(loanRegId);
//		ClsCustInfo clsCustInfo = rClsCustInfo.findByCustId(clsLoanReg.getCustId());
////		ClsLimit clsLimit = limitInquirer.findLimit(clsLoanReg.getCustId(), LimitLevel.C, clsLoanReg.getLoanAcctNo());
////		BigDecimal otb = limitManager.getOtb(clsLimit.getLmtLv(), clsLimit.getCustId(), clsLimit.getBizKey(),
////				systemStatusService.getSystemStatus().getBizDate());
//		// 结清笔数计算
//		int squareCount = 0;
//		int unSquareCount = 0;
//		// 根据合同ID查询所有的ClsLoan
//		Iterable<ClsLoan> loans = rClsLoan.findAll(qClsLoan.contrNo.eq(clsLoanReg.getLoanAcctNo()));
//		if (null != loans) {
//			for (ClsLoan loan : loans) {
//				if (null == loan.getPaidOutDate()) {
//					// 未结清的笔数 CLS_LOAN.PAID_OUT_DATE为空=未结清的笔数
//					unSquareCount++;
//				} else {
//					// 已结清的笔数 CLS_LOAN.PAID_OUT_DATE不为空=结清的笔数
//					squareCount++;
//				}
//			}
//		}
//		LetterAuditResp letterAuditResp = new LetterAuditResp();
//		letterAuditResp.setClsLoanReg(clsLoanReg);
//		letterAuditResp.setClsCustInfo(clsCustInfo);
////		letterAuditResp.setClsLimit(clsLimit);
////		letterAuditResp.setOtb(otb);
//		letterAuditResp.setSquareCount(squareCount);
//		letterAuditResp.setUnSquareCount(unSquareCount);
//		return letterAuditResp;
//	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see cn.sunline.cls.base.controller.loanInq.surface.ClsLoanRegSurface#
	 * savePaymentButtonPage(cn.sunline.common.shared.query.FetchRequest)
	 */
	@Override
	@Transactional
	public void savePaymentButtonPage(String loanRegId, String auditResult, String auditMemo) {
		logger.debug("用信审核结果执行");
		// 查询loanReg
		ClsLoanReg loanReg = rClsLoanReg.findByLoanRegId(loanRegId);
		loanReg.setAuditUserId(KC.threadLocal.getUserId());
		loanReg.setAuditUserName(KC.threadLocal.getUserName());
		loanReg.setAuditTime(systemStatusService.getSystemStatus().getBizDateTime());
		loanReg.setAuditResult(Auditing.valueOf(auditResult).getAuditResult());
		loanReg.setAuditMemo(auditMemo);
		if (loanReg.getAuditResult() == AuditResult.S) {
			// 审核通过
			LoanInfo info = new LoanInfo();
			info.setProcessDate(systemStatusService.getSystemStatus().getBizDate());
			info.setProcessDate(systemStatusService.getSystemStatus().getBizDateTime());
			info.setContr(contrInquirer.findContrByContrNo(loanReg.getLoanAcctNo()));
			info.setLoanDef(loanInquirer.findLoanDef(loanReg.getLoanRegId()));
			info.setLoanFeeDefList(loanInquirer.findLoanFeeDefList(loanReg.getLoanRegId()));
			info.setLoanReg(loanReg);
			Product product = paramService.loadProduct(loanReg.getProductCd(), info);
			paramService.loadProductSub(loanReg.getProductSubCd(), info);
			info.setAttachInfo(KC.json.reSerializerNoType(loanReg.getAttachInfo(), WithdrawItem.class));
			switch (product.withdrawMode) {
			case L:
				ClsOrder order = this.saveOrder(info);
				PayResp payResp = this.processPay(info);

				if (payResp != null && RespCode.isFailure(payResp.getRespCode())) {
					order.setRespCode(payResp.getRespCode());
					order.setRespMemo(payResp.getRespDesc());
					order.setExRespCode(payResp.getExRespCode());
					order.setExRespMemo(payResp.getExRespDesc());
					order.setOrderStatus(OrderStatus.F);

					loanReg.setLoanRegStatus(LoanRegStatus.F);
				} else {
					loanReg.setLoanRegStatus(LoanRegStatus.P);
				}
				break;
			case M:
				// 建借据
				// loanActionHandler.processAction(info, false);
				actionHandler.excute(info);
				// 更新借据号
				loanManager.fixBillNo(info);
				break;
			default:
				RespCode.E_003.exception("放款模式不存在: " + product.withdrawMode);
			}
			loanManager.saveLoanEvent(loanReg, LoanEventConstants.AUDIT,
					systemStatusService.getSystemStatus().getBizDateTime(),
					"用信审核通过, 审核人[" + loanReg.getAuditUserName() + "]");
		} else {
			loanReg.setLoanRegStatus(LoanRegStatus.V);
			loanReg.setAuditResult(AuditResult.F);
			loanManager.saveLoanEvent(loanReg, LoanEventConstants.AUDIT,
					systemStatusService.getSystemStatus().getBizDateTime(),
					"用信审核拒绝, 审核人[" + loanReg.getAuditUserName() + "]");
		}
	}

	private ClsOrder saveOrder(LoanInfo info) {
		ClsLoanReg loanReg = info.getLoanReg();
		WithdrawItem attach = KC.json.reSerializerNoType(loanReg.getAttachInfo(), WithdrawItem.class);
//		ClsCustCard card = cardInquirer.findDefaultWdCard(info.getProduct(), info.getContr().getCustId(),
//				info.getContr().getContrNo());
		// 创建支付订单
		ClsOrder order = orderManager.saveOrder(info.getContr(), info.getLoan(), OrderType.WITHDRAW,
				loanReg.getLendingAmt(), Indicator.Y, attach.getTerminalType(), "-1L", attach.getExSystem(),
				attach.getExMerTxnSeq(), info.getProcessDate());
		order.setOrderStatus(OrderStatus.J);
		order.setSendTime(info.getProcessDate());
		info.setOrder(order);
		loanReg.setOrderId(order.getOrderId());
		return order;
	}

	private PayResp processPay(LoanInfo info) {
		PayResp payResp = null;
		try {
			payResp = payManager.payOrder(info.getOrder());
		} catch (Exception e) {
			payResp = payManager.batchPayException(e);
			payManager.payRespSyn(payResp, info.getOrder());
		}
		return payResp;
	}
	/*
	 * (non-Javadoc)
	 * 
	 * @see cn.sunline.cls.base.controller.loanInq.surface.ClsLoanRegSurface#
	 * queryAuditHistoryByContrNo(cn.sunline.common.shared.query.FetchRequest)
	 */
	@Override
    public FetchResponse<?> queryAuditHistoryByContrNo(String contrNo, FetchRequest request) throws Exception {
		if (StringUtils.isBlank(contrNo)) {
			throw new ProcessException("", "合同编号不能为空");
		}
		QClsLoanReg qClsLoanReg = QClsLoanReg.clsLoanReg;
		JPAQuery<ClsLoanReg> query = new JPAQueryFactory(em).select(qClsLoanReg).from(qClsLoanReg);
		query.where(qClsLoanReg.loanAcctNo.eq(contrNo));
		return new JPAQueryFetchResponseBuilder(request, query).addFieldMapping(qClsLoanReg).build();
    }
}
