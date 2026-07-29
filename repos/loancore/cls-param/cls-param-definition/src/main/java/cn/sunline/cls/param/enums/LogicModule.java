package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

import static cn.sunline.cls.param.constants.BucketConstants.*;

/**
 * 入账逻辑模块 被{@link TxnCode}引用
 * 
 * part1-余额成分, 动作
 * part2-方向	借记-D		贷记-C
 * part3-类型	调账-ADJ		减免-WAV		回溯-BACK
 * 
 * @author yuyang
 */
@EnumInfo({ 
	"PRIN_D|本金借记",
	"PRIN_C|本金贷记",
	"PRIN_D_ADJ|本金借调",
	"PRIN_C_ADJ|本金贷调",
	"INT_D|利息借记",
	"INT_C|利息贷记",
	"INT_D_ADJ|利息借调",
	"INT_C_ADJ|利息贷调",
	"INTDELAY_D|逾期利息借记",
	"INTDELAY_C|逾期利息贷记",
	"INTDELAY_D_ADJ|逾期利息借调",
	"INTDELAY_C_ADJ|逾期利息贷调",
	"PEN_D|罚息借记",
	"PEN_C|罚息贷记",
	"PEN_D_ADJ|罚息借调",
	"PEN_C_ADJ|罚息贷调",
	"PEN_C_WAV|罚息减免",
	"PENPURPOSE_D|挪用罚息借记",
	"PENPURPOSE_C|挪用罚息贷记",
	"PENPURPOSE_D_ADJ|挪用罚息借调",
	"PENPURPOSE_C_ADJ|挪用罚息贷调",
	"PENPURPOSE_C_WAV|挪用罚息减免",
	"COMP_D|复利借记",
	"COMP_C|复利贷记",
	"COMP_D_ADJ|复利借调",
	"COMP_C_ADJ|复利贷调",
	"COMP_C_WAV|复利减免",
	"MULCT_D|罚金借记",
	"MULCT_C|罚金贷记",
	"MULCT_D_ADJ|罚金借调",
	"MULCT_C_ADJ|罚金贷调",
	"MULCT_C_WAV|罚金减免",
	"MULCT_C_BACK|罚金回溯",
	"LATEFEE_D|滞纳金借记",
	"LATEFEE_C|滞纳金贷记", 
	"LATEFEE_D_ADJ|滞纳金借调",
	"LATEFEE_C_ADJ|滞纳金贷调",
	"LATEFEE_C_WAV|滞纳金减免",
	"LATEFEE_C_BACK|滞纳金回溯",
	"TXNFEE_D|交易费借记",
	"TXNFEE_C|交易费贷记", 
	"TXNFEE_D_ADJ|交易费借调",
	"TXNFEE_C_ADJ|交易费贷调",
	"LOANFEE_D|贷款服务费借记",
	"LOANFEE_C|贷款服务费贷记",
	"LOANFEE_D_ADJ|贷款服务费借调",
	"LOANFEE_C_ADJ|贷款服务费贷调",
	"TERMFEE_D|分期服务费借记",
	"TERMFEE_C|分期服务费贷记", 
	"TERMFEE_D_ADJ|分期服务费借调",
	"TERMFEE_C_ADJ|分期服务费贷调",
	"PREFEE_D_ADJ|提前结清手续费借调",
	"PREFEE_C_ADJ|提前结清手续费贷调",
	"GUARFEE_D|担保费借记", 
	"GUARFEE_C|担保费贷记",
	"GUARFEE_D_ADJ|担保费借调",
	"GUARFEE_C_ADJ|担保费贷调",
	"SERVFEE_D|自定义服务费借记",
	"SERVFEE_C|自定义服务费贷记",
	"SERVFEE_D_ADJ|自定义服务费借调",
	"SERVFEE_C_ADJ|自定义服务费贷调",
	"REPAY_C|还款",
	"DEPOSIT_D|溢缴款提取",
	"REBATE_PRIN_D_ADJ|返现本金借调",
	"REBATE_PRIN_C_ADJ|返现本金贷调",
	"REBATE_INT_D_ADJ|返现利息借调",
	"REBATE_INT_C_ADJ|返现利息贷调",
	"REBATE_GUARFEE_D_ADJ|返现担保费借调",
	"REBATE_GUARFEE_C_ADJ|返现担保费贷调",
	"REBATE_PREFEE_D_ADJ|返现提前结清手续费借调",
	"REBATE_PREFEE_C_ADJ|返现提前结清手续费贷调",
	"SUB_GUARFEE_IN_D_ADJ|担保费切点内子成分借调",
	"SUB_GUARFEE_IN_C_ADJ|担保费切点内子成分贷调",
	"SUB_GUARFEE_OUT_D_ADJ|担保费切点外子成分借调",
	"SUB_GUARFEE_OUT_C_ADJ|担保费切点外子成分贷调"
})
public enum LogicModule {

