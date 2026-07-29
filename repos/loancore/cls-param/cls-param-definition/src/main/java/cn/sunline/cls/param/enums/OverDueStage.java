package cn.sunline.cls.param.enums;

import cn.sunline.common.KC;
import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 逾期状态
 * 
 * @author yuyang
 */
@EnumInfo({
	"M0|(未过首个到期还款日)",
	"M1|(逾期天数< =30天，分期逾期期数为1)",
	"M2|(30<逾期天数< =60天，分期逾期期数为2)",
	"M3|(60<逾期天数< =90天，分期逾期期数为3)",
	"M4|(90<逾期天数< =120天，分期逾期期数为4)",
	"M5|(120<逾期天数<=150天，分期逾期期数为5)",
	"M6|(150<逾期天数< =180天，分期逾期期数为6)",
	"M7|(180<逾期天数，分期逾期期数为7)",
})
public enum OverDueStage {

	/**
	 * 未过首个到期还款日
	 */
	M0,
	/**
	 * 逾期天数< =30天，分期逾期期数为1
	 */
	M1,
	/**
	 * 30<逾期天数< =60天，分期逾期期数为2
	 */
	M2,
	/**
	 * 60<逾期天数< =90天，分期逾期期数为3
	 */
	M3,
	/**
	 * 90<逾期天数< =120天，分期逾期期数为4
	 */
	M4,
	/**
	 * 120<逾期天数<=150天，分期逾期期数为5
	 */
	M5,
	/**
	 * 150<逾期天数< =180天，分期逾期期数为6
	 */
	M6,
	/**
	 * 180<逾期天数，分期逾期期数为7
	 */
	M7;
	
	
	/**
	 * 计算是否大于原逾期阶段
	 * @param origOverdueStage 原逾期阶段
	 * @param newOverdueStage 现逾期阶段
	 * @return
	 */
	public static boolean isGtOrigOverdueStage(String origOverdueStage, String newOverdueStage) {
		if (KC.string.isNotBlank(origOverdueStage,newOverdueStage)) {
			int origStage = Integer.valueOf(origOverdueStage.substring(1,2));
			int newStage = Integer.valueOf(newOverdueStage.substring(1,2));
			if (origStage < newStage) {
				return true;
			}
		}
		return false;
	}
}
