package cn.sunline.cls.own.surface.loanManage;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.querydsl.core.BooleanBuilder;

import cn.sunline.cls.infrastructure.shared.model.ClsLoanAgeHst;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanAgeHst;
import cn.sunline.cls.own.surface.api.loanManage.IAgeCodeSurface;
import cn.sunline.cls.own.surface.api.loanManage.protocol.AgeCodeReq;
import cn.sunline.dbs.PageInfo;
import cn.sunline.dbs.BaseQueryUtils;
import cn.sunline.dbs.querydsl.QueryDslJpaBuilder;

/**
 * 账龄历史查询
 * @author chenpengyu 13526652680
 * 2017年7月11日 下午3:40:07
 */
@Service
@Transactional
public class AgeCodeSurface implements IAgeCodeSurface {
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	private QClsLoanAgeHst qLoanAgeHst = QClsLoanAgeHst.clsLoanAgeHst;
	
	@Override
	public PageInfo<ClsLoanAgeHst> queryList(AgeCodeReq req, PageInfo<ClsLoanAgeHst> pageInfo) {
		
		BooleanBuilder bb = new BooleanBuilder();
		
		if (StringUtils.isNotBlank(req.getContrNo())) {
			bb.and(qLoanAgeHst.loanAcctNo.like(BaseQueryUtils.like(req.getContrNo())));
		}
		if (StringUtils.isNotBlank(req.getBillNo())) {
			bb.and(qLoanAgeHst.billNo.like(BaseQueryUtils.like(req.getBillNo())));
		}
		if (StringUtils.isNotBlank(req.getCustId())) {
			bb.and(qLoanAgeHst.custId.like(BaseQueryUtils.like(req.getCustId())));
		}
		
		PageInfo<ClsLoanAgeHst> resultPageInfo = QueryDslJpaBuilder.getBuilder(em).selectFrom(qLoanAgeHst).where(bb).fetchPage(pageInfo);
		
		return resultPageInfo;
	}
	
	
}
