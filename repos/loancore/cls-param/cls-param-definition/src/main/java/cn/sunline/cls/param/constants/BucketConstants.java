package cn.sunline.cls.param.constants;

import java.util.List;
import java.util.Map;

import com.google.common.collect.Lists;

import cn.sunline.common.MapBuilder;

public class BucketConstants {
	//bnp_group bnp_type中INTEREST_DELAY合并到INTEREST，PENALTY_PURPOSE合并到PENALTY中
	
	//bnp_type
	public static final String PRINCIPAL = "PRINCIPAL";//本金
	public static final String INTEREST = "INTEREST";//利息
	public static final String INTEREST_DELAY = "INTEREST_DELAY";//逾期利息,使用利息利率
	public static final String PENALTY = "PENALTY";//罚息
	public static final String PENALTY_PURPOSE = "PENALTY_PURPOSE";//挪用罚息
	public static final String COMPOUND = "COMPOUND";//复利
	public static final String MULCT_FEE = "MULCT_FEE";//罚金
	public static final String LATE_FEE = "LATE_FEE";//滞纳金
	public static final String TXN_FEE = "TXN_FEE";//交易手续费
	public static final String LOAN_SERV_FEE = "LOAN_SERV_FEE";//贷款服务费
	public static final String TERM_SERV_FEE = "TERM_SERV_FEE";//分期服务费
	public static final String GUARANTEE_FEE = "GUARANTEE_FEE";//担保费
	public static final String ADV_SETTLE_FEE = "ADV_SETTLE_FEE";//提前结清手续费
	public static final String AMC_FEE = "AMC_FEE";//资产管理咨询费

	// sub_bnp_type
	public static final String GUARANTEE_FEE_IN = "GUARANTEE_FEE_IN";//担保费切点以内
	public static final String GUARANTEE_FEE_OUT = "GUARANTEE_FEE_OUT";//担保费切点以外

	//bnp
	public static final String CTD_PRINCIPAL = "CTD_PRINCIPAL";
	public static final String PAST_PRINCIPAL = "PAST_PRINCIPAL";
	public static final String CTD_INTEREST = "CTD_INTEREST";
	public static final String CTD_INTEREST_DELAY = "CTD_INTEREST_DELAY";
	public static final String CTD_PENALTY = "CTD_PENALTY";
	public static final String CTD_PENALTY_PURPOSE = "CTD_PENALTY_PURPOSE";
	public static final String CTD_COMPOUND = "CTD_COMPOUND";
	public static final String CTD_MULCT_FEE = "CTD_MULCT_FEE";
	public static final String CTD_LATE_FEE = "CTD_LATE_FEE";
	public static final String CTD_TXN_FEE = "CTD_TXN_FEE";
	public static final String CTD_LOAN_SERV_FEE = "CTD_LOAN_SERV_FEE";
	public static final String CTD_TERM_SERV_FEE = "CTD_TERM_SERV_FEE";
	public static final String CTD_GUARANTEE_FEE = "CTD_GUARANTEE_FEE";
	public static final String CTD_AMC_FEE = "CTD_AMC_FEE";
	//溢缴款
	public static final String DEPOSIT = "DEPOSIT";
	
	// acru_bnp
	// 累计余额成分
	public static final String ACRU_INT = "ACRU_INT";
	public static final String ACRU_INT_DELAY = "ACRU_INT_DELAY";
	public static final String ACRU_PEN = "ACRU_PEN";
	public static final String ACRU_PEN_PURPOSE = "ACRU_PEN_PURPOSE";
	// 撤标逾期追回
	public static final String ACRU_PEN_TAG_REVERT = "ACRU_PEN_TAG_REVERT";
	public static final String ACRU_COMP = "ACRU_COMP";
	
	
	// schedule_bnp
	// 期供余额成分
	public static final String SCHD_PRIN = "SCHD_PRIN";
	public static final String SCHD_INT = "SCHD_INT";
	public static final String SCHD_LOAN_SERV_FEE = "SCHD_LOAN_SERV_FEE";
	public static final String SCHD_TERM_SERV_FEE = "SCHD_TERM_SERV_FEE";
	public static final String SCHD_GUARANTEE_FEE = "SCHD_GUARANTEE_FEE";
	public static final String SCHD_REMAIN_PRIN = "SCHD_REMAIN_PRIN";
	
