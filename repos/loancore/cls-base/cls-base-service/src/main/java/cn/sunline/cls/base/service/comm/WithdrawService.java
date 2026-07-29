package cn.sunline.cls.base.service.comm;

import cn.caijiajia.accounts.common.constant.Constants;
import cn.caijiajia.accounts.common.constant.OrderStatus;
import cn.caijiajia.accounts.common.req.ValidateTradeReq;
import cn.caijiajia.accounts.common.resp.AccountsResp;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.sunline.cls.base.facility.attach.WithdrawItem;
import cn.sunline.cls.base.facility.config.BizLogConfig;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.constants.FlowNodeConstants;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.loan.action.ActionHandler;
import cn.sunline.cls.base.facility.loan.fee.ChargeFeeManager;
import cn.sunline.cls.base.facility.loan.fee.ServiceFeeManager;
import cn.sunline.cls.base.facility.logmonitor.LogMonitorUtils;
import cn.sunline.cls.base.facility.manager.ContractManager;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.query.CustInquirer;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.facility.util.MathUtil;
import cn.sunline.cls.base.service.api.comm.loan.proto.AgreementRateReq;
import cn.sunline.cls.base.service.api.comm.loan.proto.WithdrawReq;
import cn.sunline.cls.base.service.api.comm.param.proto.ServiceFeeDefItem;
import cn.sunline.cls.base.service.comm.bo.RiskIntRateCheckResp;
import cn.sunline.cls.base.service.comm.bo.WithdrawAmtCheckResp;
import cn.sunline.cls.base.service.comm.respcode.WithdrawRespCode;
import cn.sunline.cls.base.service.delegator.AccountsDelegator;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.service.api.logmonitor.WithdrawAmtCheckInfo;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.def.loan.fee.ChargeFeeDef;
import cn.sunline.cls.param.def.loan.fee.ServiceFeeDef;
import cn.sunline.cls.param.enums.*;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.yer.dictionary.api.pp.protocol.Coupon;
import cn.sunline.yer.dictionary.enums.OrderType;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.google.common.base.Function;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static cn.sunline.cls.param.constants.BucketConstants.servFeeList;

/**
 * 提款提货共用
 * 
 * @author yuyang
 */
@Component
public class WithdrawService {
	public Logger logger = LoggerFactory.getLogger(getClass());

	private static final int SINGLE_TERM_NO = 0;
	
	@Autowired
	private ServiceFeeManager serviceFeeManager;
	@Autowired
	private ChargeFeeManager chargeFeeManager;
	@Autowired
	private ActionHandler actionHandler;
	@Autowired
	private OrderManager orderManager;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private ParamManager paramService;
	@Autowired
	private ContractManager contractManager;
	@Autowired
	private LoanCoreAppConfig loanCoreAppConfig;
	@Autowired
	private LogMonitorUtils logMonitorUtils;
	@Autowired
	private LoanInquirer loanInquirer;
	@Autowired
	private CustInquirer custInquirer;
	@Autowired
	private AccountsDelegator accountsDelegator;
	
	@PersistenceContext(unitName = "default")
	public EntityManager em;
	
	/**
	 * 自定义定价校验
	 * 
	 * @param ag
	 */
	public void checkAgreementReq(AgreementRateReq ag, Product product) {
		if(ag==null) return;
			
		// 上送协议利率单位时必须上送协议利率
		if(ag.getInterestRatePeriod()!=null && ag.getInterestRate()==null){
			RespCode.E_001.exception("上送协议利率单位[interestRatePeriod]时, 必须上送协议利率[interestRate]");
		}
		
		// 自定义费必须产品定义
		for(ServiceFeeDefItem servFeeDef : ag.getServiceFeeList()){
			if(StringUtils.isBlank(servFeeDef.getServiceFeeCd())){
				RespCode.E_001.exception("自定义费必须上送服务代码[serviceFeeCd]");
			}
			
			if(!product.serviceFeeDeclare.keySet().contains(servFeeDef.getServiceFeeCd())){
				RespCode.E_001.exception("自定义费必须产品定义, 不存在服务费代码[serviceFeeCd]: " +servFeeDef.getServiceFeeCd());
			}
		}
	}
	
