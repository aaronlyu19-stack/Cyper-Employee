package cn.sunline.cls.own.service.tnq.contract;



import static cn.sunline.cls.base.facility.constants.Constants.RESULT_SCALE;
import static cn.sunline.cls.base.facility.constants.Constants.ROUNDING_MODE;
import static cn.sunline.cls.base.facility.constants.Constants.TERM_FEE_SPLIT;
import static cn.sunline.cls.base.service.tnq.contract.TNQContractConstants.QUERY_LOAN_COUNT;
import static cn.sunline.cls.param.constants.BucketConstants.*;
import static cn.sunline.cls.param.constants.BucketConstants.GUARANTEE_FEE;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.config.LoanInfoQueryCopyConfig;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.query.NegotiateInquirer;
import cn.sunline.cls.base.facility.util.Calculator;
import cn.sunline.cls.base.facility.query.arch.ClsTermQueryService;
import cn.sunline.cls.base.facility.util.MathUtil;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.service.delegator.AssetAccountDelegator;
import cn.sunline.cls.param.enums.TagType;
import cn.sunline.common.enums.Indicator;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.base.facility.loan.BnpManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.service.api.comm.loan.proto.ContractInfo;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanBnpItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanInfoItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTermItem;
import cn.sunline.cls.base.service.api.tnq.proto.TNQContractReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQContractResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.KC;
import cn.sunline.dbs.KD;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.api.pp.protocol.LoanExtBo;


/**
 * 合同详情接口
 * Part2 组装返回报文
 *
 * @author chenpengyu 13526652680
 * 2017年4月18日 下午8:07:18
 */
public class TNQContractProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TNQContractReq, TNQContractResp>> {
	public Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private LoanInquirer loanInquirer;
	@Autowired
	private TermManager termManager;
	@Autowired
	private BnpManager bnpManager;
	@Autowired
	private UnifiedParameterFacility unifiedParameterFacility;
	@Autowired
	private ClsTermQueryService clsTermQueryService;
	@Autowired
	private LoanCoreAppConfig appConfig;
	@Autowired
	private AssetAccountDelegator assetAccountDelegator;
	@Autowired
	private LoanCoreAppConfig loanCoreAppConfig;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private NegotiateInquirer negotiateInquirer;

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	private QClsLoanAcct qClsContract = QClsLoanAcct.clsLoanAcct;
	private QClsLoan qClsLoan = QClsLoan.clsLoan;

