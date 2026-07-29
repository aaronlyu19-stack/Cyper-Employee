package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 交易码
 * <p>
 * part1-分类	外部-T		内部-G		撤销-V
 * part2-编码表
 * 本金		100
 * 利息		200
 * 罚金		300
 * 交易费	400
 * 服务费	500
 * 优惠券	600
 * 还款		800
 * 会计		900
 *
 * @author yuyang
 */
@EnumInfo({
		"T101|借款入账",
		"T102|退款入账",
		"G104|本金转入",
		"G105|终止本金转入",
		"G201|利息入账",
		"G205|本金借调",
		"G206|本金贷调",
		"G207|利息借调",
		"G208|利息贷调",
		"G211|逾期利息入账",
		"G217|逾期利息借调",
		"G218|逾期利息贷调",
		"G221|罚息入账",
		"G227|罚息借调",
		"G228|罚息贷调",
		"G229|罚息减免",
		"G231|挪用罚息入账",
		"G237|挪用罚息借调",
		"G238|挪用罚息贷调",
		"G239|挪用罚息减免",
		"G241|复利入账",
		"G247|复利借调",
		"G248|复利贷调",
		"G249|复利减免",
		"G301|罚金入账",
		"G302|罚金回溯",
		"G307|罚金借调",
		"G308|罚金贷调",
		"G309|罚金减免",
		"G311|滞纳金入账",
		"G312|滞纳金回溯",
		"G317|滞纳金借调",
		"G318|滞纳金贷调",
		"G319|滞纳金减免",
		"T402|提款手续费入账",
		"T411|延付费入账",
		"T412|还款日变更费入账",
		"T413|展期费入账",
		"T414|缩期费入账",
		"T415|降额费入账",
		"T416|提前结清费入账",
		"T417|退货费入账",
		"T418|代偿手续费入账",
		"G419|提前还款手续费入账",
		"T422|还款日变更费贷记",
		"T423|展期费贷记",
		"T424|缩期费贷记",
		"T425|降额费贷记",
		"G497|手续费借调",
		"G498|手续费贷调",
		"G511|自定义费入账",
		"G512|自定义费退还",
		"G517|自定义费借调",
		"G518|自定义费贷调",
		"G521|贷款服务费入账",
		"G522|贷款服务费退还",
		"G527|贷款服务费借调",
		"G528|贷款服务费贷调",
		"G531|分期服务费入账",
		"G532|分期服务费退还",
		"G537|分期服务费借调",
		"G538|分期服务费贷调",
		"G539|提前结清手续费借调",
		"G540|提前结清手续费贷调",
		"G541|担保费入账",
		"G542|担保费退还",
		"G547|担保费借调",
		"G548|担保费贷调",
		"G601|优惠券入账",
		"T801|约定批扣",
		"T802|逾期扣款",
		"T803|主动还款(剩余金额入溢缴款)",
		"T804|主动还款(剩余金额还当期)",
		"T805|主动还款(剩余金额还未来期)",
		"T806|离线还款(剩余金额入溢缴款)",
		"T807|离线还款(剩余金额还当期)",
		"T808|离线还款(剩余金额还未来期)",
		"T811|缩期扣款",
		"T812|降额扣款",
		"T813|结清扣款",
		"T814|离线结清",
		"T821|全额代偿扣款",
		"T822|按期代偿扣款",
		"G891|核销",
		"G900|溢缴款分配",
		"G901|溢缴款归集转出",
		"G902|溢缴款归集转入",
		"G903|形态转出",
		"G904|形态转入",
		"G905|呆账核销",
		"G906|溢缴款提取",
		"G911|趸交服务费",
		"G912|趸交贷款服务费",
		"G913|趸交分期服务费",
		"G914|趸交担保费",
		"G915|印花税",
		"G916|增值税",
		"G921|代收渠道费",
		"G931|利息累计",
		"G932|利息冲正",
		"G933|延迟利息累计",
		"G934|延迟利息冲正",
		"G935|罚息累计",
		"G936|罚息冲正",
		"G937|挪用罚息累计",
		"G938|挪用罚息冲正",
		"G939|复利累计",
		"G940|复利冲正",
		"G981|计提减值准备金",
		"G991|计提",
		"G992|计提冲正",
		"G993|解缴",
		"G941|积分转入",
		"G942|积分转出",
		"V549|返现本金借调撤销",
		"V554|返现担保费贷调撤销",
		"V553|返现担保费借调撤销",
		"V552|返现利息贷调撤销",
		"V551|返现利息借调撤销",
		"V550|返现本金贷调撤销",
		"V555|返现提前结清手续费借调撤销",
		"V556|返现提前结清手续费贷调撤销",
		"G550|返现本金贷调",
		"G552|返现利息贷调",
		"G551|返现利息借调",
		"G554|返现担保费贷调",
		"G553|返现担保费借调",
		"G549|返现本金借调",
		"G555|返现提前结清手续费借调",
		"V557|担保费-切点内子成分借调撤销",
		"V558|担保费-切点内子成分贷调撤销",
		"V559|担保费-切点外子成分借调撤销",
		"V560|担保费-切点外子成分贷调撤销",
		"G557|担保费-切点内子成分借调",
		"G558|担保费-切点内子成分贷调",
		"G559|担保费-切点外子成分借调",
		"G560|担保费-切点外子成分贷调",
		"G561|资产管理费借调",
		"G562|资产管理费贷调",
		"G563|返现资产管理费借调",
		"G564|返现资产管理费贷调",
		"G565|资产管理咨询费入账",
		"G566|资产管理咨询费退还",
		"V561|资产管理咨询费借调撤销",
		"V562|资产管理咨询费贷调撤销",
		"V563|返现资产管理咨询费借调撤销",
		"V564|返现资产管理咨询费贷调撤销",
		"V565|资产管理咨询费入账撤销",
		"V566|资产管理咨询费退还撤销",
})
public enum TxnCode {
	/**
	 * 借款入账撤销
	 */
	V101("借款入账撤销", "借款撤销", TxnGroup.LENDING, DbCrInd.C, LogicModule.PRIN_C, true, null),
	/**
	 * 退款入账撤销
	 */
	V102("退款入账撤销", "退款撤销", TxnGroup.REPAY, DbCrInd.D, null, true, null),
	/**
	 * 本金转入撤销
	 */
	V104("本金转入撤销", "第{0}期本金撤销", TxnGroup.MEMO, DbCrInd.C, null, true, null),
	/**
	 * 终止本金转入撤销
	 */
	V105("终止本金转入撤销", "终止本金撤销", TxnGroup.MEMO, DbCrInd.C, null, true, null),
	/**
	 * 利息入账撤销
	 */
	V201("利息入账撤销", "第{0}期利息撤销", TxnGroup.INT, DbCrInd.C, LogicModule.INT_C, true, null),
	/**
	 * 本金借调撤销
	 */
	V205("本金借调撤销", "第{0}期本金借调撤销", TxnGroup.ADJ, DbCrInd.C, LogicModule.PRIN_C_ADJ, true, null),
	/**
	 * 本金贷调撤销
	 */
	V206("本金贷调撤销", "第{0}期本金贷调撤销", TxnGroup.ADJ, DbCrInd.D, LogicModule.PRIN_D_ADJ, true, null),
	/**
	 * 利息借调撤销
	 */
	V207("利息借调撤销", "第{0}期利息借调撤销", TxnGroup.ADJ, DbCrInd.C, LogicModule.INT_C_ADJ, true, null),
	/**
	 * 利息贷调撤销
	 */
	V208("利息贷调撤销", "第{0}期利息贷调撤销", TxnGroup.ADJ, DbCrInd.D, LogicModule.INT_D_ADJ, true, null),
	/**
	 * 逾期利息入账撤销
	 */
	V211("逾期利息入账撤销", "第{0}期利息撤销", TxnGroup.INT, DbCrInd.C, LogicModule.INTDELAY_C, true, null),
	/**
	 * 逾期利息借调撤销
	 */
	V217("逾期利息借调撤销", "第{0}期利息借调撤销", TxnGroup.ADJ, DbCrInd.C, LogicModule.INTDELAY_C_ADJ, true, null),
	/**
	 * 逾期利息贷调撤销
	 */
	V218("逾期利息贷调撤销", "第{0}期利息贷调撤销", TxnGroup.ADJ, DbCrInd.D, LogicModule.INTDELAY_D_ADJ, true, null),
	/**
	 * 罚息入账撤销
	 */
	V221("罚息入账撤销", "第{0}期罚息撤销", TxnGroup.PEN, DbCrInd.C, LogicModule.PEN_C, true, null),
	/**
	 * 罚息借调撤销
	 */
	V227("罚息借调撤销", "第{0}期罚息借调撤销", TxnGroup.ADJ, DbCrInd.C, LogicModule.PEN_C_ADJ, true, null),
	/**
	 * 罚息贷调撤销
	 */
	V228("罚息贷调撤销", "第{0}期罚息贷调撤销", TxnGroup.ADJ, DbCrInd.D, LogicModule.PEN_D_ADJ, true, null),
	/**
	 * 罚息减免撤销
	 */
	V229("罚息减免撤销", "罚息减免撤销", TxnGroup.WAV, DbCrInd.D, LogicModule.PEN_D_ADJ, true, null),
	/**
	 * 挪用罚息入账撤销
	 */
	V231("挪用罚息入账撤销", "第{0}期罚息撤销", TxnGroup.PEN, DbCrInd.C, LogicModule.PENPURPOSE_C, true, null),
	/**
	 * 挪用罚息借调撤销
	 */
	V237("挪用罚息借调撤销", "第{0}期罚息借调撤销", TxnGroup.ADJ, DbCrInd.C, LogicModule.PENPURPOSE_C_ADJ, true, null),
	/**
	 * 挪用罚息贷调撤销
	 */
	V238("挪用罚息贷调撤销", "第{0}期罚息贷调撤销", TxnGroup.ADJ, DbCrInd.D, LogicModule.PENPURPOSE_D_ADJ, true, null),
	/**
	 * 挪用罚息减免撤销
	 */
	V239("挪用罚息减免撤销", "罚息减免撤销", TxnGroup.WAV, DbCrInd.D, LogicModule.PENPURPOSE_D_ADJ, true, null),
	/**
	 * 复利入账撤销
	 */
	V241("复利入账撤销", "第{0}期复利撤销", TxnGroup.COMP, DbCrInd.C, LogicModule.COMP_C, true, null),
	/**
	 * 复利借调撤销
	 */
	V247("复利借调撤销", "第{0}期复利借调撤销", TxnGroup.ADJ, DbCrInd.C, LogicModule.COMP_C_ADJ, true, null),
	/**
	 * 复利贷调撤销
	 */
	V248("复利贷调撤销", "第{0}期复利贷调撤销", TxnGroup.ADJ, DbCrInd.D, LogicModule.COMP_D_ADJ, true, null),
	/**
	 * 复利减免撤销
	 */
	V249("复利减免撤销", "复利减免撤销", TxnGroup.WAV, DbCrInd.D, LogicModule.COMP_D_ADJ, true, null),
	/**
	 * 罚金入账撤销
	 */
	V301("罚金入账撤销", "罚金撤销", TxnGroup.MULCT_FEE, DbCrInd.C, LogicModule.MULCT_C, true, null),
	/**
	 * 罚金回溯撤销
	 */
	V302("罚金回溯撤销", "罚金回溯撤销", TxnGroup.MULCT_FEE, DbCrInd.D, LogicModule.MULCT_D_ADJ, true, null),
	/**
	 * 罚金借调撤销
	 */
	V307("罚金借调撤销", "罚金借调撤销", TxnGroup.ADJ, DbCrInd.C, LogicModule.MULCT_C_ADJ, true, null),
	/**
	 * 罚金贷调撤销
	 */
	V308("罚金贷调撤销", "罚金贷调撤销", TxnGroup.ADJ, DbCrInd.D, LogicModule.MULCT_D_ADJ, true, null),
	/**
	 * 罚金减免撤销
	 */
	V309("罚金减免撤销", "罚金减免撤销", TxnGroup.WAV, DbCrInd.D, LogicModule.MULCT_D_ADJ, true, null),
	/**
	 * 滞纳金入账撤销
	 */
	V311("滞纳金入账撤销", "第{0}期滞纳金入账撤销", TxnGroup.LATE_FEE, DbCrInd.C, LogicModule.LATEFEE_C, true, null),
	/**
	 * 滞纳金回溯撤销
	 */
	V312("滞纳金回溯撤销", "滞纳金回溯撤销", TxnGroup.LATE_FEE, DbCrInd.D, LogicModule.LATEFEE_D_ADJ, true, null),
	/**
	 * 滞纳金借调撤销
	 */
	V317("滞纳金借调撤销", "第{0}期滞纳金借调撤销", TxnGroup.ADJ, DbCrInd.C, LogicModule.LATEFEE_C_ADJ, true, null),
	/**
	 * 滞纳金贷调撤销
	 */
	V318("滞纳金贷调撤销", "第{0}期滞纳金贷调撤销", TxnGroup.ADJ, DbCrInd.D, LogicModule.LATEFEE_D_ADJ, true, null),
	/**
	 * 滞纳金减免撤销
	 */
	V319("滞纳金减免撤销", "滞纳金减免撤销", TxnGroup.WAV, DbCrInd.D, LogicModule.LATEFEE_D_ADJ, true, null),
	/**
	 * 提款手续费入账撤销
	 */
	V402("提款手续费入账撤销", "提款手续费撤销", TxnGroup.CHARGE_FEE, DbCrInd.C, LogicModule.TXNFEE_C, true, null),
	/**
	 * 延付费入账撤销
	 */
	V411("延付费入账撤销", "延付手续费撤销", TxnGroup.CHARGE_FEE, DbCrInd.C, LogicModule.TXNFEE_C, true, null),
	/**
	 * 还款日变更费入账撤销
	 */
	V412("还款日变更费入账撤销", "还款日变更费撤销", TxnGroup.CHARGE_FEE, DbCrInd.C, LogicModule.TXNFEE_C, true, null),
	/**
	 * 展期费入账撤销
	 */
	V413("展期费入账撤销", "展期手续费撤销", TxnGroup.CHARGE_FEE, DbCrInd.C, LogicModule.TXNFEE_C, true, null),
	/**
	 * 缩期费入账撤销
	 */
	V414("缩期费入账撤销", "缩期手续费撤销", TxnGroup.CHARGE_FEE, DbCrInd.C, LogicModule.TXNFEE_C, true, null),
	/**
	 * 降额费入账撤销
	 */
	V415("降额费入账撤销", "降额手续费撤销", TxnGroup.CHARGE_FEE, DbCrInd.C, LogicModule.TXNFEE_C, true, null),
	/**
	 * 提前结清费入账撤销
	 */
	V416("提前结清费入账撤销", "提前结清手续费撤销", TxnGroup.CHARGE_FEE, DbCrInd.C, LogicModule.TXNFEE_C, true, null),
	/**
	 * 退货费入账撤销
	 */
	V417("退货费入账撤销", "退货手续费撤销", TxnGroup.CHARGE_FEE, DbCrInd.C, null, true, null),
	/**
	 * 代偿手续费入账撤销
	 */
	V418("代偿手续费入账撤销", "提前结清手续费撤销", TxnGroup.CHARGE_FEE, DbCrInd.C, LogicModule.TXNFEE_C, true, null),
	/**
	 * 提前还款手续费入账撤销
	 */
	V419("提前还款手续费入账撤销", "提前还款手续费撤销", TxnGroup.CHARGE_FEE, DbCrInd.C, null, false, null),
	/**
	 * 还款日变更费贷记撤销
	 */
	V422("还款日变更费贷记撤销", "还款日变更费贷记撤销", TxnGroup.CHARGE_FEE, DbCrInd.D, LogicModule.TXNFEE_C, true, null),
	/**
	 * 展期费贷记撤销
	 */
	V423("展期费贷记撤销", "展期手续费贷记撤销", TxnGroup.CHARGE_FEE, DbCrInd.D, LogicModule.TXNFEE_C, true, null),
	/**
	 * 缩期费贷记撤销
	 */
	V424("缩期费贷记撤销", "缩期手续费贷记撤销", TxnGroup.CHARGE_FEE, DbCrInd.D, LogicModule.TXNFEE_C, true, null),
	/**
	 * 降额费贷记撤销
	 */
	V425("降额费贷记撤销", "降额手续费贷记撤销", TxnGroup.CHARGE_FEE, DbCrInd.D, LogicModule.TXNFEE_C, true, null),
	/**
	 * 手续费借调撤销
	 */
	V497("手续费借调撤销", "手续费借调撤销", TxnGroup.ADJ, DbCrInd.D, LogicModule.TXNFEE_C_ADJ, true, null),
	/**
	 * 手续费贷调撤销
	 */
	V498("手续费贷调撤销", "手续费贷调撤销", TxnGroup.ADJ, DbCrInd.D, LogicModule.TXNFEE_D_ADJ, true, null),
	/**
	 * 自定义费入账撤销
	 */
	V511("自定义费入账撤销", "第{0}期{1}撤销", TxnGroup.SERV_FEE, DbCrInd.C, LogicModule.SERVFEE_C, true, null),
	/**
	 * 自定义费退还撤销
	 */
	V512("自定义费退还撤销", "{1}退还撤销", TxnGroup.SERV_FEE, DbCrInd.D, LogicModule.SERVFEE_C, true, null),
	/**
	 * 自定义费借调撤销
	 */
	V517("自定义费借调撤销", "第{0}期{1}借调撤销", TxnGroup.ADJ, DbCrInd.C, LogicModule.SERVFEE_C_ADJ, true, null),
	/**
	 * 自定义费贷调撤销
	 */
	V518("自定义费贷调撤销", "第{0}期{1}贷调撤销", TxnGroup.ADJ, DbCrInd.D, LogicModule.SERVFEE_D_ADJ, true, null),
	/**
	 * 贷款服务费入账撤销
	 */
	V521("贷款服务费入账撤销", "第{0}期贷款服务费撤销", TxnGroup.SERV_FEE, DbCrInd.C, LogicModule.LOANFEE_C, true, null),
	/**
	 * 贷款服务费退还撤销
	 */
	V522("贷款服务费退还撤销", "贷款服务费退还撤销", TxnGroup.SERV_FEE, DbCrInd.D, LogicModule.LOANFEE_C, true, null),
	/**
	 * 贷款服务费借调撤销
	 */
	V527("贷款服务费借调撤销", "第{0}期贷款服务费借调撤销", TxnGroup.ADJ, DbCrInd.C, LogicModule.LOANFEE_C_ADJ, true, null),
	/**
	 * 贷款服务费贷调撤销
	 */
	V528("贷款服务费贷调撤销", "第{0}期贷款服务费贷调撤销", TxnGroup.ADJ, DbCrInd.D, LogicModule.LOANFEE_D_ADJ, true, null),
	/**
	 * 分期服务费入账撤销
	 */
	V531("分期服务费入账撤销", "第{0}期分期服务费撤销", TxnGroup.SERV_FEE, DbCrInd.C, LogicModule.TERMFEE_C, true, null),
	/**
	 * 分期服务费退还撤销
	 */
	V532("分期服务费退还撤销", "分期服务费退还撤销", TxnGroup.SERV_FEE, DbCrInd.D, LogicModule.TERMFEE_C, true, null),
	/**
	 * 分期服务费借调撤销
	 */
	V537("分期服务费借调撤销", "第{0}期分期服务费借调撤销", TxnGroup.ADJ, DbCrInd.C, LogicModule.TERMFEE_C_ADJ, true, null),
	/**
	 * 分期服务费贷调撤销
	 */
	V538("分期服务费贷调撤销", "第{0}期分期服务费贷调撤销", TxnGroup.ADJ, DbCrInd.D, LogicModule.TERMFEE_D_ADJ, true, null),
	/**
	 * 提前结清手续费借调撤销
	 */
	V539("提前结清手续费借调撤销", "第{0}期提前结清手续费借调撤销", TxnGroup.ADJ, DbCrInd.C, LogicModule.ADVSETTLEFEE_C_ADJ, true, null),
	/**
	 * 提前结清手续费贷调撤销
	 */
	V540("提前结清手续费贷调撤销", "第{0}期提前结清手续费贷调撤销", TxnGroup.ADJ, DbCrInd.D, LogicModule.ADVSETTLEFEE_D_ADJ, true, null),
	/**
	 * 担保费入账撤销
	 */
	V541("担保费入账撤销", "第{0}期担保费撤销", TxnGroup.SERV_FEE, DbCrInd.C, LogicModule.GUARFEE_C, true, null),
	/**
	 * 担保费退还撤销
	 */
	V542("担保费退还撤销", "担保费退还撤销", TxnGroup.SERV_FEE, DbCrInd.D, LogicModule.GUARFEE_C, true, null),
	/**
	 * 担保费借调撤销
	 */
	V547("担保费借调撤销", "第{0}期担保费借调撤销", TxnGroup.ADJ, DbCrInd.C, LogicModule.GUARFEE_C_ADJ, true, null),
	/**
	 * 担保费贷调撤销
	 */
	V548("担保费贷调撤销", "第{0}期担保费贷调撤销", TxnGroup.ADJ, DbCrInd.D, LogicModule.GUARFEE_D_ADJ, true, null),
	/**
	 * 返现本金借调撤销
	 */
	V549("返现本金借调撤销", "第{0}期返现本金借调撤销", TxnGroup.ADJ, DbCrInd.D, LogicModule.REBATE_PRIN_D_ADJ, true, null),
	/**
	 * 返现本金贷调撤销
	 */
	V550("返现本金贷调撤销", "第{0}期返现本金贷调撤销", TxnGroup.ADJ, DbCrInd.C, LogicModule.REBATE_PRIN_C_ADJ, true, null),
	/**
	 * 返现利息借调撤销
	 */
	V551("返现利息借调撤销", "第{0}期返现利息借调撤销", TxnGroup.ADJ, DbCrInd.D, LogicModule.REBATE_INT_D_ADJ, true, null),
	/**
	 * 返现利息贷调撤销
	 */
	V552("返现利息贷调撤销", "第{0}期返现利息贷调撤销", TxnGroup.ADJ, DbCrInd.C, LogicModule.REBATE_INT_C_ADJ, true, null),
	/**
	 * 返现担保费借调撤销
	 */
	V553("返现担保费借调撤销", "第{0}期返现担保费借调撤销", TxnGroup.ADJ, DbCrInd.D, LogicModule.REBATE_GUARFEE_D_ADJ, true, null),
	/**
	 * 返现担保费贷调撤销
	 */
	V554("返现担保费贷调撤销", "第{0}期返现担保费贷调撤销", TxnGroup.ADJ, DbCrInd.C, LogicModule.REBATE_GUARFEE_C_ADJ, true, null),
	/**
	 * 返现提前结清手续费借调撤销
	 */
	V555("返现提前结清手续费借调撤销", "第{0}期返现提前结清手续费借调撤销", TxnGroup.ADJ, DbCrInd.D, LogicModule.REBATE_PREFEE_D_ADJ, true, null),
	/**
	 * 返现提前结清手续费贷调撤销
	 */
	V556("返现提前结清手续费贷调撤销", "第{0}期返现提前结清手续费贷调撤销", TxnGroup.ADJ, DbCrInd.C, LogicModule.REBATE_PREFEE_C_ADJ, true, null),
	/**
	 * 担保费-切点内子成分借调撤销
	 */
	V557("担保费-切点内子成分借调撤销", "第{0}期担保费-切点内子成分借调撤销", TxnGroup.ADJ, DbCrInd.D, LogicModule.SUB_GUARFEE_IN_D_ADJ, true, null),
	/**
	 * 担保费-切点内子成分贷调撤销
	 */
	V558("担保费-切点内子成分贷调撤销", "第{0}期担保费-切点内子成分贷调撤销", TxnGroup.ADJ, DbCrInd.C, LogicModule.SUB_GUARFEE_IN_C_ADJ, true, null),
	/**
	 * 担保费-切点外子成分借调撤销
	 */
	V559("担保费-切点外子成分借调撤销", "第{0}期担保费-切点外子成分借调撤销", TxnGroup.ADJ, DbCrInd.D, LogicModule.SUB_GUARFEE_OUT_D_ADJ, true, null),
	/**
	 * 担保费-切点外子成分贷调撤销
	 */
	V560("担保费-切点外子成分贷调撤销", "第{0}期担保费-切点外子成分贷调撤销", TxnGroup.ADJ, DbCrInd.C, LogicModule.SUB_GUARFEE_OUT_C_ADJ, true, null),
	/**
	 * 资产管理咨询费借调撤销
	 */
	V561("资产管理咨询费借调撤销", "第{0}期资产管理咨询费借调撤销", TxnGroup.ADJ, DbCrInd.D, LogicModule.AMC_FEE_D_ADJ, true, null),
	/**
	 * 资产管理咨询费贷调撤销
	 */
	V562("资产管理咨询费贷调撤销", "第{0}期资产管理咨询费贷调撤销", TxnGroup.ADJ, DbCrInd.C, LogicModule.AMC_FEE_C_ADJ, true, null),
	/**
	 * 返现资产管理咨询费借调撤销
	 */
	V563("返现资产管理咨询费借调撤销", "第{0}期返现资产管理咨询费借调撤销", TxnGroup.ADJ, DbCrInd.D, LogicModule.REBATE_AMC_FEE_D_ADJ, true, null),
	/**
	 * 返现资产管理咨询费贷调撤销
	 */
	V564("返现资产管理咨询费贷调撤销", "第{0}期返现资产管理咨询费贷调撤销", TxnGroup.ADJ, DbCrInd.C, LogicModule.REBATE_AMC_FEE_C_ADJ, true, null),

