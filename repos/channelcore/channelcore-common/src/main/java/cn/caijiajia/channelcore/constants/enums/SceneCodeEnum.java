package cn.caijiajia.channelcore.constants.enums;

import java.util.ArrayList;
import java.util.List;

public enum SceneCodeEnum {

    APPLY_STEP("申请环节"),
    LOAN_STEP("借款环节"),
    REGISTER_STEP("注册环节"),
    BINDCARD_STEP("绑卡环节"),
    FUSE_STEP("熔断参数环节"),
    USER_BANK_AREA("用户所选择过资方区域地址"),
    CHANNEL_ADD_INFO("渠道补充信息"),
    CHANNEL_CHECK("API渠道校验"),
    ;

    private String desc;

    static List<String> contractSteps = new ArrayList<>();
    
    static {
    	SceneCodeEnum[] sceneCode = SceneCodeEnum.values();
    	for (SceneCodeEnum sceneCodeEnum : sceneCode)
    		contractSteps.add(sceneCodeEnum.name());
    }

    public static boolean isContainStep(String step) {
        return contractSteps.contains(step);
    }

	public static List<String> getContractSteps() {
		return contractSteps;
	}

	public String getDesc() {
		return desc;
	}

	private SceneCodeEnum(String desc) {
		this.desc = desc;
	}
	
}