	// tot_bnp
	public static final String TOT_PRINCIPAL = "TOT_PRINCIPAL";
	public static final String TOT_INTEREST = "TOT_INTEREST";
	public static final String TOT_INTEREST_DELAY = "TOT_INTEREST_DELAY";
	public static final String TOT_PENALTY = "TOT_PENALTY";
	public static final String TOT_PENALTY_PURPOSE = "TOT_PENALTY_PURPOSE";
	public static final String TOT_COMPOUND = "TOT_COMPOUND";
	public static final String TOT_MULCT_FEE = "TOT_MULCT_FEE";
	public static final String TOT_LATE_FEE = "TOT_LATE_FEE";
	
	// transit_bnp
	public static final String TRANSIT_INT = "TRANSIT_INT";
	public static final String TRANSIT_INT_DELAY = "TRANSIT_INT_DELAY";
	public static final String TRANSIT_PEN = "TRANSIT_PEN";
	public static final String TRANSIT_PEN_PURPOSE = "TRANSIT_PEN_PURPOSE";
	public static final String TRANSIT_COMP = "TRANSIT_COMP";
	public static final String TRANSIT_MULCT_FEE = "TRANSIT_MULCT_FEE";
	public static final String TRANSIT_LATE_FEE = "TRANSIT_LATE_FEE";
	
	/**
	 * 还款计划固定余额成分列表
	 */
	public static List<String> schdBnpList = Lists.newArrayList(
		PRINCIPAL,
		INTEREST,
		LOAN_SERV_FEE,
		TERM_SERV_FEE,
		GUARANTEE_FEE,
		AMC_FEE
	);
	
	
	/**
	 * 固定服务费列表
	 */
	public static List<String> servFeeList = Lists.newArrayList(
		LOAN_SERV_FEE,
		TERM_SERV_FEE,
		GUARANTEE_FEE,
		AMC_FEE
	);
	
	/**
	 * 固定余额成分列表
	 */
	public static List<String> bnps = Lists.newArrayList(
		CTD_PRINCIPAL,
		PAST_PRINCIPAL,
		CTD_INTEREST,
		CTD_INTEREST_DELAY,
		CTD_PENALTY,
		CTD_PENALTY_PURPOSE,
		CTD_COMPOUND,
		CTD_MULCT_FEE,
		CTD_LATE_FEE,
		CTD_TXN_FEE,
		CTD_LOAN_SERV_FEE,
		CTD_TERM_SERV_FEE,
		CTD_GUARANTEE_FEE,
		CTD_AMC_FEE
	);
	
	/**
	 * 固定余额成分类型列表
	 */
	public static List<String> bnpTypes = Lists.newArrayList(
		PRINCIPAL,
		INTEREST,
		PENALTY ,
		COMPOUND,
		MULCT_FEE,
		LATE_FEE,
		TXN_FEE,
		LOAN_SERV_FEE,
		TERM_SERV_FEE,
		GUARANTEE_FEE,
		ADV_SETTLE_FEE,
		AMC_FEE
	);
	