	@Override
	public ExecuteStatus process(ClsTxnContext<TNQContractReq, TNQContractResp> context) {
		// 1、 获取req
		TNQContractReq req = context.getReqInfo();
		TNQContractResp resp = context.getRespInfo();
		List<ContractInfo> res = new ArrayList<ContractInfo>();

		// 强制走聚合查询
		LoanInfoQueryCopyConfig loanInfoQueryCopyConfig = loanCoreAppConfig.getLoanInfoQueryCopyConfig();
		if (loanInfoQueryCopyConfig.checkForceAggrQuery(req.getUid())) {
			return ExecuteStatus.CONTINUE;
		}
		
		// 扩展字段，如果传值为LOAN时查询loan的数量,直接返回
		if (QUERY_LOAN_COUNT.equals(req.getExtendField())) {
			Long loanCount = this.fetchLoanCount(req);
			resp.setLoanCount(loanCount);
			context.setRespInfo(resp);
			return ExecuteStatus.CONTINUE;
		}
		
		//数据维度
		String range = req.getRange();

		List<ClsLoanAcct> contrs = null;
		// 2、 加载contr
		BooleanBuilder bb = makeWhere(req);	

		List<ClsLoan> clsLoanList = null;
		if("C".equals(range)) {
			contrs = KD.jpaQueryFactory(em).select(qClsContract).from(qClsContract).where(bb).fetch();
		}else {
			List<String> loanAcctNos = KD.jpaQueryFactory(em).select(qClsLoan.loanAcctNo).distinct().from(qClsLoan).where(bb).fetch(); 
			BooleanBuilder bc = makeWhereBc(req);	
			contrs = KD.jpaQueryFactory(em).select(qClsContract).from(qClsContract).where(qClsContract.loanAcctNo.in(loanAcctNos),bc).fetch();
		}
		
		
		// 无合同直接返回
		if (contrs == null || contrs.isEmpty()) {
			resp.setRespDesc("无对应合同信息");
			return ExecuteStatus.STOP;
		}
		contrs.sort(Comparator.comparing(ClsLoanAcct::getId));
		
		Map<String, List<ClsTerm>> termMap = null;                //该合同所有期供		key = billNo
		Map<String, List<ClsTermFee>> termFeeMap = null;        //该合同所有BNP		key = billNo + termNo
		Map<String, List<ClsLoanFeeDef>> loanFeeDef = null; 
		Map<String, ClsLoanTag> loanTagMap = null; // 	key = billNo
		Map<String, ClsTermTag> termTagMap = null; // 	key = termId
		Map<String, ClsTermExt> termExtMap = null; // 	key = termId
		Map<String,Product> productAll =null;
		Map<String, ClsLoanExt> loanExtMap = null;                //		key = billNo
		Map<String, List<ClsNegotiateFlow>> negotiateFlowMap = null;
		if(!"C".equals(range)) {
			ArrayList<String> loanAcctNos = new ArrayList<String>();
			for (int i=0;i<contrs.size();i++) {
				loanAcctNos.add(contrs.get(i).getLoanAcctNo());
			}
			clsLoanList  = KD.jpaQueryFactory(em).select(qClsLoan).from(qClsLoan).where(qClsLoan.loanAcctNo.in(loanAcctNos),bb).fetch();
			clsLoanList.sort(Comparator.comparing(ClsLoan::getId));
			ArrayList<String> billNos = new ArrayList<String>();
			for (int i=0;i<clsLoanList.size();i++) {
				billNos.add(clsLoanList.get(i).getBillNo());
			}
			
			loanTagMap = loanInquirer.findClsLoanTagByBillNos(billNos);
			productAll =unifiedParameterFacility.retrieveParameterObject(Product.class);
			loanExtMap = loanInquirer.findClsLoanExtByBillNos(billNos);
			termMap = clsTermQueryService.queryTermMapByBillNos(clsLoanList);
			if("T".equals(range)) {
				termTagMap = loanInquirer.findClsTermTagByBillNos(billNos);
				termExtMap = loanInquirer.findClsTermExtByBillNos(billNos);
				
			}
			
			if("B".equals(range)) {
				termFeeMap = loanInquirer.findTermFeeMapByBillNos(billNos);
				loanFeeDef = loanInquirer.findLoanFeeDefByBillNos(billNos);
				termTagMap = loanInquirer.findClsTermTagByBillNos(billNos);
				termExtMap = loanInquirer.findClsTermExtByBillNos(billNos);
				
			}
			// 加载协商还款数据
			final List<String> uids = contrs.stream().map(ClsLoanAcct::getUid).distinct().collect(Collectors.toList());
			negotiateFlowMap = negotiateInquirer.queryClsNegotiateFlowMap(uids, billNos);
		}
		String canRepay = req.getCanRepay();
		for (ClsLoanAcct contr : contrs) {  //拿到需要返回的合同后开始搞事情
			//----------------该合同所有数据都已拿到 开始组装 ContractInfo 返回体并保存到 res 里----------------
			ContractInfo info = new ContractInfo();

			//业务数据赋值 商品订单的数据也在这里赋
			info = this.setValues(info, contr, range, clsLoanList, termMap, termFeeMap, loanFeeDef,loanTagMap,termTagMap, context.getProcessDate(),productAll,loanExtMap,termExtMap,canRepay, negotiateFlowMap);
			res.add(info);
		}
		
		resp.setContrList(res);
		context.setRespInfo(resp);
		
		return ExecuteStatus.CONTINUE;
	}

	/**
	 * 根据查询条件查询loan的数量
	 * @param req
	 * @return
	 */
	private Long fetchLoanCount(TNQContractReq req) {
		BooleanExpression expression = qClsLoan.uid.eq(req.getUid());
		if (!CollectionUtils.isEmpty(req.getBusinessTypes())) {
			expression = expression.and(qClsLoan.businessType.in(req.getBusinessTypes()));
		}
		if (!CollectionUtils.isEmpty(req.getStatuses())) {
			expression = expression.and(qClsLoan.loanStatus.in(req.getStatuses()));
		}
		
		return new JPAQueryFactory(em).select(qClsLoan.id).from(qClsLoan).where(expression).fetchCount();
	}


	/**
	 * 构建合同查询  where条件
	 * @param req
	 * @return
	 */
	private BooleanBuilder makeWhere(TNQContractReq req) {
		BooleanBuilder bb = new BooleanBuilder();
		
		if("C".equals(req.getRange())) {
			if(StringUtils.isNotBlank((req.getUid()))) {
				bb.and(qClsContract.uid.eq(req.getUid()));
			}
			if(StringUtils.isNotBlank((req.getChannel()))) {
				bb.and(qClsContract.channel.eq(req.getChannel()));
			}
			if(!CollectionUtils.isEmpty(req.getBusinessTypes())) {
				List<String> productGroupCds = req.getBusinessTypes().stream()
						.map(assetAccountDelegator::queryProductGroupCd)
						.filter(org.apache.commons.collections.CollectionUtils::isNotEmpty)
						.flatMap(Collection::parallelStream)
						.distinct()
						.collect(Collectors.toList());
				if (!CollectionUtils.isEmpty(productGroupCds)) {
					if (CollectionUtils.isEmpty(req.getProductGroupCd())) {
						req.setProductGroupCd(productGroupCds);
					} else {
						req.getProductGroupCd().addAll(productGroupCds);
					}
				}
			}
			if(req.getProductGroupCd()!=null&&!req.getProductGroupCd().isEmpty()) {
				bb.and(qClsContract.productGroupCd.in(req.getProductGroupCd()));
			}
		}
		
		
		if(!"C".equals(req.getRange())) {
			if(StringUtils.isNotBlank((req.getUid()))) {
				bb.and(qClsLoan.uid.eq(req.getUid()));
			}
			
			if(req.getBillNos()!=null&&!req.getBillNos().isEmpty()) {
				bb.and(qClsLoan.billNo.in(req.getBillNos()));
			}
			if(req.getCusOrderNos()!=null&&!req.getCusOrderNos().isEmpty()) {
				bb.and(qClsLoan.cusOrderNo.in(req.getCusOrderNos()));
			}
			
			if(req.getBanks()!=null&&!req.getBanks().isEmpty()) {
				bb.and(qClsLoan.bank.in(req.getBanks()));
			}
			if(req.getBusinessTypes()!=null&&!req.getBusinessTypes().isEmpty()) {
				bb.and(qClsLoan.businessType.in(req.getBusinessTypes()));
			}
			if(req.getStatuses()!=null&&!req.getStatuses().isEmpty()) {
				bb.and(qClsLoan.loanStatus.in(req.getStatuses()));
			}
			if(StringUtils.isNotBlank((req.getExBizOrderId()))) {
				bb.and(qClsLoan.exBizOrderId.eq(req.getExBizOrderId()));
			}
		}
		return bb;
	}
	
