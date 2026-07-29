package cn.caijiajia.channelcoreapi.constants.contract;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 协议场景枚举
 *
 * @author 黄士民
 * @date 2025/3/4 18:13
 */
@Getter
@AllArgsConstructor
public enum ContractScene {

    /**
     * 贷前
     */
    APPLY_STEP("申请环节"),
    LOAN_STEP("借款环节"),
    REGISTER_STEP("注册环节"),
    BINDCARD_STEP("绑卡环节"),
    FUSE_STEP("熔断参数环节"),

    /**
     * 贷后
     */
    USER_BANK_AREA("用户所选择过资方区域地址"),
    CHANNEL_ADD_INFO("渠道补充信息"),
    CHANNEL_CHECK("API渠道校验"),
    CREDIT_APPLY("授信申请"),
    LEND("借款"),
    BIND_CARD("绑卡"),
    ;

    private final String desc;

    /**
     * 根据描述获取枚举
     *
     * @param desc 描述
     * @return 枚举
     */
    public static ContractScene getByDesc(String desc) {
        for (ContractScene value : values()) {
            if (value.getDesc().equals(desc)) {
                return value;
            }
        }
        return null;
    }
}
