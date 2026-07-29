package cn.sunline.cls.own.surface.loanManage;

import java.math.BigDecimal;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.base.facility.constants.LoanEventConstants;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.infrastructure.server.repos.RClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsTerm;
import cn.sunline.cls.own.surface.api.loanManage.IFiveTierSurface;
import cn.sunline.cls.own.surface.api.loanManage.protocol.FiveTierReq;
import cn.sunline.cls.own.surface.api.loanManage.protocol.FiveTierResp;
import cn.sunline.cls.param.enums.FiveTier;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.dbs.BaseQueryUtils;
import cn.sunline.dbs.PageInfo;
import cn.sunline.dbs.querydsl.QueryDslJpaBuilder;
import cn.sunline.dbs.querydsl.abs.IResultMapper;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 五级分类服务
 *
 * @author 顾啸宇
 */
@Service
@Transactional
public class FiveTierSurface implements IFiveTierSurface {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private SystemStatusService globalManagementService;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private RClsLoan rClsLoan;

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	QClsLoan qClsLoan = QClsLoan.clsLoan;
	QClsTerm qClsTerm = QClsTerm.clsTerm;

	@Override
	public PageInfo<FiveTierResp> findFiveTierPaging(FiveTierReq queryParam, PageInfo<FiveTierResp> pageInfo) {
		logger.debug("查询数据开始...");
		// 多表分页查询
		return QueryDslJpaBuilder.getBuilder(em)
				.selectFrom(qClsLoan)
				.where(getBooleanBuilder(queryParam))
				.fetchPage(pageInfo, new IResultMapper<ClsLoan, FiveTierResp>() {
					@Override
					public FiveTierResp mapper(ClsLoan resource) {
						FiveTierResp resultFiveTierResp = new FiveTierResp();
						resultFiveTierResp.setClsLoan(resource);
						return resultFiveTierResp;
					}
				});
	}

	/**
	 * 通过借据编号加载期供信息数据
	 *
	 * @param billNo
	 * @param pageInfo
	 * @return
	 */
	@Override
	public PageInfo<ClsTerm> queryClsTermListByBillNo(String billNo, PageInfo<ClsTerm> pageInfo) {
		return QueryDslJpaBuilder.getBuilder(em).selectFrom(qClsTerm).where(qClsTerm.isNotNull(), qClsTerm.billNo.eq(billNo)).order(qClsTerm.termNo.asc()).fetchPage(pageInfo);
	}


	private BooleanBuilder getBooleanBuilder(FiveTierReq queryParam) {
		BooleanBuilder bb = new BooleanBuilder();
		bb.and(qClsLoan.isNotNull());
		if (StringUtils.isNotBlank(queryParam.getContrNo())) {
			bb.and(qClsLoan.loanAcctNo.like(BaseQueryUtils.like(queryParam.getContrNo())));
		}
		if (StringUtils.isNotBlank(queryParam.getqBillNo())) {
			bb.and(qClsLoan.billNo.like(BaseQueryUtils.like(queryParam.getqBillNo())));
		}

		return bb;
	}

	/**
	 * 获取调整页面数据
	 */
	@Override
	public FiveTierResp getFiveTier(String billNo) {

		ClsLoan loan = new JPAQueryFactory(em).select(qClsLoan)
				.from(qClsLoan)
				.where(qClsLoan.isNotNull(), qClsLoan.billNo.eq(billNo))
				.fetchOne();
		FiveTierResp resultFiveTierResp = new FiveTierResp();
		resultFiveTierResp.setClsLoan(loan);
		return resultFiveTierResp;
	}

