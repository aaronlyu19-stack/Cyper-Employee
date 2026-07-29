package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 入账码
 * 
 * @author yuyang
 */
@EnumInfo({
	"FFF|未入账",
	"F00|成功入账",
	"F01|借据不存在",
	"F02|合同不存在",
	"F03|借据号不匹配合同号",
	"F05|交易日期不合法",
	"F06|产品不存在",
	"F07|交易币种不合法",
	"F08|交易借贷方向不匹配",
	"F09|入账逻辑模块不存在"
})
public enum PostingFlag {

	/**
	 * 未入账
	 */
	FFF("未入账"),
	
	/**
	 * 成功入账
	 */
	F00("成功入账"),
	
	/**
	 * 借据不存在
	 */
	F01("借据不存在"),
	
	/**
	 * 合同不存在
	 */
	F02("合同不存在"),
	
	/**
	 * 借据号不匹配合同号
	 */
	F03("借据号不匹配合同号"),
	
	/**
	 * 交易日期不合法
	 */
	F05("交易日期不合法"),
	
	/**
	 * 产品不存在
	 */
	F06("产品不存在"),
	
	/**
	 * 交易币种不合法
	 */
	F07("交易币种不合法"),
	
	/**
	 * 交易借贷方向不匹配
	 */
	F08("交易借贷方向不匹配"),
	
	/**
	 * 入账逻辑模块不存在
	 */
	F09("入账逻辑模块不存在");
	
	private String desc;
	
	public String getDesc() {
		return desc;
	}
	
	private PostingFlag(String desc){
		this.desc = desc;
	}

}
