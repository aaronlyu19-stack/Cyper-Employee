package cn.sunline.cls.own.surface.loanInq;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.Tuple;

import cn.sunline.cls.infrastructure.shared.model.QClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanReg;
import cn.sunline.cls.own.surface.api.loanInq.ILoanApplyInqSurface;
import cn.sunline.cls.own.surface.api.loanInq.protocol.LoanApplyInqReq;
import cn.sunline.cls.own.surface.api.loanInq.protocol.LoanApplyInqResp;
import cn.sunline.cls.param.enums.LoanAction;
import cn.sunline.cls.param.enums.LoanRegStatus;
import cn.sunline.dbs.PageInfo;
import cn.sunline.dbs.querydsl.QueryDslJpaBuilder;
import cn.sunline.dbs.querydsl.abs.IResultMapper;

/**
 * <p>贷款申请查询</p>
 *
 * @version 1.0 2017年6月23日 Zcoup 修改内容:初版
 */
@Service
public class LoanApplyInqSurface implements ILoanApplyInqSurface {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	QClsLoanReg qClsLoanReg = QClsLoanReg.clsLoanReg;

	QClsLoanAcct qClsContract = QClsLoanAcct.clsLoanAcct;

	/* (non-Javadoc)
	 * @see cn.sunline.cls.own.surface.api.loanInq.ILoanApplyInqSurface#queryLoanAppleyInqPaging(cn.sunline.cls.own.surface.api.loanInq.protocol.LoanApplyInqReq, cn.sunline.comm.page.PageInfo)
	 */
	@Override
	public PageInfo<LoanApplyInqResp> queryLoanAppleyInqPaging(LoanApplyInqReq param, PageInfo<LoanApplyInqResp> pageInfo) {
		logger.debug("贷款申请查询分页表格数据");
		//客户姓名，证件号码，合同号是否为空,如果为空，增加一个错误查询条件
		boolean isNull = true;
		BooleanBuilder bb = new BooleanBuilder();
		bb.and(qClsContract.loanAcctNo.eq(qClsLoanReg.loanAcctNo)).and(qClsLoanReg.loanAction.eq(LoanAction.A));
		if (StringUtils.isNotBlank(param.getCustName())) {
			// bb.and(qClsContract.custName.likeIgnoreCase(BaseQueryUtils.like(param.getCustName().trim())));
			isNull = false;
		}
		if (StringUtils.isNotBlank(param.getCertNo())) {
			// bb.and(qClsContract.certNo.likeIgnoreCase(BaseQueryUtils.like(param.getCertNo().trim())));
			isNull = false;
		}
		if (StringUtils.isNotBlank(param.getContrNo())) {
			bb.and(qClsLoanReg.loanAcctNo.eq(param.getContrNo().trim()));
			isNull = false;
		}
		if (StringUtils.isNotBlank(param.getLoanRegStatus()))
			bb.and(qClsLoanReg.loanRegStatus.eq(LoanRegStatus.valueOf(param.getLoanRegStatus())));

//        pageInfo = QueryDslJpaBuilder.getBuilder(em).selectFrom(qClsLoanReg, qClsContract).where(bb).order(qClsLoanReg.setupDate.desc())
//                .fetchPage(pageInfo, new IResultMapper<Tuple, LoanApplyInqResp>(){
//                    @Override
//                    public LoanApplyInqResp mapper(Tuple resource) {
//                        LoanApplyInqResp resp = new LoanApplyInqResp();
//                        resp.setClsLoanReg(resource.get(qClsLoanReg));
//                        resp.setClsContract(resource.get(qClsContract));
//                        return resp;
//                    }
//                });

		if (isNull) {
			bb.and(qClsLoanReg.loanAcctNo.eq("默认显示为空"));

		}
		// 新的leftJoin分页写法
		pageInfo = QueryDslJpaBuilder.getBuilder(em).select(qClsLoanReg, qClsContract).from(qClsLoanReg, qClsContract)
				.where(qClsLoanReg.loanAcctNo.eq(qClsContract.loanAcctNo).and(bb)).order(qClsLoanReg.setupDate.desc())
				.fetchPage(pageInfo, new IResultMapper<Tuple, LoanApplyInqResp>() {
					@Override
					public LoanApplyInqResp mapper(Tuple resource) {
						LoanApplyInqResp resp = new LoanApplyInqResp();
						resp.setClsLoanReg(resource.get(qClsLoanReg));
						resp.setClsContract(resource.get(qClsContract));
						return resp;
					}
				});

		return pageInfo;
	}
}
