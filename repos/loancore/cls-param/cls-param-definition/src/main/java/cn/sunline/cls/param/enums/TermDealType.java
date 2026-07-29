package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 期供处理类型
 * 
 * @author huyc
 */
@EnumInfo({
	"S|停息停费"
})
public enum TermDealType {

	
	/**
	 * 停息停费
	 */
	S(false,false);
	
	private boolean isAcruPen;//是否累计罚息
	
	private boolean isCalLateFee;//是否计算滞纳金
	
	TermDealType(boolean isAcruPen,boolean isCalLateFee){
		this.isAcruPen = isAcruPen;
		this.isCalLateFee = isCalLateFee;
	}

	public boolean isAcruPen() {
		return isAcruPen;
	}
	
	public boolean isCalLateFee() {
		return isCalLateFee;
	}

}
