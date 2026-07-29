package cn.caijiajia.channelcoreapi.constants.card;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * 绑卡签约状态
 *
 * @author 黄士民
 * @date 2025/2/12 15:40
 */
@Getter
@AllArgsConstructor
public enum SignStatus {

    /**
     * 成功
     */
    S("绑卡签约成功",true),
    F("绑卡签约失败",true),
    P("绑卡签约处理中",false),


    ;

    private final String desc;
    private final boolean finalStatus;

    private static final Map<String, SignStatus> statusMap = new HashMap<>();

    static {
        Arrays.stream(SignStatus.values()).forEach(e -> {
            statusMap.put(e.name(), e);
        });
    }


    public static SignStatus getSignStatusEnum(String code) {
        return statusMap.get(code);
    }
}
