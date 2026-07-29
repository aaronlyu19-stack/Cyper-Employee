package cn.sunline.cls.base.surface.impl.loanManage;

import java.net.URLDecoder;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.base.surface.loanManage.ClsFiveCheckSurface;
import cn.sunline.cls.infrastructure.shared.model.ClsFiveCheck;
import cn.sunline.cls.infrastructure.shared.model.QClsFiveCheck;
import cn.sunline.cls.param.enums.AuditResult;
import cn.sunline.common.KC;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;
import cn.sunline.web.core.query.JPAQueryFetchResponseBuilder;

/**
 * <p>
 * 五级分类审核表 Surface 实现类
 * </p>
 * 
 * @version 1.0 2019-07-13 修改内容:初版
 */
@Service
public class ClsFiveCheckSurfaceImpl implements ClsFiveCheckSurface {

	Logger logger = LoggerFactory.getLogger(this.getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;
	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cn.sunline.cls.base.surface.ClsFiveCheckSurface#queryClsFiveCheckList(cn.
	 * sunline.common.shared.query.FetchRequest)
	 */
	@Override
	public FetchResponse<?> queryClsFiveCheckList(FetchRequest request) throws Exception {
		QClsFiveCheck qClsFiveCheck = QClsFiveCheck.clsFiveCheck;
		JPAQuery<ClsFiveCheck> query = new JPAQueryFactory(em).select(qClsFiveCheck).from(qClsFiveCheck);
		// 借据号
		if (KC.string.isNotEmpty(request.getParameter(ClsFiveCheck.P_BILL_NO))) {
			String billNo = URLDecoder.decode(request.getParameter(ClsFiveCheck.P_BILL_NO), "UTF-8");
			query.where(qClsFiveCheck.billNo.eq(billNo));
		}
		// 客户姓名
		if (KC.string.isNotEmpty(request.getParameter(ClsFiveCheck.P_CUST_NAME))) {
			String custName = URLDecoder.decode(request.getParameter(ClsFiveCheck.P_CUST_NAME), "UTF-8");
			query.where(qClsFiveCheck.custName.like("%" + custName + "%"));
		}
		// 审核状态
		if (KC.string.isNotEmpty(request.getParameter(ClsFiveCheck.P_AUDIT_STUTAS))) {
			String auditStutas = URLDecoder.decode(request.getParameter(ClsFiveCheck.P_AUDIT_STUTAS), "UTF-8");
			query.where(qClsFiveCheck.auditStutas.eq(AuditResult.valueOf(auditStutas)));
		}
		// 合同号
		if (KC.string.isNotEmpty(request.getParameter(ClsFiveCheck.P_LOAN_ACCT_NO))) {
			String contrNo = URLDecoder.decode(request.getParameter(ClsFiveCheck.P_LOAN_ACCT_NO), "UTF-8");
			query.where(qClsFiveCheck.loanAcctNo.eq(contrNo));
		}
		// 证件号码
		if (KC.string.isNotEmpty(request.getParameter(ClsFiveCheck.P_CERT_NO))) {
			String certNo = URLDecoder.decode(request.getParameter(ClsFiveCheck.P_CERT_NO), "UTF-8");
			query.where(qClsFiveCheck.certNo.eq(certNo));
		}
		return new JPAQueryFetchResponseBuilder(request, query).addFieldMapping(qClsFiveCheck).build();
	}

}