	/**
	 * 处理开户模式
	 * 
	 * @param wd
	 * @param ag
	 * @param cust
	 * @param info
	 * @param isTrial
	 */
	public void processSetupMode(WithdrawReq wd, AgreementRateReq ag, Coupon coupon, LoanInfo info, boolean isTrial){
		if (wd != null) {
			// 加载校验产品组
			paramService.loadProduct(wd.getProductCd(), info);
			// 放款
			switch (info.getProduct().setupMode) {
			case C: // 不loan不order
				logger.debug("开户模式为[仅开户]");
				break;
			case L: // 建loan建order
				logger.debug("开户模式为[开户放款]");
				
				processWithdrawMode(wd, ag, coupon, info, isTrial);
				
				logger.debug("放款预处理完成");
				break;
			default:
				RespCode.E_003.exception("开户模式异常: "+info.getProduct().setupMode);
			}
		}
	}

	/**
	 * 处理放款模式
	 * @param wd
	 * @param ag
	 * @param info
	 * @param isTrial
	 */
	public void processWithdrawMode(WithdrawReq wd, AgreementRateReq ag, Coupon coupon, LoanInfo info, boolean isTrial) {
		String needAudit = null;
//		needAudit = loanManager.needAudit(info.getProduct(), wd.getWithdrawAmt(), info.getProcessDate());
		// 赋值借据号
		info.setBillNo(wd.getBillNo());
		// 更新合同信息
		this.mergeContr(info,wd);
		// 借据定价
		this.newLoanDef(wd, ag, info);
		// 提款手续费
		BigDecimal withdrawTxnFee = this.genWithdrawFee(wd, ag, info);
		// 贷款登记
		ClsLoanReg loanReg = this.newLoanReg(wd, ag, needAudit, withdrawTxnFee, info);
		
		if(!isTrial){
			saveLoanRegLoanDef(info, loanReg);
		}
		
		switch (info.getProduct().withdrawMode) {
		case L:
			logger.debug("放款模式为[放款到客户]");
			
			// order推送单起事务processPay中做
			if(StringUtils.isBlank(needAudit)){
				// 创建支付订单
				ClsOrder order = orderManager.saveWithdrawOrder(info.getContr(), info.getLoan(), loanReg, OrderType.WITHDRAW,
						loanReg.getLendingAmt().subtract(loanReg.getTxnFeeAmt()),Indicator.Y, null, "-1", null, null,
						info.getProcessDate(), wd.getExBizOrderId(), wd.getExtOrderType(),
						KC.json.serializerNoNull(coupon));
				order.setLoanTerm(wd.getLoanTerm());
				order.setChannel(info.getContr().getChannel());
				order.setBusinessType(wd.getBussinessType());
				if (KC.string.isBlank(order.getBillNo())) {
					order.setBillNo(wd.getBillNo());
				}
				info.setOrder(order);
				
				loanReg.setOrderId(order.getOrderId());
			}
			break;
		case P:
			logger.debug("放款模式为[放款到客户不记账]");
			
			// order推送单起事务processPay中做
			if(StringUtils.isBlank(needAudit)){
				// 创建支付订单
				ClsOrder order = orderManager.saveWithdrawOrder(info.getContr(), info.getLoan(), loanReg, OrderType.LENDING,
						loanReg.getLendingAmt().subtract(loanReg.getTxnFeeAmt()),Indicator.Y, null, "-1", null, null,
						info.getProcessDate(), wd.getExBizOrderId(), wd.getExtOrderType(),
						KC.json.serializerNoNull(coupon));
				order.setLoanTerm(wd.getLoanTerm());
				order.setPayChannel(info.getContr().getChannel());
				order.setBusinessType(wd.getBussinessType());
				info.setOrder(order);
				
				loanReg.setOrderId(order.getOrderId());
			}
			break;
		case M:
			logger.debug("放款模式为[结算到商户]");
			
			// 建借据
			if(StringUtils.isBlank(needAudit)){
				if(isTrial) {
					actionHandler.trial(info);
				} else {
					actionHandler.excute(info);
				}
			}
			break;
		case N:
			logger.debug("放款模式为[结算到商户不记账]");
			
			break;
		default:
			RespCode.E_003.exception("放款模式异常: "+info.getProduct().withdrawMode);
		}
	}
	/**
	 * 更新合同信息
	 * @param info
	 */
	private void mergeContr(LoanInfo info, WithdrawReq wd) {
		ClsLoanAcct contr = info.getContr();
		Product product = info.getProduct();
		ProductGroup productGroup = info.getProductGroup();
		
		contr.setWithdrawType(product.withdrawType);
		String uid = contr.getUid();
		contractManager.updateContrStmtDay(contr, productGroup.productGroupType, uid);
		
		// 更新合同上的渠道
		if (StringUtils.isNotBlank(wd.getChannel())) {
			contr.setChannel(wd.getChannel());
		}
	}
	