	public static Map<String, String> bnpMapping;
	static {
		bnpMapping = new MapBuilder<String, String>()
				.add(CTD_PRINCIPAL, PRINCIPAL)
				.add(PAST_PRINCIPAL, PRINCIPAL)
				.add(CTD_INTEREST, INTEREST)
				.add(CTD_INTEREST_DELAY, INTEREST_DELAY)
				.add(CTD_PENALTY, PENALTY)
				.add(CTD_PENALTY_PURPOSE, PENALTY_PURPOSE)
				.add(CTD_COMPOUND, COMPOUND)
				.add(CTD_MULCT_FEE, MULCT_FEE)
				.add(CTD_LATE_FEE, LATE_FEE)
				.add(CTD_TXN_FEE, TXN_FEE)
				.add(CTD_LOAN_SERV_FEE, LOAN_SERV_FEE)
				.add(CTD_TERM_SERV_FEE, TERM_SERV_FEE)
				.add(CTD_GUARANTEE_FEE, GUARANTEE_FEE)
				.add(CTD_AMC_FEE, AMC_FEE)

				.add(ACRU_INT, INTEREST)
				.add(ACRU_INT_DELAY, INTEREST_DELAY)
				.add(ACRU_PEN, PENALTY)
				.add(ACRU_PEN_PURPOSE, PENALTY_PURPOSE)
				.add(ACRU_COMP, COMPOUND)
				
				.build();
	}
	
	/**
	 * 所有计息bnp
	 */
	public static List<String> acruBnps = Lists.newArrayList(
			ACRU_INT, 
			ACRU_INT_DELAY, 
			ACRU_PEN, 
			ACRU_PEN_PURPOSE, 
			ACRU_COMP
	);
	
	/**
	 * 需要结息的bnp
	 */
	public static List<String> settleBnps = Lists.newArrayList(
			CTD_INTEREST, 
			CTD_INTEREST_DELAY, 
			CTD_PENALTY, 
			CTD_PENALTY_PURPOSE, 
			CTD_COMPOUND
	);
	
	/**
	 * 需要累计发生额的bnp
	 */
	public static List<String> needTotBnps = Lists.newArrayList(
			CTD_INTEREST, 
			CTD_INTEREST_DELAY, 
			CTD_PENALTY, 
			CTD_PENALTY_PURPOSE, 
			CTD_COMPOUND,
			CTD_MULCT_FEE,
			CTD_LATE_FEE,
			CTD_TXN_FEE,
			CTD_GUARANTEE_FEE
	);
	
	/**
	 * 计息、罚金、滞纳金 累计bnp字段对应在途bnp字段
	 * key:acruBnp、value:transitBnp
	 */
	public static Map<String, String> transitMap;
	static {
		transitMap = new MapBuilder<String, String>()
				.add(ACRU_INT, TRANSIT_INT)
				.add(ACRU_INT_DELAY, TRANSIT_INT_DELAY)
				.add(ACRU_PEN, TRANSIT_PEN)
				.add(ACRU_PEN_PURPOSE, TRANSIT_PEN_PURPOSE)
				.add(ACRU_COMP, TRANSIT_COMP)
				.add(CTD_MULCT_FEE, TRANSIT_MULCT_FEE)
				.add(CTD_LATE_FEE, TRANSIT_LATE_FEE)
				.build();
				
	}
	
	/**
	 * 计息、罚金、滞纳金 累计bnp字段对应在途bnp字段
	 */
	public static Map<String, String> bnpNameMap;
	static {
		bnpNameMap = new MapBuilder<String, String>()
				.add(CTD_PRINCIPAL, "当期本金")
				.add(PAST_PRINCIPAL, "已出账单本金")
				.add(CTD_INTEREST, "当期利息")
				.add(CTD_INTEREST_DELAY, "当期逾期利息")
				.add(CTD_PENALTY, "当期罚息")
				.add(CTD_PENALTY_PURPOSE, "当期挪用罚息")
				.add(CTD_COMPOUND, "当期复利")
				.add(CTD_MULCT_FEE, "当期罚金")
				.add(CTD_LATE_FEE, "当期滞纳金")
				.add(CTD_TXN_FEE, "当期交易手续费")
				.add(CTD_LOAN_SERV_FEE, "当期贷款服务费")
				.add(CTD_TERM_SERV_FEE, "当期分期服务费")
				.add(CTD_GUARANTEE_FEE, "当期担保费")
				.add(CTD_AMC_FEE, "当期资产管理咨询费")
				.add(PRINCIPAL, "本金")
				.add(INTEREST, "利息")
				.add(INTEREST_DELAY, "逾期利息")
				.add(PENALTY, "罚息")
				.add(PENALTY_PURPOSE, "挪用罚息")
				.add(COMPOUND, "复利")
				.add(MULCT_FEE, "罚金")
				.add(LATE_FEE, "滞纳金")
				.add(TXN_FEE, "手续费")
				.add(LOAN_SERV_FEE, "贷款服务费")
				.add(TERM_SERV_FEE, "分期服务费")
				.add(GUARANTEE_FEE, "担保费")
				.add(AMC_FEE, "资产管理咨询费")
				.add(DEPOSIT, "溢缴款")
				.add(ADV_SETTLE_FEE, "提前结清手续费")
				.add(GUARANTEE_FEE_IN, "担保费切点内")
				.add(GUARANTEE_FEE_OUT, "担保费切点外")
				.build();
				
	}
	
