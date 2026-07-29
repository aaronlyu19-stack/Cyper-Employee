package cn.sunline.cls.own.surface.loanManage;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.manager.TxnAdjManager;
import cn.sunline.cls.infrastructure.server.repos.RClsTxnAdjReg;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermFee;
import cn.sunline.cls.infrastructure.shared.model.ClsTxnAdjReg;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.QClsTerm;
import cn.sunline.cls.infrastructure.shared.model.QClsTermFee;
import cn.sunline.cls.own.surface.api.loanManage.ITxnAdjApplySurface;
import cn.sunline.cls.own.surface.api.loanManage.protocol.TxnAdjApplyReq;
import cn.sunline.cls.own.surface.api.loanManage.protocol.TxnAdjApplyResp;
import cn.sunline.cls.own.surface.api.loanManage.protocol.TxnAdjRegParam;
import cn.sunline.cls.param.enums.AuditResult;
import cn.sunline.cls.param.enums.TxnAdjStatus;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.dbs.BaseQueryUtils;
import cn.sunline.dbs.PageInfo;
import cn.sunline.dbs.querydsl.QueryDslJpaBuilder;
import cn.sunline.dbs.querydsl.abs.IResultMapper;

/**
 * 调账申请
 *
 * @author longx
 */
@Service
@Transactional
public class TxnAdjApplySurface implements ITxnAdjApplySurface {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;
	@Autowired
	private SystemStatusService globalManagementService;
	@Autowired
	private TxnAdjManager txnAdjManager;
	@Autowired
	private RClsTxnAdjReg rClsTxnAdjReg;
	@Autowired
	private OrderManager orderManager;
	QClsTerm qClsTerm = QClsTerm.clsTerm;
	QClsTermFee qClsTermFee = QClsTermFee.clsTermFee;
	QClsLoan qClsLoan = QClsLoan.clsLoan;
	QClsLoanAcct qClsContract = QClsLoanAcct.clsLoanAcct;

	/**
	 * 获取贷款信息
	 */
	@Override
	public PageInfo<TxnAdjApplyResp> queryClsLoanList(TxnAdjApplyReq req, PageInfo<TxnAdjApplyResp> pageInfo) {
		logger.debug("查询数据开始...");
		BooleanBuilder bb = new BooleanBuilder();
		/*//不显示的状态
		List<LoanStatus> applyList = new ArrayList<>();
		applyList.add(LoanStatus.W);
		applyList.add(LoanStatus.S);*/
		//.and(qClsLoan.loanStatus.notIn(applyList))
		bb.and(qClsLoan.custId.eq(qClsContract.custId));

		if (StringUtils.isNotBlank(req.getContrNo())) {
			bb.and(qClsLoan.loanAcctNo.like(BaseQueryUtils.like(req.getContrNo())));
		}
		if (StringUtils.isNotBlank(req.getqBillNo())) {
			bb.and(qClsLoan.billNo.like(BaseQueryUtils.like(req.getqBillNo())));
		}

		PageInfo<TxnAdjApplyResp> resultPageInfo = QueryDslJpaBuilder.getBuilder(em).selectFrom(qClsContract, qClsLoan)
				.where(bb)
				.order(qClsLoan.createdAt.desc())
				.fetchPage(pageInfo, new IResultMapper<Tuple, TxnAdjApplyResp>() {
					@Override
					public TxnAdjApplyResp mapper(Tuple resource) {
						TxnAdjApplyResp resp = new TxnAdjApplyResp();
						resp.setClsLoan(resource.get(qClsLoan));
						return resp;
					}
				});

		return resultPageInfo;
	}

