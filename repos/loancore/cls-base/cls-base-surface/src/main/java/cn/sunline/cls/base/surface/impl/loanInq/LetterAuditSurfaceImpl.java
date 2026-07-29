///**
// * Project Name:cls-surface <br/>
// * File Name:LetterAuditSurface.java <br/>
// * Package Name:cn.sunline.cls.own.surface.limit <br/>
// * Date:2017年2月16日下午6:28:29 <br/>
// * Copyright (c) 2017, Sunline All Rights Reserved.
// */
//package cn.sunline.cls.base.surface.impl.loanInq;
//
//import java.util.Date;
//import java.util.HashMap;
//import java.util.Map;
//import java.util.Map.Entry;
//
//import javax.persistence.EntityManager;
//import javax.persistence.PersistenceContext;
//
//import org.apache.commons.lang3.StringUtils;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import com.querydsl.core.Tuple;
//import com.querydsl.jpa.impl.JPAQuery;
//import com.querydsl.jpa.impl.JPAQueryFactory;
//
//import cn.sunline.cls.base.facility.attach.WithdrawItem;
//import cn.sunline.cls.base.facility.constants.LoanEventConstants;
//import cn.sunline.cls.base.facility.context.LoanInfo;
//import cn.sunline.cls.base.facility.loan.LoanManager;
//import cn.sunline.cls.base.facility.loan.action.ActionHandler;
//import cn.sunline.cls.base.facility.manager.OrderManager;
//import cn.sunline.cls.base.facility.query.ContrInquirer;
//import cn.sunline.cls.base.facility.query.LoanInquirer;
//import cn.sunline.cls.base.facility.rpccall.ParamManager;
//import cn.sunline.cls.base.facility.rpccall.PayManager;
//import cn.sunline.cls.base.surface.loanInq.ILetterAuditSurface;
//import cn.sunline.cls.infrastructure.server.repos.RClsCustInfo;
//import cn.sunline.cls.infrastructure.server.repos.RClsLoan;
//import cn.sunline.cls.infrastructure.server.repos.RClsLoanReg;
//import cn.sunline.cls.infrastructure.shared.model.ClsCustInfo;
//import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
//import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
//import cn.sunline.cls.infrastructure.shared.model.QClsCustInfo;
//import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
//import cn.sunline.cls.infrastructure.shared.model.QClsLoanReg;
//import cn.sunline.cls.param.def.Product;
//import cn.sunline.cls.param.def.ProductSub;
//import cn.sunline.cls.param.enums.AuditResult;
//import cn.sunline.cls.param.enums.Auditing;
//import cn.sunline.cls.param.enums.LoanAction;
//import cn.sunline.cls.param.enums.LoanRegStatus;
//import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
//import cn.sunline.common.KC;
//import cn.sunline.common.enums.Indicator;
//import cn.sunline.common.exception.ProcessException;
//import cn.sunline.common.service.SystemStatusService;
//import cn.sunline.common.shared.query.FetchRequest;
//import cn.sunline.common.shared.query.FetchResponse;
//import cn.sunline.dbs.BaseQueryUtils;
//import cn.sunline.web.core.query.JPAQueryFetchResponseBuilder;
//import cn.sunline.yer.dictionary.api.pp.protocol.PayResp;
//import cn.sunline.yer.dictionary.enums.OrderStatus;
//import cn.sunline.yer.dictionary.enums.OrderType;
//import cn.sunline.yer.dictionary.enums.RespCode;
//
///**
// * <p>
// * 用信审核接口实现
// * </p>
// * @version 1.0 2017年2月16日 Zcoup 修改内容:初版
// */
//@Service
//public class LetterAuditSurfaceImpl implements ILetterAuditSurface {
//	private Logger logger = LoggerFactory.getLogger(getClass());
//
//	@Autowired
//	private UnifiedParameterFacility unifiedParameterFacility;
//	
//	@Autowired
//	 private SystemStatusService globalManagementService;
////	@Autowired
////	private LoanActionHandler loanActionHandler;
////	@Autowired
////	private LimitInquirer limitInquirer;
//	@Autowired
//	private ContrInquirer contrInquirer;
//	@Autowired
//	private ActionHandler actionHandler;
//	//	@Autowired
////	private BuildHandler buildHandler;
//
//	@Autowired
//	private OrderManager orderManager;
//	@Autowired
//	private ParamManager paramService;
//	@Autowired
//	private LoanInquirer loanInquirer;
//	@Autowired
//	private LoanManager loanManager;
//	@Autowired
//	private RClsLoanReg rClsLoanReg;
//	@Autowired
//	private PayManager payManager;
//	@Autowired
//	private RClsLoan rClsLoan;
//
//	@PersistenceContext(unitName = "default")
//	private EntityManager em;
//
//	QClsLoanReg qClsLoanReg = QClsLoanReg.clsLoanReg;
//	QClsLoan qClsLoan = QClsLoan.clsLoan;
//
////	@Override
////	public PageInfo<LetterAuditResp> queryLetterAuditPaging(LetterAuditReq param, PageInfo<LetterAuditResp> pageInfo) {
////		logger.debug("加载用信审核列表数据正式执行。。。。。。");
////
////		// 查询表达式构建
////		BooleanBuilder bb = new BooleanBuilder();
////		bb.and(qClsLoanReg.custId.eq(qClsCustInfo.custId)).and(qClsLoanReg.loanAction.eq(LoanAction.A));
////		// 排序标准
////		OrderSpecifier<Date> order = null;
////		if (!param.getIsHistory()) {
////			// 审核
////			bb.and(qClsLoanReg.auditResult.eq(AuditResult.U)).and(qClsLoanReg.loanRegStatus.eq(LoanRegStatus.U));
////			order = qClsLoanReg.applyTime.asc();
////		} else {
////			// 审核历史
////			bb.and(qClsLoanReg.auditResult.in(AuditResult.F, AuditResult.S));
////			order = qClsLoanReg.auditTime.desc();
////		}
////		// 其他参数拼接
////		if (StringUtils.isNotBlank(param.getContrNo()))
////			bb.and(qClsLoanReg.loanAcctNo.like(BaseQueryUtils.like(param.getContrNo().trim())));
////		if (StringUtils.isNotBlank(param.getCustName()))
////			bb.and(qClsCustInfo.custName.likeIgnoreCase(BaseQueryUtils.like(param.getCustName().trim())));
////		if (StringUtils.isNotBlank(param.getCertNo()))
////			bb.and(qClsCustInfo.certNo.like(BaseQueryUtils.like(param.getCertNo().trim())));
////		if (StringUtils.isNotBlank(param.getSetupDate())) {
////			// 日期范围处理
////			Calendar calendar = Calendar.getInstance();
////			String[] dates = param.getSetupDate().trim().split("~");
////			String startStr = dates[0].trim();
////			String endStrZero = dates[1].trim();
////			Date startDate = KC.date.parse(startStr, KC.datetimePattern.DATE_LINE);
////			calendar.setTime(KC.date.parse(endStrZero, KC.datetimePattern.DATE_LINE));
////			calendar.add(Calendar.DATE, 1);
////			Date endDate = calendar.getTime();
////			if (endDate.after(startDate)) {
////				bb.and(qClsLoanReg.setupDate.goe(startDate).and(qClsLoanReg.setupDate.lt(endDate)));
////			} else {
////				throw new ProcessException("起始日期不能大于结束日期！");
////			}
////		}
////		if (StringUtils.isNotBlank(param.getAuditUserName()))
////			bb.and(qClsLoanReg.auditUserName.likeIgnoreCase(BaseQueryUtils.like(param.getAuditUserName().trim())));
////		if (StringUtils.isNotBlank(param.getAuditResult()))
////			bb.and(qClsLoanReg.auditResult.eq(AuditResult.valueOf(param.getAuditResult())));
////
////		// 查询
////		PageInfo<LetterAuditResp> resultPageInfo =
////				QueryDslJpaBuilder.getBuilder(em).selectFrom(qClsCustInfo, qClsLoanReg).where(bb).order(order)
////						.fetchPage(pageInfo, new IResultMapper<Tuple, LetterAuditResp>() {
////
////							@Override
////							public LetterAuditResp mapper(Tuple resource) {
////								LetterAuditResp lar = new LetterAuditResp();
////								lar.setClsCustInfo(resource.get(qClsCustInfo));
////								lar.setClsLoanReg(resource.get(qClsLoanReg));
////								return lar;
////							}
////						});
////		return resultPageInfo;
////	}
//
////	@Override
////	public LetterAuditResp queryApplyInfoByLoanRegId(String loanRegId) {
////		logger.debug("申请信息获取正式执行。。。。。。查询参数loanRegId=" + loanRegId);
////		// 查询 ClsLoanReg表
////		ClsLoanReg clsLoanReg = rClsLoanReg.findOne(qClsLoanReg.loanRegId.eq(loanRegId)).orElse(null);
////		if (null == clsLoanReg) {
////			logger.debug("贷款注册信息查询失败，查询参数loanRegId={}", loanRegId);
////			throw new ProcessException("贷款注册信息查询失败，查询参数loanRegId=" + loanRegId);
////		}
////		// 查询客户信息表
////		ClsCustInfo clsCustInfo = rClsCustInfo.findOne(qClsCustInfo.custId.eq(clsLoanReg.getCustId())).orElse(null);
////		if (null == clsCustInfo) {
////			logger.debug("客户信息查询失败，查询参数custId={}", clsLoanReg.getCustId());
////			throw new ProcessException("客户信息查询失败，查询参数custId=" + clsLoanReg.getCustId());
////		}
////		// 查询 ClsLimit表
//////		ClsLimit clsLimit = limitInquirer.findLimit(clsLoanReg.getCustId(), LimitLevel.C, clsLoanReg.getContrNo());
//////		if (null == clsLimit) {
//////			logger.debug("贷款注册信息查询失败，查询参数custId={}，lmtLv={}，bizKey={}", clsLoanReg.getCustId(), LimitLevel.C.toString(), clsLoanReg.getContrNo());
//////			throw new ProcessException("额度信息查询失败，查询参数custId=" + clsLoanReg.getCustId() + "，lmtLv=" + LimitLevel.C.toString() + "，bizKey=" + clsLoanReg.getContrNo());
//////		}
////		BigDecimal otb = BigDecimal.ZERO;//limitManager.getOtb(clsLimit.getLmtLv(), clsLimit.getCustId(), clsLimit.getBizKey(), globalManagementService.getSystemStatus().getBizDate());
////		// 结清笔数计算
////		int squareCount = 0;
////		int unSquareCount = 0;
////		// 根据合同ID查询所有的ClsLoan
////		Iterable<ClsLoan> loans = rClsLoan.findAll(qClsLoan.loanAcctNo.eq(clsLoanReg.getContrNo()));
////		if (null != loans) {
////			for (ClsLoan loan : loans) {
////				if (null == loan.getPaidOutDate()) {
////					// 未结清的笔数 CLS_LOAN.PAID_OUT_DATE为空=未结清的笔数
////					unSquareCount++;
////				} else {
////					// 已结清的笔数 CLS_LOAN.PAID_OUT_DATE不为空=结清的笔数
////					squareCount++;
////				}
////			}
////		}
////
////		LetterAuditResp letterAuditResp = new LetterAuditResp();
////		letterAuditResp.setClsLoanReg(clsLoanReg);
////		letterAuditResp.setClsCustInfo(clsCustInfo);
//////		letterAuditResp.setClsLimit(clsLimit);
////		letterAuditResp.setOtb(otb);
////		letterAuditResp.setSquareCount(squareCount);
////		letterAuditResp.setUnSquareCount(unSquareCount);
////
////		return letterAuditResp;
////	}
//
//	@Override
//	@Transactional
//	public void editAudit(String loanRegId, String auditing, String auditMemo) {
//		logger.debug("用信审核结果执行");
//		try {
//			// 查询loanReg
//			ClsLoanReg loanReg = em.find(ClsLoanReg.class, Long.valueOf(loanRegId));
//
//			loanReg.setAuditUserId(KC.threadLocal.getUserId());
//			loanReg.setAuditUserName(KC.threadLocal.getUserName());
//			loanReg.setAuditTime(globalManagementService.getSystemStatus().getBizDateTime());
//			loanReg.setAuditResult(Auditing.valueOf(auditing).getAuditResult());
//			loanReg.setAuditMemo(auditMemo);
//
//			if (loanReg.getAuditResult() == AuditResult.S) {
//				// 审核通过
//				LoanInfo info = new LoanInfo();
//				info.setProcessDate(globalManagementService.getSystemStatus().getBizDate());
//				info.setContr(contrInquirer.findContrByContrNo(loanReg.getContrNo()));
//				info.setLoanDef(loanInquirer.findLoanDef(loanReg.getLoanRegId()));
//				info.setLoanFeeDefList(loanInquirer.findLoanFeeDefList(loanReg.getLoanRegId()));
//				info.setLoanReg(loanReg);
//				Product product = paramService.loadProduct(loanReg.getProductCd(), info);
//				paramService.loadProductSub(loanReg.getProductSubCd(), info);
//
//				info.setAttachInfo(KC.json.reSerializer(loanReg.getAttachInfo(), WithdrawItem.class));
//
//				switch (product.withdrawMode) {
//					case L:
//						ClsOrder order = this.saveOrder(info);
//						PayResp payResp = this.processPay(info);
//
//						if (payResp != null && RespCode.isFailure(payResp.getRespCode())) {
//							order.setRespCode(payResp.getRespCode());
//							order.setRespMemo(payResp.getRespDesc());
//							order.setExRespCode(payResp.getExRespCode());
//							order.setExRespMemo(payResp.getExRespDesc());
//							order.setOrderStatus(OrderStatus.F);
//
//							loanReg.setLoanRegStatus(LoanRegStatus.F);
//						} else {
//							loanReg.setLoanRegStatus(LoanRegStatus.P);
//						}
//						break;
//					case M:
//						// 建借据
////					loanActionHandler.processAction(info, false);
//						actionHandler.excute(info);
//						// 更新借据号
//						loanManager.fixBillNo(info);
//						break;
//					default:
//						RespCode.E_003.exception("放款模式不存在: " + product.withdrawMode);
//				}
//
//				loanManager.saveLoanEvent(loanReg, LoanEventConstants.AUDIT, globalManagementService.getSystemStatus().getBizDate(), "用信审核通过, 审核人[" + loanReg.getAuditUserName() + "]");
//			} else {
//				loanReg.setLoanRegStatus(LoanRegStatus.V);
//				loanReg.setAuditResult(AuditResult.F);
//
//				loanManager.saveLoanEvent(loanReg, LoanEventConstants.AUDIT, globalManagementService.getSystemStatus().getBizDateTime(), "用信审核拒绝, 审核人[" + loanReg.getAuditUserName() + "]");
//			}
//		} catch (Exception e) {
//			logger.error("用信审核失败loanRegId={}，{}", loanRegId, e.getMessage());
//			throw new ProcessException("用信审核失败loanRegId=" + loanRegId + "，" + e.getMessage());
//		}
//
//	}
//
//
//	private PayResp processPay(LoanInfo info) {
//		PayResp payResp = null;
//		try {
//			payResp = payManager.payOrder(info.getOrder());
//		} catch (Exception e) {
//			payResp = payManager.batchPayException(e);
//			payManager.payRespSyn(payResp, info.getOrder());
//		}
//		return payResp;
//	}
//
//	private ClsOrder saveOrder(LoanInfo info) {
//		ClsLoanReg loanReg = info.getLoanReg();
//		Product product = info.getProduct();
//		WithdrawItem attach = KC.json.reSerializer(loanReg.getAttachInfo(), WithdrawItem.class);
//
//
////		ClsCustCard card = cardInquirer.findDefaultWdCard(info.getProduct(), info.getContr().getCustId(), info.getContr().getContrNo());
//
//		// 创建支付订单
//		ClsOrder order = orderManager.saveOrder(info.getContr(), info.getLoan(), OrderType.WITHDRAW, loanReg.getLendingAmt(),
//				Indicator.Y, attach.getTerminalType(), "-1", attach.getExSystem(), attach.getExMerTxnSeq(), info.getProcessDate());
//		order.setOrderStatus(OrderStatus.J);
//		order.setSendTime(info.getProcessDate());
//		info.setOrder(order);
//		loanReg.setOrderId(order.getOrderId());
//		return order;
//	}
//
////	@Override
////	public PageInfo<ClsLoanReg> queryAuditHistoryByContrNo(String contrNo, PageInfo<ClsLoanReg> pageInfo) {
////		logger.debug("根据合同号查询用信审核历史记录contrNo=" + contrNo);
////
////		// 查询
////		PageInfo<ClsLoanReg> resultPageInfo = QueryDslJpaBuilder.getBuilder(em).selectFrom(qClsLoanReg)
////				.where(qClsLoanReg.loanAcctNo.eq(contrNo)).fetchPage(pageInfo);
////
////		return resultPageInfo;
////	}
//
//	/* (non-Javadoc)
//	 * @see cn.sunline.cls.own.surface.api.limit.ILetterAuditSurface#getProductAndProductSubCodeNameMap()
//	 */
//	@Override
//	public Map<String, String> getProductAndProductSubCodeNameMap() {
//
//		Map<String, Product> products = unifiedParameterFacility.retrieveParameterObject(Product.class);
//		Map<String, ProductSub> productSubs = unifiedParameterFacility.retrieveParameterObject(ProductSub.class);
//
//		Map<String, String> codeNameMap = new HashMap<String, String>();
//		if (null != products) {
//			for (Entry<String, Product> entry : products.entrySet()) {
//				codeNameMap.put(entry.getKey(), entry.getValue().productName);
//			}
//		}
//		if (null != productSubs) {
//			for (Entry<String, ProductSub> entry : productSubs.entrySet()) {
//				codeNameMap.put(entry.getKey(), entry.getValue().productSubName);
//			}
//		}
//		return codeNameMap;
//	}
//
//
//	@Override
//	public FetchResponse<?> queryLetterAuditPaging(FetchRequest request, Class<?> clazz) throws Exception {
//		logger.debug("加载用信审核列表数据正式执行。。。。。。");
//		JPAQuery<Tuple> query = new JPAQueryFactory(em).select(qClsCustInfo, qClsLoanReg).from(qClsCustInfo, qClsLoanReg);
//		query.where(qClsLoanReg.custId.eq(qClsCustInfo.custId)
//				.and(qClsLoanReg.loanAction.eq(LoanAction.A)));
//		// 排序标准
////		OrderSpecifier<Date> order = null;
//		if ("false".equals(request.getParameter("isHistory"))) {
//			// 审核
//			query.where(qClsLoanReg.auditResult.eq(AuditResult.U)).where(qClsLoanReg.loanRegStatus.eq(LoanRegStatus.U));
////			order = qClsLoanReg.applyTime.asc();
//		} else {
//			// 审核历史
//			query.where(qClsLoanReg.auditResult.in(AuditResult.F, AuditResult.S));
////			order = qClsLoanReg.auditTime.desc();
//		}
//		// 其他参数拼接
//		if (StringUtils.isNotBlank(request.getParameter("contrNo")))
//			query.where(qClsLoanReg.loanAcctNo.eq(request.getParameter("contrNo").trim()));
//		if (StringUtils.isNotBlank(request.getParameter("custName")))
//			query.where(qClsCustInfo.custName.likeIgnoreCase(BaseQueryUtils.like(request.getParameter("custName").trim())));
//		if (StringUtils.isNotBlank(request.getParameter("certNo")))
//			query.where(qClsCustInfo.certNo.eq(request.getParameter("certNo").trim()));
//		if(request.getParameter(ClsCustInfo.P_SETUP_DATE)!=null){
//			String tmp = request.getParameter(ClsCustInfo.P_SETUP_DATE).toString();
//			if(StringUtils.isNoneBlank(tmp)){
//				String[] dates = tmp.split(",",2);
//				String startStr = dates[0].trim();
//				String endStr = dates[1].trim();
//				if(StringUtils.isNoneBlank(startStr)){
//					Date startDate = KC.date.parse(startStr,KC.datetimePattern.DATE_LINE);
//					query.where(qClsCustInfo.setupDate.goe(startDate));
//				}
//				if(StringUtils.isNotBlank(endStr)){
//					Date endDate = KC.date.addDays(KC.date.getDateForZeroTime(KC.date.parse(endStr,KC.datetimePattern.DATE_LINE)), 1);
//					query.where(qClsCustInfo.setupDate.lt(endDate));
//				}
//				
//			}
//		}
//		if (StringUtils.isNotBlank(request.getParameter("auditUserName")))
//			query.where(qClsLoanReg.auditUserName.likeIgnoreCase(BaseQueryUtils.like(request.getParameter("auditUserName").trim())));
//		if (StringUtils.isNotBlank(request.getParameter("auditResult")))
//			query.where(qClsLoanReg.auditResult.eq(AuditResult.valueOf(request.getParameter("auditResult"))));
//		
//		// 查询
//		return (new JPAQueryFetchResponseBuilder(request, query)).addFieldMapping(qClsCustInfo).addFieldMapping(qClsLoanReg).build();
//	}
//
//	@Override
//	public FetchResponse<?> queryAuditHistoryByContrNo(FetchRequest request, Class<?> clazz) throws Exception {
//		logger.debug("根据合同号查询用信审核历史记录contrNo=" + request);
//		
//		// 查询
//		JPAQuery<?> query = (new JPAQueryFactory(this.em)).select( qClsLoanReg).from( qClsLoanReg);
//		query.where(qClsLoanReg.loanAcctNo.eq(request.getParameter("contrNo")));
//		return (new JPAQueryFetchResponseBuilder(request, query)).addFieldMapping(qClsLoanReg).build();
//	}
//
//}
