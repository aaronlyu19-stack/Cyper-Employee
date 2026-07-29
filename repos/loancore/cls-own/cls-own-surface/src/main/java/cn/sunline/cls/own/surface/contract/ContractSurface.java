package cn.sunline.cls.own.surface.contract;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanAcct;
import cn.sunline.cls.own.surface.api.contract.IContractSurface;
import cn.sunline.cls.own.surface.api.limit.protocol.ContractQueryReq;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.dbs.BaseQueryUtils;
import cn.sunline.dbs.PageInfo;
import cn.sunline.dbs.querydsl.QueryDslJpaBuilder;

/**
 * 合同查询服务实现类
 *
 * @author wufy
 */
@Service
@Transactional
public class ContractSurface implements IContractSurface {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	QClsLoanAcct qClsContract = QClsLoanAcct.clsLoanAcct;

	QClsLoan qclsLoan = QClsLoan.clsLoan;

	@Override
	public PageInfo<ClsLoanAcct> findClsContractPaging(ContractQueryReq queryParam, PageInfo<ClsLoanAcct> pageInfo) {
		// 查询分页数据
		PageInfo<ClsLoanAcct> contractsPageInfo = QueryDslJpaBuilder.getBuilder(em).selectFrom(qClsContract)
				.where(getBooleanBuilder(queryParam)).order(qClsContract.setupDate.desc()).fetchPage(pageInfo);

		return contractsPageInfo;

	}

	private BooleanBuilder getBooleanBuilder(ContractQueryReq queryParam) {
		logger.debug("开始获取合同列表查询条件...");
		BooleanBuilder expr = new BooleanBuilder();

		if (StringUtils.isNotBlank(queryParam.getContrNo()))
			expr = expr.and(qClsContract.loanAcctNo.like(BaseQueryUtils.like(queryParam.getContrNo().trim())));
		if (StringUtils.isNotBlank(queryParam.getOwningBranch()))
			expr = expr.and(qClsContract.owningBranch.like(BaseQueryUtils.like(queryParam.getOwningBranch().trim())));
		if (StringUtils.isNotBlank(queryParam.getIsValid()))
			expr = expr.and(qClsContract.isValid.eq(Indicator.valueOf(queryParam.getIsValid())));
		if (StringUtils.isNotBlank(queryParam.getSetupDate())) {
			Calendar calendar = Calendar.getInstance();
			String[] dates = queryParam.getSetupDate().trim().split("~");
			if (dates.length != 2) {
				throw new ProcessException("日期条件格式错误！");
			}
			String startStr = dates[0].trim();
			String endStrZero = dates[1].trim();
			Date startDate = KC.date.parse(startStr, KC.datetimePattern.DATE_LINE);
			calendar.setTime(KC.date.parse(endStrZero, KC.datetimePattern.DATE_LINE));
			calendar.add(Calendar.DATE, 1);
			Date endDate = calendar.getTime();
			if (endDate.after(startDate)) {
				expr.and(qClsContract.setupDate.goe(startDate).and(qClsContract.setupDate.lt(endDate)));
			} else {
				throw new ProcessException("起始日期不能大于结束日期！");
			}
		}

		return expr;
	}

	@Override
	public List<ClsLoanAcct> ClsContractByContrNo(long custId) {
		List<ClsLoanAcct> list = new JPAQueryFactory(em).select(qClsContract).from(qClsContract, qclsLoan).fetch();
		return list;
	}

	@Override
	public ClsLoanAcct getContract(String contrNo) {
		ClsLoanAcct contract = new JPAQueryFactory(em).select(qClsContract).from(qClsContract)
				.where(qClsContract.loanAcctNo.eq(contrNo)).fetchOne();
		return contract;

	}

}
