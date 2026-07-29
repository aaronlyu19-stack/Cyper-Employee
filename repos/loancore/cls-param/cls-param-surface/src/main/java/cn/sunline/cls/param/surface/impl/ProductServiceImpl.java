package cn.sunline.cls.param.surface.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.fasterxml.jackson.core.type.TypeReference;

import cn.sunline.cls.base.facility.constants.Constants;
import cn.sunline.cls.param.def.HierarchyTable;
import cn.sunline.cls.param.def.OmnibusFee;
import cn.sunline.cls.param.def.OmnibusFeeDetails;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.def.loan.fee.ChargeFeeDef;
import cn.sunline.cls.param.def.loan.fee.LateFeeDef;
import cn.sunline.cls.param.def.loan.fee.ServiceFeeDef;
import cn.sunline.cls.param.def.loan.fee.StampTaxDef;
import cn.sunline.cls.param.def.loan.fee.ValueAddTaxDef;
import cn.sunline.cls.param.enums.AcctingMode;
import cn.sunline.cls.param.enums.AdvSettleCurrServFeeInd;
import cn.sunline.cls.param.enums.AgingType;
import cn.sunline.cls.param.enums.BucketRadix;
import cn.sunline.cls.param.enums.CardPlace;
import cn.sunline.cls.param.enums.ChargeFeeMethod;
import cn.sunline.cls.param.enums.CompenTriggerType;
import cn.sunline.cls.param.enums.CostBaffleLimit;
import cn.sunline.cls.param.enums.CostBaffleType;
import cn.sunline.cls.param.enums.CycleAdjType;
import cn.sunline.cls.param.enums.CycleIntervalType;
import cn.sunline.cls.param.enums.CycleType;
import cn.sunline.cls.param.enums.LimitLevel;
import cn.sunline.cls.param.enums.LimitRecover;
import cn.sunline.cls.param.enums.LoanAction;
import cn.sunline.cls.param.enums.LoanFeeMethod;
import cn.sunline.cls.param.enums.OmnibusFeeType;
import cn.sunline.cls.param.enums.PenaltyUpType;
import cn.sunline.cls.param.enums.PmtDueDayType;
import cn.sunline.cls.param.enums.RateCalculationStandard;
import cn.sunline.cls.param.enums.RatePeriod;
import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.cls.param.enums.SettlementCalculationMethod;
import cn.sunline.cls.param.enums.SetupMode;
import cn.sunline.cls.param.enums.StmtDayType;
import cn.sunline.cls.param.enums.TerminateInd;
import cn.sunline.cls.param.enums.UpperLimitOfRate;
import cn.sunline.cls.param.enums.WithdrawAuditType;
import cn.sunline.cls.param.enums.WithdrawMode;
import cn.sunline.cls.param.enums.WithdrawType;
import cn.sunline.cls.param.proto.tnt.AgreementReq;
import cn.sunline.cls.param.proto.tnt.TNTWithdrawReq;
import cn.sunline.cls.param.proto.tnt.TNTWithdrawResp;
import cn.sunline.cls.param.proto.tnt.WithdrawReq;
import cn.sunline.cls.param.service.ParameterFacility;
import cn.sunline.cls.param.surface.IProductSurface;
import cn.sunline.cls.param.surface.api.protocol.item.ProductHierarchyTableItem;
import cn.sunline.cls.param.surface.api.protocol.item.ProductItem;
import cn.sunline.cls.param.surface.api.protocol.item.ProductSubItem;
import cn.sunline.cls.param.surface.api.protocol.item.ServiceFeeTxnCodeItem;
import cn.sunline.cls.param.surface.api.protocol.item.UniquenProductSubItem;
import cn.sunline.common.KC;
import cn.sunline.common.constant.DateTimePatternConstant;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.RPCHandler;

@Service
public class ProductServiceImpl implements IProductSurface {

	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private ParameterFacility parameterFacility;

	@Value("#{env['tntQueueAddr']}")
	private String tntQueueAddr;
	@Value("#{env['withdrawSingle']}")
	private String withdrawSingle;

	@Autowired
	private RPCHandler handler;

    private final String VERTICAL_BAR = "|";

	/**
	 * 新增产品
	 */
	@Override
	public String saveProductItem(ProductItem productItem) {
	    String orderNo = "";
		Product product = new Product();
		// 组装参数数据

		// 基础信息
		if (StringUtils.isNotBlank(productItem.getProductCd()))
			product.productCd = productItem.getProductCd();
		if (StringUtils.isNotBlank(productItem.getProductName()))
			product.productName = productItem.getProductName();
		if (StringUtils.isNotBlank(productItem.getProductType()))
			product.productType = productItem.getProductType();
		if (StringUtils.isNotBlank(productItem.getDescription()))
			product.description = productItem.getDescription();
		if (StringUtils.isNotBlank(productItem.getProductGroupCd()))
			product.productGroupCd = productItem.getProductGroupCd();
		if (StringUtils.isNotBlank(productItem.getSmsProductCd()))
			product.smsProductCd = productItem.getSmsProductCd();
		product.repayMethod = productItem.getRepayMethod();
		if (StringUtils.isNotBlank(productItem.getCycleTypeDeclare()))
			logger.info("不使用这个字段传递值");

		Map<RepayMethod, CycleType> cycleTypeMap = new HashMap<>();
		if (StringUtils.isNotBlank(productItem.getAI_cycleTypeDeclare())){
			cycleTypeMap.put(RepayMethod.AI, CycleType.valueOf(productItem.getAI_cycleTypeDeclare()));
		}
		if (StringUtils.isNotBlank(productItem.getOT_cycleType())){
			cycleTypeMap.put(RepayMethod.OT, CycleType.valueOf(productItem.getOT_cycleType()));
		}
		product.cycleTypeMap = cycleTypeMap;

		Map<RepayMethod, CycleIntervalType> cycleIntervalType = new HashMap<>();
		if (StringUtils.isNotBlank(productItem.getOT_cycleIntervalType())){
			cycleIntervalType.put(RepayMethod.OT, CycleIntervalType.valueOf(productItem.getOT_cycleIntervalType()));
		}
		product.cycleIntervalType = cycleIntervalType;

		Map<RepayMethod, Integer> cycleIntervalMap = new HashMap<>();
		cycleIntervalMap.put(RepayMethod.AI, productItem.getAI_cycleInterval());
		cycleIntervalMap.put(RepayMethod.OT, productItem.getOT_cycleInterval());
		product.cycleIntervalMap = cycleIntervalMap;

		Map<RepayMethod, Indicator> isActualDaysInterestMap = new HashMap<>();
		if (productItem.getOT_isMonCountDay() != null){
			isActualDaysInterestMap.put(RepayMethod.OT, productItem.getOT_isMonCountDay());
		}
		product.isActualDaysInterestMap = isActualDaysInterestMap;

		Map<RepayMethod, CycleAdjType> cycleAdjTypeMap = new HashMap<>();
		if (StringUtils.isNotBlank(productItem.getAI_cycleAdjType()) && !"null".equals(productItem.getAI_cycleAdjType().trim())){
			cycleAdjTypeMap.put(RepayMethod.AI, CycleAdjType.valueOf(productItem.getAI_cycleAdjType()));
		}
		if (StringUtils.isNotBlank(productItem.getOT_cycleAdjType()) && !"null".equals(productItem.getOT_cycleAdjType().trim())){
			cycleAdjTypeMap.put(RepayMethod.OT, CycleAdjType.valueOf(productItem.getOT_cycleAdjType()));
		}
		product.cycleAdjTypeMap = cycleAdjTypeMap;

		Map<RepayMethod, Integer> cycleAdjValueMap = new HashMap<>();
		cycleAdjValueMap.put(RepayMethod.AI, productItem.getAI_cycleAdjValue());
		cycleAdjValueMap.put(RepayMethod.OT, productItem.getOT_cycleAdjValue());
		product.cycleAdjValueMap = cycleAdjValueMap;

		if (productItem.getAdjustmentRules() != null)
			product.adjustmentRules = productItem.getAdjustmentRules();

		if (productItem.getBankCardType() != null)
			product.bankCardType = productItem.getBankCardType();

		if (StringUtils.isNotBlank(productItem.getQuotaAccount()))
			product.quotaAccount = productItem.getQuotaAccount();

		// 周期间隔类型
		if (StringUtils.isNotBlank(productItem.getCycleIntervalTypeDeclare()))
			product.cycleIntervalType = this.caseCycleIntervalTypeDeclare(productItem.getCycleIntervalTypeDeclare());

		if (StringUtils.isNotBlank(productItem.getCycleIntervalDeclare()))
			product.cycleIntervalMap = this.caseCycleIntervalDeclare(productItem.getCycleIntervalDeclare());
		if (StringUtils.isNotBlank(productItem.getIsActualDaysInterestMapDeclare()))
			product.isActualDaysInterestMap = this
					.caseIsActualDaysInterestMap(productItem.getIsActualDaysInterestMapDeclare());
		// TODO 修改的地方
		if (StringUtils.isNotBlank(productItem.getCycleAdjTypeDeclare()))
			product.cycleAdjTypeMap = caseCycleAdjTypeDeclare(productItem.getCycleAdjTypeDeclare());
		if (StringUtils.isNotBlank(productItem.getCycleAdjValueDeclare()))
			product.cycleAdjValueMap = caseCycleAdjValueDeclare(productItem.getCycleAdjValueDeclare());

		if (StringUtils.isNotBlank(productItem.getIsAcruDelayInt()))
			product.isAcruDelayInt = Indicator.valueOf(productItem.getIsAcruDelayInt());
		if (StringUtils.isNotBlank(productItem.getPenaltyRadix()))
			product.penaltyRadix = BucketRadix.valueOf(productItem.getPenaltyRadix());
		if (StringUtils.isNotBlank(productItem.getPenaltyRatePeriod()))
			product.penaltyRatePeriod = RatePeriod.valueOf(productItem.getPenaltyRatePeriod());
		if (StringUtils.isNotBlank(productItem.getPenaltyUpType()))
			product.penaltyUpType = PenaltyUpType.valueOf(productItem.getPenaltyUpType());
		if (productItem.getPenaltyUpVal() != null)
			product.penaltyUpVal = productItem.getPenaltyUpVal();
		if (StringUtils.isNotBlank(productItem.getCompoundRatePeriod()))
			product.compoundRatePeriod = RatePeriod.valueOf(productItem.getCompoundRatePeriod());
		if (StringUtils.isNotBlank(productItem.getProductStatus()))
			product.productStatus = Indicator.valueOf(productItem.getProductStatus());
		if (StringUtils.isNotBlank(productItem.getAcctingMode()))
			product.acctingMode = AcctingMode.valueOf(productItem.getAcctingMode());
		if (StringUtils.isNotBlank(productItem.getIsJointLoan()))
			product.isJointLoan = Indicator.valueOf(productItem.getIsJointLoan());

		if (null != productItem.getRefundDirectionType())
			product.refundDirectionType = productItem.getRefundDirectionType();

		if (null != productItem.getExpireMonth())
			product.expireMonth = productItem.getExpireMonth();

		// if(productItem.getMaxTermCnt()!=null)
		// product.maxTermCnt = productItem.getMaxTermCnt();
		// if(productItem.getMinTermCnt()!=null)
		// product.minTermCnt = productItem.getMinTermCnt();

		// 额度控制
		if (StringUtils.isNotBlank(productItem.getLimitCategory()))
			product.limitCategory = productItem.getLimitCategory();
		if (StringUtils.isNotBlank(productItem.getLimitRecover()))
			product.limitRecover = LimitRecover.valueOf(productItem.getLimitRecover());
		if (StringUtils.isNotBlank(productItem.getWithdrawType()))
			product.withdrawType = WithdrawType.valueOf(productItem.getWithdrawType());
		if (StringUtils.isNotBlank(productItem.getLimitLevelList()))
			product.limitLevelList = caselimitLevelList(productItem.getLimitLevelList());

		// 放款属性
		if (StringUtils.isNotBlank(productItem.getWithdrawMode()))
			product.withdrawMode = WithdrawMode.valueOf(productItem.getWithdrawMode());

		if (StringUtils.isNotBlank(productItem.getEstiWarnAmt()))
			product.estiWarnAmt = new BigDecimal(productItem.getEstiWarnAmt());

		if (StringUtils.isNotBlank(productItem.getSetupMode()))
			product.setupMode = SetupMode.valueOf(productItem.getSetupMode());
		if (StringUtils.isNotBlank(productItem.getWithdrawType()))
			product.withdrawAuditType = WithdrawAuditType.valueOf(productItem.getWithdrawAuditType());
		if (StringUtils.isNotBlank(productItem.getAutoAuditMaxAmt()))
			product.autoAuditMaxAmt = new BigDecimal(productItem.getAutoAuditMaxAmt());
		if (StringUtils.isNotBlank(productItem.getAutoWithdrawDayLimit()))
			product.autoWithdrawDayLimit = new BigDecimal(productItem.getAutoWithdrawDayLimit());
		product.withdrawingAllowDays = productItem.getWithdrawingAllowDays();
		if (StringUtils.isNotBlank(productItem.getWithdrawingMinAmt()))
			product.withdrawingMinAmt = new BigDecimal(productItem.getWithdrawingMinAmt());
		if (StringUtils.isNotBlank(productItem.getStmtDayType()))
			product.stmtDayType = StmtDayType.valueOf(productItem.getStmtDayType());
		if (StringUtils.isNotBlank(productItem.getFixDate()))
			product.fixDate = Integer.valueOf(productItem.getFixDate());
		if (StringUtils.isNotBlank(productItem.getCycleAdjType()))
			product.cycleAdjType =  CycleAdjType.valueOf(productItem.getCycleAdjType());
		if (StringUtils.isNotBlank(productItem.getCycleAdjValue()==null?"":productItem.getCycleAdjValue().toString()))
			product.cycleAdjValue = Integer.valueOf(productItem.getCycleAdjValue());
		// 产品还款属性
		if (StringUtils.isNotBlank(productItem.getCardPlace()))
			product.cardPlace = CardPlace.valueOf(productItem.getCardPlace());
		if (StringUtils.isNotBlank(productItem.getPmtMinAmt()))
			product.pmtMinAmt = new BigDecimal(productItem.getPmtMinAmt());
		if (StringUtils.isNotBlank(productItem.getPmtDueDayType()))
			product.pmtDueDayType = PmtDueDayType.valueOf(productItem.getPmtDueDayType());
		if (productItem.getGraceDays() != null)
			product.graceDays = productItem.getGraceDays();
		if (productItem.getDdDays() != null)
			product.ddDays = productItem.getDdDays();
		if (productItem.getKeepingDdDays() != null)
			product.keepingDdDays = productItem.getKeepingDdDays();
		if (StringUtils.isNotBlank(productItem.getPmtDueNoticeAdvDays()))
			product.pmtDueNoticeAdvDays = productItem.getPmtDueNoticeAdvDays();
		//产品新增
		product.hierarchyTableMap = caseHierarchyOfProductSave(productItem);

		// 费项定义
		product.fees=productItem.getFees();
		product.overdueLiquidatedDamages=productItem.getOverdueLiquidatedDamages();
		if (StringUtils.isNotBlank(productItem.getIsWithdrawFee())) {
			product.isWithdrawFee = Indicator.valueOf(productItem.getIsWithdrawFee());
		} else {
			product.isWithdrawFee = Indicator.N;
		}
		if (StringUtils.isNotBlank(productItem.getIsMulctFee()))
			product.isMulctFee = Indicator.valueOf(productItem.getIsMulctFee());
		if (StringUtils.isNotBlank(productItem.getIsLateFee()))
			product.isLateFee = Indicator.valueOf(productItem.getIsLateFee());
		if (StringUtils.isNotBlank(productItem.getIsLoanServFee()))
			product.isLoanServFee = Indicator.valueOf(productItem.getIsLoanServFee());
		if (StringUtils.isNotBlank(productItem.getIsTermServFee()))
			product.isTermServFee = Indicator.valueOf(productItem.getIsTermServFee());
		if (StringUtils.isNotBlank(productItem.getIsStampTax()))
			product.isStampTax = Indicator.valueOf(productItem.getIsStampTax());
		if (StringUtils.isNotBlank(productItem.getIsValueAddTax()))
			product.isValueAddTax = Indicator.valueOf(productItem.getIsValueAddTax());
		if (productItem.getGuaranteeFee()!=null)
			product.isGuaranteeFee = productItem.getGuaranteeFee();
		if (StringUtils.isNotBlank(productItem.getServiceFeeDeclare()))
			product.serviceFeeDeclare = caseServiceFeeDeclare(productItem.getServiceFeeDeclare());

		// 贷后控制 贷后相关
		if (StringUtils.isNotBlank(productItem.getAgingType()))
			product.agingType = AgingType.valueOf(productItem.getAgingType());
		// if (StringUtils.isNotBlank(productItem.getOverDueTolerRate()))
		// product.overDueTolerRate = new
		// BigDecimal(productItem.getOverDueTolerRate()).divide(new
		// BigDecimal(100));
		// if (StringUtils.isNotBlank(productItem.getOverDueTolerAmt()))
		// product.overDueTolerAmt = new
		// BigDecimal(productItem.getOverDueTolerAmt());
		if (StringUtils.isNotBlank(productItem.getCollectInMaxAmt()))
			product.collectInMaxAmt = new BigDecimal(productItem.getCollectInMaxAmt());
		if (StringUtils.isNotBlank(productItem.getTerminateInd()))
			product.terminateInd = TerminateInd.valueOf(productItem.getTerminateInd());
		if (productItem.getTerminateValue() != null)
			product.terminateValue = productItem.getTerminateValue();
		// 是否核销
		if (productItem.getIsWriteOff()!=null)
			product.isWriteOff = productItem.getIsWriteOff();
		if (Indicator.Y.toString().equals(productItem.getIsWriteOff().name()))
			;
		product.writeOffOverDueDays = productItem.getWriteOffOverDueDays();

		// //提前结清当期服务费标准
		// if
		// (productItem.getAdvSettleCurrServFeeInd().equals(AdvSettleCurrServFeeInd.))
		// product.advSettleCurrServFeeInd =
		// productItem.getAdvSettleCurrServFeeInd();

		// 贷后控制 相关功能
		if (StringUtils.isNotBlank(productItem.getIsCycleDayChange())
				&& !productItem.getIsCycleDayChange().equals(Indicator.N.name())) {
			product.isCycleDayChange = Indicator.valueOf(productItem.getIsCycleDayChange());
			product.cycleDayChangeTermMinDays = defaultCycleDayChangeTermMinDays(productItem.getCycleDayChangeApplyAdvDays());
			product.cycleDayChangeApplyMinPaidTerm = productItem.getCycleDayChangeApplyMinPaidTerm();
			product.cycleDayChangeApplyIntervalTerm = productItem.getCycleDayChangeApplyIntervalTerm();
			product.cycleDayChangeMaxCnt = productItem.getCycleDayChangeMaxCnt();
//			product.isCycleDayChangeAudit = Indicator.valueOf(productItem.getIsCycleDayChangeAudit());
		} else {
			product.isCycleDayChange = Indicator.N;
			product.cycleDayChangeTermMinDays = defaultCycleDayChangeTermMinDays(productItem.getCycleDayChangeApplyAdvDays());
		}
		if (StringUtils.isNotBlank(productItem.getIsExtend()) && !productItem.getIsExtend().equals(Indicator.N.name())) {
			product.isExtend = Indicator.valueOf(productItem.getIsExtend());
//			product.isExtendAudit = Indicator.valueOf(productItem.getIsExtendAudit()); // 数禾实施不需要此字段
			product.extendMinPrincipal = new BigDecimal(productItem.getExtendMinPrincipal());
			product.extendMinTerm = productItem.getExtendMinTerm();
		} else {
			product.isExtend = Indicator.N;
		}
		if (StringUtils.isNotBlank(productItem.getIsShorten()) && !productItem.getIsShorten().equals(Indicator.N.name())) {
			product.isShorten = Indicator.valueOf(productItem.getIsShorten());
//			product.shortenMinPrincipal = new BigDecimal(productItem.getExtendMinPrincipal());
//			product.shortenPmtMinAmt = new BigDecimal(productItem.getShortenPmtMinAmt());
		} else {
			product.isShorten = Indicator.N;
		}
		if (StringUtils.isNotBlank(productItem.getIsShrink()) && !productItem.getIsShrink().equals(Indicator.N.name())) {
			product.isShrink = Indicator.valueOf(productItem.getIsShrink());
//			product.shrinkMinPrincipal = new BigDecimal(productItem.getShrinkMinPrincipal());
//			product.shrinkPmtMinAmt = new BigDecimal(productItem.getShrinkPmtMinAmt());
		} else {
			product.isShrink = Indicator.N;
		}
		if (StringUtils.isNotBlank(productItem.getAdvSettleInd()) && !productItem.getAdvSettleInd().equals(Indicator.N.name())) {
			product.advSettleInd = Indicator.valueOf(productItem.getAdvSettleInd());
//			product.isAdvSettleAudit = Indicator.valueOf(productItem.getIsAdvSettleAudit()); // 数禾不用
			product.advSettleCurrServFeeInd = productItem.getAdvSettleCurrServFeeInd();
			product.advSettleApplyAdvDays = productItem.getAdvSettleApplyAdvDays();
			product.advSettleDeductAdvDays = productItem.getAdvSettleDeductAdvDays();
		} else {
			product.advSettleInd = Indicator.N;
		}
		if (productItem.getAdvSettleCurrServFeeInd() != null) {
			product.advSettleCurrServFeeInd = productItem.getAdvSettleCurrServFeeInd();// 新增提前结清当期服务费标准
			// by
			// mengpeng
		} else {
			product.advSettleCurrServFeeInd = AdvSettleCurrServFeeInd.U;// 默认不收服务费
		}
		if (StringUtils.isNotBlank(productItem.getReturnInd())) {
			product.returnInd = Indicator.valueOf(productItem.getReturnInd());
			product.returnForFreeDays = productItem.getReturnForFreeDays();
		} else {
			product.returnInd = Indicator.N;
		}

		// 贷后控制 代偿参数（代偿参数 + 代偿手续费）
		if (null != productItem.getIsCompen())
			product.isCompen = productItem.getIsCompen();
		if (null != productItem.getCompenPartnerType())
			product.compenPartnerType = productItem.getCompenPartnerType();
		if (null != productItem.getIsNeedAuditCompen())
			product.isNeedAuditCompen = productItem.getIsNeedAuditCompen();
		if (StringUtils.isNotBlank(productItem.getCompenTigger())) {
			product.compenTigger = this.caseCompenTigger(productItem.getCompenTigger());
		}
		if (StringUtils.isNotBlank(productItem.getCompenFeeDef())) {
			ChargeFeeDef cdf = KC.json.reSerializerNoType(productItem.getCompenFeeDef(), ChargeFeeDef.class);
			cdf.setChargeFeeRate(cdf.getChargeFeeRate().divide(BigDecimal.valueOf(100)));
			product.compenFeeDef = cdf;
		}

		// 合作管理
		// product.coOperationNo = productItem.getCoOperationNo();
		// product.coOperationName = productItem.getCoOperationName();
		product.fundsPlanCd = productItem.getFundPlanCd();
		product.agentPartnerCd = productItem.getAgentPartnerCd();
		product.agentFeeType = productItem.getAgentFeeType();
		if (null != productItem.getAgentFeeRate())
			product.agentFeeRate = productItem.getAgentFeeRate().divide(BigDecimal.valueOf(100));
		product.guaranteePartnerCd = productItem.getGuaranteePartnerCd();
		product.merchantPlanCd = productItem.getMerchantPlanCd();
		product.payOrgCd = productItem.getPayOrgCd();
		product.glProductCd = productItem.getGlProductCd();

        // 》》》》》》》》保存产品下还款冲销
//		List<HierarchyTable> repaymentReversalCode = productItem.getRepaymentReversalCode();
//		for (HierarchyTable item:
//				repaymentReversalCode) {
//			item.productCd=productItem.getProductCd();
//			if(parameterFacility.retrieveParameterObject(item.productCd + VERTICAL_BAR + item.hierarchyTableCd, HierarchyTable.class) ==null ){
//				parameterFacility.addNewParameter(item.productCd + VERTICAL_BAR + item.hierarchyTableCd, item.hierarchyTableName, item);
//			}
//		}

		Product productData = parameterFacility.retrieveParameterObject(productItem.getProductCd(), Product.class);
		if (productData == null) {
			// 保存产品参数
			orderNo += parameterFacility.addNewParameter(productItem.getProductCd(), productItem.getProductName(), product)+",";
			// 将新增产品添加至产品组
			ProductGroup productGroup = parameterFacility.retrieveParameterObject(productItem.getProductGroupCd(),
					ProductGroup.class);
			// 更新产品组参数内产品的map
			if (productGroup.productMap == null) {
				Map<String, String> map = new LinkedHashMap<>();
				map.put(productItem.getProductCd(), productItem.getProductName());
				productGroup.productMap = map;

			} else {
				productGroup.productMap.put(productItem.getProductCd(), productItem.getProductName());
			}
			parameterFacility.updateParameterObject(productItem.getProductGroupCd(), productGroup.productGroupName,
					productGroup,Boolean.FALSE);
		} else {
			throw new ProcessException("新增产品保存失败，该产品已存在");
		}
		return orderNo;
	}
	private Map<RepayMethod, Indicator> caseIsActualDaysInterestMap(String isActualDaysInterestMap) {
		if (StringUtils.isNotBlank(isActualDaysInterestMap)) {
			@SuppressWarnings("unchecked")
			Map<String, String> MapJson = KC.json.reSerializerNoType(isActualDaysInterestMap, Map.class);
			Map<RepayMethod, Indicator> map = new LinkedHashMap<RepayMethod, Indicator>();
			for (String key : MapJson.keySet()) {
				if (StringUtils.isBlank(MapJson.get(key))) {
					continue;
				}
				map.put(RepayMethod.valueOf(key), Indicator.valueOf(MapJson.get(key)));
			}
			return map;
		} else {
			return null;
		}
	}

