package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 贷款费用收取方式
 * 
 * @author yuyang
 */
@EnumInfo({
	"F|首期收取",
	"T|每期收取"
})
public enum LoanFeeMethod {
	/**
	 * 首期收取 First 
	 */
	F {
		@Override
		public boolean charge(int termNo) {
			return termNo == 1 ? true : false;
		}
	},
	/**
	 * 每期收取 Term 
	 */
	T {
		@Override
		public boolean charge(int termNo) {
			return termNo == 0 ? false : true;
		}
	},
	;

	/**
	 * 是否收取费用
	 * @param termNo
	 * @return
	 */
	public abstract boolean charge(int termNo);
}