	/**
	 * 本金借记
	 */
	PRIN_D(DbCrInd.D, PRINCIPAL),
	/**
	 * 本金贷记
	 */
	PRIN_C(DbCrInd.C, PRINCIPAL),
	/**
	 * 本金借调
	 */
	PRIN_D_ADJ(DbCrInd.D, PRINCIPAL),
	/**
	 * 本金贷调
	 */
	PRIN_C_ADJ(DbCrInd.C, PRINCIPAL),
	
	/**
	 * 利息借记
	 */
	INT_D(DbCrInd.D, INTEREST),
	/**
	 * 利息贷记
	 */
	INT_C(DbCrInd.C, INTEREST),
	/**
	 * 利息借调
	 */
	INT_D_ADJ(DbCrInd.D, INTEREST),
	/**
	 * 利息贷调
	 */
	INT_C_ADJ(DbCrInd.C, INTEREST),

	/**
	 * 逾期利息借记
	 **/
	INTDELAY_D(DbCrInd.D, INTEREST_DELAY),
	/**
	 * 逾期利息贷记
	 **/
	INTDELAY_C(DbCrInd.C, INTEREST_DELAY),
	/**
	 * 逾期利息借调
	 */
	INTDELAY_D_ADJ(DbCrInd.D, INTEREST_DELAY),
	/**
	 * 逾期利息贷调
	 */
	INTDELAY_C_ADJ(DbCrInd.C, INTEREST_DELAY),
	
	/**
	 * 罚息借记
	 **/
	PEN_D(DbCrInd.D, PENALTY),
	/**
	 * 罚息贷记
	 **/
	PEN_C(DbCrInd.C, PENALTY),
	/**
	 * 罚息借调
	 */
	PEN_D_ADJ(DbCrInd.D, PENALTY),
	/**
	 * 罚息贷调
	 */
	PEN_C_ADJ(DbCrInd.C, PENALTY),
	/**
	 * 罚息减免
	 **/
	PEN_C_WAV(DbCrInd.C, PENALTY),
	
	/**
	 * 挪用罚息借记
	 **/
	PENPURPOSE_D(DbCrInd.D, PENALTY_PURPOSE),
	/**
	 * 挪用罚息贷记
	 **/
	PENPURPOSE_C(DbCrInd.C, PENALTY_PURPOSE),
	/**
	 * 挪用罚息借调
	 */
	PENPURPOSE_D_ADJ(DbCrInd.D, PENALTY_PURPOSE),
	/**
	 * 挪用罚息贷调
	 */
	PENPURPOSE_C_ADJ(DbCrInd.C, PENALTY_PURPOSE),
	/**
	 * 挪用罚息减免
	 **/
	PENPURPOSE_C_WAV(DbCrInd.C, PENALTY_PURPOSE),
	
	/**
	 * 复利借记
	 **/
	COMP_D(DbCrInd.D, COMPOUND),
	/**
	 * 复利贷记
	 **/
	COMP_C(DbCrInd.C, COMPOUND),
	/**
	 * 复利借调
	 */
	COMP_D_ADJ(DbCrInd.D, COMPOUND),
	/**
	 * 复利贷调
	 */
	COMP_C_ADJ(DbCrInd.C, COMPOUND),
	/**
	 * 复利减免
	 */
	COMP_C_WAV(DbCrInd.C, COMPOUND),
	