	/**
	 * 为复制产品信息准备还款冲销顺序的数据
	 *
	 * @param productCd
	 * @return
	 */
	private String getHierarchyDataByProductCd(String productCd) {
		Map<String, HierarchyTable> map = parameterFacility.startWithRetrieveParameter(productCd, HierarchyTable.class);
		List<ProductHierarchyTableItem> listJson = new ArrayList<>();
		for (HierarchyTable ht : map.values()) {
			ProductHierarchyTableItem item = new ProductHierarchyTableItem();
			item.setHierarchyTableCd(ht.hierarchyTableCd.substring(
					ht.hierarchyTableCd.indexOf(Constants.PRODUCT_CD_SPLIT) + 1, ht.hierarchyTableCd.length()));
			item.setHierarchy_description(ht.description);
			item.setHierarchyTableName(ht.hierarchyTableName);
			item.setBnpListData(KC.json.serializerNoType(ht.bnpList));
			item.setHierarchyListData(KC.json.serializerNoType(ht.hierarchyList));
			listJson.add(item);
		}
		return KC.json.serializerNoType(listJson);
	}

	/**
	 * 在新增产品中保存还款冲销顺序
	 * @param listHierData
	 * @param productCd
	 * @param isAdd 是否是新增产品
	 */
	private void caseAndSaveHierarchyData(String listHierData, String productCd ,boolean isAdd) {
		if (StringUtils.isNotBlank(listHierData)) {
			List<ProductHierarchyTableItem> listJson = KC.json.reSerializerNoType(listHierData,  new TypeReference<List<ProductHierarchyTableItem>>() {});

			for (ProductHierarchyTableItem item : listJson) {
				HierarchyTable ht = new HierarchyTable();
				ht.hierarchyTableCd = productCd + Constants.PRODUCT_CD_SPLIT + item.getHierarchyTableCd();
				if(!isAdd){
					HierarchyTable hierarchy = parameterFacility.retrieveParameterObject(ht.hierarchyTableCd, HierarchyTable.class);
					if(hierarchy!=null){
						continue;
					}
				}
				ht.hierarchyTableName = item.getHierarchyTableName();
				ht.productCd = productCd;
				ht.description = item.getHierarchy_description();
				List<String> bnpList = new ArrayList<String>(); // 优先BNP 赋值
				String[] bnps = item.getBnpListData().split(",");
				for (int i = 0; i < bnps.length; i++) {
					bnpList.add(bnps[i]);
				}
				ht.bnpList = bnpList;
				List<String> hierarchyList = new ArrayList<String>();

				String[] hierarchys = item.getHierarchyListData().split(",");
				for (int i = 0; i < hierarchys.length; i++) {
					hierarchyList.add(hierarchys[i]);
				}
				ht.hierarchyList = hierarchyList;

				parameterFacility.addNewParameter(ht.hierarchyTableCd, ht.hierarchyTableName, ht);
			}

		}
	}

	/**
	 * 启用产品
	 *
	 * @param productCd
	 */
	@Override
	public void productEnable(String productCd) {
		Product product = parameterFacility.retrieveParameterObject(productCd, Product.class);
		product.productStatus = Indicator.Y;
		parameterFacility.updateParameterObject(productCd, product.productName, product);
	}

	/**
	 * 停用产品
	 *
	 * @param productCd
	 */
	@Override
	public void productStop(String productCd) {
		Product product = parameterFacility.retrieveParameterObject(productCd, Product.class);
		product.productStatus = Indicator.N;
		parameterFacility.updateParameterObject(productCd, product.productName, product);
	}

	/**
	 * 启用子产品
	 *
	 * @param productSubCd
	 */
	@Override
	public void productSubEnable(String productSubCd) {
		ProductSub productSub = parameterFacility.retrieveParameterObject(productSubCd, ProductSub.class);
		productSub.status = Indicator.Y;
		parameterFacility.updateParameterObject(productSubCd, productSub.productSubName, productSub);
	}

	/**
	 * 停用子产品
	 *
	 * @param productSubCd
	 */
	@Override
	public void productSubStop(String productSubCd) {
		ProductSub productSub = parameterFacility.retrieveParameterObject(productSubCd, ProductSub.class);
		productSub.status = Indicator.N;
		parameterFacility.updateParameterObject(productSubCd, productSub.productSubName, productSub);
	}

	/**
	 * 修改产品参数信息
	 *
	 * @param productItem
	 */
	@Override
	public String  updateProductItem(ProductItem productItem) {
		Product product = parameterFacility.retrieveParameterObject(productItem.getProductCd(), Product.class);
		// 组装参数数据
		// 基础信息
		// if(StringUtils.isNotBlank(productItem.getProductCd()))
		// product.productCd=productItem.getProductCd();
		if (StringUtils.isNotBlank(productItem.getProductName())) {
//			// 修改产品组下产品名称
//			if (!productItem.getProductName().equals(product.productName)) {
//				ProductGroup group = parameterFacility.retrieveParameterObject(productItem.getProductGroupCd(),
//						ProductGroup.class);
//				group.productMap.put(product.productCd, productItem.getProductName());
//				parameterFacility.updateParameterObject(group.productGroupCd, group.productGroupName, group);
//			}
			product.productName = productItem.getProductName();
		}
		// 产品类型不可修改
		/*
		 * if (StringUtils.isNotBlank(productItem.getProductType()))
		 * product.productType =
		 * ProductType.valueOf(productItem.getProductType());
		 */
		if (StringUtils.isNotBlank(productItem.getDescription()))
			product.description = productItem.getDescription();
		// 产品组代码不可修改
		// if(StringUtils.isNotBlank(productItem.getProductGroupCd()))
		// product.productGroupCd = productItem.getProductGroupCd();
		// 还款方式不可修改，余洋說可以修改
		product.repayMethod = productItem.getRepayMethod();
		if (StringUtils.isNotBlank(productItem.getSmsProductCd()))
			product.smsProductCd = productItem.getSmsProductCd();
//		if (StringUtils.isNotBlank(productItem.getCycleTypeDeclare()))
//			product.cycleTypeMap = this.caseCycleTypeDeclare(productItem.getCycleTypeDeclare()); TODO 不影响产品工厂进度，暂时注释掉
			// 周期间隔类型
		if (StringUtils.isNotBlank(productItem.getCycleIntervalTypeDeclare()))
			product.cycleIntervalType = this.caseCycleIntervalTypeDeclare(productItem.getCycleIntervalTypeDeclare());

		Map<RepayMethod, CycleType> cycleTypeMap = new HashMap<>();
		if (StringUtils.isNotBlank(productItem.getAI_cycleTypeDeclare())){
			cycleTypeMap.put(RepayMethod.AI, CycleType.valueOf(productItem.getAI_cycleTypeDeclare()));
		}
		if (StringUtils.isNotBlank(productItem.getOT_cycleType())){
			cycleTypeMap.put(RepayMethod.OT, CycleType.valueOf(productItem.getOT_cycleType()));
		}
		product.cycleTypeMap = cycleTypeMap;

		Map<RepayMethod, CycleIntervalType> cycleIntervalType = new HashMap<>();
		if (StringUtils.isNotBlank(productItem.getOT_cycleIntervalType())){
			cycleIntervalType.put(RepayMethod.OT, CycleIntervalType.valueOf(productItem.getOT_cycleIntervalType()));
		}
		product.cycleIntervalType = cycleIntervalType;

		Map<RepayMethod, Integer> cycleIntervalMap = new HashMap<>();
		cycleIntervalMap.put(RepayMethod.AI, productItem.getAI_cycleInterval());
		cycleIntervalMap.put(RepayMethod.OT, productItem.getOT_cycleInterval());
		product.cycleIntervalMap = cycleIntervalMap;

		Map<RepayMethod, Indicator> isActualDaysInterestMap = new HashMap<>();
		if (productItem.getOT_isMonCountDay() != null){
			isActualDaysInterestMap.put(RepayMethod.OT, productItem.getOT_isMonCountDay());
		}
		product.isActualDaysInterestMap = isActualDaysInterestMap;

		Map<RepayMethod, CycleAdjType> cycleAdjTypeMap = new HashMap<>();
		if (StringUtils.isNotBlank(productItem.getAI_cycleAdjType()) && !"null".equals(productItem.getAI_cycleAdjType().trim())){
			cycleAdjTypeMap.put(RepayMethod.AI, CycleAdjType.valueOf(productItem.getAI_cycleAdjType()));
		}
		if (StringUtils.isNotBlank(productItem.getOT_cycleAdjType()) && !"null".equals(productItem.getOT_cycleAdjType().trim())){
			cycleAdjTypeMap.put(RepayMethod.OT, CycleAdjType.valueOf(productItem.getOT_cycleAdjType()));
		}
		product.cycleAdjTypeMap = cycleAdjTypeMap;

		Map<RepayMethod, Integer> cycleAdjValueMap = new HashMap<>();
		cycleAdjValueMap.put(RepayMethod.AI, productItem.getAI_cycleAdjValue());
		cycleAdjValueMap.put(RepayMethod.OT, productItem.getOT_cycleAdjValue());
		product.cycleAdjValueMap = cycleAdjValueMap;

		if (productItem.getAdjustmentRules() != null)
			product.adjustmentRules = productItem.getAdjustmentRules();

		if (productItem.getBankCardType() != null)
			product.bankCardType = productItem.getBankCardType();

		if (StringUtils.isNotBlank(productItem.getQuotaAccount()))
			product.quotaAccount = productItem.getQuotaAccount();

//		if (StringUtils.isNotBlank(productItem.getCycleIntervalDeclare()))
//			product.cycleIntervalMap = this.caseCycleIntervalDeclare(productItem.getCycleIntervalDeclare());
//		if (StringUtils.isNotBlank(productItem.getIsActualDaysInterestMapDeclare()))
//			product.isActualDaysInterestMap = this
//					.caseIsActualDaysInterestMap(productItem.getIsActualDaysInterestMapDeclare());

		// TODO 修改的地方
//		if (StringUtils.isNotBlank(productItem.getCycleAdjTypeDeclare()))
//			product.cycleAdjTypeMap = caseCycleAdjTypeDeclare(productItem.getCycleAdjTypeDeclare());
//		if (StringUtils.isNotBlank(productItem.getCycleAdjValueDeclare()))
//			product.cycleAdjValueMap = caseCycleAdjValueDeclare(productItem.getCycleAdjValueDeclare());
		if (StringUtils.isNotBlank(productItem.getIsAcruDelayInt()))
			product.isAcruDelayInt = Indicator.valueOf(productItem.getIsAcruDelayInt());
		if (StringUtils.isNotBlank(productItem.getPenaltyRadix()))
			product.penaltyRadix = BucketRadix.valueOf(productItem.getPenaltyRadix());
		if (StringUtils.isNotBlank(productItem.getPenaltyRatePeriod()))
			product.penaltyRatePeriod = RatePeriod.valueOf(productItem.getPenaltyRatePeriod());
		if (StringUtils.isNotBlank(productItem.getPenaltyUpType()))
			product.penaltyUpType = PenaltyUpType.valueOf(productItem.getPenaltyUpType());
		if (productItem.getPenaltyUpVal() != null)
			product.penaltyUpVal = productItem.getPenaltyUpVal();
		if (StringUtils.isNotBlank(productItem.getCompoundRatePeriod()))
			product.compoundRatePeriod = RatePeriod.valueOf(productItem.getCompoundRatePeriod());
		// 产品状态不可修改
		/*
		 * if (StringUtils.isNotBlank(productItem.getProductStatus()))
		 * product.productStatus =
		 * Indicator.valueOf(productItem.getProductStatus());
		 */
		if (StringUtils.isNotBlank(productItem.getAcctingMode()))
			product.acctingMode = AcctingMode.valueOf(productItem.getAcctingMode());
		if (StringUtils.isNotBlank(productItem.getIsJointLoan()))
			product.isJointLoan = Indicator.valueOf(productItem.getIsJointLoan());
		if (null != productItem.getExpireMonth())
			product.expireMonth = productItem.getExpireMonth();
		if (null != productItem.getRefundDirectionType())
			product.refundDirectionType = productItem.getRefundDirectionType();

		// if(productItem.getMaxTermCnt()!=null)
		// product.maxTermCnt = productItem.getMaxTermCnt();
		// if(productItem.getMinTermCnt()!=null)
		// product.minTermCnt = productItem.getMinTermCnt();

		// 额度控制
		if (StringUtils.isNotBlank(productItem.getLimitCategory()))
			product.limitCategory = productItem.getLimitCategory();
		if (StringUtils.isNotBlank(productItem.getLimitRecover()))
			product.limitRecover = LimitRecover.valueOf(productItem.getLimitRecover());
		if (StringUtils.isNotBlank(productItem.getWithdrawType()))
			product.withdrawType = WithdrawType.valueOf(productItem.getWithdrawType());
		if (StringUtils.isNotBlank(productItem.getLimitLevelList()))
			product.limitLevelList = caselimitLevelList(productItem.getLimitLevelList());

		// 放款属性
		if (StringUtils.isNotBlank(productItem.getWithdrawMode()))
			product.withdrawMode = WithdrawMode.valueOf(productItem.getWithdrawMode());
		if (StringUtils.isNotBlank(productItem.getSetupMode()))
			product.setupMode = SetupMode.valueOf(productItem.getSetupMode());
		if (StringUtils.isNotBlank(productItem.getEstiWarnAmt()))
			product.estiWarnAmt = new BigDecimal(productItem.getEstiWarnAmt());

		if (StringUtils.isNotBlank(productItem.getWithdrawType()))
			product.withdrawAuditType = WithdrawAuditType.valueOf(productItem.getWithdrawAuditType());
		if (StringUtils.isNotBlank(productItem.getAutoAuditMaxAmt()))
			product.autoAuditMaxAmt = new BigDecimal(productItem.getAutoAuditMaxAmt());
		if (StringUtils.isNotBlank(productItem.getAutoWithdrawDayLimit()))
			product.autoWithdrawDayLimit = new BigDecimal(productItem.getAutoWithdrawDayLimit());
		product.withdrawingAllowDays = productItem.getWithdrawingAllowDays();
		if (StringUtils.isNotBlank(productItem.getWithdrawingMinAmt())){
			product.withdrawingMinAmt = new BigDecimal(productItem.getWithdrawingMinAmt());
		}else{
			product.withdrawingMinAmt = BigDecimal.ZERO;
		}

		// 产品还款属性
		if (StringUtils.isNotBlank(productItem.getCardPlace()))
			product.cardPlace = CardPlace.valueOf(productItem.getCardPlace());
		if (StringUtils.isNotBlank(productItem.getPmtMinAmt()))
			product.pmtMinAmt = new BigDecimal(productItem.getPmtMinAmt());
		if (StringUtils.isNotBlank(productItem.getPmtDueDayType()))
			product.pmtDueDayType = PmtDueDayType.valueOf(productItem.getPmtDueDayType());

		if (StringUtils.isNotBlank(productItem.getStmtDayType()))
			product.stmtDayType = StmtDayType.valueOf(productItem.getStmtDayType());
		if (StringUtils.isNotBlank(productItem.getFixDate()))
			product.fixDate = Integer.valueOf(productItem.getFixDate());
		if (StringUtils.isNotBlank(productItem.getCycleAdjType()))
			product.cycleAdjType =  CycleAdjType.valueOf(productItem.getCycleAdjType());
		if (StringUtils.isNotBlank(productItem.getCycleAdjValue()==null?"":productItem.getCycleAdjValue().toString()))
			product.cycleAdjValue = Integer.valueOf(productItem.getCycleAdjValue());
		if (productItem.getGraceDays() != null)
			product.graceDays = productItem.getGraceDays();
		// if (productItem.getDdDays() != null) by mengpeng 如果值为空，也可以填入 非必填选项
		product.ddDays = productItem.getDdDays();
		// if (productItem.getKeepingDdDays() != null) by mengpeng 如果值为空，也可以填入
		// 非必填选项
		product.keepingDdDays = productItem.getKeepingDdDays();
		if (StringUtils.isNotBlank(productItem.getPmtDueNoticeAdvDays()))
			product.pmtDueNoticeAdvDays = productItem.getPmtDueNoticeAdvDays();
		product.hierarchyTableMap = caseHierarchyOfProductSave(productItem);

		// 费项定义
		if (!CollectionUtils.isEmpty(productItem.getFees()))
			product.fees=productItem.getFees();
		if (productItem.getOverdueLiquidatedDamages()!=null)
			product.overdueLiquidatedDamages=productItem.getOverdueLiquidatedDamages();
		if (StringUtils.isNotBlank(productItem.getIsWithdrawFee())) {
			product.isWithdrawFee = Indicator.valueOf(productItem.getIsWithdrawFee());
		} else {
			product.isWithdrawFee = Indicator.N;
		}
		if (StringUtils.isNotBlank(productItem.getIsMulctFee()))
			product.isMulctFee = Indicator.valueOf(productItem.getIsMulctFee());
		if (StringUtils.isNotBlank(productItem.getIsLateFee()))
			product.isLateFee = Indicator.valueOf(productItem.getIsLateFee());
		if (StringUtils.isNotBlank(productItem.getIsLoanServFee()))
			product.isLoanServFee = Indicator.valueOf(productItem.getIsLoanServFee());
		if (StringUtils.isNotBlank(productItem.getIsTermServFee()))
			product.isTermServFee = Indicator.valueOf(productItem.getIsTermServFee());
		if (StringUtils.isNotBlank(productItem.getIsStampTax()))
			product.isStampTax = Indicator.valueOf(productItem.getIsStampTax());
		if (StringUtils.isNotBlank(productItem.getIsValueAddTax()))
			product.isValueAddTax = Indicator.valueOf(productItem.getIsValueAddTax());
		if (productItem.getGuaranteeFee()!=null)
			product.isGuaranteeFee = productItem.getGuaranteeFee();
		if (StringUtils.isNotBlank(productItem.getServiceFeeDeclare()))
			product.serviceFeeDeclare = caseServiceFeeDeclare(productItem.getServiceFeeDeclare());

		if (StringUtils.isNotBlank(productItem.getIsAdvSettleAudit()))
			product.isAdvSettleAudit = Indicator.valueOf(productItem.getIsAdvSettleAudit());
		if (productItem.getAdvSettleCurrServFeeInd() != null) {
			product.advSettleCurrServFeeInd = productItem.getAdvSettleCurrServFeeInd();
		}

		// 贷后控制 贷后相关
		if (StringUtils.isNotBlank(productItem.getAgingType()))
			product.agingType = AgingType.valueOf(productItem.getAgingType());
		// if (StringUtils.isNotBlank(productItem.getOverDueTolerRate()))
		// product.overDueTolerRate = new
		// BigDecimal(productItem.getOverDueTolerRate()).divide(new
		// BigDecimal(100));
		// if (StringUtils.isNotBlank(productItem.getOverDueTolerAmt()))
		// product.overDueTolerAmt = new
		// BigDecimal(productItem.getOverDueTolerAmt());
		if (StringUtils.isNotBlank(productItem.getCollectInMaxAmt()))
			product.collectInMaxAmt = new BigDecimal(productItem.getCollectInMaxAmt());
		if (StringUtils.isNotBlank(productItem.getTerminateInd()))
			product.terminateInd = TerminateInd.valueOf(productItem.getTerminateInd());
		if (productItem.getTerminateValue() != null)
			product.terminateValue = productItem.getTerminateValue();
		// 自动核销标识
		if (StringUtils.isNotBlank(productItem.getIsWriteOff().toString()))
			product.isWriteOff = productItem.getIsWriteOff();
		if (Indicator.Y.toString().equals(productItem.getIsWriteOff().name()))
			;
		product.writeOffOverDueDays = productItem.getWriteOffOverDueDays();

		if (productItem.getIsCycleDayChange() != null
				&& !productItem.getIsCycleDayChange().equals(Indicator.N.name())) {
			product.isCycleDayChange = Indicator.valueOf(productItem.getIsCycleDayChange());
			product.cycleDayChangeTermMinDays = productItem.getCycleDayChangeApplyAdvDays();
			product.cycleDayChangeApplyMinPaidTerm = productItem.getCycleDayChangeApplyMinPaidTerm();
			product.cycleDayChangeApplyIntervalTerm = productItem.getCycleDayChangeApplyIntervalTerm();
			product.cycleDayChangeMaxCnt = productItem.getCycleDayChangeMaxCnt();
//			product.isCycleDayChangeAudit = Indicator.valueOf(productItem.getIsCycleDayChangeAudit());
		} else {
			product.isCycleDayChange = Indicator.N;
			product.cycleDayChangeTermMinDays = defaultCycleDayChangeTermMinDays(productItem.getCycleDayChangeApplyAdvDays());
		}
		if (StringUtils.isNotBlank(productItem.getIsExtend()) && !productItem.getIsExtend().equals(Indicator.N.name())) {
			product.isExtend = this.isEmpty(productItem.getIsExtend())? null:Indicator.valueOf(productItem.getIsExtend());
			product.isExtendAudit =this.isEmpty(productItem.getIsExtendAudit()) ? null : Indicator.valueOf(productItem.getIsExtendAudit());
			product.extendMinPrincipal = new BigDecimal(productItem.getExtendMinPrincipal());
			product.extendMinTerm = productItem.getExtendMinTerm();
		} else {
			product.isExtend = Indicator.N;
		}
		if (StringUtils.isNotBlank(productItem.getIsShorten()) && !productItem.getIsShorten().equals(Indicator.N.name())) {
			product.isShorten = Indicator.valueOf(productItem.getIsShorten());
//			product.shortenMinPrincipal = new BigDecimal(productItem.getExtendMinPrincipal());
//			product.shortenPmtMinAmt = new BigDecimal(productItem.getShortenPmtMinAmt());
		} else {
			product.isShorten = Indicator.N;
		}
		if (StringUtils.isNotBlank(productItem.getIsShrink()) && !productItem.getIsShrink().equals(Indicator.N.name())) {
			product.isShrink = Indicator.valueOf(productItem.getIsShrink());
//			product.shrinkMinPrincipal = new BigDecimal(productItem.getShrinkMinPrincipal());
//			product.shrinkPmtMinAmt = new BigDecimal(productItem.getShrinkPmtMinAmt());
		} else {
			product.isShrink = Indicator.N;
		}
		if (productItem.getAdvSettleInd() != null && !productItem.getAdvSettleInd().equals(Indicator.N.name())) {
			product.advSettleInd = this.isEmpty(productItem.getAdvSettleInd()) ? null:Indicator.valueOf(productItem.getAdvSettleInd());
			product.isAdvSettleAudit = this.isEmpty(productItem.getIsAdvSettleAudit())? null : Indicator.valueOf(productItem.getIsAdvSettleAudit());
			product.advSettleApplyAdvDays = productItem.getAdvSettleApplyAdvDays();
			product.advSettleDeductAdvDays = productItem.getAdvSettleDeductAdvDays();
		} else {
			product.advSettleInd = Indicator.N;
		}
		if (StringUtils.isNotBlank(productItem.getReturnInd())) {
			product.returnInd = Indicator.valueOf(productItem.getReturnInd());
			product.returnForFreeDays = productItem.getReturnForFreeDays();
		} else {
			product.returnInd = Indicator.N;
		}

		// 贷后控制 代偿参数（代偿参数 + 代偿手续费）
		if (null != productItem.getIsCompen())
			product.isCompen = productItem.getIsCompen();
		if (null != productItem.getCompenPartnerType())
			product.compenPartnerType = productItem.getCompenPartnerType();
		if (null != productItem.getIsNeedAuditCompen())
			product.isNeedAuditCompen = productItem.getIsNeedAuditCompen();
		if (StringUtils.isNotBlank(productItem.getCompenTigger())) { // Map<CompenTriggerType,
			// String>
			// conpenMap
			// = new
			// HashMap<CompenTriggerType,
			// String>();
			product.compenTigger = this.caseCompenTigger(productItem.getCompenTigger());
			// product.compenTigger =
			// JSON.parseObject(productItem.getCompenTigger(),
			// compenTigger.Class);
		}
		// product.compenTigger =
		// JSON.parseObject(productItem.getCompenTigger(), Map.class);

		if (StringUtils.isNotBlank(productItem.getCompenFeeDef())) {
			ChargeFeeDef cdf = KC.json.reSerializerNoType(productItem.getCompenFeeDef(), ChargeFeeDef.class);
			cdf.setChargeFeeRate(cdf.getChargeFeeRate().divide(BigDecimal.valueOf(100)));
			product.compenFeeDef = cdf;
		}

		String orderNo = "";
		// 合作管理
		// product.coOperationNo = productItem.getCoOperationNo();
		// product.coOperationName = productItem.getCoOperationName();

		product.fundsPlanCd = productItem.getFundPlanCd();
		product.agentPartnerCd = productItem.getAgentPartnerCd();
		product.agentFeeType = productItem.getAgentFeeType();
		if (null != productItem.getAgentFeeRate())
			product.agentFeeRate = productItem.getAgentFeeRate().divide(BigDecimal.valueOf(100));
		product.guaranteePartnerCd = productItem.getGuaranteePartnerCd();
		product.merchantPlanCd = productItem.getMerchantPlanCd();
		product.payOrgCd = productItem.getPayOrgCd();
		product.glProductCd = productItem.getGlProductCd();

        // 》》》》》》》》保存产品下还款冲销
//        List<HierarchyTable> repaymentReversalCode = productItem.getRepaymentReversalCode();
//        for (HierarchyTable item:
//                repaymentReversalCode) {
//            item.productCd=productItem.getProductCd();
//            if(parameterFacility.retrieveParameterObject(item.productCd + VERTICAL_BAR + item.hierarchyTableCd, HierarchyTable.class) ==null ){
//                parameterFacility.addNewParameter(item.productCd + VERTICAL_BAR + item.hierarchyTableCd, item.hierarchyTableName, item);
//            }
//        }
		
		Product productData = parameterFacility.retrieveParameterObject(productItem.getProductCd(), Product.class);
		if (productData != null) {
			// 更新产品参数
			orderNo+=parameterFacility.updateParameterObject(productItem.getProductCd(), product.productName, product)+",";
			// 将修改产品名称更新到产品组
			ProductGroup productGroup = parameterFacility.retrieveParameterObject(productItem.getProductGroupCd(),
					ProductGroup.class);
			if (!productGroup.productMap.containsValue(productItem.getProductName())) {
				productGroup.productMap.put(productItem.getProductCd(), productItem.getProductName());
			}
			parameterFacility.updateParameterObject(productItem.getProductGroupCd(), productGroup.productGroupName,
					productGroup,Boolean.FALSE);
		} else {
			throw new ProcessException("该产品更新失败，该产品不存在");
		}

		return orderNo;
	}

