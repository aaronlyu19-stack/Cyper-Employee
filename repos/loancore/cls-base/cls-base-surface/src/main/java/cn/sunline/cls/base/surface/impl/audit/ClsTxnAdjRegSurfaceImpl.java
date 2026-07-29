package cn.sunline.cls.base.surface.impl.audit;

import java.net.URLDecoder;
import java.util.HashMap;
import java.util.Map;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.querydsl.core.Tuple;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.base.facility.loan.BnpManager;
import cn.sunline.cls.base.service.api.tfb.proto.TFBTxnAdjReq;
import cn.sunline.cls.base.service.api.tfb.proto.TFBTxnAdjResp;
import cn.sunline.cls.base.surface.audit.ClsTxnAdjRegSurface;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTxnAdjReg;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsTxnAdjReg;
import cn.sunline.cls.param.constants.BucketConstants;
import cn.sunline.cls.param.enums.AuditResult;
import cn.sunline.common.KC;
import cn.sunline.common.constant.DateTimePatternConstant;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;
import cn.sunline.rpc.common.txn.process.RPCHandler;
import cn.sunline.web.core.query.JPAQueryFetchResponseBuilder;

/**
 * <p>
 * 调账审核服务实现
 * </p>
 * 
 * @version 1.0 2019-07-13 修改内容:初版
 */
@Service
public class ClsTxnAdjRegSurfaceImpl implements ClsTxnAdjRegSurface {

	Logger logger = LoggerFactory.getLogger(this.getClass());
	
	@Autowired
	private BnpManager BnpManager;

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	private QClsTxnAdjReg qClsTxnAdjReg = QClsTxnAdjReg.clsTxnAdjReg;
	private QClsLoan qClsLoan = QClsLoan.clsLoan;
	
