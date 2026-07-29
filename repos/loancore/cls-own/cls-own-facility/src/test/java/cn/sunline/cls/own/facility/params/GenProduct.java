//package cn.sunline.cls.own.facility.params;
//
//import static cn.sunline.cls.base.facility.constants.Constants.PRODUCT_CD_SPLIT;
//
//import java.math.BigDecimal;
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.LinkedHashMap;
//import java.util.List;
//import java.util.Map;
//
//import com.google.common.collect.Lists;
//
//import cn.sunline.cls.own.facility.tool.GenSQL;
//import cn.sunline.cls.param.constants.BucketConstants;
//import cn.sunline.cls.param.def.HierarchyTable;
//import cn.sunline.cls.param.def.Product;
//import cn.sunline.cls.param.def.ProductGroup;
//import cn.sunline.cls.param.def.ProductSub;
//import cn.sunline.cls.param.def.loan.fee.ChargeFeeDef;
//import cn.sunline.cls.param.def.loan.fee.LateFeeDef;
//import cn.sunline.cls.param.def.loan.fee.MulctFeeDef;
//import cn.sunline.cls.param.def.loan.fee.MulctTable;
//import cn.sunline.cls.param.def.loan.fee.ServiceFeeDef;
//import cn.sunline.cls.param.def.loan.fee.StampTaxDef;
//import cn.sunline.cls.param.def.loan.fee.ValueAddTaxDef;
//import cn.sunline.cls.param.enums.*;
//import cn.sunline.common.KC;
//import cn.sunline.common.MapBuilder;
//import cn.sunline.common.enums.Indicator;
//
///**
// * 产品
// *
// * @author yuyang
// */
//public class GenProduct {
//
//	public static final String PARAM_ORG = "15601";
//
//	public static final String PRODUCT_GROUP_CD = "CREDIT";
//	public static final String PRODUCT_DAY7 = "DAY7";
//	public static final String PRODUCT_SUB_DAY7_1 = "DAY7_1";
//	public static final String PRODUCT_CASH = "CASH";
//	public static final String PRODUCT_CASH_P = "CASH_P";
//	public static final String PRODUCT_SUB_CASH_3 = "CASH_3";
//	public static final String PRODUCT_SUB_CASH_6 = "CASH_6";
//	public static final String PRODUCT_SUB_CASH_P_3 = "CASH_P_3";
//	public static final String PRODUCT_SUB_CASH_P_6 = "CASH_P_6";
//	public static final String PRODUCT_AT = "AT";
//	public static final String PRODUCT_SUB_AT_1 = "AT_1";
//	public static final String HIERARCHY_TABLE_NORMAL = "NORMAL";
//	public static final String HIERARCHY_TABLE_BAD = "BAD";
//
//	public static void main(String[] args) {
//
//		/******************** 产品定义 ********************/
//		// 自定义服务费列表
//		Map<String, String> serviceFeeDeclare = new LinkedHashMap<String, String>();
//		serviceFeeDeclare.put("LIFE_SERV_FEE", "寿险费");
//		serviceFeeDeclare.put("MANAGE_SERV_FEE", "管理费");
//		serviceFeeDeclare.put("PREMIUM_SERV_FEE", "保险费");
//
//		Map<RepayMethod, CycleType> day7CycleType = new MapBuilder<RepayMethod, CycleType>().add(RepayMethod.OT, CycleType.D).build();
//		Map<RepayMethod, Integer> day7CycleInterval = new MapBuilder<RepayMethod, Integer>().add(RepayMethod.OT, 7).build();
//		Map<RepayMethod, CycleType> cashCycleType = new MapBuilder<RepayMethod, CycleType>().add(RepayMethod.AI, CycleType.M).build();
//		Map<RepayMethod, Integer> cashCycleInterval = new MapBuilder<RepayMethod, Integer>().add(RepayMethod.AI, 1).build();
//		Map<RepayMethod, CycleType> atCycleType = new MapBuilder<RepayMethod, CycleType>().add(RepayMethod.AT, CycleType.M).build();
//		Map<RepayMethod, Integer> atCycleInterval = new MapBuilder<RepayMethod, Integer>().add(RepayMethod.AT, 1).build();
//
//		/******************** 子产品定义 ********************/
//		// 罚金
//		Map<Integer, MulctFeeDef> mulctFeeMap = new LinkedHashMap<Integer, MulctFeeDef>();
//		mulctFeeMap.put(10, genMulctFeeDef(BigDecimal.valueOf(0), BigDecimal.valueOf(10)));
//		mulctFeeMap.put(20, genMulctFeeDef(BigDecimal.valueOf(0), BigDecimal.valueOf(20)));
//		mulctFeeMap.put(30, genMulctFeeDef(BigDecimal.valueOf(0), BigDecimal.valueOf(30)));
//		mulctFeeMap.put(40, genMulctFeeDef(BigDecimal.valueOf(0), BigDecimal.valueOf(40)));
//		mulctFeeMap.put(50, genMulctFeeDef(BigDecimal.valueOf(0), BigDecimal.valueOf(50)));
//		mulctFeeMap.put(60, genMulctFeeDef(BigDecimal.valueOf(0), BigDecimal.valueOf(60)));
//		MulctTable mulctTable = new MulctTable();
//		mulctTable.mulctTableCd = "mulctFee";
//		mulctTable.mulctTableName = "罚金表";
//		mulctTable.description = "每10天增收10块";
//		mulctTable.mulctFeeMethod = MulctFeeMethod.CPD;
//		mulctTable.mulctFeeRadix = BucketRadix.ZERO;
//		mulctTable.mulctFeeDefMap = mulctFeeMap;
//		/******************** 生成SQL ********************/
//		GenSQL.printInsertSQL(999000101, PARAM_ORG, mulctTable.mulctTableCd, mulctTable.mulctTableName, mulctTable);
//
//		// 子产品
//		genProductSubSQL(999001101, PRODUCT_DAY7, PRODUCT_SUB_DAY7_1,	"7天还", RepayMethod.AI,	1	,RatePeriod.D,	BigDecimal.valueOf(0.1), 7, 7,	new HashMap<String, String>(),	mulctTable.mulctTableCd, "2010-01-01", "2099-01-01");
//		genProductSubSQL(999001201, PRODUCT_CASH, PRODUCT_SUB_CASH_3,	"3期", RepayMethod.AI,	3	,RatePeriod.Y,	BigDecimal.valueOf(0.1), null, null,	serviceFeeDeclare,							mulctTable.mulctTableCd, "2010-01-01", "2099-01-01");
//		genProductSubSQL(999001202, PRODUCT_CASH, PRODUCT_SUB_CASH_6,	"6期", RepayMethod.AI,	6	,RatePeriod.Y,	BigDecimal.valueOf(0.0475), null, null,	serviceFeeDeclare,							mulctTable.mulctTableCd, "2010-01-01", "2099-01-01");
//		genProductSubSQL(999001301, PRODUCT_AT, PRODUCT_SUB_AT_1,	"随借随还", RepayMethod.AI,	6	,RatePeriod.M,	BigDecimal.valueOf(0.1), null, null,	serviceFeeDeclare,							mulctTable.mulctTableCd, "2010-01-01", "2099-01-01");
//		genProductSubSQL(999001203, PRODUCT_CASH_P, PRODUCT_SUB_CASH_P_3,	"3期", RepayMethod.AI,	3	,RatePeriod.Y,	BigDecimal.valueOf(0.1), null, null,	serviceFeeDeclare,							mulctTable.mulctTableCd, "2010-01-01", "2099-01-01");
//		genProductSubSQL(999001204, PRODUCT_CASH_P, PRODUCT_SUB_CASH_P_6,	"6期", RepayMethod.AI,	6	,RatePeriod.Y,	BigDecimal.valueOf(0.0475), null, null,	serviceFeeDeclare,							mulctTable.mulctTableCd, "2010-01-01", "2099-01-01");
//
//
//		/******************** 生成SQL ********************/
//		genProductSQL(999001100, PRODUCT_DAY7,	"7天还",	"YILLION", AcctingMode.I,	day7CycleType,	day7CycleInterval,	Lists.newArrayList(RepayMethod.OT), new BigDecimal("0.1") , new HashMap<String, String>());
//		genProductSQL(999001200, PRODUCT_CASH,	"现金贷",	"YILLION", AcctingMode.I,		cashCycleType,	cashCycleInterval,	Lists.newArrayList(RepayMethod.AI), new BigDecimal("0.1") , serviceFeeDeclare);
//		genProductSQL(999001205, PRODUCT_CASH_P,	"现金贷",	"MT", AcctingMode.P,		cashCycleType,	cashCycleInterval,	Lists.newArrayList(RepayMethod.AI), new BigDecimal("0.1") , serviceFeeDeclare);
//		genProductSQL(999001300, PRODUCT_AT,	"随借随还",	"YILLION", AcctingMode.I,	atCycleType,	atCycleInterval,	Lists.newArrayList(RepayMethod.AT), new BigDecimal("0.1") , serviceFeeDeclare);
//
//		/******************** 生成SQL ********************/
//		Map<String, String> map = new LinkedHashMap<String, String>();
//		map.put(PRODUCT_DAY7, "7天还");
//		map.put(PRODUCT_CASH, "现金贷");
//		map.put(PRODUCT_AT, "随借随还");
//		genProductGroupSQL(999001000, PRODUCT_GROUP_CD, "信用贷", "信用", map);
//
//	}
//
//	private static void genProductSQL(Integer id, String productCd, String description,
//			String agentPartnerCd, AcctingMode acctingMode,
//			Map<RepayMethod, CycleType> cycleType, Map<RepayMethod, Integer> cycleInterval,
//			List<RepayMethod> repayMethod,
//			BigDecimal xfrPrincipalRate,
//			Map<String, String> serviceFeeDeclare){
//		Product p = new Product();
//
//		p.productCd = productCd;
//		p.productName = description;
//		p.description = description;
////		p.productType = ProductType.CASH;
//		p.productGroupCd = PRODUCT_GROUP_CD;
//		p.agentPartnerCd = agentPartnerCd;
//
//		p.stmtDayType = StmtDayType.N;
//		p.fixDate = 0;
//
//
//		p.cycleTypeMap = cycleType;
//		p.cycleIntervalMap = cycleInterval;
////		p.interestRatePeriod = interestRatePeriod;
//		p.isAcruDelayInt = Indicator.N;
////		p.penaltyAcurMethod = PenaltyAcruMethod.N;
//		p.penaltyRadix = BucketRadix.OVER_DUE_PRIN;
//		p.penaltyRatePeriod = RatePeriod.D;
//		p.penaltyUpType = PenaltyUpType.O;
//		p.penaltyUpVal = 3;
//		p.compoundRatePeriod = RatePeriod.D;
//		p.cycleDayChangeMaxCnt = 2;
//
//		p.productStatus = Indicator.Y;
//		p.expireMonth = 36;
//
//		p.limitCategory = "credit";
//		p.limitRecover = LimitRecover.R;
//		p.withdrawType = WithdrawType.M;
//		List<LimitLevel> limitLevelList = new ArrayList<>();
//		limitLevelList.add(LimitLevel.G);
//		limitLevelList.add(LimitLevel.C);
//		p.limitLevelList = limitLevelList;
//
//		p.acctingMode=acctingMode;
//		p.setupMode = SetupMode.L;
//		p.withdrawMode = WithdrawMode.L;
//		p.withdrawAuditType = WithdrawAuditType.A;
//		p.autoAuditMaxAmt = BigDecimal.valueOf(50000);
//		p.autoWithdrawDayLimit = BigDecimal.valueOf(50000000);
//		p.withdrawingAllowDays = 90;
//		p.withdrawingMinAmt = BigDecimal.valueOf(1000);
//
//		p.cycleAdjType  = CycleAdjType.S;
//		p.cycleAdjValue = 28;
//
//		p.repayMethod = repayMethod;
//		// 还款冲销表代码
//		List<String> normalBnpList = new ArrayList<String>();
//		for(String serviceFeeCd : serviceFeeDeclare.keySet()){
//			normalBnpList.add(serviceFeeCd);
//		}
//		normalBnpList.add(BucketConstants.CTD_LOAN_SERV_FEE);
//		normalBnpList.add(BucketConstants.CTD_TERM_SERV_FEE);
//		normalBnpList.add(BucketConstants.CTD_GUARANTEE_FEE);
//		normalBnpList.add(BucketConstants.CTD_TXN_FEE);
//		normalBnpList.add(BucketConstants.CTD_MULCT_FEE);
//		normalBnpList.add(BucketConstants.CTD_LATE_FEE);
//		normalBnpList.add(BucketConstants.CTD_COMPOUND);
//		normalBnpList.add(BucketConstants.CTD_PENALTY_PURPOSE);
//		normalBnpList.add(BucketConstants.CTD_PENALTY);
//		normalBnpList.add(BucketConstants.CTD_INTEREST_DELAY);
//		normalBnpList.add(BucketConstants.CTD_INTEREST);
//		normalBnpList.add(BucketConstants.PAST_PRINCIPAL);
//		normalBnpList.add(BucketConstants.CTD_PRINCIPAL);
//
//		List<String> badBnpList = new ArrayList<String>();
//		badBnpList.add(BucketConstants.PAST_PRINCIPAL);
//		badBnpList.add(BucketConstants.CTD_PRINCIPAL);
//		badBnpList.add(BucketConstants.CTD_INTEREST_DELAY);
//		badBnpList.add(BucketConstants.CTD_INTEREST);
//		badBnpList.add(BucketConstants.CTD_PENALTY);
//		badBnpList.add(BucketConstants.CTD_PENALTY_PURPOSE);
//		badBnpList.add(BucketConstants.CTD_COMPOUND);
//		for(String serviceFeeCd : serviceFeeDeclare.keySet()){
//			badBnpList.add(serviceFeeCd);
//		}
//		badBnpList.add(BucketConstants.CTD_LOAN_SERV_FEE);
//		badBnpList.add(BucketConstants.CTD_TERM_SERV_FEE);
//		badBnpList.add(BucketConstants.CTD_GUARANTEE_FEE);
//		badBnpList.add(BucketConstants.CTD_TXN_FEE);
//		badBnpList.add(BucketConstants.CTD_MULCT_FEE);
//		badBnpList.add(BucketConstants.CTD_LATE_FEE);
//		Map<String, String> hierarchyTableMap = new LinkedHashMap<String, String>();
//		hierarchyTableMap.put("C", HIERARCHY_TABLE_NORMAL);
//		hierarchyTableMap.put("0", HIERARCHY_TABLE_NORMAL);
//		hierarchyTableMap.put("1", HIERARCHY_TABLE_NORMAL);
//		hierarchyTableMap.put("2", HIERARCHY_TABLE_NORMAL);
//		hierarchyTableMap.put("3", HIERARCHY_TABLE_NORMAL);
//		hierarchyTableMap.put("4", HIERARCHY_TABLE_BAD);
//		hierarchyTableMap.put("5", HIERARCHY_TABLE_BAD);
//		hierarchyTableMap.put("6", HIERARCHY_TABLE_BAD);
//		hierarchyTableMap.put("7", HIERARCHY_TABLE_BAD);
//		hierarchyTableMap.put("8", HIERARCHY_TABLE_BAD);
//		hierarchyTableMap.put("9", HIERARCHY_TABLE_BAD);
//		p.hierarchyTableMap = hierarchyTableMap;
//		/******************** 生成SQL ********************/
//		genHierarchyTableSQL(id+301,	productCd,	HIERARCHY_TABLE_NORMAL,	"正常还款冲销顺序",	normalBnpList);
//		genHierarchyTableSQL(id+302,	productCd,	HIERARCHY_TABLE_BAD,		"呆滞呆账冲销顺序",	badBnpList);
//
//		p.pmtMinAmt = BigDecimal.valueOf(0);
//		p.pmtDueDayType = PmtDueDayType.C;
//		p.graceDays = 3;
//		p.ddDays = 1;
//		p.keepingDdDays = 14;
//		p.pmtDueNoticeAdvDays = "3,2,1,0";
////		p.ddInd = DdInd.F;
//		p.cardPlace = CardPlace.C;
//
//		p.agingType = AgingType.C;
////		p.overDueTolerRate = BigDecimal.ZERO;
////		p.overDueTolerAmt = BigDecimal.ZERO;
//		p.collectInMaxAmt = BigDecimal.ZERO;
//
//		p.terminateInd = TerminateInd.A;
//		p.terminateValue = 4;
//
//		p.isWithdrawFee = Indicator.Y;
//		p.isMulctFee = Indicator.Y;
//		p.isLateFee = Indicator.Y;
//		p.isLoanServFee = Indicator.Y;
//		p.isTermServFee = Indicator.Y;
//		p.isStampTax = Indicator.Y;
//		p.isValueAddTax = Indicator.Y;
//		p.isGuaranteeFee = Indicator.Y;
//
//
//		/******************** 还款日变更 ********************/
//		p.cycleDayChangeTermMinDays = 0;
//		p.cycleDayChangeApplyMinPaidTerm = 3;
//		p.cycleDayChangeApplyIntervalTerm = 1;
//		p.cycleDayChangeMaxCnt = 3;
//
//		/******************** 展期相关 ********************/
//		p.extendMinPrincipal = BigDecimal.valueOf(1000);
//		p.extendMinTerm = 3;
//
//		/******************** 缩期相关 ********************/
////		p.shortenMinPrincipal = BigDecimal.valueOf(1000);
////		p.shortenPmtMinAmt = BigDecimal.valueOf(1000);
////
////		/******************** 降额相关 ********************/
////		p.shrinkMinPrincipal = BigDecimal.valueOf(1000);
////		p.shrinkPmtMinAmt = BigDecimal.valueOf(1000);
//
//		/******************** 提前结清 ********************/
//		p.advSettleApplyAdvDays = 0;
//		p.advSettleDeductAdvDays = 0;
//
//		/******************** 退货相关 ********************/
//		p.returnForFreeDays = 7;
//
//		p.serviceFeeDeclare  = serviceFeeDeclare;
//		// 灵活包包含服务列表
//		List<LoanAction> GuaranteeFeeList = new ArrayList<LoanAction>();
//		GuaranteeFeeList.add(LoanAction.E);
//		GuaranteeFeeList.add(LoanAction.K);
//
//		p.isCycleDayChange = Indicator.Y;
//		p.isExtend = Indicator.Y;
//		p.isShorten = Indicator.Y;
//		p.isShrink = Indicator.Y;
//		p.advSettleInd = Indicator.Y;
//		p.returnInd = Indicator.Y;
//
//		p.isCycleDayChangeAudit = Indicator.N;
//		p.isExtendAudit = Indicator.N;
//		p.isShortenAudit = Indicator.N;
//		p.isShrinkAudit = Indicator.N;
//		p.isAdvSettleAudit = Indicator.N;
//		p.isReturnAudit = Indicator.N;
//
//		// p.fundsPlanCd = "fundsPlanCd";
//		p.merchantPlanCd = "merchantPlanCd";
//		p.payOrgCd = "BOLT";
//		p.glProductCd = "glProductCd";
//		p.smsProductCd = "BOLT";
//
////		p.productSubMap = productSubMap;
//
//		GenSQL.printInsertSQL(id, PARAM_ORG, productCd, p.productName, p);
//	}
//
//	private static void genHierarchyTableSQL(Integer id, String productCd, String hierarchyTableCd,String description,List<String> bnpList){
//		HierarchyTable h = new HierarchyTable();
//		h.hierarchyTableCd = productCd+PRODUCT_CD_SPLIT+hierarchyTableCd;
//		h.hierarchyTableName = description;
//		h.description = description;
//		h.productCd = productCd;
//		h.hierarchyList = bnpList;
//
//		GenSQL.printInsertSQL(id, PARAM_ORG, productCd+PRODUCT_CD_SPLIT+hierarchyTableCd, h.hierarchyTableName, h);
//	}
//
//	private static void genProductSubSQL(Integer id, String productCd, String productSubCd, String description,
//			RepayMethod repayMethod,
//			Integer cycleCnt,
//			RatePeriod interestRatePeriod,
//			BigDecimal interestRate,
//			Integer cycleRangeMin, Integer cycleRangeMax,
//			Map<String, String> serviceFeeDeclare,
//			String mulctTableCd,
//			String startDate,
//			String endDate){
//		ProductSub p = new ProductSub();
//
//		p.productSubCd = productCd+PRODUCT_CD_SPLIT+productSubCd;
//		p.productSubName = description;
//		p.description = description;
//		p.cycleCnt = cycleCnt;
//		p.repayMethod = repayMethod;
//		p.minAmt = BigDecimal.valueOf(100);
//		p.maxAmt = BigDecimal.valueOf(1000000);
//		p.tag = "";
//
//		p.status = Indicator.Y;
//		p.startDate = KC.date.parse(startDate, "yyyy-MM-dd");
//		p.endDate = KC.date.parse(endDate, "yyyy-MM-dd");
//
//		p.interestRatePeriod=interestRatePeriod;
//		p.interestRate = interestRate;
//		p.penaltyRate = BigDecimal.valueOf(0.01);
//		p.penaltyUpRate = BigDecimal.valueOf(0.02);
//		p.penaltyPurposeRate = BigDecimal.valueOf(0.1);
//		p.compoundRate = BigDecimal.valueOf(0.01);
//
//		p.cycleIntervalMin = cycleRangeMin;
//		p.cycleIntervalMax = cycleRangeMax;
//
//		p.withdrawFeeDef = genChargeFeeDef(ChargeFeeMethod.S, BucketRadix.ZERO, BigDecimal.ZERO, BigDecimal.TEN);
//
////		p.loanServFeeDef = genServFeeDef(BucketConstants.LOAN_SERV_FEE, "贷款服务费", LoanFeeMethod.S, BucketRadix.WITHDRAW_AMT, BigDecimal.valueOf(0.1), BigDecimal.valueOf(0));
//		p.termServFeeDef = genServFeeDef(BucketConstants.TERM_SERV_FEE, "分期服务费", LoanFeeMethod.T, BucketRadix.CTD_PRIN_INT, BigDecimal.valueOf(0.1), BigDecimal.valueOf(0));
//		p.guaranteeFeeDef = genServFeeDef(BucketConstants.GUARANTEE_FEE, "担保费", LoanFeeMethod.F, BucketRadix.INIT_PRIN, BigDecimal.valueOf(0.1), BigDecimal.valueOf(10));
//		List<ServiceFeeDef> serviceFeeList = new ArrayList<>();
//		int i = 0;
//		for(String serviceFeeCd : serviceFeeDeclare.keySet()){
//			i++;
//			serviceFeeList.add(genServFeeDef(serviceFeeCd, serviceFeeDeclare.get(serviceFeeCd), getLoanFeeMethod(i), BucketRadix.ZERO, BigDecimal.valueOf(0), BigDecimal.valueOf(10)));
//		}
//		p.serviceFeeList = serviceFeeList;
//
//		// 滞纳金
//		LateFeeDef lateFeeDef = new LateFeeDef();
//		lateFeeDef.tolerAmt = BigDecimal.valueOf(10);
//		lateFeeDef.lateFeeRadix = BucketRadix.OVER_DUE_PRIN;
//		lateFeeDef.lateFeeRate = BigDecimal.valueOf(0.01);
//		lateFeeDef.lateFeeVal = BigDecimal.valueOf(0);
//		lateFeeDef.maxAmt = BigDecimal.valueOf(1000);
//		lateFeeDef.minAmt = BigDecimal.valueOf(100);
//		p.lateFeeDef = lateFeeDef;
//
//		// 罚金表
//		p.mulctTableCd = mulctTableCd;
//
////		p.stampTaxDef = (StampTaxDef) genServFeeDef(BucketConstants.STAMP_TAX, "印花税", LoanFeeMethod.S, BucketRadix.INIT_PRINCIPAL, BigDecimal.valueOf(0.1), BigDecimal.valueOf(100));
//		StampTaxDef stampTaxDef = new StampTaxDef();
//		stampTaxDef.serviceFeeName = "印花税";
//		stampTaxDef.serviceFeeRadix = BucketRadix.INIT_PRIN;
//		stampTaxDef.serviceFeeRate = BigDecimal.valueOf(0.1);
//		stampTaxDef.serviceFeeVal = BigDecimal.valueOf(100);
//		p.stampTaxDef = stampTaxDef;
//
////		p.valueAddTaxDef = (ValueAddTaxDef) genServFeeDef(BucketConstants.VALUE_ADD_TAX, "增值税", LoanFeeMethod.S, BucketRadix.INIT_PRINCIPAL, BigDecimal.valueOf(0.1), BigDecimal.valueOf(100));
//		ValueAddTaxDef valueAddTaxDef = new ValueAddTaxDef();
//		valueAddTaxDef.serviceFeeName = "增值税";
//		valueAddTaxDef.serviceFeeRadix = BucketRadix.INIT_PRIN;
//		valueAddTaxDef.serviceFeeRate = BigDecimal.valueOf(0.1);
//		valueAddTaxDef.serviceFeeVal = BigDecimal.valueOf(100);
//		p.valueAddTaxDef = valueAddTaxDef;
//
//		p.broadenFeeDef = genChargeFeeDef(ChargeFeeMethod.S, BucketRadix.ZERO, BigDecimal.ZERO, BigDecimal.TEN);
//		p.cycleDayChangeFeeDef = genChargeFeeDef(ChargeFeeMethod.S, BucketRadix.ZERO, BigDecimal.ZERO, BigDecimal.TEN);
//
//		p.extendFeeDef = genChargeFeeDef(ChargeFeeMethod.S, BucketRadix.ZERO, BigDecimal.ZERO, BigDecimal.TEN);
//		p.shortenFeeDef = genChargeFeeDef(ChargeFeeMethod.S, BucketRadix.ZERO, BigDecimal.ZERO, BigDecimal.TEN);
//		p.shrinkFeeDef = genChargeFeeDef(ChargeFeeMethod.S, BucketRadix.ZERO, BigDecimal.ZERO, BigDecimal.TEN);
//		p.advSettleFeeDef = genChargeFeeDef(ChargeFeeMethod.S, BucketRadix.ZERO, BigDecimal.ZERO, BigDecimal.TEN);
//		p.returnFeeDef = genChargeFeeDef(ChargeFeeMethod.S, BucketRadix.ZERO, BigDecimal.ZERO, BigDecimal.TEN);
//
//		GenSQL.printInsertSQL(id, PARAM_ORG, productCd+PRODUCT_CD_SPLIT+productSubCd, p.productSubName, p);
//	}
//
//	private static LoanFeeMethod getLoanFeeMethod(int i) {
//		switch (i%3) {
//		case 1: return LoanFeeMethod.F;
//		case 2: return LoanFeeMethod.T;
//		}
//		return null;
//	}
//
//	private static ServiceFeeDef genServFeeDef(String serviceFeeCd, String description,
//			LoanFeeMethod serviceFeeMethod, BucketRadix serviceFeeRadix, BigDecimal serviceFeeRate, BigDecimal serviceFeeVal) {
//		ServiceFeeDef loanServFeeDef = new ServiceFeeDef();
//		loanServFeeDef.serviceFeeCd = serviceFeeCd;
//		loanServFeeDef.serviceFeeName = description;
//		loanServFeeDef.serviceFeeMethod = serviceFeeMethod;
//		loanServFeeDef.serviceFeeRadix = serviceFeeRadix;
//		loanServFeeDef.serviceFeeRate = serviceFeeRate;
//		loanServFeeDef.serviceFeeVal = serviceFeeVal;
//		return loanServFeeDef;
//	}
//
//	private static ChargeFeeDef genChargeFeeDef(ChargeFeeMethod chargeFeeMethod, BucketRadix chargeFeeRadix, BigDecimal chargeFeeRate, BigDecimal chargeFeeVal) {
//		ChargeFeeDef chargeFeeDef = new ChargeFeeDef();
//		chargeFeeDef.chargeFeeMethod = chargeFeeMethod;
//		chargeFeeDef.chargeFeeRadix = chargeFeeRadix;
//		chargeFeeDef.chargeFeeRate = chargeFeeRate;
//		chargeFeeDef.chargeFeeVal = chargeFeeVal;
//		return chargeFeeDef;
//	}
//
//	private static MulctFeeDef genMulctFeeDef(BigDecimal mulctFeeRate, BigDecimal mulctFeeVal) {
//		MulctFeeDef mulctFeeDef = new MulctFeeDef();
//		mulctFeeDef.mulctFeeRate = mulctFeeRate;
//		mulctFeeDef.mulctFeeVal = mulctFeeVal;
//		return mulctFeeDef;
//	}
//
//	private static void genProductGroupSQL(Integer id, String productGroupCd, String productGroupName, String description, Map<String, String> productMap){
//		ProductGroup pg = new ProductGroup();
//		pg.productGroupCd = productGroupCd;
//		pg.productGroupName = productGroupName;
//		pg.description = description;
//		pg.productMap = productMap;
//
//		GenSQL.printInsertSQL(id, PARAM_ORG, productGroupCd, pg.productGroupName, pg);
//	}
//
//}
