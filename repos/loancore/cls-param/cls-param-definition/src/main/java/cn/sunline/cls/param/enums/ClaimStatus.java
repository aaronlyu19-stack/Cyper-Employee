package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 理赔状态
 * 
 * @author yuyang
 */
@EnumInfo({
	"U|未理赔",
	"J|理赔中",
	"F|已理赔"
})
public enum ClaimStatus {

	/**
	 * 未理赔 Un-claim
	 */
	U,
	/**
	 * 理赔中 on Journey
	 */
	J,
	/**
	 * 已理赔 Finish
	 */
	F
}
