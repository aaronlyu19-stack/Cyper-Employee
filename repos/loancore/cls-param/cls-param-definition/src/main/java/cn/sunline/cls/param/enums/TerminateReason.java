package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 贷款终止原因
 * 
 * @author yuyang
 */
@EnumInfo({
	"M|业务人员手工终止",
	"O|逾期自动终止",
	"B|锁定码终止"
//	"C|理赔终止"
})
public enum TerminateReason {
	
	/**
	 * 业务人员手工终止 Manual
	 */
	M("业务人员手工终止"),
	
	/**
	 * 逾期自动终止 overDue
	 */
	O("逾期自动终止"),
	
	/**
	 * 锁定码终止 Blockcode
	 */
	B("锁定码终止");
	
	/**
	 * 理赔终止 Claim
	 */
//	C("理赔终止");
	
	
	private String desc;
	
	private TerminateReason(String desc){
		this.desc = desc;
	}
	
	public String getDesc(){
		return desc;
	}
}