	/**
	 * 获取调账期数Select数据
	 */
	@Override
	public Map<String, String> getTermSelectMapData(String billNo) {
		Map<String, String> map = new LinkedHashMap<String, String>();
		List<ClsTerm> termList = new JPAQueryFactory(em).select(qClsTerm).from(qClsTerm).where(qClsTerm.billNo.eq(billNo)).orderBy(qClsTerm.termNo.asc()).fetch();

		for (int i = 0; i < termList.size(); i++) {
			ClsTerm term = termList.get(i);

			if (term.getTermNo() == 0) {  //不允许调第0期
				continue;
			}

			if (term.getTermStatus().isOverDue()) {  //逾期 可以调账
				map.put(term.getTermNo() + "", term.getTermNo() + "");
			}

			if (term.getTermStatus().isEnd()) {  // 是结清 && (是最后一期  || 下一期是逾期)  可以调账

				if (i + 1 == termList.size()) {
					map.put(term.getTermNo() + "", term.getTermNo() + "");
				} else if (!termList.get(i + 1).getTermStatus().isEnd()) {
					map.put(term.getTermNo() + "", term.getTermNo() + "");
				}
			}
		}

		return map;
	}

	/**
	 * 获取借据的自定义费项
	 */
	@Override
	public Map<String, String> getCodeSelectMapData(String billNo) {
		Map<String, String> map = new LinkedHashMap<String, String>();
		List<ClsTermFee> fetchList = new JPAQueryFactory(em).select(qClsTermFee).from(qClsTermFee)
				.where(qClsTermFee.billNo.eq(billNo)).orderBy(qClsTermFee.termNo.asc()).fetch();
		for (ClsTermFee ctf : fetchList) {
			if (map.containsKey(ctf.getLoanFeeCd())) {
				return map;
			}
			map.put(ctf.getLoanFeeCd(), ctf.getLoanFeeName());
		}
		return map;
	}

	/**
	 * 获取申请基本信息(申请详细页面)
	 */
	@Override
	public ClsLoan getLoan(String billNo) {
		return new JPAQueryFactory(em).select(qClsLoan).from(qClsLoan)
				.where(qClsLoan.billNo.eq(billNo)).fetchOne();
	}

	/**
	 * 提交申请信息
	 */
	@Override
	public void saveTxnAdjReg(TxnAdjRegParam param) throws ProcessException {
		logger.debug("调账申请开始...");

		if (!txnAdjManager.isCanAdj(param.getBillNo(), param.getTermNo())) {
			throw new ProcessException("不允许调整该期");
		}

		ClsTxnAdjReg clsTxnAdjReg = new ClsTxnAdjReg();
		clsTxnAdjReg.setOrg(KC.threadLocal.getCurrentOrg());
		clsTxnAdjReg.setBillNo(param.getBillNo());
		clsTxnAdjReg.setTermNo(param.getTermNo());
		clsTxnAdjReg.setApplyMemo(param.getApplyMemo());
		clsTxnAdjReg.setApplyTime(globalManagementService.getSystemStatus().getBizDateTime());
		clsTxnAdjReg.setAuditResult(AuditResult.U);
		clsTxnAdjReg.setTxnAdjStatus(TxnAdjStatus.U);
		clsTxnAdjReg.setIsNeedAudit(Indicator.Y);
		clsTxnAdjReg.setTxnCode(TxnCode.valueOf(param.getTxnCode()));
		clsTxnAdjReg.setTxnDesc(clsTxnAdjReg.getTxnCode().getDesc());
		clsTxnAdjReg.setTxnAmt(param.getTxnAmt());
		clsTxnAdjReg.setApplyUserId(KC.threadLocal.getUserId());
		clsTxnAdjReg.setApplyUserName(KC.threadLocal.getUserName());
		if (StringUtils.isBlank(param.getBnpType())) {
			clsTxnAdjReg.setBnpType(clsTxnAdjReg.getTxnCode().getLogicModule().getBucketType());
		} else {
			clsTxnAdjReg.setBnpType(param.getBnpType());
		}

		try {
			rClsTxnAdjReg.save(clsTxnAdjReg);
		} catch (Exception e) {
			throw new ProcessException("调账申请异常" + e.getMessage());
		}
	}

	/**
	 * 检查借据是否存在在途订单
	 *
	 * @param billNo
	 * @return
	 */
	@Override
	public boolean checkHasJourneyOrder(String billNo) {
		return orderManager.hasJourneyOrder(billNo);
	}

}
