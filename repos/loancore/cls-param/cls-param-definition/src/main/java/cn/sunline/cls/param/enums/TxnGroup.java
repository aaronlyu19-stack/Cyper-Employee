package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 交易组
 * 被{@link TxnCode}引用
 * 
 * @author yuyang
 */
@EnumInfo({
	"LENDING|借款",
	"REPAY|还款",
	"INT|利息入账",
	"PEN|罚息入账",
	"COMP|复利入账",
	"MULCT_FEE|罚金入账",
	"LATE_FEE|滞纳金入账",
	"CHARGE_FEE|交易费入账",
	"SERV_FEE|服务费入账",
	"GUAR_FEE|担保费入账",
	"TAX|税",
//	"G10|优惠券",
	"DEPOSIT|溢缴款",
	"COMPEN|代偿",
	"ADJ|调账",
	"WAV|减免",
	"WRITE_OFF|核销",
	"MEMO|备忘"
})
public enum TxnGroup {
	
	/**
	 * 借款
	 */
	LENDING,
	
	/**
	 * 还款
	 */
	REPAY,
	
	/**
	 * 利息
	 */
	INT,
	
	/**
	 * 罚息
	 */
	PEN,
	
	/**
	 * 复利
	 */
	COMP,
	
	/**
	 * 罚金
	 */
	MULCT_FEE,
	
	/**
	 * 滞纳金
	 */
	LATE_FEE,
	
	/**
	 * 手续费
	 */
	CHARGE_FEE,
	
	/**
	 * 担保费
	 */
	SERV_FEE,
	
	/**
	 * 服务费
	 */
	GUAR_FEE,
	
	/**
	 * 税
	 */
	TAX,
	
	/**
	 * 溢缴款
	 */
	DEPOSIT,
	
	/**
	 * 代偿
	 */
	COMPEN,
	
	/**
	 * 调账
	 */
	ADJ,
	
	/**
	 * 减免
	 */
	WAV,
	
	/**
	 * 核销
	 */
	WRITE_OFF,
	
	/**
	 * 备忘
	 */
	MEMO,

	/**
	 * 资产管理咨询费
	 */
	AMC_FEE
}
