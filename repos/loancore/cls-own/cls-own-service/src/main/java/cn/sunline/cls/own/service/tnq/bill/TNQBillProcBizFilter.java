package cn.sunline.cls.own.service.tnq.bill;


import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.sunline.cls.base.facility.attach.WithdrawItem;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.config.LoanInfoQueryCopyConfig;
import cn.sunline.cls.base.facility.loan.BnpManager;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.query.NegotiateInquirer;
import cn.sunline.cls.base.facility.util.*;
import cn.sunline.cls.base.service.api.comm.loan.proto.*;
import cn.sunline.cls.base.facility.query.arch.ClsTermQueryService;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.*;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.api.pp.protocol.LoanExtBo;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Joiner;
import com.google.common.collect.Maps;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static cn.sunline.cls.base.facility.constants.Constants.*;
import static cn.sunline.cls.base.service.tnq.contract.TNQContractConstants.*;
import static cn.sunline.cls.param.constants.BucketConstants.*;


/**
 * 新合同详情接口
 * Part2 组装返回报文
 *
 * @author chenpengyu 13526652680
 * 2017年4月18日 下午8:07:18
 */
public class TNQBillProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TNQBillReq, TNQBillResp>> {
	public Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private LoanInquirer loanInquirer;
	@Autowired
	private TermManager termManager;
	@Autowired
	private BnpManager bnpManager;
	@Autowired
	private ClsTermQueryService clsTermQueryService;
	@Autowired
	private UnifiedParameterFacility unifiedParameterFacility;
	@Autowired
	private LoanCoreAppConfig loanCoreAppConfig;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private FundProxyUtils fundProxyUtils;
	@Autowired
	private NegotiateInquirer negotiateInquirer;

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	private QClsLoan qClsLoan = QClsLoan.clsLoan;
	private QClsLoanReg qClsLoanReg = QClsLoanReg.clsLoanReg;

	@Override
	public ExecuteStatus process(ClsTxnContext<TNQBillReq, TNQBillResp> context) {
		// 1、 获取req
		TNQBillReq req = context.getReqInfo();
		TNQBillResp resp = context.getRespInfo();

		// 强制走聚合查询
		LoanInfoQueryCopyConfig loanInfoQueryCopyConfig = loanCoreAppConfig.getLoanInfoQueryCopyConfig();
		if (loanInfoQueryCopyConfig.checkForceAggrQuery(req.getUid())) {
			return ExecuteStatus.CONTINUE;
		}

		//数据维度
		String range = req.getRange();
		//维度为LC时查询借据条数，只返回count，不返回loan数据，并直接返回
		if(QUERY_RANGE_LC.equals(range)){
			Long loanCount = this.fetchLoanCountNew(req);
			resp.setLoanCount(loanCount);
			context.setRespInfo(resp);
			return ExecuteStatus.CONTINUE;
		}

		//加载满足条件的借据信息
		List<ClsLoan> loanList = this.fetchClsLoan(req);
		List<ClsLoanReg> loanRegs = this.fetchClsLoanReg(req);
		ArrayList<String> billNos = new ArrayList<>();
		Set<String> uids = new LinkedHashSet<>();

		loanList.forEach(loan -> {
			billNos.add(loan.getBillNo());
			uids.add(loan.getUid());
		});
		loanRegs.forEach(loanReg -> {
			billNos.add(loanReg.getBillNo());
			uids.add(loanReg.getUid());
		});


		//初始化参数
		Map<String, List<ClsTerm>> termMap = null;                //该合同所有期供		key = billNo
		Map<String, ClsLoanTag> loanTagMap; // 	key = billNo
		Map<String, ClsLoanDef> loanDefMap = null; // 	key = billNo
		Map<String, ClsTermTag> termTagMap = null; // 	key = termId
		Map<String, ClsTermExt> termExtMap = null; // 	key = termId
		Map<String,Product> productAll;
		Map<String,ClsLoanExt> loanExtMap; // 	key = billNo
		Map<String, ClsLoanReg> loanRegMap;
		Map<String, List<ClsTermNegotiate>> termNegotiateMap = Maps.newHashMap();


		List<String> billNoList = loanList.stream().map(ClsLoan::getBillNo).distinct().collect(Collectors.toList());
		//如果为期供维度，加载数据
		if(QUERY_RANGE_T.equals(range)){
			termTagMap = loanInquirer.findClsTermTagByBillNos(billNoList);
			termExtMap = loanInquirer.findClsTermExtByBillNos(billNoList);
			termNegotiateMap = negotiateInquirer.queryClsTermNegotiateMap(uids, billNoList, Indicator.N.name());
		}
		//加载数据
		loanTagMap = loanInquirer.findClsLoanTagByBillNos(billNos);
		loanExtMap = loanInquirer.findClsLoanExtByBillNos(billNos);
		productAll =unifiedParameterFacility.retrieveParameterObject(Product.class);
		//获取放款成功订单对应的cls_loan_reg记录的createdAt时间 - 赋值给 新增的applyTime请款时间
		loanRegMap = loanInquirer.findClsLoanRegByBillNos(billNoList);

		//加载LoanDef
		if(loanRegs.size() !=0){
			loanDefMap =loanInquirer.findloanDefMapByLoanReg(uids, loanRegs);
		}
		termMap = clsTermQueryService.queryTermMapByBillNos(loanList);

		// 读取资金配置
		Map<String, LendRule> fundsLendRule = Maps.newHashMap();
		if (Indicator.Y.name().equals(req.getQueryGuaranteeInfo())) {
			fundsLendRule = fundProxyUtils.getFundsLendRule();
		}

		// 加载协商还款数据
		Map<String, List<ClsNegotiateFlow>> negotiateFlowMap = negotiateInquirer.queryClsNegotiateFlowMap(uids, billNoList);

		//数据赋值、封装
		List<LoanInfoNewItem> loanInfoNewItems = this.setValuesNew(range, loanList, loanRegs, termMap,
				loanTagMap, termTagMap, context.getProcessDate(), productAll,loanDefMap,loanExtMap, termExtMap, loanRegMap, fundsLendRule, negotiateFlowMap, termNegotiateMap);

		resp.setLoanList(loanInfoNewItems);
		context.setRespInfo(resp);
		return ExecuteStatus.CONTINUE;
	}

