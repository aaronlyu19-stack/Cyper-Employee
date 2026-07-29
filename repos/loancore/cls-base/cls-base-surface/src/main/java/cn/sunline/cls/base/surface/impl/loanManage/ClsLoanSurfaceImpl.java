package cn.sunline.cls.base.surface.impl.loanManage;

import java.net.URLDecoder;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.base.facility.constants.Constants;
import cn.sunline.cls.base.facility.constants.LoanEventConstants;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.manager.TxnAdjManager;
import cn.sunline.cls.base.facility.query.ContrInquirer;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.surface.loanManage.ClsLoanSurface;
import cn.sunline.cls.base.surface.loanManage.item.BlockCodeItem;
import cn.sunline.cls.base.surface.loanManage.item.TxnAdjRegParam;
import cn.sunline.cls.infrastructure.server.repos.RClsLoan;
import cn.sunline.cls.infrastructure.server.repos.RClsTxnAdjReg;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.ClsTxnAdjReg;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanReg;
import cn.sunline.cls.param.def.BlockCode;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.AuditResult;
import cn.sunline.cls.param.enums.FiveTier;
import cn.sunline.cls.param.enums.TxnAdjStatus;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.KC;
import cn.sunline.common.KC.json;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;
import cn.sunline.web.core.query.JPAQueryFetchResponseBuilder;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * <p>
 * CLS_LOAN : 借据信息表 Surface 实现类
 * </p>
 * 
 * @version 1.0 2019-07-13 修改内容:初版
 */
@Service
public class ClsLoanSurfaceImpl implements ClsLoanSurface {