	/**
	 * 检查 提款请求
	 * @param wd
	 * @param ag
	 * @param info
	 * @param product
	 */
	public void checkWithdrawReq(WithdrawReq wd, AgreementRateReq ag, LoanInfo info, Product product) {

		// TODO 设定还款周期间隔
//		if(wd.getRepayMethod()== RepayMethod.OT && product.cycleIntervalType.get(RepayMethod.OT)== CycleIntervalType.R){
//			if(wd.getCycleInterval()!=null){
//				info.setCycleInterval(wd.getCycleInterval());
//			}else{
//				RespCode.E_001.exception("周期间隔[cycleInterval]不能为空");
//			}
//		}else{
//			info.setCycleInterval(product.cycleIntervalMap.get(wd.getRepayMethod()));
//		}

		// 资金方校验：非联合贷款，不能存在资金方
		this.checkJointLoan(wd, product);

		// 协议利率校验
		this.checkAgreementReq(ag, product);

		// 资方检查
		this.checkBankAsset(wd);

	}

	/**
	 * 根据资金平台配置校验资方信息
	 * @param wd
	 */
	private void checkBankAsset(WithdrawReq wd) {
		String assetBank = wd.getBank();
		String assetId = wd.getAssetId();
		if (StringUtils.isEmpty(assetId) || StringUtils.isEmpty(assetBank)) {
			logMonitorUtils.logMonitor(LogMonitorKey.LOAN_ASSET_ERROR, "放款资方为空");
			RespCode.E_999.exception("放款资方为空");
		}
		Map<String, FundsPartner> assetMap = loanCoreAppConfig.getFundsPartnerConfig();
		if (assetMap != null) {
			FundsPartner fundsPartner = assetMap.get(assetBank + "-" + assetId);
			if (fundsPartner == null) {
				logMonitorUtils.logMonitor(LogMonitorKey.LOAN_ASSET_ERROR, String.format("放款资方异常 by %s, %s", assetBank, assetId));
				RespCode.E_999.exception("放款资方异常");
			}
		}
	}


	/**
	 * 校验
	 * 1、非联合贷产品，不能上送资金方
	 * 2、上送了fundsno，则FundsProportion不能为null
	 * @param wd
	 * @param product
	 */
	public void checkJointLoan(WithdrawReq wd, Product product) {
//		if (wd != null) {
//			if (!Optional.ofNullable(product.isJointLoan).orElse(Indicator.N).getBooleanValue()){
//				// 非联合贷款
//				String errorMsg = "非联合贷款不能上送{}[{}],资金方姓名[{}],资金方占比[{}]";
//				if (wd.getFundsNo() != null) {
//					logger.debug(errorMsg, "资金方编号", wd.getFundsNo());
//					RespCode.E_001.exception("非联合贷款不能上送资金方编号[fundsNo]");
//				} else if(wd.getFundsName() != null){
//					logger.debug(errorMsg, "资金方名称", wd.getFundsName(), wd.getFundsProportion());
//					RespCode.E_001.exception("非联合贷款不能上送资金方名称[fundsName]");
//				} else if (wd.getFundsProportion() != null) {
//					logger.debug(errorMsg, "资金方占比", wd.getFundsProportion());
//					RespCode.E_001.exception("非联合贷款不能上送资金方占比[fundsProportion]");
//				}
//			} else if(wd.getFundsNo() != null && wd.getFundsProportion() == null){
//				logger.debug("上送资金方编号[{}],必须上送资金方占比[{}]", wd.getFundsNo(), wd.getFundsProportion());
//				RespCode.E_001.exception("非联合贷款必须上送资金方占比[fundsProportion]");
//			}
//		}
	}

