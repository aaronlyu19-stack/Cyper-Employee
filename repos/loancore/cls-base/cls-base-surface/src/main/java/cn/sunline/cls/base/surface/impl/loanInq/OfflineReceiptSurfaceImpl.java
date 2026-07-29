//package cn.sunline.cls.base.surface.impl.loanInq;
//
//import java.net.URLDecoder;
//
//import javax.persistence.EntityManager;
//import javax.persistence.PersistenceContext;
//
//import org.apache.commons.lang3.StringUtils;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.stereotype.Service;
//
//import com.querydsl.jpa.impl.JPAQuery;
//
//import cn.sunline.cls.base.surface.loanInq.OfflineReceiptSurface;
//import cn.sunline.cls.infrastructure.shared.model.ClsCustInfo;
//import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
//import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
//import cn.sunline.cls.infrastructure.shared.model.QClsCustInfo;
//import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
//import cn.sunline.cls.infrastructure.shared.model.QClsLoanReg;
//import cn.sunline.cls.infrastructure.shared.model.QClsRepayReg;
//import cn.sunline.cls.param.enums.LoanRegStatus;
//import cn.sunline.common.KC;
//import cn.sunline.common.shared.query.FetchRequest;
//import cn.sunline.common.shared.query.FetchResponse;
//import cn.sunline.web.core.query.JPAQueryFetchResponseBuilder;
//
//@Service
//public class OfflineReceiptSurfaceImpl implements OfflineReceiptSurface {
//
//	Logger logger = LoggerFactory.getLogger(this.getClass());
//
//	@PersistenceContext(unitName = "default")
//	private EntityManager em;
//	QClsLoan qClsLoan = QClsLoan.clsLoan;
//	QClsLoanReg qClsLoanReg = QClsLoanReg.clsLoanReg;
//	QClsRepayReg qClsRepayReg= QClsRepayReg.clsRepayReg;
//	/**
//	 * 提前结清
//	 */
//	@Override
//	public FetchResponse<?> findOfflineReceiptOrderPaging(FetchRequest request) throws Exception {
//
//		// 如果没有任何条件则返回空
//		if (StringUtils.isBlank(request.getParameter("queryIsAdvSettleOffline"))) {
//			JPAQuery<QClsRepayReg> query = new JPAQuery<QClsRepayReg>(em);
//			query.from(qClsLoan);
//			query.leftJoin(qClsLoanReg).on(qClsLoan.billNo.eq(qClsLoanReg.billNo));
//			query.leftJoin(qClsCustInfo).on(qClsCustInfo.custId.eq(qClsLoan.custId));
//			query.where(qClsCustInfo.custId.eq(""));
//			return new JPAQueryFetchResponseBuilder(request, query).addFieldMapping(qClsLoanReg)
//					.build();
//		}
//		JPAQuery<QClsRepayReg> query = new JPAQuery<QClsRepayReg>(em);
//		query.from(qClsLoan);
//		query.leftJoin(qClsLoanReg).on(qClsLoan.billNo.eq(qClsLoanReg.billNo));
//		query.leftJoin(qClsCustInfo).on(qClsCustInfo.custId.eq(qClsLoan.custId));
//		// 客户姓名
//		if (KC.string.isNotEmpty(request.getParameter(ClsCustInfo.P_CUST_NAME))) {
//			String custName = URLDecoder.decode(request.getParameter(ClsCustInfo.P_CUST_NAME), "UTF-8");
//			query.where(qClsCustInfo.custName.like("%" + custName + "%"));
//		}
//		// 证件号码
//		if (KC.string.isNotEmpty(request.getParameter(ClsCustInfo.P_CERT_NO))) {
//			String certNo = URLDecoder.decode(request.getParameter(ClsCustInfo.P_CERT_NO), "UTF-8");
//			query.where(qClsCustInfo.certNo.eq(certNo));
//		}
//		// 借据号
//		if (KC.string.isNotEmpty(request.getParameter(ClsLoan.P_BILL_NO))) {
//			String billNo = URLDecoder.decode(request.getParameter(ClsLoan.P_BILL_NO), "UTF-8");
//			query.where(qClsLoan.billNo.eq(billNo));
//		}
//		// 合同号
//		if (KC.string.isNotEmpty(request.getParameter(ClsLoan.P_LOAN_ACCT_NO))) {
//			String contrNo = URLDecoder.decode(request.getParameter(ClsLoan.P_LOAN_ACCT_NO), "UTF-8");
//			query.where(qClsLoan.loanAcctNo.eq(contrNo));
//		}
//		// 订单编号
//		if (KC.string.isNotEmpty(request.getParameter(ClsLoanReg.P_ORDER_ID))) {
//			String orderId = URLDecoder.decode(request.getParameter(ClsLoanReg.P_ORDER_ID), "UTF-8");
//			query.where(qClsLoanReg.orderId.eq(orderId));
//		}
//		//离线收款状态
//		if (KC.string.isNotEmpty(request.getParameter(ClsLoanReg.P_LOAN_REG_STATUS))) {
//			String loanRegStatus = URLDecoder.decode(request.getParameter(ClsLoanReg.P_LOAN_REG_STATUS),"UTF-8");
//			query.where(qClsLoanReg.loanRegStatus.eq(LoanRegStatus.valueOf(loanRegStatus)));
//		}
//		return new JPAQueryFetchResponseBuilder(request, query)
//				.addFieldMapping("orderId",qClsLoanReg.orderId)
//				.addFieldMapping("productCd", qClsLoan.productCd)
//				.addFieldMapping("agentPartnerCd",qClsLoanReg.agentPartnerCd)
//				.addFieldMapping("contrNo",qClsLoan.loanAcctNo)
//				.addFieldMapping("billNo",qClsLoan.billNo)
//				.addFieldMapping("custName", qClsCustInfo.custName)
//				.addFieldMapping("certNo", qClsCustInfo.certNo)
//				.addFieldMapping("lendingDate", qClsLoan.lendingDate)
//				.addFieldMapping("lendingAmt", qClsLoan.lendingAmt)
//				.build();
//	}
//}