	Logger logger = LoggerFactory.getLogger(this.getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;
	@Autowired
	private ContrInquirer contrInquirer;
	@Autowired
	private LoanInquirer loanInquirer;
	@Autowired
	private OrderManager orderManager;
	@Autowired
	private TxnAdjManager txnAdjManager;
	@Autowired
	private RClsTxnAdjReg rClsTxnAdjReg;
	@Autowired
	private UnifiedParameterFacility unifiedParameterFacility;
	@Autowired
	private SystemStatusService systemStatusService;
	@Autowired
//	private CardInquirer cardInquirer;
	@Value("#{env['tfdQueueAddr']}")
	private String tfdQueueAddr;
	@Value("#{env['tfdDepositSingle']}")
	private String tfdDepositSingle;
	QClsLoan qClsLoan = QClsLoan.clsLoan;
	QClsLoanAcct qClsContract = QClsLoanAcct.clsLoanAcct;
	QClsLoanReg qClsLoanReg = QClsLoanReg.clsLoanReg;
	
	@Autowired
	private RClsLoan rClsLoan;
	
	@Autowired
	private LoanManager loanManager;

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cn.sunline.cls.base.surface.ClsLoanSurface#queryClsLoanList(cn.sunline.
	 * common.shared.query.FetchRequest)
	 */
	@Override
	public FetchResponse<?> queryClsLoanList(FetchRequest request) throws Exception {
		QClsLoan qClsLoan = QClsLoan.clsLoan;
		JPAQuery<ClsLoan> query = new JPAQuery<ClsLoan>(em);
		query.from(qClsLoan);
		query.leftJoin(qClsLoanReg).on(qClsLoan.loanRegId.eq(qClsLoanReg.loanRegId));
		// 合同编号
		if (KC.string.isNotEmpty(request.getParameter(ClsLoan.P_LOAN_ACCT_NO))) {
			String contrNo = URLDecoder.decode(request.getParameter(ClsLoan.P_LOAN_ACCT_NO), "UTF-8");
			query.where(qClsLoan.loanAcctNo.eq(contrNo));
		}
		// 借据编号
		if (KC.string.isNotEmpty(request.getParameter(ClsLoan.P_BILL_NO))) {
			String billNo = URLDecoder.decode(request.getParameter(ClsLoan.P_BILL_NO), "UTF-8");
			query.where(qClsLoan.billNo.eq(billNo));
		}
		return new JPAQueryFetchResponseBuilder(request, query).addFieldMapping("contrNo", qClsLoan.loanAcctNo)
				.addFieldMapping("billNo", qClsLoan.billNo)
				.addFieldMapping("productCd", qClsLoan.productCd)
				.addFieldMapping("ageCdHst", qClsLoan.ageCdHst).addFieldMapping("loanStatus", qClsLoan.loanStatus)
				.addFieldMapping("fiveTier", qClsLoan.fiveTier).addFieldMapping("fiveTierAuto", qClsLoan.fiveTierAuto)
				.addFieldMapping("loanRegId", qClsLoanReg.loanRegId)
				.addFieldMapping("custId", qClsLoan.custId).addFieldMapping("loanTerm", qClsLoan.loanTerm)
				.addFieldMapping("fiveTierManual", qClsLoan.fiveTierManual).build();
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cn.sunline.cls.base.surface.ClsLoanSurface#queryClsLoanList(cn.sunline.
	 * common.shared.query.FetchRequest)
	 */
	@Override
	public FetchResponse<?> queryClsTxnAdjLoanList(FetchRequest request) throws Exception {
		QClsLoan qClsLoan = QClsLoan.clsLoan;
		JPAQuery<ClsLoan> query = new JPAQuery<ClsLoan>(em);
		query.from(qClsLoan);
		// 合同编号
		if (KC.string.isNotEmpty(request.getParameter(ClsLoan.P_LOAN_ACCT_NO))) {
			String contrNo = URLDecoder.decode(request.getParameter(ClsLoan.P_LOAN_ACCT_NO), "UTF-8");
			query.where(qClsLoan.loanAcctNo.eq(contrNo));
		}
		// 借据编号
		if (KC.string.isNotEmpty(request.getParameter(ClsLoan.P_BILL_NO))) {
			String billNo = URLDecoder.decode(request.getParameter(ClsLoan.P_BILL_NO), "UTF-8");
			query.where(qClsLoan.billNo.eq(billNo));
		}
		return new JPAQueryFetchResponseBuilder(request, query).addFieldMapping("contrNo", qClsLoan.loanAcctNo)
				.addFieldMapping("billNo", qClsLoan.billNo)
				.addFieldMapping("productCd", qClsLoan.productCd)
				.addFieldMapping("loanPrin", qClsLoan.loanPrin).addFieldMapping("loanTerm", qClsLoan.loanTerm)
				.addFieldMapping("setupDate", qClsLoan.setupDate).addFieldMapping("loanStatus", qClsLoan.loanStatus)
				.build();
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cn.sunline.cls.base.surface.ClsLoanSurface#queryClsLoanList(cn.sunline.
	 * common.shared.query.FetchRequest)
	 */
	@Override
	public FetchResponse<?> queryClsCancelLoanList(FetchRequest request) throws Exception {
		QClsLoan qClsLoan = QClsLoan.clsLoan;
		JPAQuery<ClsLoan> query = new JPAQuery<ClsLoan>(em);
		query.from(qClsLoan);
		// 合同编号
		if (KC.string.isNotEmpty(request.getParameter(ClsLoan.P_LOAN_ACCT_NO))) {
			String contrNo = URLDecoder.decode(request.getParameter(ClsLoan.P_LOAN_ACCT_NO), "UTF-8");
			query.where(qClsLoan.loanAcctNo.eq(contrNo));
		}
		// 借据编号
		if (KC.string.isNotEmpty(request.getParameter(ClsLoan.P_BILL_NO))) {
			String billNo = URLDecoder.decode(request.getParameter(ClsLoan.P_BILL_NO), "UTF-8");
			query.where(qClsLoan.billNo.eq(billNo));
		}
		return new JPAQueryFetchResponseBuilder(request, query).addFieldMapping("contrNo", qClsLoan.loanAcctNo)
				.addFieldMapping("billNo", qClsLoan.billNo)
				.addFieldMapping("productCd", qClsLoan.productCd)
				.addFieldMapping("overDueDate", qClsLoan.overDueDate).addFieldMapping("loanStatus", qClsLoan.loanStatus)
				.build();
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cn.sunline.cls.base.surface.ClsLoanSurface#queryClsLoanList(cn.sunline.
	 * common.shared.query.FetchRequest)
	 */
	@Override
	public FetchResponse<?> queryClsLoanCodeList(FetchRequest request) throws Exception {
		QClsLoan qClsLoan = QClsLoan.clsLoan;
		QClsLoanAcct qClsContract = QClsLoanAcct.clsLoanAcct;
		JPAQuery<ClsLoan> query = new JPAQuery<ClsLoan>(em);
		query.from(qClsLoan);
		query.leftJoin(qClsContract).on(qClsLoan.loanAcctNo.eq(qClsContract.loanAcctNo));
		// 合同编号
		if (KC.string.isNotEmpty(request.getParameter(ClsLoan.P_LOAN_ACCT_NO))) {
			String contrNo = URLDecoder.decode(request.getParameter(ClsLoan.P_LOAN_ACCT_NO), "UTF-8");
			query.where(qClsLoan.loanAcctNo.eq(contrNo));
		}
		// 借据编号
		if (KC.string.isNotEmpty(request.getParameter(ClsLoan.P_BILL_NO))) {
			String billNo = URLDecoder.decode(request.getParameter(ClsLoan.P_BILL_NO), "UTF-8");
			query.where(qClsLoan.billNo.eq(billNo));
		}
		return new JPAQueryFetchResponseBuilder(request, query).addFieldMapping("contrNo", qClsLoan.loanAcctNo)
				.addFieldMapping("billNo", qClsLoan.billNo)
				.addFieldMapping("productCd", qClsLoan.productCd)
				.addFieldMapping("loanPrin", qClsLoan.loanPrin).addFieldMapping("loanTerm", qClsLoan.loanTerm)
				.addFieldMapping("overDueDate", qClsLoan.overDueDate).addFieldMapping("blockCode", qClsLoan.blockCode)
				.addFieldMapping("loanStatus", qClsLoan.loanStatus).build();
	}


	

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cn.sunline.cls.base.surface.loanManage.ClsLoanSurface#modifyForm(org.
	 * springframework.web.servlet.ModelAndView, java.lang.String)
	 */
	@Override
	public Map<String, String> modifyForm(String billNo) throws Exception {
		Map<String, String> map = new HashMap<>();
		ClsLoan loan = loanInquirer.findLoanByBillNo(billNo);
		ClsLoanAcct contr = contrInquirer.findContrByContrNo(loan.getLoanAcctNo());

		// 缓存所有锁定码 过滤掉0-9的账龄锁定码
		Map<String, String> allBlockMap = this.getAllBlockMap();
		// 得到借据上除账龄以外的锁定码
		Map<String, String> loanSelectMap = this.getSelectMap(loan.getBlockCode());
		// 得到合同上除账龄以外的锁定码
		Map<String, String> contrSelectMap = this.getSelectMap(contr.getBlockCode());

		Map<String, BlockCode> blockCodeMap = unifiedParameterFacility.retrieveParameterObject(BlockCode.class);
		map.put("blockCodeMap", json.serializerNoType(blockCodeMap));
		map.put("billNo", loan.getBillNo());
		map.put("contrNo", contr.getLoanAcctNo());

		map.put("allBlockMap", json.serializerNoType(allBlockMap));
		map.put("loanSelectMap", json.serializerNoType(loanSelectMap));
		map.put("contrSelectMap", json.serializerNoType(contrSelectMap));
		return map;
	}

	private Map<String, String> getAllBlockMap() {
		Map<String, String> map = new LinkedHashMap<String, String>();

		Map<String, BlockCode> blockCodeMap = unifiedParameterFacility.retrieveParameterObject(BlockCode.class);

		if (blockCodeMap != null && !blockCodeMap.isEmpty()) {
			for (BlockCode blockCode : blockCodeMap.values()) {
				if (!Constants.FILTER_AGECD.contains(blockCode.blockCode)) {
					map.put(blockCode.blockCode, blockCode.description);
				}
			}
		}

		return map;
	}

	private Map<String, String> getSelectMap(String blockCode) {
		Map<String, String> map = new LinkedHashMap<String, String>();

		if (KC.string.isNotBlank(blockCode)) {
			char[] chars = blockCode.toCharArray();
			for (char c : chars) {
				if (!Constants.FILTER_AGECD.contains(String.valueOf(c))) {
					map.put(String.valueOf(c), "");
				}
			}
		}

		return map;
	}

	@Override
	@Transactional
	public void saveCode(BlockCodeItem item) throws Exception {
		ClsLoan loan = loanInquirer.findLoanByBillNo(item.getBillNo());
		ClsLoanAcct contr = contrInquirer.findContrByContrNo(item.getContrNo());

		logger.info("锁定码维护,修改人:[{}],合同号:[{}],原合同锁定码:[{}],借据号:[{}],原借据号锁定码:[{}].", KC.threadLocal.getUserName(),
				contr.getLoanAcctNo(), contr.getBlockCode(), loan.getBillNo(), loan.getBlockCode());

		loan.setBlockCode(this.dealCode(loan.getBlockCode(), item.getLoanSelectData()));
		contr.setBlockCode(this.dealCode(contr.getBlockCode(), item.getContrSelectData()));

		em.merge(loan);
		em.merge(contr);

		logger.info("锁定码维护,修改人:[{}],合同号:[{}],现合同锁定码:[{}],借据号:[{}],现借据号锁定码:[{}].", KC.threadLocal.getUserName(),
				contr.getLoanAcctNo(), contr.getBlockCode(), loan.getBillNo(), loan.getBlockCode());
	}

	private String dealCode(String preBlockCode, String selectData) {

		if (KC.string.isBlank(preBlockCode)) {
			if (KC.string.isBlank(selectData)) {
				return null;
			} else {
				return selectData;
			}
		}

		String concatCode = new String();

		char[] chars = preBlockCode.toCharArray();
		for (char c : chars) { // 如果存在原账龄锁定码 先拼上去
			if (Constants.FILTER_AGECD.contains(String.valueOf(c))) {
				concatCode += c;
			}
		}

		return KC.string.isBlank(concatCode) ? selectData : concatCode + selectData;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see cn.sunline.cls.base.surface.loanManage.ClsLoanSurface#
	 * checkHasJourneyOrder(java.lang.String)
	 */
	@Override
	public Boolean checkHasJourneyOrder(String billNo) throws Exception {
		return orderManager.hasJourneyOrder(billNo);
	}

	@Override
	public Map<String, String> initTxnApllyPage(String billNo) {
		Map<String, String> map = new LinkedHashMap<String, String>();
		ClsLoan loan = new JPAQueryFactory(em).select(qClsLoan).from(qClsLoan)
				.where(qClsLoan.billNo.eq(billNo)).fetchOne();
		map.put("queryContrNo", loan.getLoanAcctNo());
		map.put("queryBillNo", loan.getBillNo());
		return map;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cn.sunline.cls.base.surface.loanManage.ClsLoanSurface#saveTxnAdjReg(cn.
	 * sunline.cls.base.surface.loanManage.item.TxnAdjRegParam)
	 */
	@Override
	public void saveTxnAdjReg(TxnAdjRegParam param) throws Exception {
		logger.debug("调账申请开始...");

		if (!txnAdjManager.isCanAdj(param.getBillNo(), param.getCurrTerm())) {
			throw new ProcessException("不允许调整该期");
		}

		ClsTxnAdjReg clsTxnAdjReg = new ClsTxnAdjReg();
		clsTxnAdjReg.setOrg(KC.threadLocal.getCurrentOrg());
		clsTxnAdjReg.setBillNo(param.getBillNo());
		clsTxnAdjReg.setTermNo(param.getCurrTerm());
		clsTxnAdjReg.setApplyMemo(param.getApplyMemo());
		clsTxnAdjReg.setApplyTime(systemStatusService.getSystemStatus().getBizDateTime());
		clsTxnAdjReg.setAuditResult(AuditResult.U);
		clsTxnAdjReg.setTxnAdjStatus(TxnAdjStatus.U);
		clsTxnAdjReg.setIsNeedAudit(Indicator.Y);
		clsTxnAdjReg.setTxnCode(TxnCode.valueOf(param.getTxnCode()));
		clsTxnAdjReg.setTxnDesc(clsTxnAdjReg.getTxnCode().getDesc());
		clsTxnAdjReg.setTxnAmt(param.getTxnAmt());
		clsTxnAdjReg.setApplyUserId(KC.threadLocal.getUserId());
		clsTxnAdjReg.setApplyUserName(KC.threadLocal.getUserName());
		if (KC.string.isBlank(param.getBnpType())) {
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

	/*
	 * (non-Javadoc)
	 * 
	 * @see cn.sunline.cls.surface.api.trade.getCradPackage#getCradPackage(java.
	 * lang.String)
	 */
	public String getCradPackage(String billNo) {
		ClsLoan clsLoan = new JPAQueryFactory(em).select(qClsLoan).from(qClsLoan).where(qClsLoan.billNo.eq(billNo))
				.fetchOne();
		if (null == clsLoan) {
			logger.debug("借据信息查询失败，参数billNo={}", billNo);
			throw new ProcessException("借据信息查询失败，参数billNo=" + billNo);
		}
		// 查询产品
		Product product = unifiedParameterFacility.retrieveParameterObject(clsLoan.getProductCd(), Product.class);
		if (null == product) {
			logger.debug("产品信息查询失败，参数productCd={}", clsLoan.getProductCd());
			throw new ProcessException("客户信息查询失败，参数productCd=" + clsLoan.getProductCd());
		}
		StringBuilder sb = new StringBuilder();
		sb.append("[");
		try {
			// 查找银行卡信息
//			List<ClsCustCard> cardArray = cardInquirer.findAllBindDdCards(product, clsLoan.getCustId(),
//					clsLoan.getLoanAcctNo());
//			for (ClsCustCard clsCustCard : cardArray) {
//				sb.append("{");
//				sb.append("\"name\":\"" + clsCustCard.getBankName() + "\",\"no\":\"" + clsCustCard.getCardNo() + "\"");
//				sb.append("},");
//			}
		} catch (Exception e) {
			throw new ProcessException("查询客户卡包数据异常" + e.getMessage());
		}
		// 银行卡json字符串拼接
		String cardJson = sb.append("]").toString();
		if (cardJson.length() > 2) {
			cardJson = cardJson.substring(0, cardJson.lastIndexOf(",")) + "]";
		}
		return cardJson;
	}

	/* (non-Javadoc)
	 * @see cn.sunline.cls.base.surface.loanManage.ClsLoanSurface#fiveTierData(java.lang.String)
	 */
	@Override
	public Map<String, String> fiveTierData(String billNo) {
		Map<String, String> map = new LinkedHashMap<String, String>();
		ClsLoan loan = new JPAQueryFactory(em).select(qClsLoan)
				.from(qClsLoan)
				.where(qClsLoan.isNotNull(),qClsLoan.billNo.eq(billNo))
				.fetchOne();
		map.put("contrNo", loan.getLoanAcctNo());
		map.put("fiveTierAuto", loan.getFiveTierAuto()==null?null:loan.getFiveTierAuto()+"");
		map.put("billNo", billNo);
		return map;
	}

	/* (non-Javadoc)
	 * @see cn.sunline.cls.base.surface.loanManage.ClsLoanSurface#getClsLoan(java.lang.String)
	 */
	@Override
	public ClsLoan getClsLoan(String billNo) {
		return rClsLoan.findByBillNo(billNo);
	}

	/* (non-Javadoc)
	 * @see cn.sunline.cls.base.surface.loanManage.ClsLoanSurface#save(cn.sunline.cls.infrastructure.model.bo.BClsLoan)
	 */
	@Override
	public void save(ClsLoan clsLoan) {
		if(clsLoan == null){
			RespCode.E_001.exception("保存五级分类失败，未找到借据");
		}
		ClsLoan oldLoan = rClsLoan.findByBillNo(clsLoan.getBillNo());
		FiveTier oldFiveTier=oldLoan.getFiveTierManual();
		FiveTier newFiveTier=clsLoan.getFiveTierManual();
		if(clsLoan.getFiveTierManual().compareTo(clsLoan.getFiveTierAuto()) >0){
			clsLoan.setFiveTier(clsLoan.getFiveTierManual());
		}else{
			clsLoan.setFiveTier(clsLoan.getFiveTierAuto());
		}
		rClsLoan.save(clsLoan);
		
		//记录事件
		if(oldFiveTier!=newFiveTier){
			String memo = "人工修改五级分类, 由["+oldLoan.getFiveTierManual()==null?"无":oldFiveTier+"]修改为["+newFiveTier+"]";
			loanManager.saveLoanEvent(oldLoan, LoanEventConstants.FIVE_TIER, systemStatusService.getSystemStatus().getBizDateTime(), memo);
		}
	}

	@Override
	public Map<String, BlockCode> queryCodeExcludeC() throws Exception {
		Map<String, BlockCode> blockCodeMap = unifiedParameterFacility.retrieveParameterObject(BlockCode.class);
		// 缓存所有锁定码 过滤掉0-9的账龄锁定码
		 Iterator<Entry<String, BlockCode>> iterator = blockCodeMap.entrySet().iterator();
		 while(iterator.hasNext()){
			 Map.Entry<String, BlockCode> next = iterator.next();
			 if(next.getKey().equals("C")){
				 iterator.remove();
			 }
			 if(Constants.FILTER_AGECD.contains(next.getKey())){
				 iterator.remove();
				}
		 }
		return blockCodeMap;
	}
}