	/**
	 * 标准bnpType列表（不包含自定义bnp）
	 */
	public static List<String> normalBnps = Lists.newArrayList(
			PRINCIPAL,
			INTEREST,
			INTEREST_DELAY,
			PENALTY,
			PENALTY_PURPOSE,
			COMPOUND,
			MULCT_FEE,
			LATE_FEE,
			TXN_FEE,
			LOAN_SERV_FEE,
			TERM_SERV_FEE,
			GUARANTEE_FEE,
			ADV_SETTLE_FEE,
			AMC_FEE
	);
	
	/**
	 * 允许还款减免的bnpType
	 */
	public static List<String> allowWaiveBnpGroup = Lists.newArrayList(
			PENALTY,
			COMPOUND,
			MULCT_FEE,
			LATE_FEE
	);

	/**
	 * 产品工厂排序用bnp字段
	 */
	public static Map<String, String> productBnpNameMap;
	static {
		productBnpNameMap = new MapBuilder<String, String>()
				.add(PRINCIPAL, "本金")
				.add(INTEREST, "利息")
				.add(INTEREST_DELAY, "逾期利息")
				.add(PENALTY, "罚息")
				.add(PENALTY_PURPOSE, "挪用罚息")
				.add(COMPOUND, "复利")
				.add(MULCT_FEE, "罚金")
				.add(LATE_FEE, "违约金")
				.add(TXN_FEE, "手续费")
				.add(LOAN_SERV_FEE, "贷款服务费")
				.add(TERM_SERV_FEE, "分期服务费")
				.add(GUARANTEE_FEE, "担保费")
				.add(DEPOSIT, "溢缴款")
				.add(ADV_SETTLE_FEE, "提前结清手续费")
				.add(AMC_FEE, "资产管理咨询费")
				.build();
	}

	/**
	 * 产品工厂冲销顺序
	 */
	public static List<String> productBnps = Lists.newArrayList(
			PRINCIPAL,
			INTEREST,
			GUARANTEE_FEE,
			AMC_FEE,
			ADV_SETTLE_FEE,
			LATE_FEE,
			PENALTY
	);
	
	/**
	 * 固定余额成分类型列表(合同查询精简余额成分)
	 */
	public static List<String> bnpShuheTypes = Lists.newArrayList(
		PRINCIPAL,
		INTEREST,
		PENALTY ,
		COMPOUND,
//		MULCT_FEE,
		LATE_FEE,
//		TXN_FEE,
//		LOAN_SERV_FEE,
//		TERM_SERV_FEE,
		GUARANTEE_FEE,
		ADV_SETTLE_FEE,
		AMC_FEE
	);

	/**
	 * 固定余额子成分类型列表(合同查询精简余额成分)
	 */
	public static List<String> subBnpShuheTypes = Lists.newArrayList(
			GUARANTEE_FEE_IN,
			GUARANTEE_FEE_OUT
	);
}