	private Boolean isEmpty(String str) {
		return StringUtils.isEmpty(str) || str.trim().equals("null");
	}

	/**
	 * 自定义费项转换
	 *
	 * @param serviceFeeDeclare
	 * @return
	 */
	private Map<String, String> caseServiceFeeDeclare(String serviceFeeDeclare) {
		if (StringUtils.isNotBlank(serviceFeeDeclare)) {
			List<ServiceFeeTxnCodeItem> listJson = KC.json.reSerializerNoType(serviceFeeDeclare,  new TypeReference<List<ServiceFeeTxnCodeItem>>() {});
			Map<String, String> map = new LinkedHashMap<String, String>();
			for (ServiceFeeTxnCodeItem item : listJson) {
				map.put(item.getServiceFeeCd(), item.getServiceFeeDescription());
			}
			return map;
		} else {
			return null;
		}

	}

	/**
	 * 结息日月末调整值转换
	 *
	 * @param cycleAdjValueDeclare
	 * @return
	 */
	private Map<RepayMethod, Integer> caseCycleAdjValueDeclare(String cycleAdjValueDeclare) {
		if (StringUtils.isNotBlank(cycleAdjValueDeclare)) {
			@SuppressWarnings("unchecked")
			Map<String, String> MapJson = KC.json.reSerializerNoType(cycleAdjValueDeclare, Map.class);
			Map<RepayMethod, Integer> map = new LinkedHashMap<RepayMethod, Integer>();
			for (String key : MapJson.keySet()) {
				if (StringUtils.isNotBlank(MapJson.get(key))) {
					map.put(RepayMethod.valueOf(key), Integer
							.valueOf(StringUtils.isNotBlank(MapJson.get(key)) == false ? "0" : MapJson.get(key)));
				}
			}
			return map;
		} else {
			return null;
		}
	}

	/**
	 * 结息日月末调整类型
	 *
	 * @param cycleAdjTypeDeclare
	 * @return
	 */
	private Map<RepayMethod, CycleAdjType> caseCycleAdjTypeDeclare(String cycleAdjTypeDeclare) {
		if (StringUtils.isNotBlank(cycleAdjTypeDeclare)) {
			@SuppressWarnings("unchecked")
			Map<String, String> MapJson = KC.json.reSerializerNoType(cycleAdjTypeDeclare, Map.class);
			Map<RepayMethod, CycleAdjType> map = new LinkedHashMap<RepayMethod, CycleAdjType>();
			for (String key : MapJson.keySet()) {
				map.put(RepayMethod.valueOf(key), CycleAdjType.valueOf(MapJson.get(key)));
			}
			return map;
		} else {
			return null;
		}
	}

	/**
	 * 周期间隔转换
	 */
	private Map<RepayMethod, Integer> caseCycleIntervalDeclare(String cycleIntervalDeclare) {
		if (StringUtils.isNotBlank(cycleIntervalDeclare)) {
			@SuppressWarnings("unchecked")
			Map<String, String> MapJson = KC.json.reSerializerNoType(cycleIntervalDeclare, Map.class);
			Map<RepayMethod, Integer> map = new LinkedHashMap<RepayMethod, Integer>();
			for (String key : MapJson.keySet()) {
				map.put(RepayMethod.valueOf(key),
						Integer.valueOf(StringUtils.isNotBlank(MapJson.get(key)) == false ? "0" : MapJson.get(key)));
			}
			return map;
		} else {
			return null;
		}
	}

	/**
	 * 代偿触发条件
	 *
	 * @return
	 */
	private Map<CompenTriggerType, String> caseCompenTigger(String compenTiggerDeclare) {
		if (StringUtils.isNotBlank(compenTiggerDeclare)) {
			@SuppressWarnings("unchecked")
			Map<String, String> MapJson = KC.json.reSerializerNoNull(compenTiggerDeclare, Map.class);
			Map<CompenTriggerType, String> map = new HashMap<CompenTriggerType, String>();
			if (MapJson != null) {
				for (String key : MapJson.keySet()) {
					map.put(CompenTriggerType.valueOf(key), MapJson.get(key));
				}
			}
			return map;
		} else {
			return null;
		}
	}

	/**
	 * 周期类型转换
	 *
	 * @param cycleTypeDeclare
	 * @return
	 */
	private Map<RepayMethod, CycleType> caseCycleTypeDeclare(String cycleTypeDeclare) {
		if (StringUtils.isNotBlank(cycleTypeDeclare)) {
			@SuppressWarnings("unchecked")
			Map<String, String> MapJson = KC.json.reSerializerNoType(cycleTypeDeclare, Map.class);
			Map<RepayMethod, CycleType> map = new LinkedHashMap<RepayMethod, CycleType>();
			for (String key : MapJson.keySet()) {
				map.put(RepayMethod.valueOf(key), CycleType.valueOf(MapJson.get(key)));
			}
			return map;
		} else {
			return null;
		}
	}

	/**
	 * 周期间隔类型转换
	 * @return
	 */
	private Map<RepayMethod, CycleIntervalType> caseCycleIntervalTypeDeclare(String cycleIntervalTypeDeclare) {
		if (StringUtils.isNotBlank(cycleIntervalTypeDeclare)) {
			@SuppressWarnings("unchecked")
			Map<String, String> MapJson = KC.json.reSerializerNoType(cycleIntervalTypeDeclare, Map.class);
			Map<RepayMethod, CycleIntervalType> map = new LinkedHashMap<RepayMethod, CycleIntervalType>();
			for (String key : MapJson.keySet()) {
				if (StringUtils.isBlank(MapJson.get(key))) {
					continue;
				}
				map.put(RepayMethod.valueOf(key), CycleIntervalType.valueOf(MapJson.get(key)));
			}
			return map;
		} else {
			return null;
		}
	}

	/**
	 * 还款方式数据转换
	 *
	 * @param repayMethodList
	 * @return
	 */
	private List<RepayMethod> caseRepayMethodList(String repayMethodList) {
		if (StringUtils.isNotBlank(repayMethodList)) {
			String[] strs = repayMethodList.split(",");
			List<RepayMethod> list = new ArrayList<RepayMethod>();
			for (String str : strs) {
				list.add(RepayMethod.valueOf(str));
			}
			return list;
		} else {
			return null;
		}
	}

	/**
	 * 灵活包包含服务列表数据转换
	 *
	 * @param GuaranteeFeeList
	 * @return
	 */
	private List<LoanAction> caseGuaranteeFeeList(String GuaranteeFeeList) {
		if (StringUtils.isNotBlank(GuaranteeFeeList)) {
			String[] strs = GuaranteeFeeList.split(",");
			List<LoanAction> list = new ArrayList<LoanAction>();
			for (String str : strs) {
				list.add(LoanAction.valueOf(str));
			}
			return list;
		} else {
			return null;
		}
	}

	/**
	 * 还款冲销表代码数据转换
	 *
	 * @param productItem
	 * @return
	 */
	private Map<String, String> caseHierarchy(ProductItem productItem) {
		Map<String, String> map = new LinkedHashMap<String, String>();
		map.put("C", productItem.getHierarchySelect_0C());
		map.put("0", productItem.getHierarchySelect_00());
		map.put("1", productItem.getHierarchySelect_01());
		map.put("2", productItem.getHierarchySelect_02());
		map.put("3", productItem.getHierarchySelect_03());
		map.put("4", productItem.getHierarchySelect_04());
		map.put("5", productItem.getHierarchySelect_05());
		map.put("6", productItem.getHierarchySelect_06());
		map.put("7", productItem.getHierarchySelect_07());
		map.put("8", productItem.getHierarchySelect_08());
		map.put("9", productItem.getHierarchySelect_09());
		return map;
	}

	/**
	 * 在新增产品中 还款冲销表代码数据转换 因为在新增产品中的还款冲销顺序信息都是在页面中 维护也是
	 * 其输入冲销code与产品code分离，导致select的key值仅仅是冲销code， 因此需要在后台做特殊处理 拼接数据库中实际存储的冲销code
	 *
	 * @param productItem
	 * @return
	 */
	private Map<String, String> caseHierarchyOfProductSave(ProductItem productItem) {
		Map<String, String> map = new LinkedHashMap<String, String>();
		map.put("C",  productItem.getHierarchySelect_0C());
		map.put("0",  productItem.getHierarchySelect_00());
		map.put("1",  productItem.getHierarchySelect_01());
		map.put("2",  productItem.getHierarchySelect_02());
		map.put("3",  productItem.getHierarchySelect_03());
		map.put("4",  productItem.getHierarchySelect_04());
		map.put("5",  productItem.getHierarchySelect_05());
		map.put("6",  productItem.getHierarchySelect_06());
		map.put("7",  productItem.getHierarchySelect_07());
		map.put("8",  productItem.getHierarchySelect_08());
		map.put("9",  productItem.getHierarchySelect_09());
		return map;
	}

	/**
	 * 额度层次结构 数据转换
	 *
	 * @param limitLevelList
	 * @return
	 */
	private List<LimitLevel> caselimitLevelList(String limitLevelList) {
		if (StringUtils.isNotBlank(limitLevelList)) {
			String[] strs = limitLevelList.split(",");
			List<LimitLevel> list = new ArrayList<LimitLevel>();
			for (String str : strs) {
				list.add(LimitLevel.valueOf(str));
			}
			return list;
		} else {
			return null;
		}
	};

//	public static void main(String[] args) {
//		String str = "[{\"serviceFeeCd\":\"123|\",\"postTxnCode\":\"T102|退款入账\",\"refundTxnCode\":\"G103|本金转出\",\"crTxnCode\":\"G103|本金转出\",\"dbTxnCode\":\"T103|提款入账\",\"serviceFeeDescription\":\"|undefined\"},{\"serviceFeeCd\":\"21321|\",\"postTxnCode\":\"G103|本金转出\",\"refundTxnCode\":\"G104|本金转入\",\"crTxnCode\":\"G104|本金转入\",\"dbTxnCode\":\"G103|本金转出\",\"serviceFeeDescription\":\"|undefined\"}]";
//		System.out.println(str);
//		List<ServiceFeeTxnCodeItem> listPerson = JSON.parseArray(str, ServiceFeeTxnCodeItem.class);
//		System.out.println(listPerson.size());
//	}