	/**
	 * 构建合同查询  where条件
	 * @param req
	 * @return
	 */
	private BooleanBuilder makeWhereBc(TNQContractReq req) {
		BooleanBuilder bc = new BooleanBuilder();
		
		if(StringUtils.isNotBlank((req.getChannel()))) {
			bc.and(qClsContract.channel.eq(req.getChannel()));
		}
		if(!CollectionUtils.isEmpty(req.getBusinessTypes())) {
			List<String> productGroupCds = req.getBusinessTypes().stream()
					.map(assetAccountDelegator::queryProductGroupCd)
					.filter(org.apache.commons.collections.CollectionUtils::isNotEmpty)
					.flatMap(Collection::parallelStream)
					.distinct()
					.collect(Collectors.toList());
			if (!CollectionUtils.isEmpty(productGroupCds)) {
				if (CollectionUtils.isEmpty(req.getProductGroupCd())) {
					req.setProductGroupCd(productGroupCds);
				} else {
					req.getProductGroupCd().addAll(productGroupCds);
				}
			}
		}
		if(req.getProductGroupCd()!=null&&!req.getProductGroupCd().isEmpty()) {
			bc.and(qClsContract.productGroupCd.in(req.getProductGroupCd()));
		}
		return bc;
	}


		/**
		 * 给定合同信息，根据提供的各种业务数据对其进行赋值。
		 *
		 * @param info 合同信息对象，是最终填充数据的对象。
		 * @param contr 贷款账户信息，提供贷款账户级别的数据。
		 * @param range 数据范围标识，决定数据处理的精细程度（合同级、借据级、期供级或BNP级）。
		 * @param clsLoanList 借据列表，用于处理借据级数据。
		 * @param termMap 期供映射，用于根据借据编号获取相应的期供列表。
		 * @param termFeeMap 期供费用映射，用于获取特定期供的费用信息。
		 * @param loanFeeDefMap 贷款费用定义映射，提供贷款费用相关数据。
		 * @param loanTagMap 贷款标签映射，用于关联贷款与标签。
		 * @param termTagMap 期供标签映射，用于关联期供与标签。
		 * @param processDate 处理日期，用于确定数据的有效性。
		 * @param productAll 产品信息全集，提供产品相关数据。
		 * @param loanExtMap 贷款扩展信息映射，用于获取贷款的额外信息。
		 * @param termExtMap 期供扩展信息映射，用于获取期供的额外信息。
		 * @param canRepay 是否允许还款的标识。
		 * @param negotiateFlowMap 谈判流程映射，用于处理谈判流程相关的数据。
		 * @return 填充后的合同信息对象。
		 */
		private ContractInfo setValues(ContractInfo info, ClsLoanAcct contr, String range,
									   List<ClsLoan> clsLoanList, Map<String, List<ClsTerm>> termMap, Map<String, List<ClsTermFee>> termFeeMap,
									   Map<String, List<ClsLoanFeeDef>> loanFeeDefMap, Map<String, ClsLoanTag> loanTagMap,
									   Map<String, ClsTermTag> termTagMap, Date processDate, Map<String, Product> productAll,
									   Map<String, ClsLoanExt> loanExtMap, Map<String, ClsTermExt> termExtMap, String canRepay,
									   Map<String, List<ClsNegotiateFlow>> negotiateFlowMap) {

			//合同级数据赋值
			this.setContrInfo(info, contr);
			

			if (range.equals("L") || range.equals("T") || range.equals("B")) {  //如果请求借据级明细则处理
				
				List<LoanInfoItem> loanItemResList = new ArrayList<LoanInfoItem>();
				
				if (clsLoanList != null && clsLoanList.size() > 0) {
//					Set<String> products = clsLoanList.stream().map(ClsLoan::getProductCd).collect(Collectors.toSet());
					
					for (ClsLoan clsLoan : clsLoanList) {
						if(null!=clsLoan) {
							if(!clsLoan.getLoanAcctNo().equals(contr.getLoanAcctNo())) {
								continue;
							}
							ClsLoanTag loanTag = loanTagMap.get(clsLoan.getBillNo());
							if (Indicator.Y.name().equals(canRepay) && !this.checkLoanCanRepay(clsLoan,loanTag)) {
								continue;
							}
							LoanInfoItem loanItemRes = new LoanInfoItem();
							BigDecimal overDueAmt =BigDecimal.ZERO;
							BigDecimal overDueInt =BigDecimal.ZERO;  //逾期利息
							BigDecimal overDuePen =BigDecimal.ZERO;	 //逾期罚息
							BigDecimal duePen =BigDecimal.ZERO;	 //利息

							Product product = productAll.get(clsLoan.getProductCd());
							

							ClsLoanExt loanExt = loanExtMap.get(clsLoan.getBillNo());
							List<ClsTerm> clsTermList = new ArrayList<>();
							if(MapUtils.isNotEmpty(termMap)){
								clsTermList = termMap.get(clsLoan.getBillNo());
							}
							//借据级数据赋值
							loanItemRes = this.setLoanInfo(loanItemRes, clsLoan,processDate,product,loanTag,loanExt, clsTermList, negotiateFlowMap);

							if (range.equals("T") || range.equals("B")) {  //如果请求期供级明细则处理

								List<LoanTermItem> termResList = new ArrayList<LoanTermItem>();

								if (clsTermList != null && clsTermList.size() > 0) {
									for (ClsTerm clsTerm : clsTermList) {
										LoanTermItem termRes = new LoanTermItem();

										//如果为贷款终止，贷款终止的借据因已结息，累计罚息清零。罚息取值当期罚息
										if(clsLoan.getLoanStatus() == LoanStatus.T){
											clsTerm.setAcruPen(clsTerm.getCtdPen());
										}
										
										ClsTermTag termTag = termTagMap.get(clsTerm.getBillNo() + clsTerm.getTermId());
										ClsTermExt clsTermExt = termExtMap.get(clsTerm.getBillNo() + clsTerm.getTermId());

										
										//期供级数据赋值
										termRes = this.setTermInfo(termRes, clsTerm, termTag,processDate, clsTermExt);

										//BNP级数据赋值
										if (range.equals("B")) {  //如果请求BNP级明细则处理
											// termRes = this.setBnpList(termRes, clsTerm.getBillNo(), clsTerm, termFeeMap, loanFeeDefMap);
											termRes = this.setBnpList(clsTerm.getBillNo(), termRes, clsTerm, termFeeMap, loanFeeDefMap, processDate, clsTermExt, loanItemRes);
										}
										overDueAmt = overDueAmt.add(termRes.getOverDueAmt());
										if(TermStatus.O.equals(termRes.getTermStatus())) {
											for(LoanBnpItem bnp:termRes.getBnpList()) {
												if(bnp.getBnpType().equals("INTEREST")){ //利息
													duePen =duePen.add(bnp.getOverDueAmt());
												}else if(bnp.getBnpType().equals("INTEREST_DELAY")){
													overDueInt = overDueInt.add(bnp.getOverDueAmt());
												}else if(bnp.getBnpType().equals("PENALTY")){
													overDuePen = overDuePen.add(bnp.getOverDueAmt());
												}
											}
										}
										
										termResList.add(termRes);
									}
									loanItemRes.setOverDueAmt(clsLoan.getOverDueAmt());
									loanItemRes.setOverDueInt(duePen.add(overDueInt));
									loanItemRes.setOverDuePen(overDuePen);
									loanItemRes.setOverDueAmcFee(clsLoan.getOverDueAmcFee());
									loanItemRes.setOverDueGuranteeFee(clsLoan.getOverDueGuaranteeFee());

									loanItemRes.setTermList(termResList);
								}
							}
							// ~ 设置子成分
							Optional.ofNullable(clsLoan.getSubComponentType()).filter(StringUtils::isNotBlank).map(s -> Arrays.asList(s.split(","))).ifPresent(loanItemRes::setSubComponentType);
							loanItemResList.add(loanItemRes);
						}
					}

					info.setLoanList(loanItemResList);
				}
			}

			return info;
		}