	/**
	 * 创建贷款登记信息
	 * @param wd
	 * @param needAudit
	 * @param withdrawTxnFee
	 * @param info
	 * @return
	 */
	public ClsLoanReg newLoanReg(WithdrawReq wd, AgreementRateReq ag, String needAudit, BigDecimal withdrawTxnFee, LoanInfo info) {
		BigDecimal lendingAmt = wd.getWithdrawAmt().subtract(withdrawTxnFee);
		BigDecimal loanPrin = wd.getWithdrawAmt();
		Map<String, BigDecimal> feeMap = Maps.newHashMap();
		
		// 固定服务费
		for (String bnpType : servFeeList) {
			if(serviceFeeManager.isServFeeProduct(bnpType, info.getProduct())){
				LoanFeeMethod method = serviceFeeManager.getServFeeMethod(bnpType, info.getLoanDef(), null);
				if (method != null && method.charge(SINGLE_TERM_NO)) {
					BigDecimal serviceFee = serviceFeeManager.calcServiceFeeAmt(bnpType, wd.getWithdrawAmt(), info.getLoanDef(), null);
					feeMap.put(bnpType, serviceFee);
				}
			}
		}
		
		// 自定义费项
		for (ClsLoanFeeDef loanFeeDef : info.getLoanFeeDefList()){
			LoanFeeMethod method = serviceFeeManager.getServFeeMethod(loanFeeDef.getLoanFeeCd(), info.getLoanDef(), loanFeeDef);
			if (method != null && method.charge(SINGLE_TERM_NO)) {
				BigDecimal serviceFee = serviceFeeManager.calcServiceFeeAmt(loanFeeDef.getLoanFeeCd(), wd.getWithdrawAmt(), info.getLoanDef(), loanFeeDef);
				feeMap.put(loanFeeDef.getLoanFeeCd(), serviceFee);
			}
		}

		
		// 放款附加信息
		WithdrawItem attachInfo = new WithdrawItem();
		attachInfo.setLoanPrin(loanPrin);
		attachInfo.setLendingAmt(lendingAmt);
		attachInfo.setWithdrawAmt(wd.getWithdrawAmt());
		attachInfo.setLoanTerm(wd.getLoanTerm()==null ? info.getProductSub().cycleCnt : wd.getLoanTerm());
		attachInfo.setSingleFeeMap(feeMap);
		attachInfo.setBank(wd.getBank());
		attachInfo.setAssetId(wd.getAssetId());
		attachInfo.setLendFundCode(wd.getLendFundCode());
		attachInfo.setBankCardId(wd.getBankCardId());
		attachInfo.setBusinessType(wd.getBussinessType());
		if (ag != null) {
			attachInfo.setRiskIntRate(ag.getRiskIntRate());
			attachInfo.setFundCostIntRate(ag.getFundCostIntRate());
			attachInfo.setFundDepIntRate(ag.getFundDepIntRate());
		}
		info.setAttachInfo(attachInfo);
		
		// 借据登记信息
		ClsLoanReg loanReg = loanManager.newLoanReg(info.getContr(), null, attachInfo.getLoanPrin(), wd.getExBizOrderId(), info.getProductSub().repayMethod, LoanAction.A,
				BigDecimal.ZERO,
				null, null,
				needAudit,
				needAudit!=null ? Indicator.Y : Indicator.N,
				attachInfo, info);
		loanReg.setTxnFeeAmt(withdrawTxnFee);
		// 对客订单编号
		loanReg.setCusOrderNo(wd.getCusOrderNo());
		// 渠道
		loanReg.setChannel(info.getContr().getChannel());
		return loanReg;
	}

	private void saveLoanRegLoanDef(LoanInfo info, ClsLoanReg loanReg) {
		em.persist(loanReg);
		
		info.getLoanDef().setLoanRegId(loanReg.getLoanRegId());
		em.persist(info.getLoanDef());
		
		for(ClsLoanFeeDef loanFeeDef : info.getLoanFeeDefList()){
			loanFeeDef.setLoanRegId(loanReg.getLoanRegId());
			em.persist(loanFeeDef);
		}
	}