	/**
	 * 保存新增子产品
	 */
	@Override
	public String saveProductSubItem(ProductSubItem productsubItem) {
		ProductSub productSub = new ProductSub();
		// 获取产品参数
		Product product = parameterFacility.retrieveParameterObject(productsubItem.getProductCd(), Product.class);
		// todo校验定价数据完整

		// 组装子产品对象
		// 基础信息
		if (productsubItem.getAdvSettleFeeDef_capCharge() != null)
			productSub.advSettleFeeDef_capCharge = String.valueOf(productsubItem.getAdvSettleFeeDef_capCharge());

		if (StringUtils.isNotBlank(productsubItem.getProductSubCd()))
			productSub.productSubCd = productsubItem.getProductCd() + Constants.PRODUCT_CD_SPLIT
					+ productsubItem.getProductSubCd();

		if (StringUtils.isNotBlank(productsubItem.getProductSubName()))
			productSub.productSubName = productsubItem.getProductSubName();

		if (StringUtils.isNotBlank(productsubItem.getDescription()))
			productSub.description = productsubItem.getDescription();

		if (StringUtils.isNotBlank(productsubItem.getRepayMethod()))
			productSub.repayMethod = RepayMethod.valueOf(productsubItem.getRepayMethod());

		if (productsubItem.getCycleCnt() != null)
			productSub.cycleCnt = productsubItem.getCycleCnt();

		BigDecimal num =  BigDecimal.valueOf(100);
		if (StringUtils.isNotBlank(productsubItem.getMaxAmt()))
			productSub.maxAmt =  new BigDecimal(productsubItem.getMaxAmt()).multiply(num);

		if (StringUtils.isNotBlank(productsubItem.getMinAmt()))
			productSub.minAmt = new BigDecimal(productsubItem.getMinAmt()).multiply(num);

		if (StringUtils.isNotBlank(productsubItem.getTag()))
			productSub.tag = productsubItem.getTag();

		if (productsubItem.getCycleIntervalMin() != null)
			productSub.cycleIntervalMin = productsubItem.getCycleIntervalMin();
		if (productsubItem.getCycleIntervalMax() != null)
			productSub.cycleIntervalMax = productsubItem.getCycleIntervalMax();

		if (StringUtils.isNotBlank(productsubItem.getStatus()))
			productSub.status = Indicator.valueOf(productsubItem.getStatus());
		if (StringUtils.isNotBlank(productsubItem.getStartDate()))
			productSub.startDate = KC.date.parse(productsubItem.getStartDate(), DateTimePatternConstant.DATE_LINE);
		if (StringUtils.isNotBlank(productsubItem.getEndDate()))
			productSub.endDate = KC.date.parse(productsubItem.getEndDate(), DateTimePatternConstant.DATE_LINE);
		// 利率信息
		if (StringUtils.isNotBlank(productsubItem.getInterestRatePeriod()))
			productSub.interestRatePeriod = RatePeriod.valueOf(productsubItem.getInterestRatePeriod());
		if (StringUtils.isNotBlank(productsubItem.getInterestRate()))
			productSub.interestRate = new BigDecimal(productsubItem.getInterestRate())
					.divide(BigDecimal.valueOf(100));

		if (StringUtils.isNotBlank(productsubItem.getPenaltyRate()))
			productSub.penaltyRate = new BigDecimal(productsubItem.getPenaltyRate())
					.divide(BigDecimal.valueOf(100));

		if (StringUtils.isNotBlank(productsubItem.getPenaltyUpValue()))
			productSub.penaltyUpRate = new BigDecimal(productsubItem.getPenaltyUpValue())
					.divide(BigDecimal.valueOf(100));

		if (StringUtils.isNoneBlank(productsubItem.getPenaltyPurposeRate()))
			productSub.penaltyPurposeRate = new BigDecimal(productsubItem.getPenaltyPurposeRate())
					.divide(BigDecimal.valueOf(100));

		productSub.compoundRate = BigDecimal.ZERO;
		// compoundRate页面上已隐藏 采用固定值
		/*
		 * if (productsubItem.getCompoundRate() != null) productSub.compoundRate
		 * = BigDecimal.valueOf(productsubItem.getCompoundRate()).divide(
		 * BigDecimal.valueOf(100));
		 */

		if (productsubItem.getRepayFreeIntInd() != null)
			productSub.repayFreeIntInd = productsubItem.getRepayFreeIntInd();

		if (StringUtils.isNotBlank(productsubItem.getGuaranteeFeeRate()))
			productSub.GuaranteeFeeRate = new BigDecimal(productsubItem.getGuaranteeFeeRate())
					.divide(BigDecimal.valueOf(100));
		// 费项定价
		// 提款提货手续费
		if (Indicator.Y.equals(product.isWithdrawFee)) {
			ChargeFeeDef withdrawFee = new ChargeFeeDef();
			withdrawFee.chargeFeeMethod = productsubItem.getWithdrawFeeDef_chargeFeeMethod() == null ? null
					: ChargeFeeMethod.valueOf(productsubItem.getWithdrawFeeDef_chargeFeeMethod());
			withdrawFee.chargeFeeRadix = productsubItem.getWithdrawFeeDef_chargeFeeRadix() == null ? null
					: BucketRadix.valueOf(productsubItem.getWithdrawFeeDef_chargeFeeRadix());
			withdrawFee.chargeFeeRate = StringUtils.isBlank(productsubItem.getWithdrawFeeDef_chargeFeeRate()) ? null
					: new BigDecimal(productsubItem.getWithdrawFeeDef_chargeFeeRate())
					.divide(BigDecimal.valueOf(100));
			withdrawFee.chargeFeeVal = StringUtils.isBlank(productsubItem.getWithdrawFeeDef_chargeFeeVal()) ? null
					: new BigDecimal(productsubItem.getWithdrawFeeDef_chargeFeeVal());
			productSub.withdrawFeeDef = withdrawFee;
		}
		// 贷款服务费
		if (Indicator.Y.equals(product.isLoanServFee)) {
			ServiceFeeDef loanServFeeDef = new ServiceFeeDef();
			// loanServFeeDef.serviceFeeCd =
			// productsubItem.getLoanServFeeDef_serviceFeeCd();
			// loanServFeeDef.description =
			// productsubItem.getLoanServFeeDef_description();
			loanServFeeDef.serviceFeeMethod = productsubItem.getLoanServFeeDef_serviceFeeMethod() == null ? null
					: LoanFeeMethod.valueOf(productsubItem.getLoanServFeeDef_serviceFeeMethod());
			loanServFeeDef.serviceFeeRadix = productsubItem.getLoanServFeeDef_serviceFeeRadix() == null ? null
					: BucketRadix.valueOf(productsubItem.getLoanServFeeDef_serviceFeeRadix());
			loanServFeeDef.serviceFeeRate = StringUtils.isBlank(productsubItem.getLoanServFeeDef_serviceFeeRate()) ? null
					: new BigDecimal(productsubItem.getLoanServFeeDef_serviceFeeRate())
					.divide(BigDecimal.valueOf(100));
			loanServFeeDef.serviceFeeVal = StringUtils.isBlank(productsubItem.getLoanServFeeDef_serviceFeeVal()) ? null
					: new BigDecimal(productsubItem.getLoanServFeeDef_serviceFeeVal());
			productSub.loanServFeeDef = loanServFeeDef;
		}
		// 分期服务费
		if (Indicator.Y.equals(product.isTermServFee)) {
			ServiceFeeDef termServFeeDef = new ServiceFeeDef();
			// termServFeeDef.serviceFeeCd =
			// productsubItem.getTermServFeeDef_serviceFeeCd();
			// termServFeeDef.description =
			// productsubItem.getTermServFeeDef_description();
			termServFeeDef.serviceFeeMethod = productsubItem.getTermServFeeDef_serviceFeeMethod() == null ? null
					: LoanFeeMethod.valueOf(productsubItem.getTermServFeeDef_serviceFeeMethod());
			termServFeeDef.serviceFeeRadix = productsubItem.getTermServFeeDef_serviceFeeRadix() == null ? null
					: BucketRadix.valueOf(productsubItem.getTermServFeeDef_serviceFeeRadix());
			termServFeeDef.serviceFeeRate = StringUtils.isBlank(productsubItem.getTermServFeeDef_serviceFeeRate()) ? null
					: new BigDecimal(productsubItem.getTermServFeeDef_serviceFeeRate())
					.divide(BigDecimal.valueOf(100));
			termServFeeDef.serviceFeeVal = StringUtils.isBlank(productsubItem.getTermServFeeDef_serviceFeeVal()) ? null
					: new BigDecimal(productsubItem.getTermServFeeDef_serviceFeeVal());
			productSub.termServFeeDef = termServFeeDef;
		}
		// 担保费
		if (Indicator.Y.equals(product.isGuaranteeFee)) {
			ServiceFeeDef GuaranteeFeeDef = new ServiceFeeDef();
			// GuaranteeFeeDef.serviceFeeCd =
			// productsubItem.getGuaranteeFeeDef_serviceFeeCd();
			// GuaranteeFeeDef.description =
			// productsubItem.getGuaranteeFeeDef_description();
            if (StringUtils.isNotBlank(productsubItem.getGuaranteeFeeDef_serviceFeeMethod()))
                GuaranteeFeeDef.serviceFeeMethod = LoanFeeMethod.valueOf(productsubItem.getGuaranteeFeeDef_serviceFeeMethod());
            if (StringUtils.isNotBlank(productsubItem.getGuaranteeFeeDef_serviceFeeRadix()))
                GuaranteeFeeDef.serviceFeeRadix =  BucketRadix.valueOf(productsubItem.getGuaranteeFeeDef_serviceFeeRadix());
			GuaranteeFeeDef.serviceFeeRate = StringUtils.isBlank(productsubItem.getGuaranteeFeeDef_serviceFeeRate()) ? null
					: new BigDecimal(productsubItem.getGuaranteeFeeDef_serviceFeeRate())
							.divide(BigDecimal.valueOf(100));
			GuaranteeFeeDef.serviceFeeVal = StringUtils.isBlank(productsubItem.getGuaranteeFeeDef_serviceFeeVal()) ? null
					: new BigDecimal(productsubItem.getGuaranteeFeeDef_serviceFeeVal());
			GuaranteeFeeDef.chargeByDifference = productsubItem.getChargeByDifference() == null ? null
					: String.valueOf(productsubItem.getChargeByDifference());
			productSub.guaranteeFeeDef = GuaranteeFeeDef;
		}
		// todo 其他服务费定价

		// 滞纳金
		if (Indicator.Y.equals(product.isLateFee)) {
			LateFeeDef lateFeeDef = new LateFeeDef();
			lateFeeDef.tolerAmt = StringUtils.isBlank(productsubItem.getLateFeeDef_tolerAmt()) ? null
					: new BigDecimal(productsubItem.getLateFeeDef_tolerAmt());
			lateFeeDef.lateFeeRadix = productsubItem.getLateFeeDef_lateFeeRadix() == null ? null
					: BucketRadix.valueOf(productsubItem.getLateFeeDef_lateFeeRadix());
			lateFeeDef.lateFeeRate = StringUtils.isBlank(productsubItem.getLateFeeDef_lateFeeRate()) ? null
					: new BigDecimal(productsubItem.getLateFeeDef_lateFeeRate()).divide(BigDecimal.valueOf(100));
			lateFeeDef.lateFeeVal = StringUtils.isBlank(productsubItem.getLateFeeDef_lateFeeVal()) ? null
					: new BigDecimal(productsubItem.getLateFeeDef_lateFeeVal());
			lateFeeDef.maxAmt = StringUtils.isBlank(productsubItem.getLateFeeDef_maxAmt()) ? null
					: new BigDecimal(productsubItem.getLateFeeDef_maxAmt());
			lateFeeDef.minAmt = StringUtils.isBlank(productsubItem.getLateFeeDef_minAmt()) ? null
					: new BigDecimal(productsubItem.getLateFeeDef_minAmt());
			productSub.lateFeeDef = lateFeeDef;
		}
		// 罚金表
		if (Indicator.Y.equals(product.isMulctFee)) {
			productSub.mulctTableCd = productsubItem.getMulctTableCd();
		}
		// 印花税
		if (Indicator.Y.equals(product.isStampTax)) {
			StampTaxDef stampTaxDef = new StampTaxDef();
			stampTaxDef.serviceFeeCd = productsubItem.getStampTaxDef_serviceFeeCd();
			stampTaxDef.serviceFeeName = productsubItem.getStampTaxDef_description();
			stampTaxDef.serviceFeeMethod = productsubItem.getStampTaxDef_serviceFeeMethod() == null ? null
					: LoanFeeMethod.valueOf(productsubItem.getStampTaxDef_serviceFeeMethod());
			stampTaxDef.serviceFeeRadix = productsubItem.getStampTaxDef_serviceFeeRadix() == null ? null
					: BucketRadix.valueOf(productsubItem.getStampTaxDef_serviceFeeRadix());
			stampTaxDef.serviceFeeRate = StringUtils.isBlank(productsubItem.getStampTaxDef_serviceFeeRate()) ? null
					: new BigDecimal(productsubItem.getStampTaxDef_serviceFeeRate())
					.divide(BigDecimal.valueOf(100));
			stampTaxDef.serviceFeeVal = StringUtils.isBlank(productsubItem.getStampTaxDef_serviceFeeVal()) ? null
					: new BigDecimal(productsubItem.getStampTaxDef_serviceFeeVal());
			productSub.stampTaxDef = stampTaxDef;
		}
		// 增值税
		if (Indicator.Y.equals(product.isValueAddTax)) {
			ValueAddTaxDef valueAddTaxDef = new ValueAddTaxDef();
			valueAddTaxDef.serviceFeeCd = productsubItem.getValueAddTaxDef_serviceFeeCd();
			valueAddTaxDef.serviceFeeName = productsubItem.getValueAddTaxDef_description();
			valueAddTaxDef.serviceFeeMethod = productsubItem.getValueAddTaxDef_serviceFeeMethod() == null ? null
					: LoanFeeMethod.valueOf(productsubItem.getValueAddTaxDef_serviceFeeMethod());
			valueAddTaxDef.serviceFeeRadix = productsubItem.getValueAddTaxDef_serviceFeeRadix() == null ? null
					: BucketRadix.valueOf(productsubItem.getValueAddTaxDef_serviceFeeRadix());
			valueAddTaxDef.serviceFeeRate = StringUtils.isBlank(productsubItem.getValueAddTaxDef_serviceFeeRate()) ? null
					: new BigDecimal(productsubItem.getValueAddTaxDef_serviceFeeRate())
					.divide(BigDecimal.valueOf(100));
			valueAddTaxDef.serviceFeeVal = StringUtils.isBlank(productsubItem.getValueAddTaxDef_serviceFeeVal()) ? null
					: new BigDecimal(productsubItem.getValueAddTaxDef_serviceFeeVal());
			productSub.valueAddTaxDef = valueAddTaxDef;
		}
		// 还款日变更手续费
		if (Indicator.Y.equals(product.isCycleDayChange)) {
			ChargeFeeDef cycleDayChangeFeeDef = new ChargeFeeDef();
			cycleDayChangeFeeDef.chargeFeeMethod = productsubItem.getCycleDayChangeFeeDef_chargeFeeMethod() == null
					? null : ChargeFeeMethod.valueOf(productsubItem.getCycleDayChangeFeeDef_chargeFeeMethod());
			cycleDayChangeFeeDef.chargeFeeRadix = productsubItem.getCycleDayChangeFeeDef_chargeFeeRadix() == null ? null
					: BucketRadix.valueOf(productsubItem.getCycleDayChangeFeeDef_chargeFeeRadix());
			cycleDayChangeFeeDef.chargeFeeRate = StringUtils.isBlank(productsubItem.getCycleDayChangeFeeDef_chargeFeeRate()) ? null
					: new BigDecimal(productsubItem.getCycleDayChangeFeeDef_chargeFeeRate())
					.divide(BigDecimal.valueOf(100));
			cycleDayChangeFeeDef.chargeFeeVal = StringUtils.isBlank(productsubItem.getCycleDayChangeFeeDef_chargeFeeVal()) ? null
					: new BigDecimal(productsubItem.getCycleDayChangeFeeDef_chargeFeeVal());
			productSub.cycleDayChangeFeeDef = cycleDayChangeFeeDef;
		}
		// 展期手续费
		if (Indicator.Y.equals(product.isExtend)) {
			ChargeFeeDef extendFeeDef = new ChargeFeeDef();
			extendFeeDef.chargeFeeMethod = productsubItem.getExtendFeeDef_chargeFeeMethod() == null ? null
					: ChargeFeeMethod.valueOf(productsubItem.getExtendFeeDef_chargeFeeMethod());
			extendFeeDef.chargeFeeRadix = productsubItem.getExtendFeeDef_chargeFeeRadix() == null ? null
					: BucketRadix.valueOf(productsubItem.getExtendFeeDef_chargeFeeRadix());
			extendFeeDef.chargeFeeRate = productsubItem.getExtendFeeDef_chargeFeeRate() == null ? null
					: new BigDecimal(productsubItem.getExtendFeeDef_chargeFeeRate())
					.divide(BigDecimal.valueOf(100));
			extendFeeDef.chargeFeeVal = StringUtils.isBlank(productsubItem.getExtendFeeDef_chargeFeeVal()) ? null
					: new BigDecimal(productsubItem.getExtendFeeDef_chargeFeeVal());
			productSub.extendFeeDef = extendFeeDef;
		}
		// 缩期手续费
		if (Indicator.Y.equals(product.isShorten)) {
			ChargeFeeDef shortenFeeDef = new ChargeFeeDef();
			shortenFeeDef.chargeFeeMethod = productsubItem.getShortenFeeDef_chargeFeeMethod() == null ? null
					: ChargeFeeMethod.valueOf(productsubItem.getShortenFeeDef_chargeFeeMethod());
			shortenFeeDef.chargeFeeRadix = productsubItem.getShortenFeeDef_chargeFeeRadix() == null ? null
					: BucketRadix.valueOf(productsubItem.getShortenFeeDef_chargeFeeRadix());
			shortenFeeDef.chargeFeeRate = StringUtils.isBlank(productsubItem.getShortenFeeDef_chargeFeeRate()) ? null
					: new BigDecimal(productsubItem.getShortenFeeDef_chargeFeeRate())
					.divide(BigDecimal.valueOf(100));
			shortenFeeDef.chargeFeeVal = StringUtils.isBlank(productsubItem.getShortenFeeDef_chargeFeeVal()) ? null
					: new BigDecimal(productsubItem.getShortenFeeDef_chargeFeeVal());
			productSub.shortenFeeDef = shortenFeeDef;
		}

		// 降额手续费
		if (Indicator.Y.equals(product.isShrink)) {
			ChargeFeeDef shrinkFeeDef = new ChargeFeeDef();
			shrinkFeeDef.chargeFeeMethod = productsubItem.getShrinkFeeDef_chargeFeeMethod() == null ? null
					: ChargeFeeMethod.valueOf(productsubItem.getShrinkFeeDef_chargeFeeMethod());
			shrinkFeeDef.chargeFeeRadix = productsubItem.getShrinkFeeDef_chargeFeeRadix() == null ? null
					: BucketRadix.valueOf(productsubItem.getShrinkFeeDef_chargeFeeRadix());
			shrinkFeeDef.chargeFeeRate = StringUtils.isBlank(productsubItem.getShrinkFeeDef_chargeFeeRate()) ? null
					: new BigDecimal(productsubItem.getShrinkFeeDef_chargeFeeRate())
					.divide(BigDecimal.valueOf(100));
			shrinkFeeDef.chargeFeeVal = StringUtils.isBlank(productsubItem.getShrinkFeeDef_chargeFeeVal()) ? null
					: new BigDecimal(productsubItem.getShrinkFeeDef_chargeFeeVal());
			productSub.shrinkFeeDef = shrinkFeeDef;
		}

		// 提前结清手续费
		if (Indicator.Y.equals(product.advSettleInd)) {
			ChargeFeeDef advSettleFeeDef = new ChargeFeeDef();
			if (StringUtils.isNotBlank(productsubItem.getAdvSettleFeeDef_chargeFeeMethod()))
				advSettleFeeDef.chargeFeeMethod = ChargeFeeMethod.valueOf(productsubItem.getAdvSettleFeeDef_chargeFeeMethod());
			if (StringUtils.isNotBlank(productsubItem.getAdvSettleFeeDef_chargeFeeRadix()))
				advSettleFeeDef.chargeFeeRadix = BucketRadix.valueOf(productsubItem.getAdvSettleFeeDef_chargeFeeRadix());
			advSettleFeeDef.chargeFeeRate = StringUtils.isBlank(productsubItem.getAdvSettleFeeDef_chargeFeeRate()) ? null
					: new BigDecimal(productsubItem.getAdvSettleFeeDef_chargeFeeRate())
					.divide(BigDecimal.valueOf(100));
			advSettleFeeDef.chargeFeeVal = StringUtils.isBlank(productsubItem.getAdvSettleFeeDef_chargeFeeVal()) ? null
					: new BigDecimal(productsubItem.getAdvSettleFeeDef_chargeFeeVal());
			productSub.advSettleFeeDef = advSettleFeeDef;
		}

		// 退货手续费
		if (Indicator.Y.equals(product.returnInd)) {
			ChargeFeeDef returnFeeDef = new ChargeFeeDef();
			returnFeeDef.chargeFeeMethod = productsubItem.getReturnFeeDef_chargeFeeMethod() == null ? null
					: ChargeFeeMethod.valueOf(productsubItem.getReturnFeeDef_chargeFeeMethod());
			returnFeeDef.chargeFeeRadix = productsubItem.getReturnFeeDef_chargeFeeRadix() == null ? null
					: BucketRadix.valueOf(productsubItem.getReturnFeeDef_chargeFeeRadix());
			returnFeeDef.chargeFeeRate = StringUtils.isBlank(productsubItem.getReturnFeeDef_chargeFeeRate()) ? null
					: new BigDecimal(productsubItem.getReturnFeeDef_chargeFeeRate())
					.divide(BigDecimal.valueOf(100));
			returnFeeDef.chargeFeeVal = StringUtils.isBlank(productsubItem.getReturnFeeDef_chargeFeeVal()) ? null
					: new BigDecimal(productsubItem.getReturnFeeDef_chargeFeeVal());
			productSub.returnFeeDef = returnFeeDef;
		}
		// 自定义费用 caseServiceFeeList
		productSub.serviceFeeList = caseServiceFeeList(productsubItem.getServiceFeeList());

		OmnibusFee omnibusFee = new OmnibusFee();
//			omnibusFee.setOmnibusFeeCd();唯一标示暂且不用
		omnibusFee.setSubProductCd(productsubItem.getProductSubCd() == null ? null : productsubItem.getProductSubCd());
		List<OmnibusFeeDetails> list = new ArrayList<OmnibusFeeDetails>();
		//罚息
		OmnibusFeeDetails feeDetailsPenalty = new OmnibusFeeDetails();	
		feeDetailsPenalty.setOmnibusFeeType(OmnibusFeeType.FX);
		feeDetailsPenalty.setCostBaffleLimit(productsubItem.getfXcostBaffleLimit() == null ? null : CostBaffleLimit.valueOf(productsubItem.getfXcostBaffleLimit()));
		feeDetailsPenalty.setServiceFeeRate(StringUtils.isBlank(productsubItem.getPenaltyRate()) ? null : new BigDecimal(productsubItem.getPenaltyRate()));
		feeDetailsPenalty.setStartDate(productsubItem.getfXpenaltyRateStartDate() == null ? null : productsubItem.getfXpenaltyRateStartDate());
		list.add(feeDetailsPenalty);
		//综合费率
		OmnibusFeeDetails feeDetailsZh = new OmnibusFeeDetails();
		feeDetailsZh.setOmnibusFeeType(OmnibusFeeType.ZH);
		feeDetailsZh.setUpperLimitOfRate(productsubItem.getzHupperLimitOfRate() == null ? null : UpperLimitOfRate.valueOf(productsubItem.getzHupperLimitOfRate()));
		feeDetailsZh.setServiceFeeRate(StringUtils.isBlank(productsubItem.getInterestRate()) ? null : new BigDecimal(productsubItem.getInterestRate()));
		feeDetailsZh.setRateCalculationStandard(productsubItem.getzHrateCalculationStandard() == null ? null : RateCalculationStandard.valueOf(productsubItem.getzHrateCalculationStandard()));
		feeDetailsZh.setStartDate(productsubItem.getzHinterestRateStartDate() == null ? null : productsubItem.getzHinterestRateStartDate());
		list.add(feeDetailsZh);
		//担保费
		if(productsubItem.getGuaranteeFeeDef_startDate() != null) {
			OmnibusFeeDetails feeDetailsGuaranteeFeeDef = new OmnibusFeeDetails();
			feeDetailsGuaranteeFeeDef.setOmnibusFeeType(OmnibusFeeType.GFD);
			feeDetailsGuaranteeFeeDef.setUpperLimitOfRate(productsubItem.getGuaranteeFeeDef_upperLimitOfRate() == null ? null : UpperLimitOfRate.valueOf(productsubItem.getGuaranteeFeeDef_upperLimitOfRate()));
			feeDetailsGuaranteeFeeDef.setServiceFeeRate(StringUtils.isBlank(productsubItem.getGuaranteeFeeDef_rate()) ? null : new BigDecimal(productsubItem.getGuaranteeFeeDef_rate()));
			feeDetailsGuaranteeFeeDef.setRateCalculationStandard(productsubItem.getRateCalculationStandard() == null ? null : RateCalculationStandard.valueOf(productsubItem.getRateCalculationStandard()));
			feeDetailsGuaranteeFeeDef.setStartDate(productsubItem.getGuaranteeFeeDef_startDate());
			list.add(feeDetailsGuaranteeFeeDef);
		}
		//提前结清手续费
		OmnibusFeeDetails feeDetailsadv = new OmnibusFeeDetails();
		feeDetailsadv.setOmnibusFeeType(OmnibusFeeType.ADV);
		feeDetailsadv.setSettlementCalculationMethod(productsubItem.getRateCalculationType() == null ? null : SettlementCalculationMethod.valueOf(productsubItem.getRateCalculationType()));
		feeDetailsadv.setCostBaffleType(productsubItem.getAdvSettleFeeDef_costBaffleType() == null ? null : CostBaffleType.valueOf(productsubItem.getAdvSettleFeeDef_costBaffleType()));
		feeDetailsadv.setCostBaffleLimit(productsubItem.getAdvSettleFeeDef_CostBaffleLimit() == null ? null : CostBaffleLimit.valueOf(productsubItem.getAdvSettleFeeDef_CostBaffleLimit()));
		feeDetailsadv.setServiceFeeRate(StringUtils.isBlank(productsubItem.getAdvSettleFeeDef_rate()) ? null : new BigDecimal(productsubItem.getAdvSettleFeeDef_rate()));
		feeDetailsadv.setOverchargeRefund(productsubItem.getAdvSettleFeeDef_refund() ==null ? null : Indicator.valueOf(productsubItem.getAdvSettleFeeDef_refund()));
		feeDetailsadv.setMinRefundAmount(StringUtils.isBlank(productsubItem.getLowestRefund()) ? null : new BigDecimal(productsubItem.getLowestRefund()));
		feeDetailsadv.setStartDate(productsubItem.getAdvSettleFeeDef_startDate() == null ? null : productsubItem.getAdvSettleFeeDef_startDate());
		list.add(feeDetailsadv);
		omnibusFee.setOmnibusFeeDetailsList(list);
		parameterFacility.addNewParameter(productSub.productSubCd, productSub.productSubName, omnibusFee);
		if (StringUtils.isNotBlank(productsubItem.getCyclePrinRateMaps())){
			productSub.cyclePrinRateMap = caseCyclePrinRateMap(productsubItem.getCyclePrinRateMaps());
		}
		return parameterFacility.addNewParameter(productSub.productSubCd, productSub.productSubName, productSub);
	}