	/**
	 * 资产管理咨询费入账撤销
	 */
	V565("资产管理咨询费入账撤销", "第{0}期资产管理咨询费入账撤销", TxnGroup.AMC_FEE, DbCrInd.C, LogicModule.AMC_FEE_C, true, null),
	/**
	 * 资产管理咨询费退还撤销
	 */
	V566("资产管理咨询费退还撤销", "第{0}期资产管理咨询费退还撤销", TxnGroup.AMC_FEE, DbCrInd.D, LogicModule.AMC_FEE_C, true, null),
	/**
	 * 优惠券入账撤销撤销
	 */
	V601("优惠券入账撤销", "优惠劵使用撤销", TxnGroup.TAX, DbCrInd.D, LogicModule.REPAY_C, true, null),
	/**
	 * 约定批扣撤销
	 */
	V801("约定批扣撤销", "还款撤销", TxnGroup.REPAY, DbCrInd.D, LogicModule.REPAY_C, true, null),
	/**
	 * 逾期扣款撤销
	 */
	V802("逾期扣款撤销", "还款撤销", TxnGroup.REPAY, DbCrInd.D, LogicModule.REPAY_C, true, null),
	/**
	 * 主动还款撤销
	 */
	V803("主动还款撤销", "还款撤销", TxnGroup.REPAY, DbCrInd.D, LogicModule.REPAY_C, true, null),
	/**
	 * 主动还款撤销
	 */
	V804("主动还款撤销", "还款撤销", TxnGroup.REPAY, DbCrInd.D, LogicModule.REPAY_C, true, null),
	/**
	 * 主动还款撤销
	 */
	V805("主动还款撤销", "还款撤销", TxnGroup.REPAY, DbCrInd.D, LogicModule.REPAY_C, true, null),
	/**
	 * 离线还款撤销
	 */
	V806("离线还款撤销", "还款撤销", TxnGroup.REPAY, DbCrInd.D, LogicModule.REPAY_C, true, null),
	/**
	 * 离线还款撤销
	 */
	V807("离线还款撤销", "还款撤销", TxnGroup.REPAY, DbCrInd.D, LogicModule.REPAY_C, true, null),
	/**
	 * 离线还款撤销
	 */
	V808("离线还款撤销", "还款撤销", TxnGroup.REPAY, DbCrInd.D, LogicModule.REPAY_C, true, null),
	/**
	 * 缩期扣款撤销
	 */
	V811("缩期扣款撤销", "还款撤销", TxnGroup.REPAY, DbCrInd.D, LogicModule.REPAY_C, true, null),
	/**
	 * 降额扣款撤销
	 */
	V812("降额扣款撤销", "还款撤销", TxnGroup.REPAY, DbCrInd.D, LogicModule.REPAY_C, true, null),
	/**
	 * 结清扣款撤销
	 */
	V813("结清扣款撤销", "还款撤销", TxnGroup.REPAY, DbCrInd.D, LogicModule.REPAY_C, true, null),
	/**
	 * 离线结清撤销
	 */
	V814("离线结清撤销", "还款撤销", TxnGroup.REPAY, DbCrInd.D, LogicModule.REPAY_C, true, null),
	/**
	 * 全额代偿扣款撤销
	 */
	V821("全额代偿扣款撤销", "全额代偿扣款撤销", TxnGroup.COMPEN, DbCrInd.D, LogicModule.REPAY_C, true, null),
	/**
	 * 按期代偿扣款撤销
	 */
	V822("按期代偿扣款撤销", "第{0}期代偿扣款撤销", TxnGroup.COMPEN, DbCrInd.D, LogicModule.REPAY_C, true, null),
	/**
	 * 核销撤销
	 */
	V891("核销撤销", "核销撤销", TxnGroup.WRITE_OFF, DbCrInd.C, null, false, null),
	/**
	 * 溢缴款分配撤销
	 */
	V900("溢缴款分配撤销", "溢缴款分配撤销", TxnGroup.MEMO, DbCrInd.C, null, false, null),
	/**
	 * 溢缴款归集转出撤销
	 */
	V901("溢缴款归集转出撤销", "溢缴款归集结转撤销", TxnGroup.MEMO, DbCrInd.C, null, false, null),
	/**
	 * 溢缴款归集转入撤销
	 */
	V902("溢缴款归集转入撤销", "溢缴款归集结转撤销", TxnGroup.MEMO, DbCrInd.C, null, false, null),
	/**
	 * 积分转入撤销
	 */
	V941("积分转入撤销", "积分转入撤销", TxnGroup.MEMO, DbCrInd.C, null, false, null),
	/**
	 * 积分转出撤销
	 */
	V942("积分转出撤销", "积分转出撤销", TxnGroup.MEMO, DbCrInd.C, null, false, null),
	/**
	 * 形态转出撤销
	 */
	V903("形态转出撤销", "形态结转撤销", TxnGroup.MEMO, DbCrInd.C, null, false, null),
	/**
	 * 形态转入撤销
	 */
	V904("形态转入撤销", "形态结转撤销", TxnGroup.MEMO, DbCrInd.C, null, false, null),
	/**
	 * 呆账核销撤销
	 */
	V905("呆账核销撤销", "呆账核销撤销", TxnGroup.MEMO, DbCrInd.C, null, false, null),
	/**
	 * 溢缴款提取撤销
	 */
	V906("溢缴款提取撤销", "溢缴款提取撤销", TxnGroup.DEPOSIT, DbCrInd.C, null, true, null),
	/**
	 * 自定义费趸交撤销
	 */
	V911("自定义费趸交撤销", "{1}撤销", TxnGroup.SERV_FEE, DbCrInd.C, null, true, null),
	/**
	 * 趸交贷款服务费撤销
	 */
	V912("趸交贷款服务费撤销", "贷款服务费撤销", TxnGroup.SERV_FEE, DbCrInd.C, null, true, null),
	/**
	 * 趸交分期服务费撤销
	 */
	V913("趸交分期服务费撤销", "分期服务费撤销", TxnGroup.SERV_FEE, DbCrInd.C, null, true, null),
	/**
	 * 趸交担保费撤销
	 */
	V914("趸交担保费撤销", "担保费撤销", TxnGroup.SERV_FEE, DbCrInd.C, null, true, null),
	/**
	 * 印花税撤销
	 */
	V915("印花税撤销", "印花税撤销", TxnGroup.MEMO, DbCrInd.C, null, true, null),
	/**
	 * 增值税撤销
	 */
	V916("增值税撤销", "增值税撤销", TxnGroup.MEMO, DbCrInd.C, null, true, null),
	/**
	 * 代收渠道费撤销
	 */
	V921("代收渠道费撤销", "代收费撤销", TxnGroup.MEMO, DbCrInd.C, null, false, null),
	/**
	 * 利息累计撤销
	 */
	V931("利息累计撤销", "利息撤销", TxnGroup.MEMO, DbCrInd.C, null, false, null),
	/**
	 * 利息冲正撤销
	 */
	V932("利息冲正撤销", "利息撤销", TxnGroup.MEMO, DbCrInd.C, null, false, null),
	/**
	 * 延迟利息累计撤销
	 */
	V933("延迟利息累计撤销", "延迟利息撤销", TxnGroup.MEMO, DbCrInd.C, null, false, null),
	/**
	 * 延迟利息冲正撤销
	 */
	V934("延迟利息冲正撤销", "延迟利息撤销", TxnGroup.MEMO, DbCrInd.C, null, false, null),
	/**
	 * 罚息累计撤销
	 */
	V935("罚息累计撤销", "罚息撤销", TxnGroup.MEMO, DbCrInd.C, null, false, null),
	/**
	 * 罚息冲正撤销
	 */
	V936("罚息冲正撤销", "罚息撤销", TxnGroup.MEMO, DbCrInd.C, null, false, null),
	/**
	 * 挪用罚息累计撤销
	 */
	V937("挪用罚息累计撤销", "挪用罚息撤销", TxnGroup.MEMO, DbCrInd.C, null, false, null),
	/**
	 * 挪用罚息冲正撤销
	 */
	V938("挪用罚息冲正撤销", "挪用罚息撤销", TxnGroup.MEMO, DbCrInd.C, null, false, null),
	/**
	 * 复利累计撤销
	 */
	V939("复利累计撤销", "复利撤销", TxnGroup.MEMO, DbCrInd.C, null, false, null),
	/**
	 * 复利冲正撤销
	 */
	V940("复利冲正撤销", "复利撤销", TxnGroup.MEMO, DbCrInd.C, null, false, null),
	/**
	 * 计提减值准备金撤销
	 */
	V981("计提减值准备金撤销", "减值准备金撤销", TxnGroup.MEMO, DbCrInd.C, null, false, null),
	/**
	 * 利息计提撤销
	 */
	V991("利息计提撤销", "计提撤销", TxnGroup.MEMO, DbCrInd.C, null, false, null),
	/**
	 * 补收利息转手续费撤销
	 */
	V992("补收利息转手续费撤销", "计提撤销", TxnGroup.MEMO, DbCrInd.C, null, false, null),
	/**
	 * 解缴撤销
	 */
	V993("解缴撤销", "解缴撤销", TxnGroup.MEMO, DbCrInd.C, null, false, null),
	/**
	 * 借款入账
	 */
	T101("借款入账", "借款", TxnGroup.LENDING, DbCrInd.D, LogicModule.PRIN_D, true, TxnCode.V101),
	/**
	 * 退款入账
	 */
	T102("退款入账", "退款", TxnGroup.REPAY, DbCrInd.C, null, true, TxnCode.V102),
	/**
	 * 本金转入
	 */
	G104("本金转入", "第{0}期本金", TxnGroup.MEMO, DbCrInd.M, null, true, TxnCode.V104),
	/**
	 * 终止本金转入
	 */
	G105("终止本金转入", "终止本金", TxnGroup.MEMO, DbCrInd.M, null, true, TxnCode.V105),
	/**
	 * 利息入账
	 */
	G201("利息入账", "第{0}期利息", TxnGroup.INT, DbCrInd.D, LogicModule.INT_D, true, TxnCode.V201),
	/**
	 * 本金借调
	 */
	G205("本金借调", "第{0}期本金借调", TxnGroup.ADJ, DbCrInd.D, LogicModule.PRIN_D_ADJ, true, TxnCode.V207),
	/**
	 * 本金贷调
	 */
	G206("本金贷调", "第{0}期本金贷调", TxnGroup.ADJ, DbCrInd.C, LogicModule.PRIN_C_ADJ, true, TxnCode.V208),
	/**
	 * 利息借调
	 */
	G207("利息借调", "第{0}期利息借调", TxnGroup.ADJ, DbCrInd.D, LogicModule.INT_D_ADJ, true, TxnCode.V207),
	/**
	 * 利息贷调
	 */
	G208("利息贷调", "第{0}期利息贷调", TxnGroup.ADJ, DbCrInd.C, LogicModule.INT_C_ADJ, true, TxnCode.V208),
	/**
	 * 逾期利息入账
	 */
	G211("逾期利息入账", "第{0}期利息", TxnGroup.INT, DbCrInd.D, LogicModule.INTDELAY_D, true, TxnCode.V211),
	/**
	 * 逾期利息借调
	 */
	G217("逾期利息借调", "第{0}期利息借调", TxnGroup.ADJ, DbCrInd.D, LogicModule.INTDELAY_D_ADJ, true, TxnCode.V217),
	/**
	 * 逾期利息贷调
	 */
	G218("逾期利息贷调", "第{0}期利息贷调", TxnGroup.ADJ, DbCrInd.C, LogicModule.INTDELAY_C_ADJ, true, TxnCode.V218),
	/**
	 * 罚息入账
	 */
	G221("罚息入账", "第{0}期罚息", TxnGroup.PEN, DbCrInd.D, LogicModule.PEN_D, true, TxnCode.V221),
	/**
	 * 罚息借调
	 */
	G227("罚息借调", "第{0}期罚息借调", TxnGroup.ADJ, DbCrInd.D, LogicModule.PEN_D_ADJ, true, TxnCode.V227),
	/**
	 * 罚息贷调
	 */
	G228("罚息贷调", "第{0}期罚息贷调", TxnGroup.ADJ, DbCrInd.C, LogicModule.PEN_C_ADJ, true, TxnCode.V228),
	/**
	 * 罚息减免
	 */
	G229("罚息减免", "罚息减免", TxnGroup.WAV, DbCrInd.C, LogicModule.PEN_C_WAV, true, TxnCode.V229),
	/**
	 * 挪用罚息入账
	 */
	G231("挪用罚息入账", "第{0}期罚息", TxnGroup.PEN, DbCrInd.D, LogicModule.PENPURPOSE_D, true, TxnCode.V231),
	/**
	 * 挪用罚息借调
	 */
	G237("挪用罚息借调", "第{0}期罚息借调", TxnGroup.ADJ, DbCrInd.D, LogicModule.PENPURPOSE_D_ADJ, true, TxnCode.V237),
	/**
	 * 挪用罚息贷调
	 */
	G238("挪用罚息贷调", "第{0}期罚息贷调", TxnGroup.ADJ, DbCrInd.C, LogicModule.PENPURPOSE_C_ADJ, true, TxnCode.V238),
	/**
	 * 挪用罚息减免
	 */
	G239("挪用罚息减免", "罚息减免", TxnGroup.WAV, DbCrInd.C, LogicModule.PENPURPOSE_C_WAV, true, TxnCode.V239),
	/**
	 * 复利入账
	 */
	G241("复利入账", "第{0}期复利", TxnGroup.COMP, DbCrInd.D, LogicModule.COMP_D, true, TxnCode.V241),
	/**
	 * 复利借调
	 */
	G247("复利借调", "第{0}期复利借调", TxnGroup.ADJ, DbCrInd.D, LogicModule.COMP_D_ADJ, true, TxnCode.V247),
	/**
	 * 复利贷调
	 */
	G248("复利贷调", "第{0}期复利贷调", TxnGroup.ADJ, DbCrInd.C, LogicModule.COMP_C_ADJ, true, TxnCode.V248),
	/**
	 * 复利减免
	 */
	G249("复利减免", "复利减免", TxnGroup.WAV, DbCrInd.C, LogicModule.COMP_C_WAV, true, TxnCode.V249),
	/**
	 * 罚金入账
	 */
	G301("罚金入账", "罚金", TxnGroup.MULCT_FEE, DbCrInd.D, LogicModule.MULCT_D, true, TxnCode.V301),
	/**
	 * 罚金回溯
	 */
	G302("罚金回溯", "罚金回溯", TxnGroup.MULCT_FEE, DbCrInd.C, LogicModule.MULCT_C_WAV, true, TxnCode.V302),
	/**
	 * 罚金借调
	 */
	G307("罚金借调", "罚金借调", TxnGroup.ADJ, DbCrInd.D, LogicModule.MULCT_D_ADJ, true, TxnCode.V307),
	/**
	 * 罚金贷调
	 */
	G308("罚金贷调", "罚金贷调", TxnGroup.ADJ, DbCrInd.C, LogicModule.MULCT_C_ADJ, true, TxnCode.V308),
	/**
	 * 罚金减免
	 */
	G309("罚金减免", "罚金减免", TxnGroup.WAV, DbCrInd.C, LogicModule.MULCT_C_WAV, true, TxnCode.V309),
	/**
	 * 滞纳金入账
	 */
	G311("滞纳金入账", "第{0}期滞纳金入账", TxnGroup.LATE_FEE, DbCrInd.D, LogicModule.LATEFEE_D, true, TxnCode.V311),
	/**
	 * 滞纳金回溯
	 */
	G312("滞纳金回溯", "滞纳金回溯", TxnGroup.LATE_FEE, DbCrInd.C, LogicModule.LATEFEE_C_WAV, true, TxnCode.V312),
	/**
	 * 滞纳金借调
	 */
	G317("滞纳金借调", "第{0}期滞纳金借调", TxnGroup.ADJ, DbCrInd.D, LogicModule.LATEFEE_D_ADJ, true, TxnCode.V317),
	/**
	 * 滞纳金贷调
	 */
	G318("滞纳金贷调", "第{0}期滞纳金贷调", TxnGroup.ADJ, DbCrInd.C, LogicModule.LATEFEE_C_ADJ, true, TxnCode.V318),
	/**
	 * 滞纳金减免
	 */
	G319("滞纳金减免", "滞纳金减免", TxnGroup.WAV, DbCrInd.C, LogicModule.LATEFEE_C_WAV, true, TxnCode.V319),
	/**
	 * 提款手续费入账
	 */
	T402("提款手续费入账", "提款手续费", TxnGroup.CHARGE_FEE, DbCrInd.D, LogicModule.TXNFEE_D, true, TxnCode.V402),
	/**
	 * 延付费入账
	 */
	T411("延付费入账", "延付手续费", TxnGroup.CHARGE_FEE, DbCrInd.D, LogicModule.TXNFEE_D, true, TxnCode.V411),
	/**
	 * 还款日变更费入账
	 */
	T412("还款日变更费入账", "还款日变更费", TxnGroup.CHARGE_FEE, DbCrInd.D, LogicModule.TXNFEE_D, true, TxnCode.V412),
	/**
	 * 展期费入账
	 */
	T413("展期费入账", "展期手续费", TxnGroup.CHARGE_FEE, DbCrInd.D, LogicModule.TXNFEE_D, true, TxnCode.V413),
	/**
	 * 缩期费入账
	 */
	T414("缩期费入账", "缩期手续费", TxnGroup.CHARGE_FEE, DbCrInd.D, LogicModule.TXNFEE_D, true, TxnCode.V414),
	/**
	 * 降额费入账
	 */
	T415("降额费入账", "降额手续费", TxnGroup.CHARGE_FEE, DbCrInd.D, LogicModule.TXNFEE_D, true, TxnCode.V415),
	/**
	 * 提前结清费入账
	 */
	T416("提前结清费入账", "提前结清手续费", TxnGroup.CHARGE_FEE, DbCrInd.D, LogicModule.TXNFEE_D, true, TxnCode.V416),
	/**
	 * 退货费入账
	 */
	T417("退货费入账", "退货手续费", TxnGroup.CHARGE_FEE, DbCrInd.M, null, true, TxnCode.V417),
	/**
	 * 代偿手续费入账
	 */
	T418("代偿手续费入账", "提前结清手续费", TxnGroup.CHARGE_FEE, DbCrInd.D, LogicModule.TXNFEE_D, true, TxnCode.V418),
	/**
	 * 提前还款手续费入账
	 */
	G419("提前还款手续费入账", "提前还款手续费", TxnGroup.CHARGE_FEE, DbCrInd.M, null, false, TxnCode.V419),
	/**
	 * 还款日变更费贷记
	 */
	T422("还款日变更费贷记", "还款日变更费贷记", TxnGroup.CHARGE_FEE, DbCrInd.C, LogicModule.TXNFEE_C, true, TxnCode.V422),
	/**
	 * 展期费贷记
	 */
	T423("展期费贷记", "展期手续费贷记", TxnGroup.CHARGE_FEE, DbCrInd.C, LogicModule.TXNFEE_C, true, TxnCode.V423),
	/**
	 * 缩期费贷记
	 */
	T424("缩期费贷记", "缩期手续费贷记", TxnGroup.CHARGE_FEE, DbCrInd.C, LogicModule.TXNFEE_C, true, TxnCode.V424),
	/**
	 * 降额费贷记
	 */
	T425("降额费贷记", "降额手续费贷记", TxnGroup.CHARGE_FEE, DbCrInd.C, LogicModule.TXNFEE_C, true, TxnCode.V425),
	/**
	 * 手续费借调
	 */
	G497("手续费借调", "手续费借调", TxnGroup.ADJ, DbCrInd.D, LogicModule.TXNFEE_D_ADJ, true, TxnCode.V497),
	/**
	 * 手续费贷调
	 */
	G498("手续费贷调", "手续费贷调", TxnGroup.ADJ, DbCrInd.C, LogicModule.TXNFEE_C_ADJ, true, TxnCode.V498),
	/**
	 * 自定义费入账
	 */
	G511("自定义费入账", "第{0}期{1}", TxnGroup.SERV_FEE, DbCrInd.D, LogicModule.SERVFEE_D, true, TxnCode.V511),
	/**
	 * 自定义费退还
	 */
	G512("自定义费退还", "{1}退还", TxnGroup.SERV_FEE, DbCrInd.C, LogicModule.SERVFEE_C, true, TxnCode.V512),
	/**
	 * 自定义费借调
	 */
	G517("自定义费借调", "第{0}期{1}借调", TxnGroup.ADJ, DbCrInd.D, LogicModule.SERVFEE_D_ADJ, true, TxnCode.V517),
	/**
	 * 自定义费贷调
	 */
	G518("自定义费贷调", "第{0}期{1}贷调", TxnGroup.ADJ, DbCrInd.C, LogicModule.SERVFEE_C_ADJ, true, TxnCode.V518),
	/**
	 * 贷款服务费入账
	 */
	G521("贷款服务费入账", "第{0}期贷款服务费", TxnGroup.SERV_FEE, DbCrInd.D, LogicModule.LOANFEE_D, true, TxnCode.V521),
	/**
	 * 贷款服务费退还
	 */
	G522("贷款服务费退还", "贷款服务费退还", TxnGroup.SERV_FEE, DbCrInd.C, LogicModule.LOANFEE_C, true, TxnCode.V522),
	/**
	 * 贷款服务费借调
	 */
	G527("贷款服务费借调", "第{0}期贷款服务费借调", TxnGroup.ADJ, DbCrInd.D, LogicModule.LOANFEE_D_ADJ, true, TxnCode.V527),
	/**
	 * 贷款服务费贷调
	 */
	G528("贷款服务费贷调", "第{0}期贷款服务费贷调", TxnGroup.ADJ, DbCrInd.C, LogicModule.LOANFEE_C_ADJ, true, TxnCode.V528),
	/**
	 * 分期服务费入账
	 */
	G531("分期服务费入账", "第{0}期分期服务费", TxnGroup.SERV_FEE, DbCrInd.D, LogicModule.TERMFEE_D, true, TxnCode.V531),
	/**
	 * 分期服务费退还
	 */
	G532("分期服务费退还", "分期服务费退还", TxnGroup.SERV_FEE, DbCrInd.C, LogicModule.TERMFEE_C, true, TxnCode.V532),
	/**
	 * 分期服务费借调
	 */
	G537("分期服务费借调", "第{0}期分期服务费借调", TxnGroup.ADJ, DbCrInd.D, LogicModule.TERMFEE_D_ADJ, true, TxnCode.V537),
	/**
	 * 分期服务费贷调
	 */
	G538("分期服务费贷调", "第{0}期分期服务费贷调", TxnGroup.ADJ, DbCrInd.C, LogicModule.TERMFEE_C_ADJ, true, TxnCode.V538),
	/**
	 * 提前结清手续费借调
	 */
	G539("提前结清手续费借调", "第{0}期提前结清手续费借调", TxnGroup.ADJ, DbCrInd.D, LogicModule.ADVSETTLEFEE_D_ADJ, true, TxnCode.V539),
	/**
	 * 提前结清手续费贷调
	 */
	G540("提前结清手续费贷调", "第{0}期提前结清手续费贷调", TxnGroup.ADJ, DbCrInd.C, LogicModule.ADVSETTLEFEE_C_ADJ, true, TxnCode.V540),
	/**
	 * 担保费入账
	 */
	G541("担保费入账", "第{0}期担保费", TxnGroup.GUAR_FEE, DbCrInd.D, LogicModule.GUARFEE_D, true, TxnCode.V541),
	/**
	 * 担保费退还
	 */
	G542("担保费退还", "担保费退还", TxnGroup.GUAR_FEE, DbCrInd.C, LogicModule.GUARFEE_C, true, TxnCode.V542),
	/**
	 * 担保费借调
	 */
	G547("担保费借调", "第{0}期担保费借调", TxnGroup.ADJ, DbCrInd.D, LogicModule.GUARFEE_D_ADJ, true, TxnCode.V547),
	/**
	 * 担保费贷调
	 */
	G548("担保费贷调", "第{0}期担保费贷调", TxnGroup.ADJ, DbCrInd.C, LogicModule.GUARFEE_C_ADJ, true, TxnCode.V548),
	/**
	 * 返现本金借调
	 */
	G549("返现本金借调", "第{0}期返现本金借调", TxnGroup.ADJ, DbCrInd.D, LogicModule.REBATE_PRIN_D_ADJ, true, TxnCode.V549),
	/**
	 * 返现本金贷调
	 */
	G550("返现本金贷调", "第{0}期返现本金贷调", TxnGroup.ADJ, DbCrInd.C, LogicModule.REBATE_PRIN_C_ADJ, true, TxnCode.V550),
	/**
	 * 返现利息借调
	 */
	G551("返现利息借调", "第{0}期返现利息借调", TxnGroup.ADJ, DbCrInd.D, LogicModule.REBATE_INT_D_ADJ, true, TxnCode.V551),
	/**
	 * 返现利息贷调
	 */
	G552("返现利息贷调", "第{0}期返现利息贷调", TxnGroup.ADJ, DbCrInd.C, LogicModule.REBATE_INT_C_ADJ, true, TxnCode.V552),
	/**
	 * 返现担保费借调
	 */
	G553("返现担保费借调", "第{0}期返现担保费借调", TxnGroup.ADJ, DbCrInd.D, LogicModule.REBATE_GUARFEE_D_ADJ, true, TxnCode.V553),
	/**
	 * 返现担保费贷调
	 */
	G554("返现担保费贷调", "第{0}期返现担保费贷调", TxnGroup.ADJ, DbCrInd.C, LogicModule.REBATE_GUARFEE_C_ADJ, true, TxnCode.V554),
	/**
	 * 返现提前结清手续费借调
	 */
	G555("返现提前结清手续费借调", "第{0}期返现提前结清手续费借调", TxnGroup.ADJ, DbCrInd.D, LogicModule.REBATE_PREFEE_D_ADJ, true, TxnCode.V555),
	/**
	 * 返现提前结清手续费贷调
	 */
	G556("返现提前结清手续费贷调", "第{0}期返现提前结清手续费贷调", TxnGroup.ADJ, DbCrInd.C, LogicModule.REBATE_PREFEE_C_ADJ, true, TxnCode.V556),
	/**
	 * 担保费-切点内子成分借调
	 */
	G557("担保费-切点内子成分借调", "第{0}期担保费-切点内子成分借调", TxnGroup.ADJ, DbCrInd.D, LogicModule.SUB_GUARFEE_IN_D_ADJ, true, TxnCode.V557),
	/**
	 * 返现提前结清手续费贷调
	 */
	G558("担保费-切点内子成分贷调", "第{0}期担保费-切点内子成分贷调", TxnGroup.ADJ, DbCrInd.C, LogicModule.SUB_GUARFEE_IN_C_ADJ, true, TxnCode.V558),
	/**
	 * 担保费-切点外子成分借调
	 */
	G559("担保费-切点外子成分借调", "第{0}期担保费-切点外子成分借调", TxnGroup.ADJ, DbCrInd.D, LogicModule.SUB_GUARFEE_OUT_D_ADJ, true, TxnCode.V559),
	/**
	 * 担保费-切点外子成分贷调
	 */
	G560("担保费-切点外子成分贷调", "第{0}期担保费-切点外子成分贷调", TxnGroup.ADJ, DbCrInd.C, LogicModule.SUB_GUARFEE_OUT_C_ADJ, true, TxnCode.V560),
	/**
	 * 资产管理费借调
	 */
	G561("资产管理费借调", "第{0}期资产管理费借调", TxnGroup.ADJ, DbCrInd.D, LogicModule.AMC_FEE_D_ADJ, true, TxnCode.V561),
	/**
	 * 资产管理费贷调
	 */
	G562("资产管理费贷调", "第{0}期资产管理费贷调", TxnGroup.ADJ, DbCrInd.C, LogicModule.AMC_FEE_C_ADJ, true, TxnCode.V562),
	/**
	 * 返现资产管理费借调
	 */
	G563("返现资产管理费借调", "第{0}期返现资产管理费借调", TxnGroup.ADJ, DbCrInd.D, LogicModule.REBATE_AMC_FEE_D_ADJ, true, TxnCode.V563),
	/**
	 * 返现资产管理费贷调
	 */
	G564("返现资产管理费贷调", "第{0}期返现资产管理费贷调", TxnGroup.ADJ, DbCrInd.C, LogicModule.REBATE_AMC_FEE_C_ADJ, true, TxnCode.V564),
	/**
	 * 资产管理咨询费入账
	 */
	G565("资产管理咨询费入账", "第{0}期资产管理咨询费入账", TxnGroup.AMC_FEE, DbCrInd.D, LogicModule.AMC_FEE_D, true, TxnCode.V565),
	/**
	 * 资产管理咨询费退还
	 */
	G566("资产管理咨询费退还", "资产管理咨询费退还退还", TxnGroup.AMC_FEE, DbCrInd.C, LogicModule.AMC_FEE_C, true, TxnCode.V566),
	/**
	 * 优惠券入账
	 */
	G601("优惠券入账", "优惠劵使用", TxnGroup.TAX, DbCrInd.C, LogicModule.REPAY_C, true, TxnCode.V601),
	/**
	 * 约定批扣
	 */
	T801("约定批扣", "还款", TxnGroup.REPAY, DbCrInd.C, LogicModule.REPAY_C, true, TxnCode.V801),
	/**
	 * 逾期扣款
	 */
	T802("逾期扣款", "还款", TxnGroup.REPAY, DbCrInd.C, LogicModule.REPAY_C, true, TxnCode.V802),
	/**
	 * 主动还款
	 */
	T803("主动还款", "还款", TxnGroup.REPAY, DbCrInd.C, LogicModule.REPAY_C, true, TxnCode.V803),
	/**
	 * 主动还款
	 */
	T804("主动还款", "还款", TxnGroup.REPAY, DbCrInd.C, LogicModule.REPAY_C, true, TxnCode.V804),
	/**
	 * 主动还款
	 */
	T805("主动还款", "还款", TxnGroup.REPAY, DbCrInd.C, LogicModule.REPAY_C, true, TxnCode.V805),
	/**
	 * 离线还款
	 */
	T806("离线还款", "还款", TxnGroup.REPAY, DbCrInd.C, LogicModule.REPAY_C, true, TxnCode.V806),
	/**
	 * 离线还款
	 */
	T807("离线还款", "还款", TxnGroup.REPAY, DbCrInd.C, LogicModule.REPAY_C, true, TxnCode.V807),
	/**
	 * 离线还款
	 */
	T808("离线还款", "还款", TxnGroup.REPAY, DbCrInd.C, LogicModule.REPAY_C, true, TxnCode.V808),
	/**
	 * 缩期扣款
	 */
	T811("缩期扣款", "还款", TxnGroup.REPAY, DbCrInd.C, LogicModule.REPAY_C, true, TxnCode.V811),
	/**
	 * 降额扣款
	 */
	T812("降额扣款", "还款", TxnGroup.REPAY, DbCrInd.C, LogicModule.REPAY_C, true, TxnCode.V812),
	/**
	 * 结清扣款
	 */
	T813("结清扣款", "还款", TxnGroup.REPAY, DbCrInd.C, LogicModule.REPAY_C, true, TxnCode.V813),
	/**
	 * 离线结清
	 */
	T814("离线结清", "还款", TxnGroup.REPAY, DbCrInd.C, LogicModule.REPAY_C, true, TxnCode.V814),
	/**
	 * 全额代偿扣款
	 */
	T821("全额代偿扣款", "全额代偿扣款", TxnGroup.COMPEN, DbCrInd.C, LogicModule.REPAY_C, true, TxnCode.V821),
	/**
	 * 按期代偿扣款
	 */
	T822("按期代偿扣款", "第{0}期代偿扣款", TxnGroup.COMPEN, DbCrInd.C, LogicModule.REPAY_C, true, TxnCode.V822),
	/**
	 * 核销
	 */
	G891("核销", "核销", TxnGroup.WRITE_OFF, DbCrInd.M, null, false, TxnCode.V891),
	/**
	 * 溢缴款分配
	 */
	G900("溢缴款分配", "溢缴款分配", TxnGroup.MEMO, DbCrInd.M, null, false, TxnCode.V900),
	/**
	 * 溢缴款归集转出
	 */
	G901("溢缴款归集转出", "溢缴款归集结转", TxnGroup.MEMO, DbCrInd.M, null, false, TxnCode.V901),
	/**
	 * 溢缴款归集转入
	 */
	G902("溢缴款归集转入", "溢缴款归集结转", TxnGroup.MEMO, DbCrInd.M, null, false, TxnCode.V902),
	/**
	 * 形态转出
	 */
	G903("形态转出", "形态结转", TxnGroup.MEMO, DbCrInd.M, null, false, TxnCode.V903),
	/**
	 * 形态转入
	 */
	G904("形态转入", "形态结转", TxnGroup.MEMO, DbCrInd.M, null, false, TxnCode.V904),
	/**
	 * 呆账核销
	 */
	G905("呆账核销", "呆账核销", TxnGroup.MEMO, DbCrInd.M, null, false, TxnCode.V905),
	/**
	 * 溢缴款提取
	 */
	G906("溢缴款提取", "溢缴款提取", TxnGroup.DEPOSIT, DbCrInd.D, LogicModule.DEPOSIT_D, true, TxnCode.V906),
	/**
	 * 形态转回
	 */
	G907("形态转回",	"形态转回",TxnGroup.MEMO,DbCrInd.M,null,false,null),
	/**
	 * 自定义费趸交
	 */
	G911("自定义费趸交", "{1}", TxnGroup.SERV_FEE, DbCrInd.D, null, true, TxnCode.V911),
	/**
	 * 趸交贷款服务费
	 */
	G912("趸交贷款服务费", "贷款服务费", TxnGroup.SERV_FEE, DbCrInd.D, null, true, TxnCode.V912),
	/**
	 * 趸交分期服务费
	 */
	G913("趸交分期服务费", "分期服务费", TxnGroup.SERV_FEE, DbCrInd.D, null, true, TxnCode.V913),
	/**
	 * 趸交担保费
	 */
	G914("趸交担保费", "担保费", TxnGroup.GUAR_FEE, DbCrInd.D, null, true, TxnCode.V914),
	/**
	 * 印花税
	 */
	G915("印花税", "印花税", TxnGroup.MEMO, DbCrInd.D, null, true, TxnCode.V915),
	/**
	 * 增值税
	 */
	G916("增值税", "增值税", TxnGroup.MEMO, DbCrInd.D, null, true, TxnCode.V916),
	/**
	 * 代收渠道费
	 */
	G921("代收渠道费", "代收费", TxnGroup.MEMO, DbCrInd.M, null, false, TxnCode.V921),
	/**
	 * 利息累计
	 */
	G931("利息累计", "利息", TxnGroup.MEMO, DbCrInd.M, null, false, TxnCode.V931),
	/**
	 * 利息冲正
	 */
	G932("利息冲正", "利息", TxnGroup.MEMO, DbCrInd.M, null, false, TxnCode.V932),
	/**
	 * 延迟利息累计
	 */
	G933("延迟利息累计", "延迟利息", TxnGroup.MEMO, DbCrInd.M, null, false, TxnCode.V933),
	/**
	 * 延迟利息冲正
	 */
	G934("延迟利息冲正", "延迟利息", TxnGroup.MEMO, DbCrInd.M, null, false, TxnCode.V934),
	/**
	 * 罚息累计
	 */
	G935("罚息累计", "罚息", TxnGroup.MEMO, DbCrInd.M, null, false, TxnCode.V935),
	/**
	 * 罚息冲正
	 */
	G936("罚息冲正", "罚息", TxnGroup.MEMO, DbCrInd.M, null, false, TxnCode.V936),
	/**
	 * 挪用罚息累计
	 */
	G937("挪用罚息累计", "挪用罚息", TxnGroup.MEMO, DbCrInd.M, null, false, TxnCode.V937),
	/**
	 * 挪用罚息冲正
	 */
	G938("挪用罚息冲正", "挪用罚息", TxnGroup.MEMO, DbCrInd.M, null, false, TxnCode.V938),
	/**
	 * 复利累计
	 */
	G939("复利累计", "复利", TxnGroup.MEMO, DbCrInd.M, null, false, TxnCode.V939),
	/**
	 * 复利冲正
	 */
	G940("复利冲正", "复利", TxnGroup.MEMO, DbCrInd.M, null, false, TxnCode.V940),
	/**
	 * 计提减值准备金
	 */
	G981("计提减值准备金", "减值准备金", TxnGroup.MEMO, DbCrInd.M, null, false, TxnCode.V981),
	/**
	 * 利息计提
	 */
	G991("利息计提", "计提", TxnGroup.MEMO, DbCrInd.M, null, false, TxnCode.V991),
	/**
	 * 补收利息转手续费
	 */
	G992("补收利息转手续费", "计提", TxnGroup.MEMO, DbCrInd.M, null, false, TxnCode.V992),
	/**
	 * 解缴
	 */
	G993("解缴", "解缴", TxnGroup.MEMO, DbCrInd.M, null, false, TxnCode.V993),
	/**
	 * 积分转入
	 */
	G941("积分转入", "积分转入", TxnGroup.MEMO, DbCrInd.M, null, false, TxnCode.V941),
	/**
	 * 积分转出
	 */
	G942("积分转出", "积分转出", TxnGroup.MEMO, DbCrInd.M, null, false, TxnCode.V942),

	;

	private String desc;
	private String descOnStmt;
	private TxnGroup txnGroup;
	private DbCrInd dbCrInd;
	private LogicModule logicModule;
	private boolean stmtInd;
	private TxnCode voidTxnCode;


	public String getDesc() {
		return desc;
	}

	public String getDescOnStmt() {
		return descOnStmt;
	}

	public TxnGroup getTxnGroup() {
		return txnGroup;
	}

	public DbCrInd getDbCrInd() {
		return dbCrInd;
	}

	public LogicModule getLogicModule() {
		return logicModule;
	}

	public boolean isStmtInd() {
		return stmtInd;
	}

	public TxnCode getVoidTxnCode() {
		return voidTxnCode;
	}

	TxnCode(String desc, String descOnStmt, TxnGroup txnGroup, DbCrInd dbCrInd, LogicModule logicModule, boolean stmtInd, TxnCode voidTxnCode) {
		this.desc = desc;
		this.descOnStmt = descOnStmt;
		this.txnGroup = txnGroup;
		this.dbCrInd = dbCrInd;
		this.logicModule = logicModule;
		this.stmtInd = stmtInd;
		this.voidTxnCode = voidTxnCode;
	}

	public Boolean isVoid() {
		return this.name().startsWith("V");
	}
}
