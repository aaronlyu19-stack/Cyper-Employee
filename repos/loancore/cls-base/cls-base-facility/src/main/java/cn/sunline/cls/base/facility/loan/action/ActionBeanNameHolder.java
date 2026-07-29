package cn.sunline.cls.base.facility.loan.action;

import java.util.Map;

import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.common.MapBuilder;

public class ActionBeanNameHolder {
	
	public static String getAdvSettleOfflineBeanName(RepayMethod method) {
		if(method == RepayMethod.AT) {
			return beanNameMap.get("termQActionSettleOffline");
		} else {
			return beanNameMap.get("termQActionSettleOffline");
		}
	}
	
	public static Map<String, String> beanNameMap;
	static {
		beanNameMap = new MapBuilder<String, String>()
				.add("termQActionSettleOffline", "termQActionSettleOffline")
				.build();
	}
}
