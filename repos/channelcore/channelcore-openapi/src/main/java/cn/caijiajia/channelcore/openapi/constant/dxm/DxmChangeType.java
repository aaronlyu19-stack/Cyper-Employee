package cn.caijiajia.channelcore.openapi.constant.dxm;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * @author wuxiaoxing
 * @date 2023/8/2 16:59
 */
@Getter
@AllArgsConstructor
public enum DxmChangeType {
    OVERDUE(1, "逾期跑批（含宽限期内）"),
    REDUCE(2, "人工减免"),
    ACCOUNT_FIX(3, "账务修复"),
    ;

    private Integer code;
    private String desc;

    public static DxmChangeType valueFrom(Integer code) {
        return Arrays.stream(DxmChangeType.values())
                .filter(e -> e.getCode().equals(code))
                .findFirst()
                .orElse(null);
    }

}