	/**
	 * 保存修改数据
	 */
	@Override
	public void save(ClsLoan clsLoan) {
		if (clsLoan == null) {
			RespCode.E_001.exception("保存五级分类失败，未找到借据");
		}
		ClsLoan oldLoan = rClsLoan.findOne(qClsLoan.billNo.eq(clsLoan.getBillNo())).orElse(null);
		FiveTier oldFiveTier = oldLoan.getFiveTierManual();
		FiveTier newFiveTier = clsLoan.getFiveTierManual();
		if (clsLoan.getFiveTierManual().compareTo(clsLoan.getFiveTierAuto()) > 0) {
			clsLoan.setFiveTier(clsLoan.getFiveTierManual());
		} else {
			clsLoan.setFiveTier(clsLoan.getFiveTierAuto());
		}
		rClsLoan.save(clsLoan);

		//记录事件
		if (oldFiveTier != newFiveTier) {
			String memo = "人工修改五级分类, 由[" + oldLoan.getFiveTierManual() == null ? "无" : oldFiveTier + "]修改为[" + newFiveTier + "]";
			loanManager.saveLoanEvent(oldLoan, LoanEventConstants.FIVE_TIER, globalManagementService.getSystemStatus().getBizDateTime(), memo);
		}
	}

	/**
	 * 获取贷款信息
	 *
	 * @return ClsLoan
	 */
	public ClsLoan getClsLoan(String billNo) {
		return rClsLoan.findOne(qClsLoan.billNo.eq(billNo)).orElse(null);
	}


	@Override
	public void addTermAll(PageInfo<ClsTerm> pageInfo) {
		List<ClsTerm> data = pageInfo.getData();

		//合计的期供信息
		ClsTerm clsTermTotal = new ClsTerm();
		BigDecimal ctdPrin = BigDecimal.ZERO;
		BigDecimal ctdInt = BigDecimal.ZERO;
		BigDecimal ctdPen = BigDecimal.ZERO;
		BigDecimal ctdMulctFee = BigDecimal.ZERO;
		BigDecimal ctdLateFee = BigDecimal.ZERO;
		BigDecimal ctdLoanServFee = BigDecimal.ZERO;
		BigDecimal ctdTermServFee = BigDecimal.ZERO;
		BigDecimal ctdGuaranteeFee = BigDecimal.ZERO;
		BigDecimal ctdTermFee = BigDecimal.ZERO;
		BigDecimal currBal = BigDecimal.ZERO;

		for (ClsTerm clsTerm : pageInfo.getData()) {
			ctdPrin = ctdPrin.add(clsTerm.getCtdPrin());
			ctdInt = ctdInt.add(clsTerm.getCtdInt());
			ctdPen = ctdPen.add(clsTerm.getCtdPen());
			ctdMulctFee = ctdMulctFee.add(clsTerm.getCtdMulctFee());
			ctdLateFee = ctdLateFee.add(clsTerm.getCtdLateFee());
			ctdLoanServFee = ctdLoanServFee.add(clsTerm.getCtdLoanServFee());
			ctdTermServFee = ctdTermServFee.add(clsTerm.getCtdTermServFee());
			ctdGuaranteeFee = ctdGuaranteeFee.add(clsTerm.getCtdGuaranteeFee());
			ctdTermFee = ctdTermFee.add(clsTerm.getCtdTermFee());
			currBal = currBal.add(clsTerm.getDueBal());
		}
		clsTermTotal.setTermNo(new Integer(0));
		clsTermTotal.setCtdPrin(ctdPrin);
		clsTermTotal.setCtdInt(ctdInt);
		clsTermTotal.setCtdPen(ctdPen);
		clsTermTotal.setCtdMulctFee(ctdMulctFee);
		clsTermTotal.setCtdLateFee(ctdLateFee);
		clsTermTotal.setCtdLoanServFee(ctdLoanServFee);
		clsTermTotal.setCtdTermServFee(ctdTermServFee);
		clsTermTotal.setCtdGuaranteeFee(ctdGuaranteeFee);
		clsTermTotal.setCtdTermFee(ctdTermFee);
		clsTermTotal.setDueBal(currBal);


		data.add(clsTermTotal);
		pageInfo.setData(data);

	}

}
