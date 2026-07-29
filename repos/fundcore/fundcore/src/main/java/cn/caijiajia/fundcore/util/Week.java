package cn.caijiajia.fundcore.util;

import lombok.Getter;
import lombok.Setter;

/**

* @Description:    周期枚举

* @Author:         zhanghua

* @CreateDate:     2019/4/12 12:17 PM

* @UpdateUser:     zhanghua

* @UpdateDate:     2019/4/12 12:17 PM

* @UpdateRemark:

* @Version:        1.0

*/
@Getter
public enum Week {

	MONDAY("星期一", "Monday", "Mon.", 1),
	TUESDAY("星期二", "Tuesday", "Tues.", 2),
	WEDNESDAY("星期三", "Wednesday", "Wed.", 3),
	THURSDAY("星期四", "Thursday", "Thur.", 4),
	FRIDAY("星期五", "Friday", "Fri.", 5),
	SATURDAY("星期六", "Saturday", "Sat.", 6),
	SUNDAY("星期日", "Sunday", "Sun.", 7);

	String name_cn;
	String name_en;
	String name_enShort;
	int number;

	Week(String name_cn, String name_en, String name_enShort, int number) {
		this.name_cn = name_cn;
		this.name_en = name_en;
		this.name_enShort = name_enShort;
		this.number = number;
	}
}