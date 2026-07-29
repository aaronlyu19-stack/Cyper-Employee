package cn.sunline.cls.own.surface.audit;

import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.base.facility.loan.BnpManager;
import cn.sunline.cls.own.service.api.tfb.proto.TFBTxnAdjReq;
import cn.sunline.cls.own.service.api.tfb.proto.TFBTxnAdjResp;
import cn.sunline.cls.own.surface.api.audit.IReconciliationAuditSurface;
import cn.sunline.cls.own.surface.api.audit.protocol.ReconciliationAuditParm;
import cn.sunline.cls.own.surface.api.audit.protocol.item.ReconciliationAuditResp;
import cn.sunline.cls.param.constants.BucketConstants;
import cn.sunline.cls.param.enums.AuditResult;
import cn.sunline.common.KC;
import cn.sunline.dbs.BaseQueryUtils;
import cn.sunline.dbs.PageInfo;
import cn.sunline.dbs.querydsl.QueryDslJpaBuilder;
import cn.sunline.dbs.querydsl.abs.IResultMapper;
import cn.sunline.rpc.common.txn.process.RPCHandler;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.Tuple;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

/**
 * 调账审核表格查询
 *
 * @author yunht
 */
@Service
@Transactional
public class ReconciliationAuditSurface implements IReconciliationAuditSurface {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Autowired
	private BnpManager BnpManager;

	@Value("#{env['tfbQueueAddr']}")
	private String tfbQueueAddr;

	@Value("#{env['tfbTxnAdj']}")
	private String tfbTxnAdj;

	@Autowired
	private RPCHandler rpcHandler;

	private QClsTxnAdjReg qClsTxnAdjReg = QClsTxnAdjReg.clsTxnAdjReg;
	private QClsTerm qClsTerm = QClsTerm.clsTerm;
	private QClsLoan qClsLoan = QClsLoan.clsLoan;

	private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

	/**
	 * 查询调账审核信息
	 */
	@Override
	public PageInfo<ReconciliationAuditResp> queryReconciliationAudit(ReconciliationAuditParm auditParm, PageInfo<ReconciliationAuditResp> pageInfo) throws Exception {
		logger.debug("开始查询调账审核信息");

		BooleanBuilder bb = new BooleanBuilder();

		String contrNo = auditParm.getContrNo();// 合同编号
		String applyTime = auditParm.getApplyTime();// 申请日期
		String auditUserName = auditParm.getAuditUserName();// 审核人姓名
		String auditResult = auditParm.getAuditResult();// 审核结果

		bb = bb.and(qClsLoan.billNo.eq(qClsTxnAdjReg.billNo));

		if (StringUtils.isNotBlank(contrNo)) {
			bb = bb.and(qClsLoan.loanAcctNo.like(BaseQueryUtils.like(contrNo)));
		}
		if (StringUtils.isNotBlank(auditUserName)) {
			bb = bb.and(qClsTxnAdjReg.applyUserName.like(BaseQueryUtils.like(auditUserName)));
		}
		if (StringUtils.isNotBlank(auditResult)) {
			bb = bb.and(qClsTxnAdjReg.auditResult.eq(AuditResult.valueOf(auditResult)));
		}
		if (StringUtils.isNotBlank(auditParm.getBillNo())) {
			bb = bb.and(qClsTxnAdjReg.billNo.eq(auditParm.getBillNo()));
		}

		if (StringUtils.isNotBlank(applyTime)) {
			String[] dates = applyTime.split("~");
			String startStr = dates[0].trim();
			String endStr = dates[1].trim();
			Date startDate = KC.date.parse(startStr, "yyyy-MM-dd");
			Date endDate = KC.date.parse(endStr, "yyyy-MM-dd");
			bb = bb.and(qClsTxnAdjReg.applyTime.between(startDate, endDate));
		}

		return QueryDslJpaBuilder.getBuilder(em).selectFrom(qClsLoan, qClsTxnAdjReg).where(bb).fetchPage(pageInfo, new IResultMapper<Tuple, ReconciliationAuditResp>() {
			@Override
			public ReconciliationAuditResp mapper(Tuple tp) {
				ReconciliationAuditResp resp = new ReconciliationAuditResp();
				resp.setClsLoan(tp.get(qClsLoan));
				resp.setClsTxnAdjReg(tp.get(qClsTxnAdjReg));
				return resp;
			}
		});
	}