	@Autowired
    private RPCHandler rpcHandler;
	@Value("#{env['qqwewqww']?:'clsOwnServiceHandler'}")
	private String clsOwnServiceHandler;
	@Value("#{env['qqwewqww']?:'tfbTxnAdj'}")
	private String tfbTxnAdj;
	    
	
	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cn.sunline.cls.base.surface.ClsTxnAdjRegSurface#queryClsTxnAdjRegList(cn.
	 * sunline.common.shared.query.FetchRequest)
	 */
	@Override
	public FetchResponse<?> queryClsTxnAdjRegList(FetchRequest request) throws Exception {
		QClsTxnAdjReg qClsTxnAdjReg = QClsTxnAdjReg.clsTxnAdjReg;
		QClsLoan qClsLoan = QClsLoan.clsLoan;
		JPAQuery<ClsTxnAdjReg> query = new JPAQuery<ClsTxnAdjReg>(em);
		query.from(qClsTxnAdjReg);
		query.leftJoin(qClsLoan).on(qClsTxnAdjReg.billNo.eq(qClsLoan.billNo));
		// 合同编号
		if (KC.string.isNotEmpty(request.getParameter(ClsLoan.P_LOAN_ACCT_NO))) {
			String contrNo = URLDecoder.decode(request.getParameter(ClsLoan.P_LOAN_ACCT_NO), "UTF-8");
			query.where(qClsLoan.loanAcctNo.eq(contrNo));
		}
		// 申请人
		if (KC.string.isNotEmpty(request.getParameter(ClsTxnAdjReg.P_APPLY_USER_NAME))) {
			String applyUserName = URLDecoder.decode(request.getParameter(ClsTxnAdjReg.P_APPLY_USER_NAME), "UTF-8");
			query.where(qClsTxnAdjReg.applyUserName.like("%" + applyUserName + "%"));
		}
		// 申请结果
		if (KC.string.isNotEmpty(request.getParameter(ClsTxnAdjReg.P_AUDIT_RESULT))) {
			String auditResult = URLDecoder.decode(request.getParameter(ClsTxnAdjReg.P_AUDIT_RESULT), "UTF-8");
			query.where(qClsTxnAdjReg.auditResult.eq(AuditResult.valueOf(auditResult)));
		}
		return new JPAQueryFetchResponseBuilder(request, query)
				.addFieldMapping("contrNo", qClsLoan.loanAcctNo)
				.addFieldMapping("billNo", qClsLoan.billNo)
				.addFieldMapping("txnCode", qClsTxnAdjReg.txnCode)
				.addFieldMapping("txnDesc", qClsTxnAdjReg.txnDesc)
				.addFieldMapping("txnAmt", qClsTxnAdjReg.txnAmt)
				.addFieldMapping("applyTime", qClsTxnAdjReg.applyTime)
				.addFieldMapping("txnAdjId", qClsTxnAdjReg.txnAdjId)
				.addFieldMapping("applyUserName", qClsTxnAdjReg.applyUserName)
				.addFieldMapping("auditUserName", qClsTxnAdjReg.auditUserName)
				.addFieldMapping("auditResult", qClsTxnAdjReg.auditResult).build();
	}

	@Override
	public Map<String, String> queryRecDetail(String txnAdjId) {
		logger.debug("开始根据借据号查询调账信息,申请信息,和原审核信息,请求参数:txnAdjId={}", txnAdjId);
		Map<String, String> map = new HashMap<>();
		Tuple tuple = new JPAQueryFactory(em).select(qClsLoan, qClsTxnAdjReg).from(qClsLoan, qClsTxnAdjReg)
				.where(qClsLoan.billNo.eq(qClsTxnAdjReg.billNo), qClsTxnAdjReg.txnAdjId.eq(txnAdjId)).fetchOne();
		
		Map<String, String> bnpMap = BnpManager.getBnpNameMap(tuple.get(qClsLoan).getProductCd());
		String txnDesc ="";
		if(BucketConstants.bnpNameMap.containsKey(tuple.get(qClsTxnAdjReg).getBnpType())){
			txnDesc = "第"+tuple.get(qClsTxnAdjReg).getTermNo()+"期"+tuple.get(qClsTxnAdjReg).getTxnDesc();  
		}else{
			txnDesc = "第"+tuple.get(qClsTxnAdjReg).getTermNo()+"期"+tuple.get(qClsTxnAdjReg).getTxnDesc()+"|"+ bnpMap.get(tuple.get(qClsTxnAdjReg).getBnpType());  //翻译bnpType
		}
		map.put("txnDesc", txnDesc);
		map.put("contrNo", tuple.get(qClsLoan).getLoanAcctNo());
		map.put("billNo", tuple.get(qClsLoan).getBillNo());
		map.put("txnAdjId", tuple.get(qClsTxnAdjReg).getTxnAdjId());
		map.put("termNo", tuple.get(qClsTxnAdjReg).getTermNo()+"");
		map.put("txnCode", tuple.get(qClsTxnAdjReg).getTxnCode()+"");
		map.put("txnAmt", tuple.get(qClsTxnAdjReg).getTxnAmt()+"");
//		map.put("custId", tuple.get(qClsLoan).getCustId());
		map.put("applyUserName", tuple.get(qClsTxnAdjReg).getApplyUserName());
		map.put("applyTime", KC.date.format(tuple.get(qClsTxnAdjReg).getApplyTime(), DateTimePatternConstant.DATE_LINE));
		map.put("applyMemo", tuple.get(qClsTxnAdjReg).getApplyMemo());
		map.put("auditMemo", tuple.get(qClsTxnAdjReg).getAuditMemo());
		return map;
	}

	/* (non-Javadoc)
	 * @see cn.sunline.cls.base.surface.audit.ClsTxnAdjRegSurface#saveTxnAdjRegAudit(cn.sunline.cls.infrastructure.shared.model.ClsTxnAdjReg)
	 */
	@Override
	public void saveTxnAdjRegAudit(ClsTxnAdjReg item) {
		TFBTxnAdjReq req = new TFBTxnAdjReq();
		req.setTxnAdjRegId(item.getTxnAdjId());
		req.setAuditMemo(item.getAuditMemo());
		req.setBillNo(item.getBillNo());
		req.setTermNo(item.getTermNo());
		req.setAuditResult(item.getAuditResult());
		rpcHandler.handler(clsOwnServiceHandler, tfbTxnAdj, req, TFBTxnAdjResp.class);
	}

}