	/**
	 * 创建贷款定价及费用定价
	 * @param req
	 * @param ag
	 * @param info
	 */
	public void newLoanDef(WithdrawReq req, AgreementRateReq ag, LoanInfo info) {
		// 协议利率处理
		Product product = info.getProduct();
		ProductSub productSub = info.getProductSub();
		BigDecimal floatRate = null;

		if(ag==null){
			// 定价
			loanManager.newLoanDef(req.getWithdrawAmt(), req.getExBizOrderId(), null, productSub.interestRatePeriod, productSub.interestRate, floatRate,
					productSub.loanServFeeDef, productSub.termServFeeDef, productSub.guaranteeFeeDef, info,null,null,null,req.getJointLoan());
			loanManager.newLoanFeeDef(productSub.serviceFeeList, info);
		}
		
		// 协议利率处理, 上送覆盖参数, 不送取参数
		else{
			// 定价
			BigDecimal interestRate = ag.getInterestRate()==null ? productSub.interestRate : ag.getInterestRate();
			//若产品也没有配置，此时设为0
			interestRate = ObjectUtils.defaultIfNull(interestRate, BigDecimal.ZERO);
			loanManager.newLoanDef(req.getWithdrawAmt(), req.getExBizOrderId(), null,
					ag.getInterestRatePeriod()==null ? productSub.interestRatePeriod : ag.getInterestRatePeriod(),
					interestRate, floatRate,
					ag.getLoanServFeeDef()==null ? productSub.loanServFeeDef : createServFeeDef(ag.getLoanServFeeDef()),
					ag.getTermServFeeDef()==null ? productSub.termServFeeDef : createServFeeDef(ag.getTermServFeeDef()),
					productSub.guaranteeFeeDef,info,
					ag.getRiskIntRate(), ag.getFundDepIntRate(), ag.getFundCostIntRate(),req.getJointLoan());
			
			// 少于产品的取参数
			if(ag.getServiceFeeList().isEmpty()){
				loanManager.newLoanFeeDef(productSub.serviceFeeList, info);
			}else{
				Map<String, ServiceFeeDef> productSubServiceFeeDefMap = Maps.uniqueIndex(productSub.serviceFeeList, new Function <ServiceFeeDef, String> () {
					public String apply(ServiceFeeDef serviceFeeDef){
						return serviceFeeDef.getServiceFeeCd();
					}});
				HashMap<String, ServiceFeeDef> serviceFeeDefMap = Maps.newHashMap();
				for(ServiceFeeDefItem item : ag.getServiceFeeList()){
					serviceFeeDefMap.put(item.getServiceFeeCd(), createServFeeDef(item));
				}
				
				for(String loanFeeCd : product.serviceFeeDeclare.keySet()){
					if(!serviceFeeDefMap.containsKey(loanFeeCd)){
						serviceFeeDefMap.put(loanFeeCd, productSubServiceFeeDefMap.get(loanFeeCd));
					}
				}
				
				loanManager.newLoanFeeDef(serviceFeeDefMap, info);
			}
		}
		
	}

	/**
	 * 数据转换
	 * @param item
	 * @return
	 */
	private ServiceFeeDef createServFeeDef(ServiceFeeDefItem item) {
		ServiceFeeDef servFeeDef = new ServiceFeeDef();
		
		servFeeDef.serviceFeeCd = item.getServiceFeeCd();
		servFeeDef.serviceFeeMethod = item.getServiceFeeMethod();
		servFeeDef.serviceFeeRadix = item.getServiceFeeRadix();
		servFeeDef.serviceFeeRate = item.getServiceFeeRate();
		servFeeDef.serviceFeeVal = item.getServiceFeeVal();
		
		return servFeeDef;
	}

	/**
	 * 生成提款手续费
	 * @param wd WithdrawReq
	 * @param ag AgreementReq
	 * @param info
	 * @return
	 */
	public BigDecimal genWithdrawFee(WithdrawReq wd, AgreementRateReq ag, LoanInfo info){
		if(info.getProductSub().repayMethod!=RepayMethod.AT){
			return BigDecimal.ZERO;
		}
		if(!info.getProduct().isWithdrawFee.getBooleanValue()){
			return BigDecimal.ZERO;
		}
		
		BigDecimal txnFeeAmt = BigDecimal.ZERO;
		if(ag==null){
			txnFeeAmt = chargeFeeManager.calcWithdrawFee(info.getProductSub().withdrawFeeDef, wd.getWithdrawAmt());
		}else{
			ChargeFeeDef withdrawFeeDef = new ChargeFeeDef();
			if(ag.getWithdrawFeeDef()!=null){
				withdrawFeeDef.chargeFeeMethod = ag.getWithdrawFeeDef().getChargeFeeMethod();
				withdrawFeeDef.chargeFeeRadix = ag.getWithdrawFeeDef().getChargeFeeRadix();
				withdrawFeeDef.chargeFeeRate = ag.getWithdrawFeeDef().getChargeFeeRate();
				withdrawFeeDef.chargeFeeVal = ag.getWithdrawFeeDef().getChargeFeeVal();
			}else{
				withdrawFeeDef = info.getProductSub().withdrawFeeDef;
			}
			txnFeeAmt = chargeFeeManager.calcWithdrawFee(withdrawFeeDef, wd.getWithdrawAmt());
		}
		return txnFeeAmt;
	}


