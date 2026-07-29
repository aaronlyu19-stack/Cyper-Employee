package cn.sunline.cls.own.surface.loanInq;

import java.util.Date;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.Tuple;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanReg;
import cn.sunline.cls.own.surface.api.loanInq.IClsCollSurface;
import cn.sunline.cls.own.surface.api.loanInq.protocol.ClsLoanInqReq;
import cn.sunline.cls.own.surface.api.loanInq.protocol.item.ClsLoanInqResp;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.KC;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.dbs.PageInfo;
import cn.sunline.dbs.querydsl.QueryDslJpaBuilder;
import cn.sunline.dbs.querydsl.abs.IResultMapper;

/**
 * @author 侯华兵
 */
@Service
@Transactional
public class ClsCollSurface implements IClsCollSurface {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private SystemStatusService globalManagementService;

	@Autowired
	private UnifiedParameterFacility unifiedParameterFacility;


	@PersistenceContext(unitName = "default")
	private EntityManager em;

	QClsLoan qClsLoan = QClsLoan.clsLoan;

	// QClsLoanReg
	QClsLoanReg qClsLoanReg = QClsLoanReg.clsLoanReg;

	/**
	 * 加载催收信息信息数据（本质是逾期借据和已终止借据）
	 */
	@Override
	public PageInfo<ClsLoanInqResp> queryClsLoanInqList(ClsLoanInqReq queryParam, PageInfo<ClsLoanInqResp> pageInfo) {
		logger.debug("查询催收信息数据开始...");

		// 多表分页查询例子
		return QueryDslJpaBuilder.getBuilder(em).selectFrom(qClsLoan,qClsLoanReg)
				.where(getBooleanBuilder(queryParam)).order(qClsLoan.createdAt.desc())
				.fetchPage(pageInfo, new IResultMapper<Tuple, ClsLoanInqResp>() {
					@Override
					public ClsLoanInqResp mapper(Tuple resource) {
						Date busDate = globalManagementService.getSystemStatus().getBizDate();
						ClsLoanInqResp resp = new ClsLoanInqResp();
						ClsLoan loan = resource.get(qClsLoan);
						resp.setClsLoan(loan);
						resp.setClsLoanReg(resource.get(qClsLoanReg));
						resp.setDaysOverDue(loan.getPaidOutDate() == null ? (KC.date.daysBetween(loan.getPmtDueDate(), busDate) < 0
								? 0 : KC.date.daysBetween(loan.getPmtDueDate(), busDate)) : 0);
						Product product = unifiedParameterFacility.retrieveParameterObject(
								resp.getClsLoan().getProductCd(), Product.class);
						if (product != null)
							resp.setProductName(product.productName);
						return resp;
					}
				});
	}

	/**
	 * 获取借据信息查询项选择
	 *
	 * @param queryParam
	 * @return
	 */
	private BooleanBuilder getBooleanBuilder(ClsLoanInqReq queryParam) {
		// 姓名，证件号码，合同号，借据号是否为空，为空增加一个不肯能条件，不显示数据
//		boolean isNull = true;
		BooleanBuilder bb = new BooleanBuilder();
		bb.and(qClsLoan.isNotNull()
				.and(qClsLoan.loanStatus.in(LoanStatus.O, LoanStatus.T))
				.and(qClsLoan.loanRegId.eq(qClsLoanReg.loanRegId)));
		if (StringUtils.isNotBlank(queryParam.getContrNo())) {
//			isNull = false;
			bb.and(qClsLoan.loanAcctNo.eq(queryParam.getContrNo()));
		}
		if (StringUtils.isNotBlank(queryParam.getBillNo())) {
//			isNull = false;
			bb.and(qClsLoan.billNo.eq(queryParam.getBillNo()));
		}
		/*if (isNull) {
			bb.and(qClsCustInfo.certNo.eq("默认不显示数据"));
		}*/
		return bb;
	}


}
