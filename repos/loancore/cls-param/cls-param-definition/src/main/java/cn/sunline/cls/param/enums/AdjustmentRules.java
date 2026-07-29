package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * @author zzq
 * @date 2020/5/2
 * 等额本息调整规则
 */
@EnumInfo({
        "A|首期调整",
})
public enum AdjustmentRules {

    /**
     *
     *   首期调整
     */
    A("首期调整");
	private String description;

	public String getDescription() {
		return description;
	}

	private AdjustmentRules(String description) {
		this.description = description;
	}

	
	
}