	/**
	 * 放款是否需要审核
	 * 
	 * @param product
	 * @param withdrawAmt
	 * @return
	 */
	public boolean needAudit(Product product, BigDecimal withdrawAmt) {
		switch (product.withdrawAuditType) {
		case A:
			return false;
		case B:
			if (withdrawAmt.compareTo(product.autoAuditMaxAmt) > 0) {
				return true;
			} else {
				return false;
			}
		case M:
			return true;
		default:
			throw new ProcessException(RespCode.E_003.name(), "未知的放款审核类型["+product.withdrawAuditType+"]");
		}
	}

	/**
	 * 校验放款金额
	 *
	 * @param uid     用户id
	 * @param wd      放款数据
	 * @param product 产品
	 */
	public WithdrawAmtCheckResp checkWithdrawAmt(String uid, WithdrawReq wd, Product product) {
		WithdrawAmtCheckResp withdrawAmtCheckResp = new WithdrawAmtCheckResp();
		if (!loanCoreAppConfig.getWithdrawConfig().isCheckWithdrawLimit()) {
            return withdrawAmtCheckResp;
        }
		if (wd == null || StringUtils.isEmpty(wd.getBussinessType())
				|| wd.getWithdrawAmt() == null || product == null) {
			logger.warn("checkWithdrawAmt error by empty param");
			return withdrawAmtCheckResp;
		}
		BigDecimal withdrawAmt = wd.getWithdrawAmt();
		String bussinessType = wd.getBussinessType();
		ClsAccountLimitWhite accountLimitWhite = custInquirer.findAccountLimitWhite(uid, bussinessType);
		BigDecimal lendingPrin;
		Integer withdrawLimit;
		if (accountLimitWhite != null) {
			lendingPrin = loanInquirer.queryAccountLendingPrin(uid, bussinessType);
			withdrawLimit = accountLimitWhite.getAccountLimit();
		} else {
			String productCd = product.getProductCd();
			withdrawLimit = product.getUpperLimitOfProductAccount();
			BizLogConfig bizLogConfig = loanCoreAppConfig.getBizLogConfig();
			if (bizLogConfig.isPrintProductWithdrawLimit()) {
				logger.info("productCd {} withdrawLimit is {}", productCd, withdrawLimit);
			}
			lendingPrin = loanInquirer.queryProductLendingPrin(uid, productCd);
		}
		BigDecimal totalWithdrawAmt = MathUtil.add(withdrawAmt, lendingPrin);

		if (withdrawLimit != null && MathUtil.intValue(totalWithdrawAmt).compareTo(withdrawLimit) > 0) {
			withdrawAmtCheckResp.setOverLimit(true);
			withdrawAmtCheckResp.setWithdrawAmt(withdrawAmt);
			withdrawAmtCheckResp.setLendingAmt(lendingPrin);
			withdrawAmtCheckResp.setWithdrawAmtLimit(withdrawLimit);
		}
		return withdrawAmtCheckResp;
	}