		//合同级数据赋值
		private ContractInfo setContrInfo(ContractInfo info, ClsLoanAcct contr) {
//			Product product = unifiedParameterFacility.retrieveParameterObject(contr.getProductCd(), Product.class);
			info.setContrNo(contr.getLoanAcctNo());
			info.setUid(contr.getUid());
			info.setStmtDay(contr.getStmtDay());
			info.setUid(contr.getUid());
			info.setProductGroupCd(contr.getProductGroupCd());
			info.setBlockCode(contr.getBlockCode());
			info.setSetupDate(contr.getSetupDate());
			info.setApplyDate(contr.getApplyDate());
			info.setSignDate(contr.getPurposeConfirmDate());    
			info.setIsValid(contr.getIsValid());
			info.setCustSource(contr.getCustSource());
			info.setGuarNo(contr.getGuarNo());
			info.setChannel(contr.getChannel());
			return info;
		}

		/**
		 * 借据级数据赋值
		 *
		 * @param loanItem 要赋值的贷款信息项对象
		 * @param loan 贷款信息对象
		 * @param processDate 处理日期
		 * @param product 产品信息对象
		 * @param loanTag 贷款标签对象
		 * @param loanExt 贷款扩展信息对象
		 * @param clsTermList 期次列表
		 * @param negotiateFlowMap 协商还款流程映射
		 * @return 赋值后的贷款信息项对象
		 */
		private LoanInfoItem setLoanInfo(LoanInfoItem loanItem, ClsLoan loan, Date processDate,Product product,ClsLoanTag loanTag,ClsLoanExt loanExt, List<ClsTerm> clsTermList, Map<String, List<ClsNegotiateFlow>> negotiateFlowMap) {
			loanItem.setBillNo(loan.getBillNo());
			loanItem.setCusOrderNo(loan.getCusOrderNo());
			loanItem.setExBizOrderId(loan.getExBizOrderId());
			loanItem.setProductGroupCd(loan.getProductGroupCd());
			loanItem.setProductCd(loan.getProductCd());
			if(product!=null) {
				loanItem.setProductName(product.productName);
			}
			
			if(StringUtils.isNotBlank(loan.getProductSubCd()) && loan.getProductSubCd().contains("|")){
				loanItem.setProductSubCd(loan.getProductSubCd().substring(loan.getProductSubCd().indexOf("|") + 1));
        	}
			loanItem.setBank(loan.getBank());
			loanItem.setLendFundCode(loan.getLendFundId());
			loanItem.setAssetId(loan.getAssetId());
			loanItem.setBusinessType(loan.getBusinessType());
			loanItem.setBankCardId(loan.getBankCardId());
			loanItem.setLoanTerm(loan.getLoanTerm());
			loanItem.setLoanPrin(loan.getLoanPrin());
			loanItem.setXfrOutPrin(loan.getXfrOutPrin());
			loanItem.setRepayMethod(loan.getRepayMethod());
			loanItem.setWithdrawAmt(loan.getWithdrawAmt());
			loanItem.setWithdrawDate(loan.getWithdrawDate());
			loanItem.setTermNo(loan.getTermNo());
			loanItem.setLoanStatus(loan.getLoanStatus());
			loanItem.setExceedStatus(loan.getOverDueStage());  					
			loanItem.setCurrBal(loan.getXfrOutPrin().add(loan.getOverDueAmt()));
			loanItem.setDepositBal(loan.getDepositBal());
			loanItem.setSettleReduceAmount(loan.getSettWavAmt());
			loanItem.setNextCycleDate(loan.getNextCycleDate());
			loanItem.setLastPaidDate(loan.getLastRepayDate());
			loanItem.setPaidOutDate(loan.getPaidOutDate());
			loanItem.setCutOverDueStage(loan.getCutOverDueStage());// 日终逾期阶段 20200611新增返回字段
			loanItem.setOverDueDate(loan.getOverDueDate());
			loanItem.setOverDueTerm(loan.getOverDueTerm());
			loanItem.setOverDueDays(loan.getOverdueDays());
			loanItem.setOverDuePrin(loan.getOverDuePrin());
			loanItem.setOverDueInt(loan.getOverDueInt());
			loanItem.setOverDueGuranteeFee(loan.getOverDueGuaranteeFee());
			loanItem.setOverDuePen(loan.getOverDuePen());
			loanItem.setOverDueMulctFee(loan.getOverDueMulctFee());
			loanItem.setOverDueLateFee(loan.getOverDueLateFee());
			loanItem.setOverDueTxnFee(loan.getOverDueTxnFee());
			loanItem.setOverDueServFee(loan.getOverDueLoanServFee().add(loan.getOverDueTermServFee()).add(loan.getOverDueFee()));
			loanItem.setOverDueAmt(loan.getOverDueAmt());
			loanItem.setGuaranteeFee(loanManager.queryLoanBnqSchdAmt(clsTermList, GUARANTEE_FEE));
			loanItem.setUpaidGuarnteeFee(loanManager.queryLoanBnqUnpaidAmt(clsTermList, GUARANTEE_FEE));
			loanItem.setExpireDate(loan.getExpireDate());
			loanItem.setReturnAmt(loan.getReturnAmt());
			loanItem.setReturnCnt(loan.getReturnCnt());
			loanItem.setSchRefundAmt(loan.getSchRefundAmt());
			loanItem.setTotRefundAmt(loan.getTotRefundAmt());
			// 20200616新增累计补偿退款金额
			loanItem.setTotCompensateRefund(loan.getTotCompensateRefund());
			if(loan.getTotRefundAmt()!=null&&loan.getTotRefundAmt().compareTo(BigDecimal.ZERO)==1) {
				loanItem.setRefund(true);
			}else {
				loanItem.setRefund(false);
			}
			loanItem.setCouponId(loan.getCoupInfo());  
			loanItem.setInterestRate(loan.getIntRate());
			loanItem.setInterestRatePeriod(loan.getIntRatePeriod());
			loanItem.setFundDepIntRate(loan.getFundDepIntRate());
			loanItem.setPenRate(loan.getPenRate());  
			loanItem.setRiskIntRate(loan.getRiskIntRate());
			loanItem.setFundCostIntRate(loan.getFundCostIntRate());  
			loanItem.setLoanType(loan.getLoanType());
			loanItem.setCalculationMethod(loan.getCalculationMethod());
			loanItem.setExtOrderType(loan.getExtOrderType());
			loanItem.setWhetherAmc(loan.getWhetherAmc());
			loanItem.setAmcCompany(loan.getAmcCompany());
			loanItem.setAmcFee(loan.getAmcFee());
			loanItem.setOverDueAmcFee(loan.getOverDueAmcFee());
			loanItem.setPaidAmcFee(loan.getPaidAmcFee());
			if(null != loanTag){
				loanItem.setProcessTagType(loanTag.getProcessTagType());
				loanItem.setProcessTagTime(loanTag.getProcessTagTime());
				loanItem.setProcessTagContent(loanTag.getProcessTagContent());
				loanItem.setHandleTagType(loanTag.getHandleTagType());
				loanItem.setHandleTagTime(loanTag.getHandleTagTime());
				loanItem.setHandleTagContent(loanTag.getHandleTagContent());	
			}
			loanItem.setPaidOutDate(loan.getPaidOutDate());
			loanItem.setFullRefundInd(loan.getFullRefundInd());
			loanItem.setCreatedAt(loan.getCreatedAt());
			loanItem.setUpdatedAt(loan.getUpdatedAt());
			loanItem.setChannel(loan.getChannel());
			
			// 未还金额
//			Map<Integer,ClsTerm> termMap = new HashMap<Integer, ClsTerm>();
//			for(ClsTerm term : termList){
//			if(termList!=null&&termList.size()>0) {
//					termMap.put(term.getTermNo(), term);
//				}
//			}
//			
//			loanItem.setUnpaidAmt(loanManager.unpaidAmt(loan, termMap));
			loanItem.setUnpaidAmt(loan.getUnpaidAmt());

			if(!Objects.isNull(loanExt)){
				loanItem.setLpr(loanExt.getLpr());
				loanItem.setUpperLimitOfRate(loanExt.getUpperLimitRate());

				LoanExtBo loanExtBo = JSONObject.parseObject(loanExt.getExtension(), LoanExtBo.class);
				loanItem.setLendConfigs(loanExtBo.getLendConfigs());
				loanItem.setSettleConfigs(loanExtBo.getSettleConfigs());
				loanItem.setPenaltyConfigs(loanExtBo.getPenaltyConfigs());
				loanItem.setCalculatorVersion(loanExtBo.getCalculatorVersionEnum());
				loanItem.setFundTag(loanExtBo.getFundTag());
				/*if(Constants.API_ASSET_MEITUAN.equals(loan.getChannel())){
					loanItem.setGuaranteeFee(loanExtBo.getLoanGuarFee());
				}*/
			}
			BigDecimal loanPrin = loan.getLoanPrin();
			if(!Objects.isNull(loanPrin)){
				String s = loanPrin.toString();
				int i = Integer.parseInt(s);
				//转化为年利率
				BigDecimal annualFeeRate = Calculator.calcYearIntRt(loan.getIntRate(), loan.getIntRatePeriod());
				BigDecimal month = new BigDecimal("12");
				BigDecimal interestAprRate = FunctionTools.calcMonthFeeRate(annualFeeRate, loan.getLoanTerm(), i).multiply(month);
				loanItem.setInterestAprRate(interestAprRate);
			}
            loanItem.setLastSettleDate(loan.getLastSettleDate());
			loanItem.setLastSettlePaidInt(loan.getLastSettlePaidInt());
			loanItem.setLastSettlePaidGuarFee(loan.getLastSettlePaidGuarFee());
			// 设置协商还款信息
			final ClsNegotiateFlow clsNegotiateFlow = negotiateInquirer.fetchClsNegotiateFlow(loanItem.getBillNo(), negotiateFlowMap);
			if (clsNegotiateFlow != null) {
				loanItem.setNegotiateStatus(clsNegotiateFlow.getNegotiateStatus().toString());
				loanItem.setNegotiateDate(clsNegotiateFlow.getNegotiateDate());
				loanItem.setNegotiateInvalidDate(clsNegotiateFlow.getNegotiateInvalidDate());
			}
			return loanItem;
		}
		
		
		//期供级数据赋值
		private LoanTermItem setTermInfo(LoanTermItem termRes, ClsTerm clsTerm, ClsTermTag termTag,Date processDate, ClsTermExt clsTermExt) {
			termRes.setTermId(clsTerm.getTermId());
			termRes.setTermNo(clsTerm.getTermNo().toString());
			termRes.setStmtNo(clsTerm.getStmtNo());
			termRes.setPmtDueDate(clsTerm.getPmtDueDate());
			termRes.setDeductType(clsTerm.getDeductType());
			if(TermStatus.S.equals(clsTerm.getTermStatus())) {  //已还款时  应还金额取 已还金额
				termRes.setSchdAmt(clsTerm.getPaidAmt());
			}
			else if(KC.date.truncatedDateCompareTo(processDate, clsTerm.getGraceDate()) > 0){   //宽限日外
				termRes.setSchdAmt(clsTerm.getSchdAmt().add(clsTerm.getAcruInt().setScale(RESULT_SCALE, ROUNDING_MODE))
						.add(clsTerm.getAcruPen().setScale(RESULT_SCALE, ROUNDING_MODE))
						.add(clsTerm.getAcruPenPurpose().setScale(RESULT_SCALE, ROUNDING_MODE))
						.add(clsTerm.getAcruComp().setScale(RESULT_SCALE, ROUNDING_MODE)));
			}else {
				termRes.setSchdAmt(clsTerm.getSchdAmt().add(clsTerm.getAcruIntDelay().setScale(RESULT_SCALE, ROUNDING_MODE)));
			}
			
			termRes.setPaidAmt(clsTerm.getPaidAmt());
			termRes.setReturnDepositBal(clsTerm.getReturnDepositBal());
			termRes.setOverDueAmt(termManager.getTermBalWithAcru(clsTerm, processDate));
			termRes.setWavAmt(clsTerm.getWavAmt());
			termRes.setCoupInt(clsTerm.getCoupInt());
			termRes.setCoupGuarFee(clsTerm.getCoupGuarFee());
			termRes.setAgeCd(clsTerm.getAgeCd());
			
			if(null != termTag){
				termRes.setProcessTagType(termTag.getProcessTagType());
				termRes.setProcessTagTime(termTag.getProcessTagTime());
				termRes.setProcessTagContent(termTag.getProcessTagContent());
				termRes.setHandleTagType(termTag.getHandleTagType());
				termRes.setHandleTagTime(termTag.getHandleTagTime());
				termRes.setHandleTagContent(termTag.getHandleTagContent());
			}
			
			termRes.setPaidOutDate(clsTerm.getPaidOutDate());
			termRes.setPaidOutTime(clsTerm.getPaidOutTime());
			termRes.setTermStatus(clsTerm.getTermStatus());
			termRes.setExceedStatus(clsTerm.getHstMaxOverdueStage()); // 20200617 ExceedStatus修改为历史最大逾期阶段返回
			termRes.setPayFlag(clsTerm.getPayFlag());// 20200709新增支付标识返回

			termRes.setCreatedAt(clsTerm.getCreatedAt());
			termRes.setUpdatedAt(clsTerm.getUpdatedAt());

			// amc
			termRes.setSchdTotAmcFeeAmt(clsTerm.getSchdTotalAmcFee());
			termRes.setUnpaidAmcFeeAmt(clsTerm.getUnpaidAmcFee());
			termRes.setPaidAmcFeeAmt(clsTerm.getPaidAmcFee());

			if (clsTermExt != null) {
				termRes.setSchdTotRebateAmt(Optional.ofNullable(clsTermExt.getSchdTotalRebateAmt()).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO));
				termRes.setRebatedAmt(Optional.ofNullable(clsTermExt.getRebatedAmt()).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO));
				termRes.setLeftRebateAmt(termRes.getSchdTotRebateAmt().subtract(termRes.getRebatedAmt()));
				termRes.setSchdTotRebateAmcFee(Optional.ofNullable(clsTermExt.getSchdTotalRebateAmcFee()).orElse(0));
				termRes.setRebatedAmcFee(Optional.ofNullable(clsTermExt.getRebatedAmcFee()).orElse(0));
				termRes.setLeftRebateAmcFee(MathUtil.subtract(termRes.getSchdTotRebateAmcFee(), termRes.getRebatedAmcFee()));
			} else {
				termRes.setSchdTotRebateAmt(BigDecimal.ZERO);
				termRes.setRebatedAmt(BigDecimal.ZERO);
				termRes.setLeftRebateAmt(BigDecimal.ZERO);
				termRes.setSchdTotRebateAmcFee(0);
				termRes.setRebatedAmcFee(0);
				termRes.setLeftRebateAmcFee(0);
			}
			return termRes;
		}
		
		//BNP级数据赋值
		private LoanTermItem setBnpList(String billNo, LoanTermItem termItem, ClsTerm term, Map<String, List<ClsTermFee>> termFeeMap, Map<String, List<ClsLoanFeeDef>> loanFeeDefMap, Date bizDate, ClsTermExt clsTermExt, LoanInfoItem loanItemRes) {
			List<ClsTermFee> termFeeList = termFeeMap.get(billNo + termItem.getTermNo().toString());
			Map<String, ClsTermFee> _termFeeMap = Maps.newLinkedHashMap();
			StringBuilder sb = new StringBuilder(20);
			if(termFeeList != null && termFeeList.size() > 0){// by mengpeng 加载termFee为空
				for (ClsTermFee termFee : termFeeList) {
					sb.setLength(0);
					_termFeeMap.put(sb.append(termFee.getTermNo()).append(TERM_FEE_SPLIT).append(termFee.getLoanFeeCd()).toString(), termFee);
				}
			}
			
			List<ClsLoanFeeDef> loanFeeDefList = loanFeeDefMap.get(billNo);

			List<LoanBnpItem> bnpList = new ArrayList<>();
			for (String bnpCode : bnpShuheTypes) {
				if (!Indicator.Y.name().equals(loanItemRes.getWhetherAmc()) && AMC_FEE.equals(bnpCode)) {
					continue;
				}
				LoanBnpItem loanBnpItem = new LoanBnpItem();
				loanBnpItem.setBnpType(bnpCode);
				loanBnpItem.setBnpName(bnpNameMap.get(bnpCode));
				loanBnpItem.setOverDueAmt(bnpManager.getDueBnpTypeBalWithAcru(term, _termFeeMap, bnpCode, false, bizDate));
				loanBnpItem.setSchdAmt(bnpManager.getTermSchdAmt(term, bnpCode));
				
				// 20200601新增schdTotAmt、unpaidAmt、refundAmt、adjAmt
				loanBnpItem.setSchdTotAmt(bnpManager.getTermSchdTotAmt(term, bnpCode));
				loanBnpItem.setRefundAmt(bnpManager.getTermRefundAmt(term, bnpCode));
				loanBnpItem.setUnpaidAmt(bnpManager.getTermUnpaidAmt(term, bnpCode));
				loanBnpItem.setAdjAmt(bnpManager.getTermAdjAmt(term, bnpCode));
				
				loanBnpItem.setPaidAmt(bnpManager.getPaidBnpBal(term, _termFeeMap, bnpCode));
				loanBnpItem.setWavAmt(bnpManager.getWaiveBnpBal(term, _termFeeMap, bnpCode));

				if (clsTermExt != null) {
					loanBnpItem.setSchdTotRebateAmt(bnpManager.getTermSchdRebateAmt(clsTermExt, bnpCode));
					loanBnpItem.setRebatedAmt(bnpManager.getTermRebatedAmt(clsTermExt, bnpCode));
					loanBnpItem.setLeftRebateAmt(bnpManager.getTermLeftRebateAmt(clsTermExt, bnpCode));
				} else {
					loanBnpItem.setSchdTotRebateAmt(BigDecimal.ZERO);
					loanBnpItem.setRebatedAmt(BigDecimal.ZERO);
					loanBnpItem.setLeftRebateAmt(BigDecimal.ZERO);
				}
				bnpList.add(loanBnpItem);
			}
			
			if(loanFeeDefList != null && loanFeeDefList.size() > 0){// by mengpeng 加载loanFeeDef为空
				for (ClsLoanFeeDef loanFeeDef : loanFeeDefList) {
					ClsTermFee termFee = _termFeeMap.get(termManager.getTermFeeKey(term.getTermNo(), loanFeeDef.getLoanFeeCd()));
					if(null!=termFee) {
						LoanBnpItem loanBnpItem = new LoanBnpItem();
						loanBnpItem.setBnpType(termFee.getLoanFeeCd());
						loanBnpItem.setBnpName(termFee.getLoanFeeName());
						loanBnpItem.setOverDueAmt(termFee.getCtdFeeAmt());
						loanBnpItem.setSchdAmt(termFee.getSchdFeeAmt());
						loanBnpItem.setPaidAmt(termFee.getPaidFeeAmt());
						loanBnpItem.setCouponAmt(termFee.getCoupFeeAmt());
						loanBnpItem.setWavAmt(termFee.getWavFeeAmt());
						bnpList.add(loanBnpItem);
					}
				}
			}
			
			termItem.setBnpList(bnpList);
			return termItem;
		}


	/**
	 * 订单状态是未结清并且未打出让标和预出让标
	 *
	 * @param clsLoanTag
	 * @return
	 */
	private boolean checkLoanCanRepay(ClsLoan clsLoan, ClsLoanTag clsLoanTag) {
		return LoanStatus.canRepayStatus().contains(clsLoan.getLoanStatus()) && !this.checkLoanSold(clsLoanTag);
	}

	/**
	 * 判断订单是否打了出让标和预出让标
	 *
	 * @param clsLoanTag
	 * @return
	 */
	private boolean checkLoanSold(ClsLoanTag clsLoanTag) {
		return clsLoanTag != null && (TagType.PRE_SOLD.name().equals(clsLoanTag.getProcessTagType()) || TagType.SOLD.name().equals(clsLoanTag.getHandleTagType()));
	}
}