	/**
	 * 罚金借记
	 **/
	MULCT_D(DbCrInd.D, MULCT_FEE),
	/**
	 * 罚金贷记
	 **/
	MULCT_C(DbCrInd.C, MULCT_FEE),
	/**
	 * 罚金借调
	 */
	MULCT_D_ADJ(DbCrInd.D, MULCT_FEE),
	/**
	 * 罚金贷调
	 */
	MULCT_C_ADJ(DbCrInd.C, MULCT_FEE),
	/**
	 * 罚金减免
	 **/
	MULCT_C_WAV(DbCrInd.C, MULCT_FEE),
	/**
	 * 罚金回溯
	 */
	MULCT_C_BACK(DbCrInd.C, MULCT_FEE),
	
	/**
	 * 滞纳金借记
	 **/
	LATEFEE_D(DbCrInd.D, LATE_FEE),
	/**
	 * 滞纳金贷记
	 **/
	LATEFEE_C(DbCrInd.C, LATE_FEE),
	/**
	 * 滞纳金借调
	 */
	LATEFEE_D_ADJ(DbCrInd.D, LATE_FEE),
	/**
	 * 滞纳金贷调
	 */
	LATEFEE_C_ADJ(DbCrInd.C, LATE_FEE),
	/**
	 * 滞纳金减免
	 **/
	LATEFEE_C_WAV(DbCrInd.C, LATE_FEE),
	/**
	 * 滞纳金回溯
	 **/
	LATEFEE_C_BACK(DbCrInd.C, LATE_FEE),
	
	/**
	 * 交易费借记
	 **/
	TXNFEE_D(DbCrInd.D, TXN_FEE),
	/**
	 * 交易费贷记
	 **/
	TXNFEE_C(DbCrInd.C, TXN_FEE),
	/**
	 * 交易费借调
	 **/
	TXNFEE_D_ADJ(DbCrInd.D, TXN_FEE),
	/**
	 * 交易费贷调
	 **/
	TXNFEE_C_ADJ(DbCrInd.C, TXN_FEE),

	/**
	 * 贷款服务费借记
	 **/
	LOANFEE_D(DbCrInd.D, LOAN_SERV_FEE),
	/**
	 * 贷款服务费贷记
	 **/
	LOANFEE_C(DbCrInd.C, LOAN_SERV_FEE),
	/**
	 * 贷款服务费借调
	 */
	LOANFEE_D_ADJ(DbCrInd.D, LOAN_SERV_FEE),
	/**
	 * 贷款服务费贷调
	 */
	LOANFEE_C_ADJ(DbCrInd.C, LOAN_SERV_FEE),
	
	/**
	 * 分期服务费借记
	 **/
	TERMFEE_D(DbCrInd.D, TERM_SERV_FEE),
	/**
	 * 分期服务费贷记
	 **/
	TERMFEE_C(DbCrInd.C, TERM_SERV_FEE),
	/**
	 * 分期服务费借调
	 */
	TERMFEE_D_ADJ(DbCrInd.D, TERM_SERV_FEE),
	/**
	 * 分期服务费贷调
	 */
	TERMFEE_C_ADJ(DbCrInd.C, TERM_SERV_FEE),
	/**
	 * 提前结清手续费借调
	 */
	ADVSETTLEFEE_D_ADJ(DbCrInd.D, ADV_SETTLE_FEE),
	/**
	 * 提前结清手续费贷调
	 */
	ADVSETTLEFEE_C_ADJ(DbCrInd.C, ADV_SETTLE_FEE),
	
	/**
	 * 担保费借记
	 **/
	GUARFEE_D(DbCrInd.D, GUARANTEE_FEE),
	/**
	 * 担保费贷记
	 **/
	GUARFEE_C(DbCrInd.C, GUARANTEE_FEE),
	/**
	 * 担保费借调
	 */
	GUARFEE_D_ADJ(DbCrInd.D, GUARANTEE_FEE),
	/**
	 * 担保费贷调
	 */
	GUARFEE_C_ADJ(DbCrInd.C, GUARANTEE_FEE),
	
