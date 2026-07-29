package cn.sunline.cls.base.surface.impl.contract;

import java.net.URLDecoder;
import java.util.Date;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.base.surface.api.contract.ClsContractSurface;
import cn.sunline.cls.infrastructure.model.bo.BClsLoanAcct;
import cn.sunline.cls.infrastructure.server.repos.RClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanAcct;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;
import cn.sunline.web.core.query.JPAQueryFetchResponseBuilder;

/** 
 * <p>
 * CLS_CONTRACT : 合同信息表 Surface 实现类
 * </p>
 * @version 1.0 2019-06-18 修改内容:初版
 */
@Service
public class ClsContractSurfaceImpl implements ClsContractSurface {

	Logger logger = LoggerFactory.getLogger(this.getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Autowired
	private RClsLoanAcct rClsContract;
	
	/*
	 * (non-Javadoc)
	 * @see cn.sunline.cls.base.surface.ClsContractSurface#queryClsContractList(cn.sunline.common.shared.query.FetchRequest)
	 */
	@Override
	public FetchResponse<?> queryClsContractList(FetchRequest request) throws Exception {
		QClsLoanAcct qClsContract = QClsLoanAcct.clsLoanAcct;
		JPAQuery<ClsLoanAcct> query = new JPAQueryFactory(em).select(qClsContract).from(qClsContract);
		query.orderBy(qClsContract.setupDate.desc());
		if (KC.string.isNotEmpty(request.getParameter(ClsLoanAcct.P_LOAN_ACCT_NO))) {
			String contrNo = URLDecoder.decode(request.getParameter(ClsLoanAcct.P_LOAN_ACCT_NO),"UTF-8");
			query.where(qClsContract.loanAcctNo.eq(contrNo));
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsLoanAcct.P_OWNING_BRANCH))) {
			String owningBranch = URLDecoder.decode(request.getParameter(ClsLoanAcct.P_OWNING_BRANCH),"UTF-8");
			query.where(qClsContract.owningBranch.eq(owningBranch));
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsLoanAcct.P_SETUP_DATE))) {
			Date setupDate = KC.date.parse(request.getParameter(ClsLoanAcct.P_SETUP_DATE),"yyyy-MM-dd");
			query.where(qClsContract.setupDate.eq(setupDate));
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsLoanAcct.P_IS_VALID))) {
			Indicator isValid = Indicator.valueOf(request.getParameter(ClsLoanAcct.P_IS_VALID));
			query.where(qClsContract.isValid.eq(isValid));	
		}
		return new JPAQueryFetchResponseBuilder(request, query).addFieldMapping(qClsContract).build();
	}
	
	/*
	 * (non-Javadoc)
	 * @see cn.sunline.cls.base.surface.ClsContractSurface#findAllClsContract()
	 */
	@Override
	public List<BClsLoanAcct> findAllClsContract() throws Exception {
		return ClsLoanAcct.convertToBOList(rClsContract.findAll());
	}

	/*
	 * (non-Javadoc)
	 * @see cn.sunline.cls.base.surface.ClsContractSurface#findClsContractByContrNo(String contrNo)
	 */
	@Override
	public BClsLoanAcct findClsContractByContrNo(String contrNo) throws Exception {
		ClsLoanAcct clsContract = rClsContract.findByLoanAcctNo(contrNo);
		return clsContract == null ? null : clsContract.toBO();
	}
	


}