	/**
	 * 修改子产品
	 *
	 * @param productsubItem
	 */
	@Override
	public String updateProductSubItem(ProductSubItem productsubItem) {
		
		// 获取产品参数
		Product product = parameterFacility.retrieveParameterObject(productsubItem.getProductCd(), Product.class);
		ProductSub productSub = parameterFacility
				.startWithRetrieveParameter(productsubItem.getProductCd(), ProductSub.class)
				.get(productsubItem.getProductCd() + Constants.PRODUCT_CD_SPLIT + productsubItem.getProductSubCd());
		
		if (productSub == null) {
			throw new ProcessException("修改产品失败，该子产品不存在");
		}
		// todo校验定价数据完整

		// 组装子产品对象
		// 基础信息
		// if(StringUtils.isBlank(productsubItem.getProductSubCd()))
		// productSub.productSubCd = productsubItem.getProductSubCd();
		//
		if (productsubItem.getAdvSettleFeeDef_capCharge() != null)
			productSub.advSettleFeeDef_capCharge = String.valueOf(productsubItem.getAdvSettleFeeDef_capCharge());

		if (StringUtils.isNotBlank(productsubItem.getProductSubName()))
			productSub.productSubName = productsubItem.getProductSubName();

		if (StringUtils.isNotBlank(productsubItem.getDescription()))
			productSub.description = productsubItem.getDescription();

		if (StringUtils.isNotBlank(productsubItem.getRepayMethod()))
			productSub.repayMethod = RepayMethod.valueOf(productsubItem.getRepayMethod());

		if (productsubItem.getCycleCnt() != null)
			productSub.cycleCnt = productsubItem.getCycleCnt();

		BigDecimal num =  BigDecimal.valueOf(100);
		if (StringUtils.isNotBlank(productsubItem.getMaxAmt()))
			productSub.maxAmt = new BigDecimal(productsubItem.getMaxAmt()).multiply(num);

		if (StringUtils.isNotBlank(productsubItem.getMinAmt()))
			productSub.minAmt = new BigDecimal(productsubItem.getMinAmt()).multiply(num);

		if (StringUtils.isNotBlank(productsubItem.getTag()))
			productSub.tag = productsubItem.getTag();

		if (productsubItem.getCycleIntervalMin() != null)
			productSub.cycleIntervalMin = productsubItem.getCycleIntervalMin();
		if (productsubItem.getCycleIntervalMax() != null)
			productSub.cycleIntervalMax = productsubItem.getCycleIntervalMax();

		if (StringUtils.isNotBlank(productsubItem.getStatus()))
			productSub.status = Indicator.valueOf(productsubItem.getStatus());
		if (StringUtils.isNotBlank(productsubItem.getStartDate()))
			productSub.startDate = KC.date.parse(productsubItem.getStartDate(), DateTimePatternConstant.DATE_LINE);
		if (StringUtils.isNotBlank(productsubItem.getEndDate()))
			productSub.endDate = KC.date.parse(productsubItem.getEndDate(), DateTimePatternConstant.DATE_LINE);

		// 利率信息
		/* 基准利率单位 */
		if (StringUtils.isNotBlank(productsubItem.getInterestRatePeriod()))
			productSub.interestRatePeriod = RatePeriod.valueOf(productsubItem.getInterestRatePeriod());
		if (StringUtils.isNotBlank(productsubItem.getInterestRate()))
			productSub.interestRate = new BigDecimal(productsubItem.getInterestRate())
					.divide(BigDecimal.valueOf(100));
		;

		if (StringUtils.isNotBlank(productsubItem.getPenaltyRate()))
			productSub.penaltyRate = new BigDecimal(productsubItem.getPenaltyRate())
					.divide(BigDecimal.valueOf(100));

		if (StringUtils.isNotBlank(productsubItem.getPenaltyUpValue()))
			productSub.penaltyUpRate = new BigDecimal(productsubItem.getPenaltyUpValue())
					.divide(BigDecimal.valueOf(100));

		if (StringUtils.isNotBlank(productsubItem.getPenaltyPurposeRate()))
			productSub.penaltyPurposeRate = new BigDecimal(productsubItem.getPenaltyPurposeRate())
					.divide(BigDecimal.valueOf(100));
		// compoundRate页面上已隐藏 采用固定值
		/*
		 * if (productsubItem.getCompoundRate() != null) productSub.compoundRate
		 * = BigDecimal.valueOf(productsubItem.getCompoundRate()).divide(
		 * BigDecimal.valueOf(100));
		 */

		if (productsubItem.getRepayFreeIntInd() != null)
			productSub.repayFreeIntInd = productsubItem.getRepayFreeIntInd();

		if (StringUtils.isNotBlank(productsubItem.getGuaranteeFeeRate()))
			productSub.GuaranteeFeeRate = new BigDecimal(productsubItem.getGuaranteeFeeRate())
					.divide(BigDecimal.valueOf(100));
		// 费项定价
		// 提款提货手续费
		if (Indicator.Y.equals(product.isWithdrawFee)) {
			ChargeFeeDef withdrawFee = new ChargeFeeDef();
			withdrawFee.chargeFeeMethod = productsubItem.getWithdrawFeeDef_chargeFeeMethod() == null ? null
					: ChargeFeeMethod.valueOf(productsubItem.getWithdrawFeeDef_chargeFeeMethod());
			withdrawFee.chargeFeeRadix = productsubItem.getWithdrawFeeDef_chargeFeeRadix() == null ? null
					: BucketRadix.valueOf(productsubItem.getWithdrawFeeDef_chargeFeeRadix());
			withdrawFee.chargeFeeRate = StringUtils.isBlank(productsubItem.getWithdrawFeeDef_chargeFeeRate()) ? null
					: new BigDecimal(productsubItem.getWithdrawFeeDef_chargeFeeRate())
					.divide(BigDecimal.valueOf(100));
			withdrawFee.chargeFeeVal = StringUtils.isBlank(productsubItem.getWithdrawFeeDef_chargeFeeVal()) ? null
					: new BigDecimal(productsubItem.getWithdrawFeeDef_chargeFeeVal());
			productSub.withdrawFeeDef = withdrawFee;
		}
		// 贷款服务费
		if (Indicator.Y.equals(product.isLoanServFee)) {
			ServiceFeeDef loanServFeeDef = new ServiceFeeDef();
			// loanServFeeDef.serviceFeeCd =
			// productsubItem.getLoanServFeeDef_serviceFeeCd();
			// loanServFeeDef.description =
			// productsubItem.getLoanServFeeDef_description();
			loanServFeeDef.serviceFeeMethod = productsubItem.getLoanServFeeDef_serviceFeeMethod() == null ? null
					: LoanFeeMethod.valueOf(productsubItem.getLoanServFeeDef_serviceFeeMethod());
			loanServFeeDef.serviceFeeRadix = productsubItem.getLoanServFeeDef_serviceFeeRadix() == null ? null
					: BucketRadix.valueOf(productsubItem.getLoanServFeeDef_serviceFeeRadix());
			loanServFeeDef.serviceFeeRate = StringUtils.isBlank(productsubItem.getLoanServFeeDef_serviceFeeRate()) ? null
					: new BigDecimal(productsubItem.getLoanServFeeDef_serviceFeeRate())
					.divide(BigDecimal.valueOf(100));
			loanServFeeDef.serviceFeeVal = StringUtils.isBlank(productsubItem.getLoanServFeeDef_serviceFeeVal()) ? null
					: new BigDecimal(productsubItem.getLoanServFeeDef_serviceFeeVal());
			productSub.loanServFeeDef = loanServFeeDef;
		}
		// 分期服务费
		if (Indicator.Y.equals(product.isTermServFee)) {
			ServiceFeeDef termServFeeDef = new ServiceFeeDef();
			// termServFeeDef.serviceFeeCd =
			// productsubItem.getTermServFeeDef_serviceFeeCd();
			// termServFeeDef.description =
			// productsubItem.getTermServFeeDef_description();
			termServFeeDef.serviceFeeMethod = productsubItem.getTermServFeeDef_serviceFeeMethod() == null ? null
					: LoanFeeMethod.valueOf(productsubItem.getTermServFeeDef_serviceFeeMethod());
			termServFeeDef.serviceFeeRadix = productsubItem.getTermServFeeDef_serviceFeeRadix() == null ? null
					: BucketRadix.valueOf(productsubItem.getTermServFeeDef_serviceFeeRadix());
			termServFeeDef.serviceFeeRate = StringUtils.isBlank(productsubItem.getTermServFeeDef_serviceFeeRate()) ? null
					: new BigDecimal(productsubItem.getTermServFeeDef_serviceFeeRate())
					.divide(BigDecimal.valueOf(100));
			termServFeeDef.serviceFeeVal = StringUtils.isBlank(productsubItem.getTermServFeeDef_serviceFeeVal()) ? null
					: new BigDecimal(productsubItem.getTermServFeeDef_serviceFeeVal());
			productSub.termServFeeDef = termServFeeDef;
		}
		// 担保费
		if (Indicator.Y.equals(product.isGuaranteeFee)) {
			ServiceFeeDef GuaranteeFeeDef = new ServiceFeeDef();
			// GuaranteeFeeDef.serviceFeeCd =
			// productsubItem.getGuaranteeFeeDef_serviceFeeCd();
			// GuaranteeFeeDef.description =
			// productsubItem.getGuaranteeFeeDef_description();
			if (StringUtils.isNotBlank(productsubItem.getGuaranteeFeeDef_serviceFeeMethod()))
				GuaranteeFeeDef.serviceFeeMethod = LoanFeeMethod.valueOf(productsubItem.getGuaranteeFeeDef_serviceFeeMethod());
            if (StringUtils.isNotBlank(productsubItem.getGuaranteeFeeDef_serviceFeeRadix()))
                GuaranteeFeeDef.serviceFeeRadix =  BucketRadix.valueOf(productsubItem.getGuaranteeFeeDef_serviceFeeRadix());
			GuaranteeFeeDef.serviceFeeRate = StringUtils.isBlank(productsubItem.getGuaranteeFeeDef_serviceFeeRate()) ? null
					: new BigDecimal(productsubItem.getGuaranteeFeeDef_serviceFeeRate())
					.divide(BigDecimal.valueOf(100));
			GuaranteeFeeDef.serviceFeeVal = StringUtils.isBlank(productsubItem.getGuaranteeFeeDef_serviceFeeVal()) ? null
					: new BigDecimal(productsubItem.getGuaranteeFeeDef_serviceFeeVal());
			GuaranteeFeeDef.chargeByDifference = productsubItem.getChargeByDifference() == null ? null
					: String.valueOf(productsubItem.getChargeByDifference());
			productSub.guaranteeFeeDef = GuaranteeFeeDef;
		}
		// todo 其他服务费定价

		// 滞纳金
		if (Indicator.Y.equals(product.isLateFee)) {
			LateFeeDef lateFeeDef = new LateFeeDef();
			lateFeeDef.tolerAmt = StringUtils.isBlank(productsubItem.getLateFeeDef_tolerAmt()) ? null
					: new BigDecimal(productsubItem.getLateFeeDef_tolerAmt());
			lateFeeDef.lateFeeRadix = productsubItem.getLateFeeDef_lateFeeRadix() == null ? null
					: BucketRadix.valueOf(productsubItem.getLateFeeDef_lateFeeRadix());
			lateFeeDef.lateFeeRate = StringUtils.isBlank(productsubItem.getLateFeeDef_lateFeeRate()) ? null
					: new BigDecimal(productsubItem.getLateFeeDef_lateFeeRate()).divide(BigDecimal.valueOf(100));
			lateFeeDef.lateFeeVal = StringUtils.isBlank(productsubItem.getLateFeeDef_lateFeeVal()) ? null
					: new BigDecimal(productsubItem.getLateFeeDef_lateFeeVal());
			lateFeeDef.maxAmt = StringUtils.isBlank(productsubItem.getLateFeeDef_maxAmt()) ? null
					: new BigDecimal(productsubItem.getLateFeeDef_maxAmt());
			lateFeeDef.minAmt = StringUtils.isBlank(productsubItem.getLateFeeDef_minAmt()) ? null
					: new BigDecimal(productsubItem.getLateFeeDef_minAmt());
			productSub.lateFeeDef = lateFeeDef;
		}
		// 罚金表
		if (Indicator.Y.equals(product.isMulctFee)) {
			productSub.mulctTableCd = productsubItem.getMulctTableCd();
		}
		// 印花税
		if (Indicator.Y.equals(product.isStampTax)) {
			StampTaxDef stampTaxDef = new StampTaxDef();
			stampTaxDef.serviceFeeCd = productsubItem.getStampTaxDef_serviceFeeCd();
			stampTaxDef.serviceFeeName = productsubItem.getStampTaxDef_description();
			stampTaxDef.serviceFeeMethod = productsubItem.getStampTaxDef_serviceFeeMethod() == null ? null
					: LoanFeeMethod.valueOf(productsubItem.getStampTaxDef_serviceFeeMethod());
			stampTaxDef.serviceFeeRadix = productsubItem.getStampTaxDef_serviceFeeRadix() == null ? null
					: BucketRadix.valueOf(productsubItem.getStampTaxDef_serviceFeeRadix());
			stampTaxDef.serviceFeeRate = StringUtils.isBlank(productsubItem.getStampTaxDef_serviceFeeRate()) ? null
					: new BigDecimal(productsubItem.getStampTaxDef_serviceFeeRate())
					.divide(BigDecimal.valueOf(100));
			stampTaxDef.serviceFeeVal = StringUtils.isBlank(productsubItem.getStampTaxDef_serviceFeeVal()) ? null
					: new BigDecimal(productsubItem.getStampTaxDef_serviceFeeVal());
			productSub.stampTaxDef = stampTaxDef;
		}
		// 增值税
		if (Indicator.Y.equals(product.isValueAddTax)) {
			ValueAddTaxDef valueAddTaxDef = new ValueAddTaxDef();
			valueAddTaxDef.serviceFeeCd = productsubItem.getValueAddTaxDef_serviceFeeCd();
			valueAddTaxDef.serviceFeeName = productsubItem.getValueAddTaxDef_description();
			valueAddTaxDef.serviceFeeMethod = productsubItem.getValueAddTaxDef_serviceFeeMethod() == null ? null
					: LoanFeeMethod.valueOf(productsubItem.getValueAddTaxDef_serviceFeeMethod());
			valueAddTaxDef.serviceFeeRadix = productsubItem.getValueAddTaxDef_serviceFeeRadix() == null ? null
					: BucketRadix.valueOf(productsubItem.getValueAddTaxDef_serviceFeeRadix());
			valueAddTaxDef.serviceFeeRate = StringUtils.isBlank(productsubItem.getValueAddTaxDef_serviceFeeRate()) ? null
					: new BigDecimal(productsubItem.getValueAddTaxDef_serviceFeeRate())
					.divide(BigDecimal.valueOf(100));
			valueAddTaxDef.serviceFeeVal = StringUtils.isBlank(productsubItem.getValueAddTaxDef_serviceFeeVal()) ? null
					: new BigDecimal(productsubItem.getValueAddTaxDef_serviceFeeVal());
			productSub.valueAddTaxDef = valueAddTaxDef;
		}
		// 还款日变更手续费
		if (Indicator.Y.equals(product.isCycleDayChange)) {
			ChargeFeeDef cycleDayChangeFeeDef = new ChargeFeeDef();
			cycleDayChangeFeeDef.chargeFeeMethod = productsubItem.getCycleDayChangeFeeDef_chargeFeeMethod() == null
					? null : ChargeFeeMethod.valueOf(productsubItem.getCycleDayChangeFeeDef_chargeFeeMethod());
			cycleDayChangeFeeDef.chargeFeeRadix = productsubItem.getCycleDayChangeFeeDef_chargeFeeRadix() == null ? null
					: BucketRadix.valueOf(productsubItem.getCycleDayChangeFeeDef_chargeFeeRadix());
			cycleDayChangeFeeDef.chargeFeeRate = StringUtils.isBlank(productsubItem.getCycleDayChangeFeeDef_chargeFeeRate()) ? null
					: new BigDecimal(productsubItem.getCycleDayChangeFeeDef_chargeFeeRate())
					.divide(BigDecimal.valueOf(100));
			cycleDayChangeFeeDef.chargeFeeVal = StringUtils.isBlank(productsubItem.getCycleDayChangeFeeDef_chargeFeeVal()) ? null
					: new BigDecimal(productsubItem.getCycleDayChangeFeeDef_chargeFeeVal());
			productSub.cycleDayChangeFeeDef = cycleDayChangeFeeDef;
		}
		// 展期手续费
		if (Indicator.Y.equals(product.isExtend)) {
			ChargeFeeDef extendFeeDef = new ChargeFeeDef();
			extendFeeDef.chargeFeeMethod = productsubItem.getExtendFeeDef_chargeFeeMethod() == null ? null
					: ChargeFeeMethod.valueOf(productsubItem.getExtendFeeDef_chargeFeeMethod());
			extendFeeDef.chargeFeeRadix = productsubItem.getExtendFeeDef_chargeFeeRadix() == null ? null
					: BucketRadix.valueOf(productsubItem.getExtendFeeDef_chargeFeeRadix());
			extendFeeDef.chargeFeeRate = StringUtils.isBlank(productsubItem.getExtendFeeDef_chargeFeeRate()) ? null
					: new BigDecimal(productsubItem.getExtendFeeDef_chargeFeeRate())
					.divide(BigDecimal.valueOf(100));
			extendFeeDef.chargeFeeVal = StringUtils.isBlank(productsubItem.getExtendFeeDef_chargeFeeVal()) ? null
					: new BigDecimal(productsubItem.getExtendFeeDef_chargeFeeVal());
			productSub.extendFeeDef = extendFeeDef;
		}
		// 缩期手续费
		if (Indicator.Y.equals(product.isShorten)) {
			ChargeFeeDef shortenFeeDef = new ChargeFeeDef();
			shortenFeeDef.chargeFeeMethod = productsubItem.getShortenFeeDef_chargeFeeMethod() == null ? null
					: ChargeFeeMethod.valueOf(productsubItem.getShortenFeeDef_chargeFeeMethod());
			shortenFeeDef.chargeFeeRadix = productsubItem.getShortenFeeDef_chargeFeeRadix() == null ? null
					: BucketRadix.valueOf(productsubItem.getShortenFeeDef_chargeFeeRadix());
			shortenFeeDef.chargeFeeRate = StringUtils.isBlank(productsubItem.getShortenFeeDef_chargeFeeRate()) ? null
					: new BigDecimal(productsubItem.getShortenFeeDef_chargeFeeRate())
					.divide(BigDecimal.valueOf(100));
			shortenFeeDef.chargeFeeVal = StringUtils.isBlank(productsubItem.getShortenFeeDef_chargeFeeVal()) ? null
					: new BigDecimal(productsubItem.getShortenFeeDef_chargeFeeVal());
			productSub.shortenFeeDef = shortenFeeDef;
		}

		// 降额手续费
		if (Indicator.Y.equals(product.isShrink)) {
			ChargeFeeDef shrinkFeeDef = new ChargeFeeDef();
			shrinkFeeDef.chargeFeeMethod = productsubItem.getShrinkFeeDef_chargeFeeMethod() == null ? null
					: ChargeFeeMethod.valueOf(productsubItem.getShrinkFeeDef_chargeFeeMethod());
			shrinkFeeDef.chargeFeeRadix = productsubItem.getShrinkFeeDef_chargeFeeRadix() == null ? null
					: BucketRadix.valueOf(productsubItem.getShrinkFeeDef_chargeFeeRadix());
			shrinkFeeDef.chargeFeeRate = StringUtils.isBlank(productsubItem.getShrinkFeeDef_chargeFeeRate()) ? null
					: new BigDecimal(productsubItem.getShrinkFeeDef_chargeFeeRate())
					.divide(BigDecimal.valueOf(100));
			shrinkFeeDef.chargeFeeVal = StringUtils.isBlank(productsubItem.getShrinkFeeDef_chargeFeeVal()) ? null
					: new BigDecimal(productsubItem.getShrinkFeeDef_chargeFeeVal());
			productSub.shrinkFeeDef = shrinkFeeDef;
		}

		// 提前结清手续费
		if (Indicator.Y.equals(product.advSettleInd)) {
			ChargeFeeDef advSettleFeeDef = new ChargeFeeDef();
            if (StringUtils.isNotBlank(productsubItem.getAdvSettleFeeDef_chargeFeeMethod()))
                advSettleFeeDef.chargeFeeMethod = ChargeFeeMethod.valueOf(productsubItem.getAdvSettleFeeDef_chargeFeeMethod());
            if (StringUtils.isNotBlank(productsubItem.getAdvSettleFeeDef_chargeFeeRadix()))
                advSettleFeeDef.chargeFeeRadix = BucketRadix.valueOf(productsubItem.getAdvSettleFeeDef_chargeFeeRadix());
			advSettleFeeDef.chargeFeeRate = StringUtils.isBlank(productsubItem.getAdvSettleFeeDef_chargeFeeRate()) ? null
					: new BigDecimal(productsubItem.getAdvSettleFeeDef_chargeFeeRate())
					.divide(BigDecimal.valueOf(100));
			advSettleFeeDef.chargeFeeVal = StringUtils.isBlank(productsubItem.getAdvSettleFeeDef_chargeFeeVal()) ? null
					: new BigDecimal(productsubItem.getAdvSettleFeeDef_chargeFeeVal());
			productSub.advSettleFeeDef = advSettleFeeDef;
		}

		// 退货手续费
		if (Indicator.Y.equals(product.returnInd)) {
			ChargeFeeDef returnFeeDef = new ChargeFeeDef();
			returnFeeDef.chargeFeeMethod = productsubItem.getReturnFeeDef_chargeFeeMethod() == null ? null
					: ChargeFeeMethod.valueOf(productsubItem.getReturnFeeDef_chargeFeeMethod());
			returnFeeDef.chargeFeeRadix = productsubItem.getReturnFeeDef_chargeFeeRadix() == null ? null
					: BucketRadix.valueOf(productsubItem.getReturnFeeDef_chargeFeeRadix());
			returnFeeDef.chargeFeeRate = StringUtils.isBlank(productsubItem.getReturnFeeDef_chargeFeeRate()) ? null
					: new BigDecimal(productsubItem.getReturnFeeDef_chargeFeeRate())
					.divide(BigDecimal.valueOf(100));
			returnFeeDef.chargeFeeVal = StringUtils.isBlank(productsubItem.getReturnFeeDef_chargeFeeVal()) ? null
					: new BigDecimal(productsubItem.getReturnFeeDef_chargeFeeVal());
			productSub.returnFeeDef = returnFeeDef;
		}
		// 自定义费用 caseServiceFeeList
		productSub.serviceFeeList = caseServiceFeeList(productsubItem.getServiceFeeList());
		if (StringUtils.isNotBlank(productsubItem.getCyclePrinRateMaps())){
			productSub.cyclePrinRateMap = caseCyclePrinRateMap(productsubItem.getCyclePrinRateMaps());
		}
		
		//查询费用详情
		OmnibusFee omnibusFee = parameterFacility.retrieveParameterObject(productsubItem.getProductCd()+"|"+productsubItem.getProductSubCd(), OmnibusFee.class);
		if(omnibusFee!=null) {
			ProductSubItem ps = new ProductSubItem();
			List<OmnibusFeeDetails> omnibusFeeDetailsList = omnibusFee.getOmnibusFeeDetailsList();
			//查询上一次最新费用详情
			if(omnibusFeeDetailsList.size()!=0) {
				Date dateFX = new Date(0);
				Date dateZH = new Date(0);
				Date dateGFD = new Date(0);
				Date dateADV = new Date(0);
				for (OmnibusFeeDetails omnibusFeeDetails : omnibusFeeDetailsList) {
					if(omnibusFeeDetails.getOmnibusFeeType().equals(OmnibusFeeType.FX)) {
						if (omnibusFeeDetails.getStartDate() == null) {
							logger.info("[{}]该条数据没有配置生效时间！",omnibusFeeDetails);
						} else if(dateFX.getTime()<omnibusFeeDetails.getStartDate().getTime()) {
							dateFX = omnibusFeeDetails.getStartDate();
							ps.setfXcostBaffleLimit(omnibusFeeDetails.getCostBaffleLimit() == null ? null : omnibusFeeDetails.getCostBaffleLimit().toString());
							ps.setPenaltyRate(omnibusFeeDetails.getServiceFeeRate() == null ? null : omnibusFeeDetails.getServiceFeeRate().toString());
							ps.setfXpenaltyRateStartDate(omnibusFeeDetails.getStartDate());
						}
					}
					if(omnibusFeeDetails.getOmnibusFeeType().equals(OmnibusFeeType.ZH)) {
						if (omnibusFeeDetails.getStartDate() == null) {
							logger.info("[{}]该条数据没有配置生效时间！",omnibusFeeDetails);
						} else if(dateZH.getTime()<omnibusFeeDetails.getStartDate().getTime()) {
							dateZH = omnibusFeeDetails.getStartDate();
							ps.setzHupperLimitOfRate(omnibusFeeDetails.getUpperLimitOfRate() == null ? null : omnibusFeeDetails.getUpperLimitOfRate().toString());
							ps.setInterestRate(omnibusFeeDetails.getServiceFeeRate() == null ? null : omnibusFeeDetails.getServiceFeeRate().toString());
							ps.setzHrateCalculationStandard(omnibusFeeDetails.getRateCalculationStandard() == null ? null : omnibusFeeDetails.getRateCalculationStandard().toString());
							ps.setzHinterestRateStartDate(omnibusFeeDetails.getStartDate());
						}
					}
					if(omnibusFeeDetails.getOmnibusFeeType().equals(OmnibusFeeType.GFD)) {
						if (omnibusFeeDetails.getStartDate() == null) {
							logger.info("[{}]该条数据没有配置生效时间！",omnibusFeeDetails);
						} else if(omnibusFeeDetails.getStartDate() != null ? dateGFD.getTime()<omnibusFeeDetails.getStartDate().getTime() : false) {
							dateGFD = omnibusFeeDetails.getStartDate();
							ps.setGuaranteeFeeDef_upperLimitOfRate(omnibusFeeDetails.getUpperLimitOfRate() == null ? null : omnibusFeeDetails.getUpperLimitOfRate().toString());
							ps.setGuaranteeFeeDef_rate(omnibusFeeDetails.getServiceFeeRate() == null ? null : omnibusFeeDetails.getServiceFeeRate().toString());
							ps.setRateCalculationStandard(omnibusFeeDetails.getRateCalculationStandard() == null ? null : omnibusFeeDetails.getRateCalculationStandard().toString());
							ps.setGuaranteeFeeDef_startDate(omnibusFeeDetails.getStartDate());
						}
					}
					if(omnibusFeeDetails.getOmnibusFeeType().equals(OmnibusFeeType.ADV)) {
						if (omnibusFeeDetails.getStartDate() == null) {
							logger.info("[{}]该条数据没有配置生效时间！",omnibusFeeDetails);
						} else if(dateADV.getTime()<omnibusFeeDetails.getStartDate().getTime()) {
							dateADV = omnibusFeeDetails.getStartDate();
							ps.setRateCalculationType(omnibusFeeDetails.getSettlementCalculationMethod() == null ? null : omnibusFeeDetails.getSettlementCalculationMethod().toString());
							ps.setAdvSettleFeeDef_costBaffleType(omnibusFeeDetails.getSettlementCalculationMethod() == null ? null : omnibusFeeDetails.getCostBaffleType().toString());
							ps.setAdvSettleFeeDef_CostBaffleLimit(omnibusFeeDetails.getCostBaffleLimit() == null ? null : omnibusFeeDetails.getCostBaffleLimit().toString());
							ps.setAdvSettleFeeDef_rate(omnibusFeeDetails.getServiceFeeRate() == null ? null : omnibusFeeDetails.getServiceFeeRate().toString());
							ps.setAdvSettleFeeDef_refund(omnibusFeeDetails.getOverchargeRefund() == null ? null : omnibusFeeDetails.getOverchargeRefund().toString());
							ps.setLowestRefund(omnibusFeeDetails.getMinRefundAmount() == null ? null : omnibusFeeDetails.getMinRefundAmount().toString());
							ps.setAdvSettleFeeDef_startDate(omnibusFeeDetails.getStartDate());
						}
					}
				}
			}
			Date date = new Date();
			if(ps.getfXpenaltyRateStartDate().getTime()!=productsubItem.getfXpenaltyRateStartDate().getTime()) {
				if(ps.getfXpenaltyRateStartDate().getTime()<date.getTime()) {
					//罚息
					OmnibusFeeDetails feeDetailsPenalty = new OmnibusFeeDetails();	
					feeDetailsPenalty.setOmnibusFeeType(OmnibusFeeType.FX);
					feeDetailsPenalty.setCostBaffleLimit(productsubItem.getfXcostBaffleLimit() == null ? null : CostBaffleLimit.valueOf(productsubItem.getfXcostBaffleLimit()));
					feeDetailsPenalty.setServiceFeeRate(StringUtils.isBlank(productsubItem.getPenaltyRate()) ? null : new BigDecimal(productsubItem.getPenaltyRate()));
					feeDetailsPenalty.setStartDate(productsubItem.getfXpenaltyRateStartDate() == null ? null : productsubItem.getfXpenaltyRateStartDate());
					omnibusFeeDetailsList.add(feeDetailsPenalty);
				} else {
					for(int i = 0; i<omnibusFeeDetailsList.size(); i++) {
						if(omnibusFeeDetailsList.get(i).omnibusFeeType == OmnibusFeeType.FX && omnibusFeeDetailsList.get(i).getStartDate().getTime() == ps.getfXpenaltyRateStartDate().getTime()) {
							omnibusFeeDetailsList.remove(omnibusFeeDetailsList.get(i));
						}
					}
					OmnibusFeeDetails feeDetailsPenalty = new OmnibusFeeDetails();	
					feeDetailsPenalty.setOmnibusFeeType(OmnibusFeeType.FX);
					feeDetailsPenalty.setCostBaffleLimit(productsubItem.getfXcostBaffleLimit() == null ? null : CostBaffleLimit.valueOf(productsubItem.getfXcostBaffleLimit()));
					feeDetailsPenalty.setServiceFeeRate(StringUtils.isBlank(productsubItem.getPenaltyRate()) ? null : new BigDecimal(productsubItem.getPenaltyRate()));
					feeDetailsPenalty.setStartDate(productsubItem.getfXpenaltyRateStartDate() == null ? null : productsubItem.getfXpenaltyRateStartDate());
					omnibusFeeDetailsList.add(feeDetailsPenalty);
				}
			}
			if(ps.getzHinterestRateStartDate().getTime()!=productsubItem.getzHinterestRateStartDate().getTime()) {
				if(ps.getzHinterestRateStartDate().getTime()<date.getTime()) {
					//综合费率
					OmnibusFeeDetails feeDetailsZh = new OmnibusFeeDetails();
					feeDetailsZh.setOmnibusFeeType(OmnibusFeeType.ZH);
					feeDetailsZh.setUpperLimitOfRate(productsubItem.getzHupperLimitOfRate() == null ? null : UpperLimitOfRate.valueOf(productsubItem.getzHupperLimitOfRate()));
					feeDetailsZh.setServiceFeeRate(StringUtils.isBlank(productsubItem.getInterestRate()) ? null : new BigDecimal(productsubItem.getInterestRate()));
					feeDetailsZh.setRateCalculationStandard(productsubItem.getzHrateCalculationStandard() == null ? null : RateCalculationStandard.valueOf(productsubItem.getzHrateCalculationStandard()));
					feeDetailsZh.setStartDate(productsubItem.getzHinterestRateStartDate() == null ? null : productsubItem.getzHinterestRateStartDate());
					omnibusFeeDetailsList.add(feeDetailsZh);
				} else {
					for(int i = 0; i<omnibusFeeDetailsList.size(); i++) {
						if(omnibusFeeDetailsList.get(i).omnibusFeeType == OmnibusFeeType.ZH && omnibusFeeDetailsList.get(i).getStartDate().getTime() == ps.getzHinterestRateStartDate().getTime()) {
							omnibusFeeDetailsList.remove(omnibusFeeDetailsList.get(i));
						}
					}
					OmnibusFeeDetails feeDetailsZh = new OmnibusFeeDetails();
					feeDetailsZh.setOmnibusFeeType(OmnibusFeeType.ZH);
					feeDetailsZh.setUpperLimitOfRate(productsubItem.getzHupperLimitOfRate() == null ? null : UpperLimitOfRate.valueOf(productsubItem.getzHupperLimitOfRate()));
					feeDetailsZh.setServiceFeeRate(StringUtils.isBlank(productsubItem.getInterestRate()) ? null : new BigDecimal(productsubItem.getInterestRate()));
					feeDetailsZh.setRateCalculationStandard(productsubItem.getzHrateCalculationStandard() == null ? null : RateCalculationStandard.valueOf(productsubItem.getzHrateCalculationStandard()));
					feeDetailsZh.setStartDate(productsubItem.getzHinterestRateStartDate() == null ? null : productsubItem.getzHinterestRateStartDate());
					omnibusFeeDetailsList.add(feeDetailsZh);
				}
			}
            if(productsubItem.getGuaranteeFeeDef_startDate() != null) {
				if(ps.getGuaranteeFeeDef_startDate() != null ? ps.getGuaranteeFeeDef_startDate().getTime()<date.getTime() : false) {
					//担保费
					OmnibusFeeDetails feeDetailsGuaranteeFeeDef = new OmnibusFeeDetails();
					feeDetailsGuaranteeFeeDef.setOmnibusFeeType(OmnibusFeeType.GFD);
					feeDetailsGuaranteeFeeDef.setUpperLimitOfRate(productsubItem.getGuaranteeFeeDef_upperLimitOfRate() == null ? null : UpperLimitOfRate.valueOf(productsubItem.getGuaranteeFeeDef_upperLimitOfRate()));
					feeDetailsGuaranteeFeeDef.setServiceFeeRate(StringUtils.isBlank(productsubItem.getGuaranteeFeeDef_rate()) ? null : new BigDecimal(productsubItem.getGuaranteeFeeDef_rate()));
					feeDetailsGuaranteeFeeDef.setRateCalculationStandard(productsubItem.getRateCalculationStandard() == null ? null : RateCalculationStandard.valueOf(productsubItem.getRateCalculationStandard()));
					feeDetailsGuaranteeFeeDef.setStartDate(productsubItem.getGuaranteeFeeDef_startDate() == null ? null : productsubItem.getGuaranteeFeeDef_startDate());
					omnibusFeeDetailsList.add(feeDetailsGuaranteeFeeDef);
				} else if (ps.getGuaranteeFeeDef_startDate() != null) {
					for(int i = 0; i<omnibusFeeDetailsList.size(); i++) {
						if(omnibusFeeDetailsList.get(i).omnibusFeeType == OmnibusFeeType.GFD && omnibusFeeDetailsList.get(i).getStartDate().getTime() == ps.getGuaranteeFeeDef_startDate().getTime()) {
							omnibusFeeDetailsList.remove(omnibusFeeDetailsList.get(i));
						}
					}
					OmnibusFeeDetails feeDetailsGuaranteeFeeDef = new OmnibusFeeDetails();
					feeDetailsGuaranteeFeeDef.setOmnibusFeeType(OmnibusFeeType.GFD);
					feeDetailsGuaranteeFeeDef.setUpperLimitOfRate(productsubItem.getGuaranteeFeeDef_upperLimitOfRate() == null ? null : UpperLimitOfRate.valueOf(productsubItem.getGuaranteeFeeDef_upperLimitOfRate()));
					feeDetailsGuaranteeFeeDef.setServiceFeeRate(StringUtils.isBlank(productsubItem.getGuaranteeFeeDef_rate()) ? null : new BigDecimal(productsubItem.getGuaranteeFeeDef_rate()));
					feeDetailsGuaranteeFeeDef.setRateCalculationStandard(productsubItem.getRateCalculationStandard() == null ? null : RateCalculationStandard.valueOf(productsubItem.getRateCalculationStandard()));
					feeDetailsGuaranteeFeeDef.setStartDate(productsubItem.getGuaranteeFeeDef_startDate() == null ? null : productsubItem.getGuaranteeFeeDef_startDate());
					omnibusFeeDetailsList.add(feeDetailsGuaranteeFeeDef);
				}
			}
			if(ps.getAdvSettleFeeDef_startDate().getTime()!=productsubItem.getAdvSettleFeeDef_startDate().getTime()) {
				if(ps.getAdvSettleFeeDef_startDate().getTime()<date.getTime()) {
					//提前结清手续费
					OmnibusFeeDetails feeDetailsadv = new OmnibusFeeDetails();
					feeDetailsadv.setOmnibusFeeType(OmnibusFeeType.ADV);
					feeDetailsadv.setSettlementCalculationMethod(productsubItem.getRateCalculationType() == null ? null : SettlementCalculationMethod.valueOf(productsubItem.getRateCalculationType()));
					feeDetailsadv.setCostBaffleType(productsubItem.getAdvSettleFeeDef_costBaffleType() == null ? null : CostBaffleType.valueOf(productsubItem.getAdvSettleFeeDef_costBaffleType()));
					feeDetailsadv.setCostBaffleLimit(productsubItem.getAdvSettleFeeDef_CostBaffleLimit() == null ? null : CostBaffleLimit.valueOf(productsubItem.getAdvSettleFeeDef_CostBaffleLimit()));
					feeDetailsadv.setServiceFeeRate(StringUtils.isBlank(productsubItem.getAdvSettleFeeDef_rate()) ? null : new BigDecimal(productsubItem.getAdvSettleFeeDef_rate()));
					feeDetailsadv.setOverchargeRefund(productsubItem.getAdvSettleFeeDef_refund() ==null ? null : Indicator.valueOf(productsubItem.getAdvSettleFeeDef_refund()));
					feeDetailsadv.setMinRefundAmount(StringUtils.isBlank(productsubItem.getLowestRefund()) ? null : new BigDecimal(productsubItem.getLowestRefund()));
					feeDetailsadv.setStartDate(productsubItem.getAdvSettleFeeDef_startDate() == null ? null : productsubItem.getAdvSettleFeeDef_startDate());
					omnibusFeeDetailsList.add(feeDetailsadv);
				} else {
					for(int i = 0; i<omnibusFeeDetailsList.size(); i++) {
						if(omnibusFeeDetailsList.get(i).omnibusFeeType == OmnibusFeeType.ADV && omnibusFeeDetailsList.get(i).getStartDate().getTime() == ps.getAdvSettleFeeDef_startDate().getTime()) {
							omnibusFeeDetailsList.remove(omnibusFeeDetailsList.get(i));
						}
					}
					OmnibusFeeDetails feeDetailsadv = new OmnibusFeeDetails();
					feeDetailsadv.setOmnibusFeeType(OmnibusFeeType.ADV);
					feeDetailsadv.setSettlementCalculationMethod(productsubItem.getRateCalculationType() == null ? null : SettlementCalculationMethod.valueOf(productsubItem.getRateCalculationType()));
					feeDetailsadv.setCostBaffleType(productsubItem.getAdvSettleFeeDef_costBaffleType() == null ? null : CostBaffleType.valueOf(productsubItem.getAdvSettleFeeDef_costBaffleType()));
					feeDetailsadv.setCostBaffleLimit(productsubItem.getAdvSettleFeeDef_CostBaffleLimit() == null ? null : CostBaffleLimit.valueOf(productsubItem.getAdvSettleFeeDef_CostBaffleLimit()));
					feeDetailsadv.setServiceFeeRate(StringUtils.isBlank(productsubItem.getAdvSettleFeeDef_rate()) ? null : new BigDecimal(productsubItem.getAdvSettleFeeDef_rate()));
					feeDetailsadv.setOverchargeRefund(productsubItem.getAdvSettleFeeDef_refund() ==null ? null : Indicator.valueOf(productsubItem.getAdvSettleFeeDef_refund()));
					feeDetailsadv.setMinRefundAmount(StringUtils.isBlank(productsubItem.getLowestRefund()) ? null : new BigDecimal(productsubItem.getLowestRefund()));
					feeDetailsadv.setStartDate(productsubItem.getAdvSettleFeeDef_startDate() == null ? null : productsubItem.getAdvSettleFeeDef_startDate());
					omnibusFeeDetailsList.add(feeDetailsadv);
				}
			}
			omnibusFee.setOmnibusFeeDetailsList(omnibusFeeDetailsList);
			parameterFacility.updateParameterObject(productSub.productSubCd, productSub.productSubName, omnibusFee);
		}else {
			OmnibusFee omnibusFeeNew = new OmnibusFee();
//			omnibusFeeNew.setomnibusFeeNewCd();唯一标示暂且不用
			omnibusFeeNew.setSubProductCd(productsubItem.getProductSubCd() == null ? null : productsubItem.getProductSubCd());
			List<OmnibusFeeDetails> list = new ArrayList<OmnibusFeeDetails>();
			//罚息
			OmnibusFeeDetails feeDetailsPenalty = new OmnibusFeeDetails();	
			feeDetailsPenalty.setOmnibusFeeType(OmnibusFeeType.FX);
			feeDetailsPenalty.setCostBaffleLimit(productsubItem.getfXcostBaffleLimit() == null ? null : CostBaffleLimit.valueOf(productsubItem.getfXcostBaffleLimit()));
			feeDetailsPenalty.setServiceFeeRate(StringUtils.isBlank(productsubItem.getPenaltyRate()) ? null : new BigDecimal(productsubItem.getPenaltyRate()));
			feeDetailsPenalty.setStartDate(productsubItem.getfXpenaltyRateStartDate() == null ? null : productsubItem.getfXpenaltyRateStartDate());
			list.add(feeDetailsPenalty);
			//综合费率
			OmnibusFeeDetails feeDetailsZh = new OmnibusFeeDetails();
			feeDetailsZh.setOmnibusFeeType(OmnibusFeeType.ZH);
			feeDetailsZh.setUpperLimitOfRate(productsubItem.getzHupperLimitOfRate() == null ? null : UpperLimitOfRate.valueOf(productsubItem.getzHupperLimitOfRate()));
			feeDetailsZh.setServiceFeeRate(StringUtils.isBlank(productsubItem.getInterestRate()) ? null : new BigDecimal(productsubItem.getInterestRate()));
			feeDetailsZh.setRateCalculationStandard(productsubItem.getzHrateCalculationStandard() == null ? null : RateCalculationStandard.valueOf(productsubItem.getzHrateCalculationStandard()));
			feeDetailsZh.setStartDate(productsubItem.getzHinterestRateStartDate() == null ? null : productsubItem.getzHinterestRateStartDate());
			list.add(feeDetailsZh);
			//担保费
			OmnibusFeeDetails feeDetailsGuaranteeFeeDef = new OmnibusFeeDetails();
			feeDetailsGuaranteeFeeDef.setOmnibusFeeType(OmnibusFeeType.GFD);
			feeDetailsGuaranteeFeeDef.setUpperLimitOfRate(productsubItem.getGuaranteeFeeDef_upperLimitOfRate() == null ? null : UpperLimitOfRate.valueOf(productsubItem.getGuaranteeFeeDef_upperLimitOfRate()));
			feeDetailsGuaranteeFeeDef.setServiceFeeRate(StringUtils.isBlank(productsubItem.getGuaranteeFeeDef_rate()) ? null : new BigDecimal(productsubItem.getGuaranteeFeeDef_rate()));
			feeDetailsGuaranteeFeeDef.setRateCalculationStandard(productsubItem.getRateCalculationStandard() == null ? null : RateCalculationStandard.valueOf(productsubItem.getRateCalculationStandard()));
			feeDetailsGuaranteeFeeDef.setStartDate(productsubItem.getGuaranteeFeeDef_startDate() == null ? null : productsubItem.getGuaranteeFeeDef_startDate());
			list.add(feeDetailsGuaranteeFeeDef);
			//提前结清手续费
			OmnibusFeeDetails feeDetailsadv = new OmnibusFeeDetails();
			feeDetailsadv.setOmnibusFeeType(OmnibusFeeType.ADV);
			feeDetailsadv.setSettlementCalculationMethod(productsubItem.getRateCalculationType() == null ? null : SettlementCalculationMethod.valueOf(productsubItem.getRateCalculationType()));
			feeDetailsadv.setCostBaffleType(productsubItem.getAdvSettleFeeDef_costBaffleType() == null ? null : CostBaffleType.valueOf(productsubItem.getAdvSettleFeeDef_costBaffleType()));
			feeDetailsadv.setCostBaffleLimit(productsubItem.getAdvSettleFeeDef_CostBaffleLimit() == null ? null : CostBaffleLimit.valueOf(productsubItem.getAdvSettleFeeDef_CostBaffleLimit()));
			feeDetailsadv.setServiceFeeRate(StringUtils.isBlank(productsubItem.getAdvSettleFeeDef_rate()) ? null : new BigDecimal(productsubItem.getAdvSettleFeeDef_rate()));
			feeDetailsadv.setOverchargeRefund(productsubItem.getAdvSettleFeeDef_refund() ==null ? null : Indicator.valueOf(productsubItem.getAdvSettleFeeDef_refund()));
			feeDetailsadv.setMinRefundAmount(StringUtils.isBlank(productsubItem.getLowestRefund()) ? null : new BigDecimal(productsubItem.getLowestRefund()));
			feeDetailsadv.setStartDate(productsubItem.getAdvSettleFeeDef_startDate() == null ? null : productsubItem.getAdvSettleFeeDef_startDate());
			list.add(feeDetailsadv);
			omnibusFeeNew.setOmnibusFeeDetailsList(list);
			parameterFacility.addNewParameter(productSub.productSubCd, productSub.productSubName, omnibusFeeNew);
		}
		return parameterFacility.updateParameterObject(productSub.productSubCd, productSub.productSubName, productSub);
	}