	/**
	 * 根据查询条件查询借据信息
	 * @param req
	 * @return
	 */
	private List<ClsLoan> fetchClsLoan(TNQBillReq req){
		List<ClsLoan> loanList = new ArrayList<>();
		BooleanBuilder expression = new BooleanBuilder();
		if(StringUtils.isNotBlank((req.getUid()))) {
			expression.and(qClsLoan.uid.eq(req.getUid()));
		}
		if (!CollectionUtils.isEmpty(req.getBusinessTypes())) {
			expression.and(qClsLoan.businessType.in(req.getBusinessTypes()));
		}
		if(req.getBillNos()!=null&&!req.getBillNos().isEmpty()) {
			expression.and(qClsLoan.billNo.in(req.getBillNos()));
		}
		if(req.getCusOrderNos()!=null&&!req.getCusOrderNos().isEmpty()) {
			expression.and(qClsLoan.cusOrderNo.in(req.getCusOrderNos()));
		}

		if(req.getBanks()!=null&&!req.getBanks().isEmpty()) {
			expression.and(qClsLoan.bank.in(req.getBanks()));
		}
		if(StringUtils.isNotBlank((req.getExBizOrderId()))) {
			expression.and(qClsLoan.exBizOrderId.eq(req.getExBizOrderId()));
		}
		if(StringUtils.isNotBlank((req.getChannel()))) {
			expression.and(qClsLoan.channel.eq(req.getChannel()));
		}
		if (!CollectionUtils.isEmpty(req.getStatuses())) {
			List<LoanStatus> loanStatuses =this.changeTypeLoanStatus(req.getStatuses());
			if(loanStatuses.size() != 0){
				expression.and(qClsLoan.loanStatus.in(loanStatuses));
				loanList = new JPAQueryFactory(em).select(qClsLoan).from(qClsLoan).where(expression).fetch();
			}
		}else{
			//查询除了F（失败）、P（处理中）的所有借据信息
			loanList = new JPAQueryFactory(em).select(qClsLoan).from(qClsLoan).where(expression).fetch();
		}
		return loanList;
	}

	/**
	 * 根据查询条件查询是否有F（失败）、P（处理中）的借据信息
	 */
	private List<ClsLoanReg> fetchClsLoanReg(TNQBillReq req){
		List<ClsLoanReg> loanRegs = new ArrayList<>();
		BooleanBuilder expressionLoanReg = new BooleanBuilder();
		if(StringUtils.isNotBlank((req.getUid()))) {
			expressionLoanReg.and(qClsLoanReg.uid.eq(req.getUid()));
		}
		if(req.getBillNos()!=null&&!req.getBillNos().isEmpty()) {
			expressionLoanReg.and(qClsLoanReg.billNo.in(req.getBillNos()));
		}
		if(req.getCusOrderNos()!=null&&!req.getCusOrderNos().isEmpty()) {
			expressionLoanReg.and(qClsLoanReg.cusOrderNo.in(req.getCusOrderNos()));
		}

		if(req.getBanks()!=null&&!req.getBanks().isEmpty()) {
			expressionLoanReg.and(qClsLoanReg.bank.in(req.getBanks()));
		}
		if(StringUtils.isNotBlank((req.getExBizOrderId()))) {
			expressionLoanReg.and(qClsLoanReg.exBizOrderId.eq(req.getExBizOrderId()));
		}
		if (!CollectionUtils.isEmpty(req.getBusinessTypes())) {
			expressionLoanReg.and(qClsLoanReg.businessType.in(req.getBusinessTypes()));
		}
		if(StringUtils.isNotBlank((req.getChannel()))) {
			expressionLoanReg.and(qClsLoanReg.channel.eq(req.getChannel()));
		}
		if(!CollectionUtils.isEmpty(req.getStatuses())){
			List<LoanRegStatus> loanRegStatuses = this.changeTypeLoanRegStatus(req.getStatuses());
			if(loanRegStatuses.size() !=0){
				loanRegs =new JPAQueryFactory(em).select(qClsLoanReg).from(qClsLoanReg)
						.where(expressionLoanReg.and(qClsLoanReg.loanRegStatus.in(loanRegStatuses))).fetch();
			}
		}else{
			//没有查询条件，默认查询LoanReg的F（失败）、P（处理中）状态时的数量
			loanRegs =new JPAQueryFactory(em).select(qClsLoanReg).from(qClsLoanReg)
					.where(expressionLoanReg.and(qClsLoanReg.loanRegStatus.in(LoanRegStatus.F,LoanRegStatus.P))).fetch();
		}
		return loanRegs;
	}