	/**
	 * 自定义服务费借记
	 **/
	SERVFEE_D(DbCrInd.D, ""),
	/**
	 * 自定义服务费贷记
	 **/
	SERVFEE_C(DbCrInd.C, ""),
	/**
	 * 自定义服务费借调
	 */
	SERVFEE_D_ADJ(DbCrInd.D, ""),
	/**
	 * 自定义服务费贷调
	 */
	SERVFEE_C_ADJ(DbCrInd.C, ""),
	
	/**
	 * 还款（
	 **/
	REPAY_C(DbCrInd.C, ""),

	/**
	 * 溢缴款提取
	 */
	DEPOSIT_D(DbCrInd.D, DEPOSIT),

	/**
	 * 返现本金借调
	 */
	REBATE_PRIN_D_ADJ(DbCrInd.D, PRINCIPAL),
	/**
	 * 返现本金贷调
	 */
	REBATE_PRIN_C_ADJ(DbCrInd.C, PRINCIPAL),
	/**
	 * 返现利息借调
	 */
	REBATE_INT_D_ADJ(DbCrInd.D, INTEREST),
	/**
	 * 返现利息贷调
	 */
	REBATE_INT_C_ADJ(DbCrInd.C, INTEREST),
	/**
	 * 返现担保费借调
	 */
	REBATE_GUARFEE_D_ADJ(DbCrInd.D, GUARANTEE_FEE),
	/**
	 * 返现担保费贷调
	 */
	REBATE_GUARFEE_C_ADJ(DbCrInd.C, GUARANTEE_FEE),
	/**
	 * 返现提前结清手续费借调
	 */
	REBATE_PREFEE_D_ADJ(DbCrInd.D, ADV_SETTLE_FEE),
	/**
	 * 返现提前结清手续费贷调
	 */
	REBATE_PREFEE_C_ADJ(DbCrInd.C, ADV_SETTLE_FEE),
	/**
	 * 担保费切点内子成分借调
	 */
	SUB_GUARFEE_IN_D_ADJ(DbCrInd.D, GUARANTEE_FEE),
	/**
	 * 担保费切点内子成分贷调
	 */
	SUB_GUARFEE_IN_C_ADJ(DbCrInd.C, GUARANTEE_FEE),
	/**
	 * 担保费切点外子成分借调
	 */
	SUB_GUARFEE_OUT_D_ADJ(DbCrInd.D, GUARANTEE_FEE),
	/**
	 * 担保费切点外子成分贷调
	 */
	SUB_GUARFEE_OUT_C_ADJ(DbCrInd.C, GUARANTEE_FEE),
	/**
	 * 资产管理咨询费借调
	 */
	AMC_FEE_D_ADJ(DbCrInd.D, AMC_FEE),
	/**
	 * 资产管理咨询费贷调
	 */
	AMC_FEE_C_ADJ(DbCrInd.C, AMC_FEE),
	/**
	 * 返现资产管理咨询费借调
	 */
	REBATE_AMC_FEE_D_ADJ(DbCrInd.D, AMC_FEE),
	/**
	 * 返现资产管理咨询费贷调
	 */
	REBATE_AMC_FEE_C_ADJ(DbCrInd.C, AMC_FEE),
	/**
	 * 资产管理咨询费借记
	 **/
	AMC_FEE_D(DbCrInd.D, AMC_FEE),
	/**
	 * 资产管理咨询费贷记
	 **/
	AMC_FEE_C(DbCrInd.C, AMC_FEE),
	;

	private DbCrInd dbCrInd;
	private String bucketType;

	public DbCrInd getDbCrInd() {
		return dbCrInd;
	}

	public String getBucketType() {
		return bucketType;
	}

	private LogicModule(DbCrInd dbCrInd, String bucketType) {
		this.dbCrInd = dbCrInd;
		this.bucketType = bucketType;
	}
}

