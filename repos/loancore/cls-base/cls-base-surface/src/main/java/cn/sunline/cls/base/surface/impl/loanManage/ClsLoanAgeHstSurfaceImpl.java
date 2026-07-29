package cn.sunline.cls.base.surface.impl.loanManage;

import java.net.URLDecoder;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.base.surface.loanManage.ClsLoanAgeHstSurface;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAgeHst;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanAgeHst;
import cn.sunline.common.KC;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;
import cn.sunline.web.core.query.JPAQueryFetchResponseBuilder;

/**
 * <p>
 * CLS_LOAN_AGE_HST : 借据账龄历史表 Surface 实现类
 * </p>
 * 
 * @version 1.0 2019-07-14 修改内容:初版
 */
@Service
public class ClsLoanAgeHstSurfaceImpl implements ClsLoanAgeHstSurface {

	Logger logger = LoggerFactory.getLogger(this.getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;


	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cn.sunline.cls.base.surface.ClsLoanAgeHstSurface#queryClsLoanAgeHstList(
	 * cn.sunline.common.shared.query.FetchRequest)
	 */
	@Override
	public FetchResponse<?> queryClsLoanAgeHstList(FetchRequest request) throws Exception {
		QClsLoanAgeHst qClsLoanAgeHst = QClsLoanAgeHst.clsLoanAgeHst;
		JPAQuery<ClsLoanAgeHst> query = new JPAQueryFactory(em).select(qClsLoanAgeHst).from(qClsLoanAgeHst).orderBy(qClsLoanAgeHst.setupDate.desc());;
		if (KC.string.isNotEmpty(request.getParameter(ClsLoanAgeHst.P_CUST_ID))) {
			String custId = URLDecoder.decode(request.getParameter(ClsLoanAgeHst.P_CUST_ID), "UTF-8");
			query.where(qClsLoanAgeHst.custId.eq(custId));
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsLoanAgeHst.P_LOAN_ACCT_NO))) {
			String contrNo = URLDecoder.decode(request.getParameter(ClsLoanAgeHst.P_LOAN_ACCT_NO), "UTF-8");
			query.where(qClsLoanAgeHst.loanAcctNo.eq(contrNo));
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsLoanAgeHst.P_BILL_NO))) {
			String billNo = URLDecoder.decode(request.getParameter(ClsLoanAgeHst.P_BILL_NO), "UTF-8");
			query.where(qClsLoanAgeHst.billNo.eq(billNo));
		}
		return new JPAQueryFetchResponseBuilder(request, query).addFieldMapping(qClsLoanAgeHst).build();
	}

}
