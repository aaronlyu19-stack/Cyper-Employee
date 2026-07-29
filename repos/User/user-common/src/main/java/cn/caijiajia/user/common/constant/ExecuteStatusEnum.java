package cn.caijiajia.user.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author gaolong
 * @date 2020/2/27
 */
@Getter
@AllArgsConstructor
public enum ExecuteStatusEnum {

    SUCCESS("成功"),
    FAILED("失败"),
    PROCESSING("处理中");

    private String desc;

    public static ExecuteStatusEnum changeExecuteStatusEnum(String type) {
        for (ExecuteStatusEnum statusEnum : ExecuteStatusEnum.values()) {
            if (statusEnum.name().equals(type)) {
                return statusEnum;
            }
        }
        return null;
    }

}