	/**
	 * 校验借款定价利率限上限
	 *
	 * @param agreementRateReq 协议数据
	 * @param product          产品
	 * @param productSub       子产品
	 */
	public RiskIntRateCheckResp checkRiskIntRate(AgreementRateReq agreementRateReq, Product product, ProductSub productSub) {
		RiskIntRateCheckResp riskIntRateCheckResp = new RiskIntRateCheckResp();
		if (!loanCoreAppConfig.getWithdrawConfig().isCheckRiskIntRateLimit()) {
			return riskIntRateCheckResp;
		}
		if (agreementRateReq == null || agreementRateReq.getRiskIntRate() == null || productSub == null) {
			logger.warn("checkRiskIntRate error by empty param");
			return riskIntRateCheckResp;
		}
		BizLogConfig bizLogConfig = loanCoreAppConfig.getBizLogConfig();
		String upperLimitOfRate = productSub.getzHupperLimitOfRate();
		String rateCalculationStandard = productSub.getzHrateCalculationStandard();
		BigDecimal interestRate = productSub.getInterestRate();
		if (bizLogConfig.isPrintRiskIntRateLimit()) {
			logger.info("productSub {} RiskIntRateLimit is {} by rateCalculationStandard {} and upperLimitOfRate {}", productSub.getProductSubCd(), interestRate, rateCalculationStandard, upperLimitOfRate);
		}
		// 判断是否支持利率上限校验
		if (!checkRiskIntRate(rateCalculationStandard, upperLimitOfRate)) {
			return riskIntRateCheckResp;
		}
		// 如果费率上限类型是LPR4倍,从算费读取LPR值乘以4
		if (UpperLimitOfRate.F.name().equals(upperLimitOfRate)) {
			BigDecimal feecalculatorLpr = loanCoreAppConfig.getFeecalculatorLpr();
			if (feecalculatorLpr == null) {
				WithdrawRespCode.WDCS_003.processException();
			}
			interestRate = feecalculatorLpr.multiply(new BigDecimal(4));
		}
		// 如果费率上限计算标准是APR,需要将费率上限转成IRR模式的值
		if (CostBaffleType.APR.name().equals(rateCalculationStandard)) {
			interestRate = FunctionTools.aprToIRR(interestRate, productSub.getCycleCnt());
		}
		interestRate = ObjectUtils.defaultIfNull(interestRate, BigDecimal.ZERO);
		BigDecimal riskIntRate = ObjectUtils.defaultIfNull(agreementRateReq.getRiskIntRate(), BigDecimal.ZERO);
		if (riskIntRate.compareTo(interestRate) > 0) {
			riskIntRateCheckResp.setOverLimit(true);
			riskIntRateCheckResp.setProductCd(product.getProductCd());
			riskIntRateCheckResp.setProductSubCd(productSub.getProductSubCd());
			riskIntRateCheckResp.setRiskIntRate(riskIntRate);
			riskIntRateCheckResp.setInterestRate(interestRate);
		}
		return riskIntRateCheckResp;
	}

	/**
	 * 1. IRR和APR的计算模式
	 * 2. 非不限制类型
	 *
	 * @param rateCalculationStandard
	 * @param upperLimitOfRate
	 * @return
	 */
	private boolean checkRiskIntRate(String rateCalculationStandard, String upperLimitOfRate) {
		boolean checkRateCalculationStandard = CostBaffleType.IRR.name().equals(rateCalculationStandard) || CostBaffleType.APR.name().equals(rateCalculationStandard);
		boolean checkUpperLimitOfRate = !UpperLimitOfRate.U.name().equals(upperLimitOfRate);
		return checkRateCalculationStandard && checkUpperLimitOfRate;
	}