	/**
	 * 通过产品key查询产品
	 *
	 * @param productCd
	 * @return
	 */
	@Override
	public Product queryProductByProdectCd(String productCd) {
		return parameterFacility.retrieveParameterObject(productCd, Product.class);
	}

	/**
	 * 通过产品key和子产品key查询子产品信息
	 *
	 * @param productCd
	 * @param productSubCd
	 * @return
	 */
	@Override
	public ProductSubItem getProductSubItemByProductCdAndSubCd(String productCd, String productSubCd) {
		ProductSubItem ps = new ProductSubItem();
		Product product = queryProductByProdectCd(productCd);
		ProductSub productSub = parameterFacility.retrieveParameterObject(productSubCd, ProductSub.class);
		//查询费用详情
		OmnibusFee omnibusFee = parameterFacility.retrieveParameterObject(productSubCd, OmnibusFee.class);
		// 组装子产品对象
		// 基础信息
		ps.setProductCd(productCd);
		ps.setProductSubCd(productSub.productSubCd.substring(
				productSub.productSubCd.indexOf(Constants.PRODUCT_CD_SPLIT) + 1, productSub.productSubCd.length()));
		ps.setProductSubName(productSub.productSubName);
		ps.setDescription(productSub.description);
		ps.setCycleCnt(productSub.cycleCnt);
		ps.setCycleIntervalValue(productSub.cycleIntervalValue);
		BigDecimal num = BigDecimal.valueOf(100);
		ps.setMaxAmt(productSub.maxAmt == null ? null : (productSub.maxAmt.divide(num)).toString());
		ps.setMinAmt(productSub.minAmt == null ? null : (productSub.minAmt.divide(num)).toString());
		ps.setTag(productSub.tag);
		ps.setCycleIntervalMin(productSub.cycleIntervalMin);
		ps.setCycleIntervalMax(productSub.cycleIntervalMax);
		ps.setStatus(productSub.status + "");
		ps.setStartDate(productSub.startDate == null ? null
				: KC.date.format(productSub.startDate, DateTimePatternConstant.DATE_LINE));
		ps.setEndDate(productSub.endDate == null ? null
				: KC.date.format(productSub.endDate, DateTimePatternConstant.DATE_LINE));
		ps.setRepayMethod(productSub.repayMethod + "");
		ps.setAdvSettleFeeDef_capCharge(Boolean.valueOf(productSub.advSettleFeeDef_capCharge));

		// 利率信息
		ps.setInterestRatePeriod(productSub.interestRatePeriod + "");
		ps.setInterestRate(productSub.interestRate == null ? null
				: productSub.interestRate.multiply(BigDecimal.valueOf(100)).toString());
		ps.setPenaltyRate(productSub.penaltyRate == null ? null
				: productSub.penaltyRate.multiply(BigDecimal.valueOf(100)).toString());
		ps.setPenaltyUpValue(productSub.penaltyUpRate == null ? null
				: productSub.penaltyUpRate.multiply(BigDecimal.valueOf(100)).toString());
		ps.setPenaltyPurposeRate(productSub.penaltyPurposeRate == null ? null
				: productSub.penaltyPurposeRate.multiply(BigDecimal.valueOf(100)).toString());
		ps.setCompoundRate(productSub.compoundRate == null ? null
				: productSub.compoundRate.multiply(BigDecimal.valueOf(100)).toString());
		ps.setGuaranteeFeeRate(productSub.GuaranteeFeeRate == null ? null
				: productSub.GuaranteeFeeRate.multiply(BigDecimal.valueOf(100)).toString());

		// 费项定价
		// 提款提货手续费
		if (Indicator.Y.equals(product.isWithdrawFee) && productSub.withdrawFeeDef != null) {
			ps.setWithdrawFeeDef_chargeFeeMethod(productSub.withdrawFeeDef.chargeFeeMethod + "");
			ps.setWithdrawFeeDef_chargeFeeRadix(productSub.withdrawFeeDef.chargeFeeRadix + "");
			ps.setWithdrawFeeDef_chargeFeeRate(productSub.withdrawFeeDef.chargeFeeRate == null ? null
					: productSub.withdrawFeeDef.chargeFeeRate.multiply(BigDecimal.valueOf(100)).toString());
			ps.setWithdrawFeeDef_chargeFeeVal(productSub.withdrawFeeDef.chargeFeeVal == null ? null
					: productSub.withdrawFeeDef.chargeFeeVal.toString());
		}
		// 贷款服务费
		if (Indicator.Y.equals(product.isLoanServFee) && productSub.loanServFeeDef != null) {
			ps.setLoanServFeeDef_serviceFeeCd(productSub.loanServFeeDef.serviceFeeCd);
			ps.setLoanServFeeDef_description(productSub.loanServFeeDef.serviceFeeName);
			ps.setLoanServFeeDef_serviceFeeMethod(productSub.loanServFeeDef.serviceFeeMethod + "");
			ps.setLoanServFeeDef_serviceFeeRadix(productSub.loanServFeeDef.serviceFeeRadix + "");
			ps.setLoanServFeeDef_serviceFeeRate(productSub.loanServFeeDef.serviceFeeRate == null ? null
					: productSub.loanServFeeDef.serviceFeeRate.multiply(BigDecimal.valueOf(100)).toString());
			ps.setLoanServFeeDef_serviceFeeVal(productSub.loanServFeeDef.serviceFeeVal == null ? null
					: productSub.loanServFeeDef.serviceFeeVal.toString());
		}
		// 分期服务费
		if (Indicator.Y.equals(product.isTermServFee) && productSub.termServFeeDef != null) {
			ps.setTermServFeeDef_serviceFeeCd(productSub.termServFeeDef.serviceFeeCd);
			ps.setTermServFeeDef_description(productSub.termServFeeDef.serviceFeeName);
			ps.setTermServFeeDef_serviceFeeMethod(productSub.termServFeeDef.serviceFeeMethod + "");
			ps.setTermServFeeDef_serviceFeeRadix(productSub.termServFeeDef.serviceFeeRadix + "");
			ps.setTermServFeeDef_serviceFeeRate(productSub.termServFeeDef.serviceFeeRate == null ? null
					: productSub.termServFeeDef.serviceFeeRate.multiply(BigDecimal.valueOf(100)).toString());
			ps.setTermServFeeDef_serviceFeeVal(productSub.termServFeeDef.serviceFeeVal == null ? null
					: productSub.termServFeeDef.serviceFeeVal.toString());
		}
		// 担保费
		if (Indicator.Y.equals(product.isGuaranteeFee) && productSub.guaranteeFeeDef != null) {
//			ps.setGuaranteeFeeDef_serviceFeeCd(productSub.guaranteeFeeDef.serviceFeeCd);
//			ps.setGuaranteeFeeDef_description(productSub.guaranteeFeeDef.serviceFeeName);
            if (productSub.guaranteeFeeDef.serviceFeeMethod != null)
			    ps.setGuaranteeFeeDef_serviceFeeMethod(productSub.guaranteeFeeDef.serviceFeeMethod + "");
            if (productSub.guaranteeFeeDef.serviceFeeRadix != null)
			    ps.setGuaranteeFeeDef_serviceFeeRadix(productSub.guaranteeFeeDef.serviceFeeRadix + "");
			ps.setGuaranteeFeeDef_serviceFeeRate(productSub.guaranteeFeeDef.serviceFeeRate == null ? null
					: productSub.guaranteeFeeDef.serviceFeeRate.multiply(BigDecimal.valueOf(100)).toString());
			ps.setGuaranteeFeeDef_serviceFeeVal(productSub.guaranteeFeeDef.serviceFeeVal == null ? null
					: productSub.guaranteeFeeDef.serviceFeeVal.toString());
			ps.setChargeByDifference(Boolean.valueOf(productSub.guaranteeFeeDef.chargeByDifference));
		}
		// todo 其他服务费定价

		ps.setRepayFreeIntInd(productSub.repayFreeIntInd);
		ps.setRepFreePeriodType(productSub.getRepFreePeriodType());
		ps.setRepFreePeriodValue(productSub.getRepFreePeriodValue());

		// 滞纳金
		if (Indicator.Y.equals(product.isLateFee) && productSub.lateFeeDef != null) {
			ps.setLateFeeDef_tolerAmt(
					productSub.lateFeeDef.tolerAmt == null ? null : productSub.lateFeeDef.tolerAmt.toString());
			ps.setLateFeeDef_lateFeeRadix(productSub.lateFeeDef.lateFeeRadix + "");
			ps.setLateFeeDef_lateFeeRate(productSub.lateFeeDef.lateFeeRate == null ? null
					: productSub.lateFeeDef.lateFeeRate.multiply(BigDecimal.valueOf(100)).toString());
			ps.setLateFeeDef_lateFeeVal(
					productSub.lateFeeDef.lateFeeVal == null ? null : productSub.lateFeeDef.lateFeeVal.toString());
			ps.setLateFeeDef_maxAmt(
					productSub.lateFeeDef.maxAmt == null ? null : productSub.lateFeeDef.maxAmt.toString());
			ps.setLateFeeDef_minAmt(
					productSub.lateFeeDef.minAmt == null ? null : productSub.lateFeeDef.minAmt.toString());
		}
		// 罚金表
		if (Indicator.Y.equals(product.isMulctFee)) {
			ps.setMulctTableCd(productSub.mulctTableCd);
		}
		// 印花税
		if (Indicator.Y.equals(product.isStampTax) && productSub.stampTaxDef != null) {
			ps.setStampTaxDef_serviceFeeCd(productSub.stampTaxDef.serviceFeeCd);
			ps.setStampTaxDef_description(productSub.stampTaxDef.serviceFeeName);
			ps.setStampTaxDef_serviceFeeMethod(productSub.stampTaxDef.serviceFeeMethod + "");
			ps.setStampTaxDef_serviceFeeRadix(productSub.stampTaxDef.serviceFeeRadix + "");
			ps.setStampTaxDef_serviceFeeRate(productSub.stampTaxDef.serviceFeeRate == null ? null
					: productSub.stampTaxDef.serviceFeeRate.multiply(BigDecimal.valueOf(100)).toString());
			ps.setStampTaxDef_serviceFeeVal(productSub.stampTaxDef.serviceFeeVal == null ? null
					: productSub.stampTaxDef.serviceFeeVal.toString());
		}
		// 增值税
		if (Indicator.Y.equals(product.isValueAddTax) && productSub.valueAddTaxDef != null) {
			ps.setValueAddTaxDef_serviceFeeCd(productSub.valueAddTaxDef.serviceFeeCd);
			ps.setValueAddTaxDef_description(productSub.valueAddTaxDef.serviceFeeName);
			ps.setValueAddTaxDef_serviceFeeMethod(productSub.valueAddTaxDef.serviceFeeMethod + "");
			ps.setValueAddTaxDef_serviceFeeRadix(productSub.valueAddTaxDef.serviceFeeRadix + "");
			ps.setValueAddTaxDef_serviceFeeRate(productSub.valueAddTaxDef.serviceFeeRate == null ? null
					: productSub.valueAddTaxDef.serviceFeeRate.multiply(BigDecimal.valueOf(100)).toString());
			ps.setValueAddTaxDef_serviceFeeVal(productSub.valueAddTaxDef.serviceFeeVal == null ? null
					: productSub.valueAddTaxDef.serviceFeeVal.toString());
		}
		// 还款日变更手续费
		if (Indicator.Y.equals(product.isCycleDayChange) && productSub.cycleDayChangeFeeDef != null) {
			ps.setCycleDayChangeFeeDef_chargeFeeMethod(productSub.cycleDayChangeFeeDef.chargeFeeMethod + "");
			ps.setCycleDayChangeFeeDef_chargeFeeRadix(productSub.cycleDayChangeFeeDef.chargeFeeRadix + "");
			ps.setCycleDayChangeFeeDef_chargeFeeRate(productSub.cycleDayChangeFeeDef.chargeFeeRate == null ? null
					: productSub.cycleDayChangeFeeDef.chargeFeeRate.multiply(BigDecimal.valueOf(100)).toString());
			ps.setCycleDayChangeFeeDef_chargeFeeVal(productSub.cycleDayChangeFeeDef.chargeFeeVal == null ? null
					: productSub.cycleDayChangeFeeDef.chargeFeeVal.toString());
		}
		// 展期手续费
		if (Indicator.Y.equals(product.isExtend) && productSub.extendFeeDef != null) {
			ps.setExtendFeeDef_chargeFeeMethod(productSub.extendFeeDef.chargeFeeMethod + "");
			ps.setExtendFeeDef_chargeFeeRadix(productSub.extendFeeDef.chargeFeeRadix + "");
			ps.setExtendFeeDef_chargeFeeRate(productSub.extendFeeDef.chargeFeeRate == null ? null
					: productSub.extendFeeDef.chargeFeeRate.multiply(BigDecimal.valueOf(100)).toString());
			ps.setExtendFeeDef_chargeFeeVal(productSub.extendFeeDef.chargeFeeVal == null ? null
					: productSub.extendFeeDef.chargeFeeVal.toString());
		}
		// 缩期手续费
		if (Indicator.Y.equals(product.isShorten) && productSub.shortenFeeDef != null) {
			ps.setShortenFeeDef_chargeFeeMethod(productSub.shortenFeeDef.chargeFeeMethod + "");
			ps.setShortenFeeDef_chargeFeeRadix(productSub.shortenFeeDef.chargeFeeRadix + "");
			ps.setShortenFeeDef_chargeFeeRate(productSub.shortenFeeDef.chargeFeeRate == null ? null
					: productSub.shortenFeeDef.chargeFeeRate.multiply(BigDecimal.valueOf(100)).toString());
			ps.setShortenFeeDef_chargeFeeVal(productSub.shortenFeeDef.chargeFeeVal == null ? null
					: productSub.shortenFeeDef.chargeFeeVal.toString());
		}

		// 降额手续费
		if (Indicator.Y.equals(product.isShrink) && productSub.shrinkFeeDef != null) {
			ps.setShrinkFeeDef_chargeFeeMethod(productSub.shrinkFeeDef.chargeFeeMethod + "");
			ps.setShrinkFeeDef_chargeFeeRadix(productSub.shrinkFeeDef.chargeFeeRadix + "");
			ps.setShrinkFeeDef_chargeFeeRate(productSub.shrinkFeeDef.chargeFeeRate == null ? null
					: productSub.shrinkFeeDef.chargeFeeRate.multiply(BigDecimal.valueOf(100)).toString());
			ps.setShrinkFeeDef_chargeFeeVal(productSub.shrinkFeeDef.chargeFeeVal == null ? null
					: productSub.shrinkFeeDef.chargeFeeVal.toString());
		}

		// 提前结清手续费
		if (!Indicator.N.equals(product.advSettleInd) && productSub.advSettleFeeDef != null) {
		    if (productSub.advSettleFeeDef.chargeFeeMethod != null)
			    ps.setAdvSettleFeeDef_chargeFeeMethod(productSub.advSettleFeeDef.chargeFeeMethod + "");
            if (productSub.advSettleFeeDef.chargeFeeRadix != null)
			    ps.setAdvSettleFeeDef_chargeFeeRadix(productSub.advSettleFeeDef.chargeFeeRadix + "");
			ps.setAdvSettleFeeDef_chargeFeeRate(productSub.advSettleFeeDef.chargeFeeRate == null ? null
					: productSub.advSettleFeeDef.chargeFeeRate.multiply(BigDecimal.valueOf(100)).toString());
			ps.setAdvSettleFeeDef_chargeFeeVal(productSub.advSettleFeeDef.chargeFeeVal == null ? null
					: productSub.advSettleFeeDef.chargeFeeVal.toString());
		}

		// 退货手续费
		if (!Indicator.N.equals(product.returnInd) && productSub.returnFeeDef != null) {
			ps.setReturnFeeDef_chargeFeeMethod(productSub.returnFeeDef.chargeFeeMethod + "");
			ps.setReturnFeeDef_chargeFeeRadix(productSub.returnFeeDef.chargeFeeRadix + "");
			ps.setReturnFeeDef_chargeFeeRate(productSub.returnFeeDef.chargeFeeRate == null ? null
					: productSub.returnFeeDef.chargeFeeRate.multiply(BigDecimal.valueOf(100)).toString());
			ps.setReturnFeeDef_chargeFeeVal(productSub.returnFeeDef.chargeFeeVal == null ? null
					: productSub.returnFeeDef.chargeFeeVal.toString());
		}
		// 子产品自定义服务费
		List<ServiceFeeDef> serviceFeeList = new ArrayList<>();
		serviceFeeList = productSub.serviceFeeList;
		if(serviceFeeList != null && !serviceFeeList.isEmpty()) {
			for (ServiceFeeDef sfd : serviceFeeList) {
				if (null != sfd.getServiceFeeRate()) // TODO 待处理为更好方法
					sfd.setServiceFeeRate(sfd.getServiceFeeRate().multiply(BigDecimal.valueOf(100)));
			}
		}
		
		if(omnibusFee!=null) {
			List<OmnibusFeeDetails> omnibusFeeDetailsList = omnibusFee.getOmnibusFeeDetailsList();
			if(omnibusFeeDetailsList.size()!=0) {
				Date dateFX = new Date(0);
				Date dateZH = new Date(0);
				Date dateGFD = new Date(0);
				Date dateADV = new Date(0);
				for (OmnibusFeeDetails omnibusFeeDetails : omnibusFeeDetailsList) {
					if(omnibusFeeDetails.getOmnibusFeeType().equals(OmnibusFeeType.FX)) {
						if (omnibusFeeDetails.getStartDate() == null) {
							logger.info("[{}]该条数据没有配置生效时间！",omnibusFeeDetails);
						} else if(dateFX.getTime()<omnibusFeeDetails.getStartDate().getTime()) {
							dateFX = omnibusFeeDetails.getStartDate();
							ps.setfXcostBaffleLimit(omnibusFeeDetails.getCostBaffleLimit() == null ? null : omnibusFeeDetails.getCostBaffleLimit().toString());
							ps.setPenaltyRate(omnibusFeeDetails.getServiceFeeRate() == null ? null : omnibusFeeDetails.getServiceFeeRate().toString());
							ps.setfXpenaltyRateStartDate(omnibusFeeDetails.getStartDate());
						}
					}
					if(omnibusFeeDetails.getOmnibusFeeType().equals(OmnibusFeeType.ZH)) {
						if (omnibusFeeDetails.getStartDate() == null) {
							logger.info("[{}]该条数据没有配置生效时间！",omnibusFeeDetails);
						} else if(dateZH.getTime()<omnibusFeeDetails.getStartDate().getTime()) {
							dateZH = omnibusFeeDetails.getStartDate();
							ps.setzHupperLimitOfRate(omnibusFeeDetails.getUpperLimitOfRate() == null ? null : omnibusFeeDetails.getUpperLimitOfRate().toString());
							ps.setInterestRate(omnibusFeeDetails.getServiceFeeRate() == null ? null : omnibusFeeDetails.getServiceFeeRate().toString());
							ps.setzHrateCalculationStandard(omnibusFeeDetails.getRateCalculationStandard() == null ? null : omnibusFeeDetails.getRateCalculationStandard().toString());
							ps.setzHinterestRateStartDate(omnibusFeeDetails.getStartDate());
						}
					}
					if(omnibusFeeDetails.getOmnibusFeeType().equals(OmnibusFeeType.GFD)) {
						if (omnibusFeeDetails.getStartDate() == null) {
							logger.info("[{}]该条数据没有配置生效时间！",omnibusFeeDetails);
						} else if(omnibusFeeDetails.getStartDate() != null ? dateGFD.getTime()<omnibusFeeDetails.getStartDate().getTime() : false) {
							dateGFD = omnibusFeeDetails.getStartDate();
							ps.setGuaranteeFeeDef_upperLimitOfRate(omnibusFeeDetails.getUpperLimitOfRate() == null ? null : omnibusFeeDetails.getUpperLimitOfRate().toString());
							ps.setGuaranteeFeeDef_rate(omnibusFeeDetails.getServiceFeeRate() ==null ? null : omnibusFeeDetails.getServiceFeeRate().toString());
							ps.setRateCalculationStandard(omnibusFeeDetails.getRateCalculationStandard() == null ? null : omnibusFeeDetails.getRateCalculationStandard().toString());
							ps.setGuaranteeFeeDef_startDate(omnibusFeeDetails.getStartDate());
						}
					}
					if(omnibusFeeDetails.getOmnibusFeeType().equals(OmnibusFeeType.ADV)) {
						if (omnibusFeeDetails.getStartDate() == null) {
							logger.info("[{}]该条数据没有配置生效时间！",omnibusFeeDetails);
						} else if(dateADV.getTime()<omnibusFeeDetails.getStartDate().getTime()) {
							dateADV = omnibusFeeDetails.getStartDate();
							ps.setRateCalculationType(omnibusFeeDetails.getSettlementCalculationMethod() == null ? null : omnibusFeeDetails.getSettlementCalculationMethod().toString());
							ps.setAdvSettleFeeDef_costBaffleType(omnibusFeeDetails.getCostBaffleType() == null ? null : omnibusFeeDetails.getCostBaffleType().toString());
							ps.setAdvSettleFeeDef_CostBaffleLimit(omnibusFeeDetails.getCostBaffleLimit() == null ? null : omnibusFeeDetails.getCostBaffleLimit().toString());
							ps.setAdvSettleFeeDef_rate(omnibusFeeDetails.getServiceFeeRate() ==null ? null : omnibusFeeDetails.getServiceFeeRate().toString());
							ps.setAdvSettleFeeDef_refund(omnibusFeeDetails.getOverchargeRefund() == null ? null : omnibusFeeDetails.getOverchargeRefund().toString());
							ps.setLowestRefund(omnibusFeeDetails.getMinRefundAmount() == null ? null : omnibusFeeDetails.getMinRefundAmount().toString());
							ps.setAdvSettleFeeDef_startDate(omnibusFeeDetails.getStartDate());
						}
					}
				}
				
			}
		}
		ps.setServiceFeeList(KC.json.serializerNoType(serviceFeeList));
		return ps;
	}