	/**
	 * 根据查询条件查询loan的数量
	 * @param req
	 * @return
	 */
	private Long fetchLoanCountNew(TNQBillReq req) {
		long count =0;
		BooleanBuilder expression = new BooleanBuilder();
		if(StringUtils.isNotBlank((req.getUid()))) {
			expression.and(qClsLoan.uid.eq(req.getUid()));
		}
		if (!CollectionUtils.isEmpty(req.getBusinessTypes())) {
			expression.and(qClsLoan.businessType.in(req.getBusinessTypes()));
		}
		if(req.getBillNos()!=null&&!req.getBillNos().isEmpty()) {
			expression.and(qClsLoan.billNo.in(req.getBillNos()));
		}
		if(req.getCusOrderNos()!=null&&!req.getCusOrderNos().isEmpty()) {
			expression.and(qClsLoan.cusOrderNo.in(req.getCusOrderNos()));
		}

		if(req.getBanks()!=null&&!req.getBanks().isEmpty()) {
			expression.and(qClsLoan.bank.in(req.getBanks()));
		}
		if(StringUtils.isNotBlank((req.getExBizOrderId()))) {
			expression.and(qClsLoan.exBizOrderId.eq(req.getExBizOrderId()));
		}
		if (!CollectionUtils.isEmpty(req.getBusinessTypes())) {
			expression.and(qClsLoan.businessType.in(req.getBusinessTypes()));
		}
		if(StringUtils.isNotBlank((req.getChannel()))) {
			expression.and(qClsLoan.channel.eq(req.getChannel()));
		}
		if (!CollectionUtils.isEmpty(req.getStatuses())) {
			List<LoanStatus> loanStatuses =this.changeTypeLoanStatus(req.getStatuses());
			if(loanStatuses.size() != 0){
				expression.and(qClsLoan.loanStatus.in(loanStatuses));
				count = new JPAQueryFactory(em).select(qClsLoan.id).from(qClsLoan).where(expression).fetchCount();
			}
		}else{
			//查询除了F（失败）、P（处理中）的所有借据条数
			 count = new JPAQueryFactory(em).select(qClsLoan.id).from(qClsLoan).where(expression).fetchCount();
		}

		//查询当查询条件中含有F（失败）、P（处理中）状态时的ClsLoanReg的条数
		long countLoanReg = 0;
		BooleanBuilder expressionLoanReg = new BooleanBuilder();
		if(StringUtils.isNotBlank((req.getUid()))) {
			expressionLoanReg.and(qClsLoanReg.uid.eq(req.getUid()));
		}
		if(req.getBillNos()!=null&&!req.getBillNos().isEmpty()) {
			expressionLoanReg.and(qClsLoanReg.billNo.in(req.getBillNos()));
		}
		if(req.getCusOrderNos()!=null&&!req.getCusOrderNos().isEmpty()) {
			expressionLoanReg.and(qClsLoanReg.cusOrderNo.in(req.getCusOrderNos()));
		}

		if(req.getBanks()!=null&&!req.getBanks().isEmpty()) {
			expressionLoanReg.and(qClsLoanReg.bank.in(req.getBanks()));
		}
		if(StringUtils.isNotBlank((req.getExBizOrderId()))) {
			expressionLoanReg.and(qClsLoanReg.exBizOrderId.eq(req.getExBizOrderId()));
		}
		if (!CollectionUtils.isEmpty(req.getBusinessTypes())) {
			expressionLoanReg.and(qClsLoanReg.businessType.in(req.getBusinessTypes()));
		}
		if(StringUtils.isNotBlank((req.getChannel()))) {
			expression.and(qClsLoanReg.channel.eq(req.getChannel()));
		}
		if(!CollectionUtils.isEmpty(req.getStatuses())){
			List<LoanRegStatus> loanRegStatuses = this.changeTypeLoanRegStatus(req.getStatuses());
			if(loanRegStatuses.size() !=0){
				countLoanReg =new JPAQueryFactory(em).select(qClsLoanReg.id).from(qClsLoanReg)
						.where(expressionLoanReg.and(qClsLoanReg.loanRegStatus.in(loanRegStatuses))).fetchCount();
			}
		}else{
			//没有查询条件，默认查询LoanReg的F（失败）、P（处理中）状态时的数量
			countLoanReg =new JPAQueryFactory(em).select(qClsLoanReg.id).from(qClsLoanReg)
					.where(expressionLoanReg.and(qClsLoanReg.loanRegStatus.in(LoanRegStatus.F,LoanRegStatus.P))).fetchCount();
		}
		count = count + countLoanReg;
		return count;
	}


