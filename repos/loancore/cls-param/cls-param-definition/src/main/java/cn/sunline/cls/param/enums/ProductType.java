package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 产品类型
 * 
 * @author yuyang
 */
@EnumInfo({
	"CASH|现金贷",
	"BUSINESS|经营贷",
	"EXPEND|消费贷",
	"CONSUME|商品贷",
	"CAR|车贷",
	"HOUSE|房贷",
	"BILL|票据抵押贷"
})
public enum ProductType {

	/**
	 * 现金贷
	 */
	CASH("现金贷"),
	/**
	 * 经营贷
	 */
	BUSINESS("经营贷"),
	/**
	 * 消费贷
	 */
	EXPEND("消费贷"),
	/**
	 * 商品贷
	 */
	CONSUME("商品贷"),
	/**
	 * 车贷
	 */
	CAR("车贷"),
	/**
	 * 房贷
	 */
	HOUSE("房贷"),
	/**
	 * 票据抵押贷
	 */
	BILL("票据抵押贷");
	
	private String desc;
	
	private ProductType(String desc){
		this.desc = desc;
	}
	
	public String getDesc(){
		return desc;
	}
}