	private List<ServiceFeeDef> caseServiceFeeList(String serviceFeeList) {
		if (StringUtils.isNotBlank(serviceFeeList)) {
			List<ServiceFeeDef> sflist = KC.json.reSerializerNoType(serviceFeeList,  new TypeReference<List<ServiceFeeDef>>() {});

			for (ServiceFeeDef sfd : sflist) {
				if (null != sfd.serviceFeeRate) // TODO 待处理为更好方法
					sfd.setServiceFeeRate(sfd.serviceFeeRate.divide(BigDecimal.valueOf(100)));
			}
			return sflist;
		} else {
			return null;
		}
	}

	/**
	 * 周期还本比例
	 */
	private Map<Integer, BigDecimal> caseCyclePrinRateMap(String serviceFeeList) {
		if (StringUtils.isNotBlank(serviceFeeList)) {
			@SuppressWarnings("unchecked")
			Map<String, String> MapJson = KC.json.reSerializerNoType(serviceFeeList, Map.class);
			Map<Integer, BigDecimal> map = new LinkedHashMap<Integer, BigDecimal>();
			for (String key : MapJson.keySet()) {
				if (StringUtils.isBlank(MapJson.get(key))) {
					continue;
				}
				map.put(Integer.valueOf(key) ,new BigDecimal(MapJson.get(key)).divide(new BigDecimal("100")));
			}
			return map;
		} else {
			return null;
		}
	}
	/**
	 * 通过产品key查询产品信息 用于加载产品页面数据
	 *
	 * @param productCd
	 * @return
	 */
	@Override
	public String getProductItemByProductCd(String productCd) {
		Product product = queryProductByProdectCd(productCd);
		ProductItem pi = new ProductItem();
		pi.setProductCd(product.productCd);
		pi.setProductName(product.productName);
		pi.setProductType(product.productType + "");
		pi.setDescription(product.description);
		pi.setProductGroupCd(product.productGroupCd);
		pi.setSmsProductCd(product.smsProductCd);
		pi.setRepayMethod(product.repayMethod);

		if(product.cycleTypeMap!=null) {
			if (product.cycleTypeMap.get(RepayMethod.AI)!=null)
				pi.setAI_cycleTypeDeclare(String.valueOf(product.cycleTypeMap.get(RepayMethod.AI)));
			if (product.cycleTypeMap.get(RepayMethod.OT)!=null)
				pi.setOT_cycleType(String.valueOf(product.cycleTypeMap.get(RepayMethod.OT)));
		}
		if(product.cycleIntervalType.get(RepayMethod.OT)!=null)
			pi.setOT_cycleIntervalType(String.valueOf(product.cycleIntervalType.get(RepayMethod.OT)));
		if(product.cycleIntervalMap!=null) {
			if (product.cycleIntervalMap.get(RepayMethod.AI)!=null)
				pi.setAI_cycleInterval(product.cycleIntervalMap.get(RepayMethod.AI));
			if (product.cycleIntervalMap.get(RepayMethod.OT)!=null)
				pi.setOT_cycleInterval(product.cycleIntervalMap.get(RepayMethod.OT));
		}
		if(product.isActualDaysInterestMap!=null || product.isActualDaysInterestMap.get(RepayMethod.OT)!=null)
			pi.setOT_isMonCountDay(product.isActualDaysInterestMap.get(RepayMethod.OT));
		if(product.cycleAdjTypeMap!=null) {
			if (product.cycleAdjTypeMap.get(RepayMethod.AI)!=null)
				pi.setAI_cycleAdjType(String.valueOf(product.cycleAdjTypeMap.get(RepayMethod.AI)));
			if (product.cycleAdjTypeMap.get(RepayMethod.OT)!=null)
				pi.setOT_cycleAdjType(String.valueOf(product.cycleAdjTypeMap.get(RepayMethod.OT)));
		}
		if(product.cycleAdjValueMap!=null) {
			if (product.cycleAdjValueMap.get(RepayMethod.AI)!=null)
				pi.setAI_cycleAdjValue(product.cycleAdjValueMap.get(RepayMethod.AI));
			if (product.cycleAdjValueMap.get(RepayMethod.OT)!=null)
				pi.setOT_cycleAdjValue(product.cycleAdjValueMap.get(RepayMethod.OT));
		}
		pi.setAdjustmentRules(product.adjustmentRules);
		pi.setQuotaAccount(product.quotaAccount);
		pi.setBankCardType(product.bankCardType);

//		pi.setCycleTypeDeclare(KC.json.serializerNoType(product.cycleTypeMap));
//		pi.setCycleIntervalDeclare(KC.json.serializerNoType(product.cycleIntervalMap));
//		pi.setCycleIntervalTypeDeclare(KC.json.serializerNoType(product.cycleIntervalType));// 间隔
//		pi.setIsActualDaysInterestMapDeclare(KC.json.serializerNoType(product.isActualDaysInterestMap));
//		pi.setCycleAdjTypeDeclare(KC.json.serializerNoType(product.cycleAdjTypeMap));
//		pi.setCycleAdjValueDeclare(KC.json.serializerNoType(product.cycleAdjValueMap));
		pi.setIsAcruDelayInt(product.isAcruDelayInt + "");
		pi.setPenaltyRadix(product.penaltyRadix + "");
		pi.setPenaltyRatePeriod(product.penaltyRatePeriod + "");
		if(product.penaltyUpType!=null)
			pi.setPenaltyUpType(product.penaltyUpType + "");
		pi.setPenaltyUpVal(product.penaltyUpVal);
		if(product.compoundRatePeriod!=null)
			pi.setCompoundRatePeriod(product.compoundRatePeriod + "");
		pi.setProductStatus(product.productStatus + "");
		pi.setAcctingMode(product.acctingMode +"");
		if(product.isJointLoan!=null)
			pi.setIsJointLoan(product.isJointLoan +"");
		pi.setRefundDirectionType(product.refundDirectionType);

		pi.setExpireMonth(product.expireMonth);
		// pi.setMaxTermCnt(product.maxTermCnt);
		// pi.setMinTermCnt(product.minTermCnt);
		pi.setLimitCategory(product.limitCategory);
		if(product.limitRecover!=null)
			pi.setLimitRecover(product.limitRecover + "");
		if(product.withdrawType!=null)
			pi.setWithdrawType(product.withdrawType + "");
		if(product.estiWarnAmt!=null)
			pi.setEstiWarnAmt(product.estiWarnAmt+ "");
		// 额度层级结构
		pi.setLimitLevelList(KC.json.serializerNoType(product.limitLevelList));
		pi.setWithdrawMode(product.withdrawMode + "");
		pi.setSetupMode(product.setupMode + "");
		if(product.withdrawAuditType!=null)
			pi.setWithdrawAuditType(product.withdrawAuditType + "");
		pi.setAutoAuditMaxAmt(product.autoAuditMaxAmt == null ? null : product.autoAuditMaxAmt + "");
		pi.setAutoWithdrawDayLimit(product.autoWithdrawDayLimit == null ? null : product.autoWithdrawDayLimit + "");
		pi.setWithdrawingAllowDays(product.withdrawingAllowDays);
		pi.setWithdrawingMinAmt(product.withdrawingMinAmt == null ? null : product.withdrawingMinAmt + "");
		// 分群控制表代码
		// pi.setGroupCtrlCd(product.groupCtrlCd);
		if(product.cardPlace!=null)
			pi.setCardPlace(product.cardPlace + "");
		pi.setHierarchySelect_0C(product.hierarchyTableMap.get("C").substring(product.hierarchyTableMap.get("C").indexOf("|")+1, product.hierarchyTableMap.get("C").length()));
		pi.setHierarchySelect_00(product.hierarchyTableMap.get("0").substring(product.hierarchyTableMap.get("0").indexOf("|")+1, product.hierarchyTableMap.get("0").length()));
		pi.setHierarchySelect_01(product.hierarchyTableMap.get("1").substring(product.hierarchyTableMap.get("1").indexOf("|")+1, product.hierarchyTableMap.get("1").length()));
		pi.setHierarchySelect_02(product.hierarchyTableMap.get("2").substring(product.hierarchyTableMap.get("2").indexOf("|")+1, product.hierarchyTableMap.get("2").length()));
		pi.setHierarchySelect_03(product.hierarchyTableMap.get("3").substring(product.hierarchyTableMap.get("3").indexOf("|")+1, product.hierarchyTableMap.get("3").length()));
		pi.setHierarchySelect_04(product.hierarchyTableMap.get("4").substring(product.hierarchyTableMap.get("4").indexOf("|")+1, product.hierarchyTableMap.get("4").length()));
		pi.setHierarchySelect_05(product.hierarchyTableMap.get("5").substring(product.hierarchyTableMap.get("5").indexOf("|")+1, product.hierarchyTableMap.get("5").length()));
		pi.setHierarchySelect_06(product.hierarchyTableMap.get("6").substring(product.hierarchyTableMap.get("6").indexOf("|")+1, product.hierarchyTableMap.get("6").length()));
		pi.setHierarchySelect_07(product.hierarchyTableMap.get("7").substring(product.hierarchyTableMap.get("7").indexOf("|")+1, product.hierarchyTableMap.get("7").length()));
		pi.setHierarchySelect_08(product.hierarchyTableMap.get("8").substring(product.hierarchyTableMap.get("8").indexOf("|")+1, product.hierarchyTableMap.get("8").length()));
		pi.setHierarchySelect_09(product.hierarchyTableMap.get("9").substring(product.hierarchyTableMap.get("9").indexOf("|")+1, product.hierarchyTableMap.get("9").length()));
		pi.setPmtMinAmt(product.pmtMinAmt == null ? "" : product.pmtMinAmt.toString());
		if(product.pmtDueDayType!=null)
			pi.setPmtDueDayType(product.pmtDueDayType + "");
		pi.setStmtDayType(product.stmtDayType + "");
		if(product.cycleAdjType!=null)
			pi.setCycleAdjType(product.cycleAdjType + "");
		pi.setCycleAdjValue(product.cycleAdjValue);
		pi.setFixDate(product.fixDate == null ? null : product.fixDate.toString());
		pi.setGraceDays(product.graceDays);
		pi.setDdDays(product.ddDays);
		pi.setKeepingDdDays(product.keepingDdDays);
		pi.setPmtDueNoticeAdvDays(product.pmtDueNoticeAdvDays);
		pi.setAgingType(product.agingType + "");
		// pi.setOverDueTolerRate(
		// product.overDueTolerRate == null ? null :
		// (product.overDueTolerRate.multiply(BigDecimal.valueOf(100))).toString());
		// pi.setOverDueTolerAmt(
		// product.overDueTolerAmt == null ? null :
		// product.overDueTolerAmt.toString());
		pi.setCollectInMaxAmt(product.collectInMaxAmt == null ? null : product.collectInMaxAmt.toString());
		pi.setTerminateInd(product.terminateInd + "");
		pi.setTerminateValue(product.terminateValue);
		pi.setIsWithdrawFee(product.isWithdrawFee + "");
		if(product.isMulctFee!=null)
			pi.setIsMulctFee(product.isMulctFee + "");
		pi.setIsLateFee(product.isLateFee + "");
		if(product.isLoanServFee!=null)
			pi.setIsLoanServFee(product.isLoanServFee + "");
		pi.setIsTermServFee(product.isTermServFee + "");
		if(product.isStampTax!=null)
			pi.setIsStampTax(product.isStampTax + "");
		if(product.isValueAddTax!=null)
			pi.setIsValueAddTax(product.isValueAddTax + "");
		pi.setIsAdvSettleAudit(product.isAdvSettleAudit + "");
		// 自定义服务费列表
		pi.setServiceFeeDeclare(KC.json.serializerNoType(product.serviceFeeDeclare));

		pi.setIsCycleDayChange(product.isCycleDayChange + "");
		pi.setCycleDayChangeApplyAdvDays(product.cycleDayChangeTermMinDays);
		pi.setCycleDayChangeApplyMinPaidTerm(product.cycleDayChangeApplyMinPaidTerm);
		pi.setCycleDayChangeApplyIntervalTerm(product.cycleDayChangeApplyIntervalTerm);
		pi.setCycleDayChangeMaxCnt(product.cycleDayChangeMaxCnt);
		if(product.isCycleDayChangeAudit!=null)
			pi.setIsCycleDayChangeAudit(product.isCycleDayChangeAudit + "");
		if(product.isExtend!=null)
			pi.setIsExtend(product.isExtend + "");
		pi.setIsExtendAudit(product.isExtendAudit + "");
		pi.setExtendMinPrincipal(product.extendMinPrincipal == null ? null : product.extendMinPrincipal.toString());
		pi.setExtendMinTerm(product.extendMinTerm);
		pi.setIsShorten(product.isShorten + "");
//		pi.setShortenMinPrincipal(product.shortenMinPrincipal == null ? null : product.shortenMinPrincipal.toString());
//		pi.setShortenPmtMinAmt(product.shortenPmtMinAmt == null ? null : product.shortenPmtMinAmt.toString());
		pi.setIsShrink(product.isShrink + "");
//		pi.setShrinkMinPrincipal(product.shrinkMinPrincipal == null ? null : product.shrinkMinPrincipal.toString());
//		pi.setShrinkPmtMinAmt(product.shrinkPmtMinAmt == null ? null : product.shrinkPmtMinAmt.toString());
		pi.setAdvSettleInd(product.advSettleInd + "");
		pi.setAdvSettleCurrServFeeInd(product.advSettleCurrServFeeInd);// 提前结清当期服务费标准
		pi.setAdvSettleApplyAdvDays(product.advSettleApplyAdvDays);
		pi.setAdvSettleDeductAdvDays(product.advSettleDeductAdvDays);
		pi.setReturnInd(product.returnInd + "");
		pi.setReturnForFreeDays(product.returnForFreeDays);
		// pi.setCoOperationNo(product.coOperationNo);
		// pi.setCoOperationName(product.coOperationName);
		pi.setFundPlanCd(product.fundsPlanCd);
		pi.setAgentPartnerCd(product.agentPartnerCd);
		pi.setAgentFeeType(product.agentFeeType);
		if (null != product.agentFeeRate)
			pi.setAgentFeeRate(product.agentFeeRate.multiply(BigDecimal.valueOf(100)));
		pi.setGuaranteePartnerCd(product.guaranteePartnerCd);
		pi.setMerchantPlanCd(product.merchantPlanCd);
		pi.setPayOrgCd(product.payOrgCd);
		pi.setGlProductCd(product.glProductCd);

		pi.setListHierData(getHierarchyDataByProductCd(product.productCd));

		Map<String, HierarchyTable> map = parameterFacility.startWithRetrieveParameter("233", HierarchyTable.class);
		if (!map.isEmpty() && map != null) {
			List<HierarchyTable> list = new ArrayList<>();
			for (HierarchyTable ht : map.values()) {
				list.add(ht);
			}
			pi.setRepaymentReversalCode(list);
		}


		// 代偿信息
		pi.setIsCompen(product.isCompen);
		pi.setCompenPartnerType(product.compenPartnerType);
		pi.setIsNeedAuditCompen(product.isNeedAuditCompen);
		pi.setCompenTigger(null == product.compenTigger ? "" : KC.json.serializerNoNull(product.compenTigger));
		if (null != product.compenFeeDef) {
			product.compenFeeDef.chargeFeeRate = product.compenFeeDef.chargeFeeRate.multiply(BigDecimal.valueOf(100));
			pi.setCompenFeeDef(null == product.compenFeeDef ? "" : KC.json.serializerNoNull(product.compenFeeDef));
		}
		pi.setIsWriteOff(product.isWriteOff);
		if (product.isWriteOff == Indicator.Y) {
			pi.setWriteOffOverDueDays(product.writeOffOverDueDays);
		}
		if(product.advSettleCurrServFeeInd!=null)
			pi.setAdvSettleCurrServFeeInd(product.advSettleCurrServFeeInd);

		pi.setOverdueLiquidatedDamages(product.overdueLiquidatedDamages);
		pi.setGuaranteeFee(product.isGuaranteeFee);
		pi.setFees(product.fees);
		return KC.json.serializerNoType(pi);
	}