	//各种业务数据赋值
	private List<LoanInfoNewItem> setValuesNew(String range, List<ClsLoan> clsLoanList, List<ClsLoanReg> loanRegs, Map<String, List<ClsTerm>> termMap,
											   Map<String, ClsLoanTag> loanTagMap, Map<String, ClsTermTag> termTagMap, Date processDate,
											   Map<String, Product> productAll, Map<String, ClsLoanDef> loanDefMap,
											   Map<String, ClsLoanExt> loanExtMap, Map<String, ClsTermExt> termExtMap,
											   Map<String, ClsLoanReg> loanRegMap, Map<String, LendRule> fundsLendRule,
											   Map<String, List<ClsNegotiateFlow>> negotiateFlowMap,
											   Map<String, List<ClsTermNegotiate>> termNegotiateMap) {
		List<LoanInfoNewItem> loanItemResList = new ArrayList<LoanInfoNewItem>();
		if (range.equals("L") || range.equals("T")) {  //如果请求借据级明细则处理
			if (clsLoanList != null && clsLoanList.size() > 0) {
				clsLoanList.sort(Comparator.comparing(ClsLoan::getId));
				for (ClsLoan clsLoan : clsLoanList) {
					if(null!=clsLoan) {
						LoanInfoNewItem loanItemRes = new LoanInfoNewItem();
						BigDecimal overDueAmt =BigDecimal.ZERO;
						BigDecimal overDueInt =BigDecimal.ZERO;  //逾期利息
						BigDecimal overDuePen =BigDecimal.ZERO;	 //逾期罚息
						BigDecimal duePen =BigDecimal.ZERO;	 //利息
						 ClsLoanExt clsLoanExt = null;
						Product product = productAll.get(clsLoan.getProductCd());

						ClsLoanTag loanTag = loanTagMap.get(clsLoan.getBillNo());

						if(!Objects.isNull(loanExtMap)){
							clsLoanExt = loanExtMap.get(clsLoan.getBillNo());
						}
						List<ClsTerm> clsTermList = new ArrayList<>();
						if(MapUtils.isNotEmpty(termMap)){
							clsTermList = termMap.get(clsLoan.getBillNo());
						}

						//借据级数据赋值
						loanItemRes = this.setLoanNewInfo(loanItemRes, clsLoan,null,product,loanTag,null,clsLoanExt,clsTermList, loanRegMap, fundsLendRule, negotiateFlowMap);

						if (range.equals("T")) {  //如果请求期供级明细则处理
							List<LoanTermNewItem> termResList = new ArrayList<LoanTermNewItem>();

							if (clsTermList != null && clsTermList.size() > 0) {
								for (ClsTerm clsTerm : clsTermList) {
									LoanTermNewItem termRes = new LoanTermNewItem();

									//如果为贷款终止，贷款终止的借据因已结息，累计罚息清零。罚息取值当期罚息
									if(clsLoan.getLoanStatus() == LoanStatus.T){
										clsTerm.setAcruPen(clsTerm.getCtdPen());
									}

									ClsTermTag termTag = termTagMap.get(clsTerm.getBillNo() + clsTerm.getTermId());
									ClsTermExt termExt = termExtMap.get(clsTerm.getBillNo() + clsTerm.getTermId());
									//期供级数据赋值
									termRes = this.setTermInfo(termRes, clsTerm, termTag,processDate, termExt);

									//BNP级数据赋值，T级别默认加载
									termRes = this.setBnpList(clsTerm.getBillNo(), termRes, clsTerm, processDate, termExt, loanItemRes);

									overDueAmt = overDueAmt.add(termRes.getOverDueAmt());
									if(TermStatus.O.equals(termRes.getTermStatus())) {
										for(LoanBnpNewItem bnp:termRes.getBnpList()) {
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
								// 设置相关可退金额
								setRefundableAmt(loanItemRes);
							}
							// 协商还款分期计划,协商还款成功才返回
							if (NegotiateStatus.S.toString().equals(loanItemRes.getNegotiateStatus())) {
								final List<LoanTermNegotiateItem> loanTermNegotiateItems = negotiateInquirer.getNegotiateStagePlanList(loanItemRes.getBillNo(), termNegotiateMap,termResList);
								loanItemRes.setNegotiateStagePlanList(loanTermNegotiateItems);
							}
						}
						loanItemResList.add(loanItemRes);
					}
				}
			}

			if(!Objects.isNull(loanRegs)){
				loanRegs.sort(Comparator.comparing(ClsLoanReg::getId));
				for (ClsLoanReg clsLoanReg:loanRegs) {
					LoanInfoNewItem loanItemRes = new LoanInfoNewItem();
					Product product = productAll.get(clsLoanReg.getProductCd());
					ClsLoanTag loanTag = loanTagMap.get(clsLoanReg.getBillNo());
					ClsLoanDef clsLoanDef = null;
					ClsLoanExt clsLoanExt = null;
					if(!Objects.isNull(loanExtMap)){
						clsLoanExt = loanExtMap.get(clsLoanReg.getBillNo());
					}
					if(!Objects.isNull(loanDefMap)){
						clsLoanDef = loanDefMap.get(clsLoanReg.getBillNo());
					}
					//借据级数据赋值
					loanItemRes = this.setLoanNewInfo(loanItemRes,null, clsLoanReg,product,loanTag,clsLoanDef,clsLoanExt, null, null, fundsLendRule, negotiateFlowMap);
					loanItemResList.add(loanItemRes);
				}
			}
		}
		return loanItemResList;
	}
	//借据级数据赋值
	private LoanInfoNewItem setLoanNewInfo(LoanInfoNewItem loanItem, ClsLoan loan, ClsLoanReg clsLoanReg, Product product, ClsLoanTag loanTag,
										   ClsLoanDef loanDef, ClsLoanExt loanExt, List<ClsTerm> clsTermList, Map<String, ClsLoanReg> loanRegMap,
										   Map<String, LendRule> fundsLendRule, Map<String, List<ClsNegotiateFlow>> negotiateFlowMap) {
		if(!Objects.isNull(loan)){
			loanItem.setUid(loan.getUid());
			loanItem.setBillNo(loan.getBillNo());
			loanItem.setCusOrderNo(loan.getCusOrderNo());
			loanItem.setExBizOrderId(loan.getExBizOrderId());
			loanItem.setProductGroupCd(loan.getProductGroupCd());
			loanItem.setProductCd(loan.getProductCd());
            ClsLoanReg loanRegTemp = loanRegMap.get(loan.getBillNo());//新增请款时间
            if(loanRegTemp !=null) {
                loanItem.setApplyTime(loanRegTemp.getCreatedAt());
            }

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
			loanItem.setLoanStatus(loan.getLoanStatus().name());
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
			loanItem.setUnpaidAmt(loan.getUnpaidAmt());
			BigDecimal loanPrin = loan.getLoanPrin();
			if(!Objects.isNull(loanPrin)){
				String s = loanPrin.toString();
				int i = Integer.parseInt(s);
				//转化为年利率
				BigDecimal annualFeeRate = Calculator.calcYearIntRt(loan.getIntRate(), loan.getIntRatePeriod());
				BigDecimal month = new BigDecimal("12");
				BigDecimal interestAprRate = FunctionTools.calcMonthFeeRate(annualFeeRate, loan.getLoanTerm(), i) .multiply(month);
				loanItem.setInterestAprRate(interestAprRate);
			}
			loanItem.setLastSettleDate(loan.getLastSettleDate());
			loanItem.setLastSettlePaidInt(loan.getLastSettlePaidInt());
			loanItem.setLastSettlePaidGuarFee(loan.getLastSettlePaidGuarFee());
			loanItem.setPaidAmt(MathUtil.intValue(loan.getPaidAmt()));
			loanItem.setCollaborativeEntity(loan.getCollaborativeEntity());
			Optional.ofNullable(loan.getSubComponentType()).filter(StringUtils::isNotBlank).map(s -> Arrays.asList(s.split(","))).ifPresent(loanItem::setSubComponentType);
		}

		if(!Objects.isNull(clsLoanReg)){
			loanItem.setUid(clsLoanReg.getUid());
			loanItem.setBillNo(clsLoanReg.getBillNo());
			loanItem.setCusOrderNo(clsLoanReg.getCusOrderNo());
			loanItem.setExBizOrderId(clsLoanReg.getExBizOrderId());
			loanItem.setProductCd(clsLoanReg.getProductCd());
			loanItem.setApplyTime(clsLoanReg.getCreatedAt());//新增请款时间
			if(product!=null) {
				loanItem.setProductName(product.productName);
			}

			if(StringUtils.isNotBlank(clsLoanReg.getProductSubCd()) && clsLoanReg.getProductSubCd().contains("|")){
				loanItem.setProductSubCd(clsLoanReg.getProductSubCd().substring(clsLoanReg.getProductSubCd().indexOf("|") + 1));
			}
			loanItem.setBank(clsLoanReg.getBank());
			loanItem.setLendFundCode(clsLoanReg.getLendFundId());
			loanItem.setAssetId(clsLoanReg.getAssetId());
			loanItem.setBusinessType(clsLoanReg.getBusinessType());
			loanItem.setBankCardId(clsLoanReg.getBankCardId());
			loanItem.setLoanPrin(clsLoanReg.getLoanPrin());
			loanItem.setRepayMethod(clsLoanReg.getRepayMethod());
			loanItem.setWithdrawAmt(clsLoanReg.getWithdrawAmt());
			loanItem.setLoanType(clsLoanReg.getLoanType());
			loanItem.setLoanStatus(clsLoanReg.getLoanRegStatus().name());
			if(null != loanTag){
				loanItem.setProcessTagType(loanTag.getProcessTagType());
				loanItem.setProcessTagTime(loanTag.getProcessTagTime());
				loanItem.setProcessTagContent(loanTag.getProcessTagContent());
				loanItem.setHandleTagType(loanTag.getHandleTagType());
				loanItem.setHandleTagTime(loanTag.getHandleTagTime());
				loanItem.setHandleTagContent(loanTag.getHandleTagContent());
			}
			String attachInfo = clsLoanReg.getAttachInfo();
			if(!Objects.isNull(attachInfo) && !"".equals(attachInfo)){
				WithdrawItem withdrawItem = JSONObject.parseObject(attachInfo, WithdrawItem.class);
				String couponInfo = withdrawItem.getCouponInfo();
				loanItem.setCouponId(couponInfo);

			}
			if(!Objects.isNull(loanDef)){
				loanItem.setInterestRate(loanDef.getIntRate());
				loanItem.setInterestRatePeriod(loanDef.getIntRatePeriod());
				BigDecimal loanPrin = clsLoanReg.getLoanPrin();
				if(!Objects.isNull(loanPrin)){
					String s = loanPrin.toString();
					int i = Integer.parseInt(s);
					//转化为年利率
					BigDecimal annualFeeRate = Calculator.calcYearIntRt(loanDef.getIntRate(), loanDef.getIntRatePeriod());
					BigDecimal month = new BigDecimal("12");
					BigDecimal interestAprRate = FunctionTools.calcMonthFeeRate(annualFeeRate, loanDef.getLoanTerm(), i) .multiply(month);
					loanItem.setInterestAprRate(interestAprRate);
				}
				loanItem.setLoanTerm(loanDef.getLoanTerm());
				loanItem.setRiskIntRate(loanDef.getRiskIntRate());
				loanItem.setFundDepIntRate(loanDef.getFundDepIntRate());
				loanItem.setFundCostIntRate(loanDef.getFundCostIntRate());
			}
			loanItem.setCreatedAt(clsLoanReg.getCreatedAt());
			loanItem.setUpdatedAt(clsLoanReg.getUpdatedAt());
			loanItem.setChannel(clsLoanReg.getChannel());
			LoanRegStatus loanRegStatus = clsLoanReg.getLoanRegStatus();
			if(LoanRegStatus.F == loanRegStatus){
				loanItem.setOrderRespDesc(clsLoanReg.getOptMemo());
			}
		}
		if(!Objects.isNull(loanExt)){
			loanItem.setLpr(loanExt.getLpr());
			loanItem.setUpperLimitOfRate(loanExt.getUpperLimitRate());

			LoanExtBo loanExtBo = JSONObject.parseObject(loanExt.getExtension(), LoanExtBo.class);
			loanItem.setLendConfigs(loanExtBo.getLendConfigs());
			loanItem.setSettleConfigs(loanExtBo.getSettleConfigs());
			loanItem.setPenaltyConfigs(loanExtBo.getPenaltyConfigs());
			loanItem.setCalculatorVersion(loanExtBo.getCalculatorVersionEnum());
			loanItem.setFundTag(loanExtBo.getFundTag());
			/*if(API_ASSET_MEITUAN.equals(loan.getChannel())){
				loanItem.setGuaranteeFee(loanExtBo.getLoanGuarFee());
			}*/
		}
		// 赋值担保公司信息
		if (StringUtils.isNoneBlank(loanItem.getBank(), loanItem.getAssetId())) {
			String key = Joiner.on("-").join(loanItem.getBank(), loanItem.getAssetId());
			Optional<LendRule> lendRuleOptional = MapUtil.getOptional(key, fundsLendRule);
			loanItem.setGuaranteeCompany(lendRuleOptional.map(LendRule::getGuaranteeCompany).orElse(null));
			loanItem.setGuaranteeCreditCode(lendRuleOptional.map(LendRule::getGuaranteeCreditCode).orElse(null));
		}
		// 设置协商还款信息
		final ClsNegotiateFlow clsNegotiateFlow = negotiateInquirer.fetchClsNegotiateFlow(loanItem.getBillNo(), negotiateFlowMap);
		if (clsNegotiateFlow != null) {
			loanItem.setNegotiateStatus(clsNegotiateFlow.getNegotiateStatus().toString());
			loanItem.setNegotiateDate(clsNegotiateFlow.getNegotiateDate());
			loanItem.setNegotiateInvalidDate(clsNegotiateFlow.getNegotiateInvalidDate());
		}
		// 订单是否在贷标识
		loanItem.setIsLending(loanManager.isLending(clsLoanReg, loan, loanTag));
		return loanItem;
	}
		
		
	//期供级数据赋值
	private LoanTermNewItem setTermInfo(LoanTermNewItem termRes, ClsTerm clsTerm, ClsTermTag termTag,Date processDate, ClsTermExt clsTermExt) {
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
		termRes.setOverDueDays(clsTerm.getOverdueDays());

		if(null != termTag){
			termRes.setProcessTagType(termTag.getProcessTagType());
			termRes.setProcessTagTime(termTag.getProcessTagTime());
//				termRes.setProcessSoldTo();
			termRes.setProcessTagContent(termTag.getProcessTagContent());
			termRes.setHandleTagType(termTag.getHandleTagType());
			termRes.setHandleTagTime(termTag.getHandleTagTime());
//				termRes.setHandleSoldTo(handleSoldTo);
			termRes.setHandleTagContent(termTag.getHandleTagContent());
			termRes.setSoldPayoff(termTag.getSoldPayoff());
			termRes.setSoldPayoffTime(termTag.getSoldPayoffTime());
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
		termRes.setCoupAmcFee(clsTerm.getCoupAmcFee());

		if (clsTermExt != null) {
			termRes.setSchdTotRebateAmt(Optional.ofNullable(clsTermExt.getSchdTotalRebateAmt()).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO));
			termRes.setRebatedAmt(Optional.ofNullable(clsTermExt.getRebatedAmt()).map(BigDecimal::valueOf).orElse(BigDecimal.ZERO));
			termRes.setLeftRebateAmt(termRes.getSchdTotRebateAmt().subtract(termRes.getRebatedAmt()));
			termRes.setTermReduceAdjust(MathUtil.lessThanZero(clsTermExt.getAdjustChangeAmt()) ? Indicator.Y.name() : Indicator.N.name());
			termRes.setSchdTotRebateAmcFee(Optional.ofNullable(clsTermExt.getSchdTotalRebateAmcFee()).orElse(0));
			termRes.setRebatedAmcFee(Optional.ofNullable(clsTermExt.getRebatedAmcFee()).orElse(0));
			termRes.setLeftRebateAmcFee(MathUtil.subtract(termRes.getSchdTotRebateAmcFee(), termRes.getRebatedAmcFee()));
		} else {
			termRes.setSchdTotRebateAmt(BigDecimal.ZERO);
			termRes.setRebatedAmt(BigDecimal.ZERO);
			termRes.setLeftRebateAmt(BigDecimal.ZERO);
			termRes.setTermReduceAdjust(Indicator.N.name());
			termRes.setSchdTotRebateAmcFee(0);
			termRes.setRebatedAmcFee(0);
			termRes.setLeftRebateAmcFee(0);
		}
		return termRes;
	}
		
	//BNP级数据赋值
	private LoanTermNewItem setBnpList(String billNo, LoanTermNewItem termItem, ClsTerm term, Date bizDate, ClsTermExt clsTermExt, LoanInfoNewItem loanItemRes) {
		List<LoanBnpNewItem> bnpList = new ArrayList<>();
		for (String bnpCode : bnpShuheTypes) {
			if (!Indicator.Y.name().equals(loanItemRes.getWhetherAmc()) && AMC_FEE.equals(bnpCode)) {
				continue;
			}
			LoanBnpNewItem loanBnpItem = new LoanBnpNewItem();
			loanBnpItem.setBnpType(bnpCode);
			loanBnpItem.setBnpName(bnpNameMap.get(bnpCode));
			loanBnpItem.setOverDueAmt(bnpManager.getDueBnpTypeBalWithAcru(term, null, bnpCode, false, bizDate));
			loanBnpItem.setSchdAmt(bnpManager.getTermSchdAmt(term, bnpCode));

			// 20200601新增schdTotAmt、unpaidAmt、refundAmt、adjAmt
			loanBnpItem.setSchdTotAmt(bnpManager.getTermSchdTotAmt(term, bnpCode));
			loanBnpItem.setRefundAmt(bnpManager.getTermRefundAmt(term, bnpCode));
			loanBnpItem.setUnpaidAmt(bnpManager.getTermUnpaidAmt(term, bnpCode));
			loanBnpItem.setAdjAmt(bnpManager.getTermAdjAmt(term, bnpCode));
			// 20220901新增coupAmt
			loanBnpItem.setCouponAmt(bnpManager.getTermCoupAmt(term, bnpCode));

			loanBnpItem.setPaidAmt(bnpManager.getPaidBnpBal(term, null, bnpCode));
			loanBnpItem.setWavAmt(bnpManager.getWaiveBnpBal(term, null, bnpCode));

			if (clsTermExt != null) {
				loanBnpItem.setSchdTotRebateAmt(bnpManager.getTermSchdRebateAmt(clsTermExt, bnpCode));
				loanBnpItem.setRebatedAmt(bnpManager.getTermRebatedAmt(clsTermExt, bnpCode));
				loanBnpItem.setLeftRebateAmt(bnpManager.getTermLeftRebateAmt(clsTermExt, bnpCode));
				loanBnpItem.setOrigRebateAmt(bnpManager.getTermOrigRebateAmt(clsTermExt, bnpCode));
			} else {
				loanBnpItem.setSchdTotRebateAmt(BigDecimal.ZERO);
				loanBnpItem.setRebatedAmt(BigDecimal.ZERO);
				loanBnpItem.setLeftRebateAmt(BigDecimal.ZERO);
				loanBnpItem.setOrigRebateAmt(BigDecimal.ZERO);
			}

			loanBnpItem.setOrigSchdAmt(bnpManager.getTermOrigAmt(term, bnpCode));
			bnpList.add(loanBnpItem);
		}
		termItem.setBnpList(bnpList);
		// 子成分余额成分
		List<LoanSubBnpNewItem> subBnpList = new ArrayList<>();
		if (this.checkSubBnpAmt(clsTermExt)) {
			subBnpShuheTypes.forEach(bnpCode -> subBnpList.add(bnpManager.getLoanSubBnoItem(clsTermExt, bnpCode)));
		}
		termItem.setSubBnpList(subBnpList);
		return termItem;
	}

	/**
	 * 判断需要返回子成分
	 * 1. clsTermExt不等于null
	 * 2. 原始和应还担保费子成分存在不为0
	 *
	 * @param clsTermExt
	 * @return
	 */
	private boolean checkSubBnpAmt(ClsTermExt clsTermExt) {
		return clsTermExt != null && MathUtil.anyNotEqualsZero(clsTermExt.getOrigSchdGuarFeeIn(), clsTermExt.getOrigSchdGuarFeeOut(),
				clsTermExt.getSchdTotalGuarFeeIn(), clsTermExt.getSchdTotalGuarFeeOut());
	}

	/**
	 * 将请求体中的部分字段转化为LoanStatus
	 * @param statusList
	 * @return
	 */
		private List<LoanStatus> changeTypeLoanStatus(List<String> statusList){
			List<LoanStatus> loanStatuses = new ArrayList<>();
			statusList.forEach(s->{
				 if(EnumUtils.isValidEnum(LoanStatus.class, s)){
					 LoanStatus loanStatus = LoanStatus.valueOf(s);
					 loanStatuses.add(loanStatus);
				 }
			});
			return loanStatuses;
		}

	/**
	 * 将请求体中的部分字段转化为LoanRegStatus
	 * @param statusList
	 * @return
	 */
	private List<LoanRegStatus> changeTypeLoanRegStatus(List<String> statusList){
		List<LoanRegStatus> loanRegStatuses = new ArrayList<>();
		statusList.forEach(s->{
			if("F".equals(s) || "P".equals(s)){
				LoanRegStatus loanRegStatus = LoanRegStatus.valueOf(s);
				loanRegStatuses.add(loanRegStatus);
			}
		});
		return loanRegStatuses;
	}

	/**
	 * 设置相关可退金额
	 * 总可退金额 = 已还利息+已还担保费+已还提前结清手续费+已还违约金+已还罚息+已还AMC-客户还款已退金额（补偿退款金额）-还款返现已退金额-优惠返现已退金额
	 * 还款返现可退金额 = Min(还款返现应退金额 - 还款返现已退金额,总可退金额)
	 * 优惠返现可退金额 = Min(优惠返现应退金额 - 优惠返现已退金额,总可退金额)
	 *
	 * @param loanItem
	 */
	private void setRefundableAmt(LoanInfoNewItem loanItem) {
		BigDecimal totalRefundableAmt = LoanInfoMapping.getLoanPaidAmt(BnpTypeEnum.INTEREST, loanItem)
				.add(LoanInfoMapping.getLoanPaidAmt(BnpTypeEnum.GUARANTEE_FEE, loanItem))
				.add(LoanInfoMapping.getLoanPaidAmt(BnpTypeEnum.ADV_SETTLE_FEE, loanItem))
				.add(LoanInfoMapping.getLoanPaidAmt(BnpTypeEnum.LATE_FEE, loanItem))
				.add(LoanInfoMapping.getLoanPaidAmt(BnpTypeEnum.PENALTY, loanItem))
				.add(LoanInfoMapping.getLoanPaidAmt(BnpTypeEnum.AMC_FEE, loanItem))
				.subtract(Optional.ofNullable(loanItem.getTotCompensateRefund()).orElse(BigDecimal.ZERO))
				.subtract(LoanInfoMapping.getLoanRebatedAmt(loanItem))
				.subtract(Optional.ofNullable(loanItem.getTotRefundAmt()).orElse(BigDecimal.ZERO));
		BigDecimal repayRefundableAmt = totalRefundableAmt.min(Optional.ofNullable(loanItem.getSchRefundAmt()).orElse(BigDecimal.ZERO)
				.subtract(Optional.ofNullable(loanItem.getTotRefundAmt()).orElse(BigDecimal.ZERO)));
		BigDecimal rebateRefundableAmt;
		if(loanCoreAppConfig.getTnqConfig().isSettleRebateAmtQuery()){
			rebateRefundableAmt = totalRefundableAmt.min(LoanInfoMapping.getSettleLoanSchdTotRebateAmt(loanItem)
					.subtract(LoanInfoMapping.getLoanRebatedAmt(loanItem)));
		}else {
			rebateRefundableAmt = totalRefundableAmt.min(LoanInfoMapping.getLoanSchdTotRebateAmt(loanItem)
					.subtract(LoanInfoMapping.getLoanRebatedAmt(loanItem)));
		}
		logger.info("rebateRefundableAmt:{} isSettleRebateAmtQuery:{}", rebateRefundableAmt, loanCoreAppConfig.getTnqConfig().isSettleRebateAmtQuery());
		loanItem.setTotalRefundableAmt(totalRefundableAmt);
		loanItem.setRepayRefundableAmt(repayRefundableAmt);
		loanItem.setRebateRefundableAmt(rebateRefundableAmt);
	}
}