	/**
	 * 获取审核页面表格信息
	 */
	@Override
	public PageInfo<ClsTerm> queryClsTermList(String billNo, PageInfo<ClsTerm> pageInfo) {
		logger.debug("获取审核表格信息,请求参数:billNo={}", billNo);
		return QueryDslJpaBuilder.getBuilder(em).selectFrom(qClsTerm)
				.where(qClsTerm.isNotNull(), qClsTerm.billNo.eq(billNo)).order(qClsTerm.termNo.asc()).fetchPage(pageInfo);
	}

	/**
	 * 根据借据号查询调账信息,申请信息,和原审核信息,以及客户编号
	 */
	@Override
	public Model queryRecDetail(Model model, String txnAdjId) {
		logger.debug("开始根据借据号查询调账信息,申请信息,和原审核信息,请求参数:txnAdjId={}", txnAdjId);
		Tuple tuple = new JPAQueryFactory(em).select(qClsLoan, qClsTxnAdjReg).from(qClsLoan, qClsTxnAdjReg)
				.where(qClsLoan.billNo.eq(qClsTxnAdjReg.billNo), qClsTxnAdjReg.txnAdjId.eq(txnAdjId)).fetchOne();

		Map<String, String> bnpMap = BnpManager.getBnpNameMap(tuple.get(qClsLoan).getProductCd());
		String txnDesc = "";
		if (BucketConstants.bnpNameMap.containsKey(tuple.get(qClsTxnAdjReg).getBnpType())) {
			txnDesc = "第" + tuple.get(qClsTxnAdjReg).getTermNo() + "期" + tuple.get(qClsTxnAdjReg).getTxnDesc();
		} else {
			txnDesc = "第" + tuple.get(qClsTxnAdjReg).getTermNo() + "期" + tuple.get(qClsTxnAdjReg).getTxnDesc() + "|" + bnpMap.get(tuple.get(qClsTxnAdjReg).getBnpType());  //翻译bnpType
		}
		model.addAttribute("txnDesc", txnDesc);
		model.addAttribute("contrNo", tuple.get(qClsLoan).getLoanAcctNo());
		model.addAttribute("billNo", tuple.get(qClsLoan).getBillNo());
		model.addAttribute("txnAdjId", tuple.get(qClsTxnAdjReg).getTxnAdjId());
		model.addAttribute("termNo", tuple.get(qClsTxnAdjReg).getTermNo());
		model.addAttribute("txnCode", tuple.get(qClsTxnAdjReg).getTxnCode());
		model.addAttribute("txnAmt", tuple.get(qClsTxnAdjReg).getTxnAmt());
		model.addAttribute("custId", tuple.get(qClsLoan).getCustId());
		model.addAttribute("applyUserName", tuple.get(qClsTxnAdjReg).getApplyUserName());
		model.addAttribute("applyTime", sdf.format(tuple.get(qClsTxnAdjReg).getApplyTime()));
		model.addAttribute("applyMemo", tuple.get(qClsTxnAdjReg).getApplyMemo());
		model.addAttribute("auditResult", tuple.get(qClsTxnAdjReg).getAuditResult());
		model.addAttribute("auditMemo", tuple.get(qClsTxnAdjReg).getAuditMemo());

		return model;
	}

	/**
	 * 修改审核信息
	 */
	@Override
	public void save(ClsTxnAdjReg reqReg) {
		TFBTxnAdjReq req = new TFBTxnAdjReq();
		req.setTxnAdjRegId(reqReg.getTxnAdjId());
		req.setAuditMemo(reqReg.getAuditMemo());
		req.setBillNo(reqReg.getBillNo());
		req.setTermNo(reqReg.getTermNo());
		req.setAuditResult(reqReg.getAuditResult());
		rpcHandler.handler(tfbQueueAddr, tfbTxnAdj, req, TFBTxnAdjResp.class);
	}


}