	/**
	 * 检查子产品编号是否在某产品下已存在 若存在返回false 不存在返回true;
	 *
	 * @param productCd
	 * @param productSubCd
	 * @return
	 */
	@Override
	public boolean checkProductSubCdIsExist(String productCd, String productSubCd) {
		ProductSub productSub = parameterFacility.startWithRetrieveParameter(productCd, ProductSub.class)
				.get(productCd + "|" + productSubCd);
		if (productSub == null) {
			return true;
		} else {
			return false;
		}
	}

	@Override
	public Map<String, ProductSub> getPruductSubsByProductCd(String productCd) {

		Map<String, ProductSub> productSub = parameterFacility.startWithRetrieveParameter(productCd, ProductSub.class);

		return productSub;
	}

	/**
	 * 通过产品编号查询子产品中存在的还款方式
	 *
	 * @return
	 */
	@Override
	public List<String> getPruductSubsRepayByProductCd(String productCd) {
		List<String> list = new ArrayList<>();
		Map<String, ProductSub> productSub = this.getPruductSubsByProductCd(productCd);
		for (ProductSub sub : productSub.values()) {
			if (list != null && !(list.contains(sub.repayMethod + ""))) {
				list.add(sub.repayMethod + "");
			}
		}
		return list;
	}

	@Override
	public String getWithdrawData(String productCd, String selePro, String cycleInterval, Integer loanTerm,
								  String amount, String tag, String yearamount) {

		TNTWithdrawReq req = new TNTWithdrawReq();
		req.setProductCd(productCd);// 产品号

		req.setRange("B");// 数据维度
		WithdrawReq withdrawReq = new WithdrawReq();
		withdrawReq.setExBizOrderId("111111111");// 外部订单号
		withdrawReq.setExMerTxnSeq("111111111");// 外部商户流水号
		withdrawReq.setExSystem("1111111");// 外部系统
		withdrawReq.setRepayMethod(RepayMethod.valueOf(selePro));// 还款方式
		withdrawReq.setLoanTerm(loanTerm);// 贷款期数
		withdrawReq.setWithdrawAmt(new BigDecimal(amount));// 放款金额
		withdrawReq.setTag(tag);// 标签
		if (RepayMethod.valueOf(selePro) == RepayMethod.OT && cycleInterval != "") {
			withdrawReq.setCycleInterval(Integer.parseInt(cycleInterval));// 一次性还本付息时
			// 上送周期数值}
		}
		if (yearamount != null && yearamount != "") {
			AgreementReq agreementReq = new AgreementReq();// 协议利率
			agreementReq.setInterestRatePeriod(RatePeriod.Y);// 基准利率单位
			agreementReq.setInterestRate(new BigDecimal(yearamount));// 协议利率
			req.setAgreementReq(agreementReq);
		}
		req.setWithdrawReq(withdrawReq);
		TNTWithdrawResp resp = handler.handler(tntQueueAddr, withdrawSingle, req, TNTWithdrawResp.class);
		return KC.json.serializerNoType(resp);
	}

	/**
	 * 通过产品key查询所有子产品，准备唯一性校验数据
	 *
	 * @param productCd
	 * @return List<UniquenProductSubItem>
	 */
	@Override
	public List<UniquenProductSubItem> queryProductSubItemByProductCd(String productCd) {
		Map<String, ProductSub> map = this.getPruductSubsByProductCd(productCd);
		List<UniquenProductSubItem> list = new ArrayList<>();
		for (ProductSub sub : map.values()) {
			UniquenProductSubItem uni = new UniquenProductSubItem();
			uni.setProductSubCd(sub.productSubCd.substring(sub.productSubCd.indexOf("|") + 1));
			uni.setCycleCnt(sub.cycleCnt + "");
			uni.setMaxAmt(sub.maxAmt + "");
			uni.setMinAmt(sub.minAmt + "");
			uni.setRepayMethod(sub.repayMethod + "");
			uni.setTag(sub.tag + "");
			list.add(uni);
		}
		return list;
	}

	/**
	 * 临时方案 为空默认 cycleDayChangeTermMinDays 15天
	 * @param cycleDayChangeTermMinDays
	 * @return
	 */
	private Integer defaultCycleDayChangeTermMinDays(Integer cycleDayChangeTermMinDays){
		if (cycleDayChangeTermMinDays == null){
			return Integer.valueOf("15");
		}
		return cycleDayChangeTermMinDays;
	}

}