	/**
	 * 校验放款金额
	 *
	 * @param uid     用户id
	 * @param wd      放款数据
	 * @param product 产品
	 */
	@FlowNode(nodeId = FlowNodeConstants.EXECUTE_ACCOUNTS_STRATEGY, contextSourceType = ContextSourceType.METHOD_PARAM)
	public WithdrawAmtCheckResp checkWithdrawAmt(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.PROXY) WithdrawReq wd, Product product, AgreementRateReq ag) {
		WithdrawAmtCheckResp withdrawAmtCheckResp = this.checkWithdrawAmtByAccounts(uid, wd, product, ag);
		if (withdrawAmtCheckResp != null) {
			return withdrawAmtCheckResp;
		}
		final WithdrawAmtCheckResp withdrawAmtCheckByUid = this.checkWithdrawAmtByUid(uid, wd);
		if (withdrawAmtCheckByUid != null) {
			return withdrawAmtCheckByUid;
		}
		return this.checkWithdrawAmt(uid, wd, product);
	}

	/**
	 * 通过账户平台校验用户放款交易
	 *
	 * @param uid
	 * @param wd
	 * @return
	 */
	public WithdrawAmtCheckResp checkWithdrawAmtByUid(String uid,  WithdrawReq wd) {
		if (!loanCoreAppConfig.getWithdrawConfig().isCheckWithdrawLimitByUid()) {
			return null;
		}
		if (StringUtils.isBlank(uid) || wd == null || wd.getWithdrawAmt() == null) {
			logger.warn("checkWithdrawAmtByUid error by empty param");
			return null;
		}
		BigDecimal withdrawAmt = wd.getWithdrawAmt();
		Integer withdrawLimit = Optional.ofNullable(loanCoreAppConfig.getWithdrawConfig().getWithdrawByUidLimit()).orElse(15000000);
		BigDecimal lendingPrin = loanInquirer.queryLendingPrin(uid);
		BigDecimal totalWithdrawAmt = MathUtil.add(withdrawAmt, lendingPrin);
		if (MathUtil.intValue(totalWithdrawAmt).compareTo(withdrawLimit) > 0) {
			WithdrawAmtCheckResp withdrawAmtCheckResp = new WithdrawAmtCheckResp();
			withdrawAmtCheckResp.setOverLimit(true);
			withdrawAmtCheckResp.setWithdrawAmt(withdrawAmt);
			withdrawAmtCheckResp.setLendingAmt(lendingPrin);
			withdrawAmtCheckResp.setWithdrawAmtLimit(withdrawLimit);
			return withdrawAmtCheckResp;
		}
		return null;
	}

	/**
	 * 通过账户平台校验用户放款交易
	 *
	 * @param uid
	 * @param wd
	 * @param product
	 * @return
	 */
	public WithdrawAmtCheckResp checkWithdrawAmtByAccounts(String uid,  WithdrawReq wd, Product product, AgreementRateReq ag) {
		if (!loanCoreAppConfig.getWithdrawConfig().isCheckWithdrawLimitByAccounts()) {
			return null;
		}
		if (wd == null || product == null || ag == null
				|| ag.getRiskIntRate() == null
				|| StringUtils.isAnyBlank(wd.getBussinessType(), product.getProductCd())
				|| wd.getLoanTerm() == null
				|| wd.getWithdrawAmt() == null) {
			logger.warn("checkWithdrawAmtByAccounts error by empty param");
			return null;
		}
		BigDecimal riskIntRate = ag.getRiskIntRate();
		String productCd = product.getProductCd();
		BigDecimal withdrawAmt = wd.getWithdrawAmt();
		BigDecimal lendingPrin = ObjectUtils.defaultIfNull(loanInquirer.queryAccountLendingPrin(uid, productCd), BigDecimal.ZERO);

		ValidateTradeReq req = new ValidateTradeReq();
		req.setBizSerial(wd.getExBizOrderId());
		req.setUid(uid);
		req.setAccountType(wd.getBussinessType());
		Map<String, String> customerBizData = Maps.newHashMap();
		customerBizData.put(AccountsBizKey.TOTAL_UN_SETTLE_PRINCIPLE.getCode(), MathUtil.add(withdrawAmt, lendingPrin).toString());
		req.setCustomerBizData(customerBizData);
		Map<String, String> accountBizData = Maps.newHashMap();
		accountBizData.put(AccountsBizKey.TOTAL_UN_SETTLE_PRINCIPLE.getCode(), MathUtil.add(withdrawAmt, lendingPrin).toString());
		accountBizData.put(AccountsBizKey.LOAN_TERM.getCode(), String.valueOf(wd.getLoanTerm()));
		accountBizData.put(AccountsBizKey.LOAN_RISK_PRICE.getCode(), riskIntRate.toString());
		req.setAccountBizData(accountBizData);
		req.setDomain(Constants.DOMAIN_LOAN);
		req.setBizCode("lendLoan");
		AccountsResp accountsResp = accountsDelegator.validateTrade(req);
		if (accountsResp != null && OrderStatus.ERROR.name().equals(accountsResp.getOrderStatus())) {
			WithdrawAmtCheckResp withdrawAmtCheckResp = new WithdrawAmtCheckResp();
			withdrawAmtCheckResp.setOverLimit(true);
			withdrawAmtCheckResp.setWithdrawAmt(withdrawAmt);
			withdrawAmtCheckResp.setLendingAmt(lendingPrin);
//			withdrawAmtCheckResp.setWithdrawAmtLimit(withdrawLimit);
			return withdrawAmtCheckResp;
		}
		if (accountsResp != null && OrderStatus.WARN.name().equals(accountsResp.getOrderStatus())) {
			WithdrawAmtCheckInfo logInfo = new WithdrawAmtCheckInfo();
			logInfo.setWithdrawAmt(withdrawAmt);
			logInfo.setLendingAmt(lendingPrin);
//			logInfo.setWithdrawAmtLimit();
			logInfo.setUid(uid);
			logInfo.setBizSerial(accountsResp.getBizSerial());
			logInfo.setBizCode(accountsResp.getBizCode());
			logInfo.setBizKey(LogMonitorKey.ACCOUNTS_WITHDRAW_AMT_CHECK_WARN.getKey());
			logInfo.setDesc(LogMonitorKey.ACCOUNTS_WITHDRAW_AMT_CHECK_WARN.getDesc());
			logMonitorUtils.logMonitor(logInfo);
		}
		return null;
	}
}
