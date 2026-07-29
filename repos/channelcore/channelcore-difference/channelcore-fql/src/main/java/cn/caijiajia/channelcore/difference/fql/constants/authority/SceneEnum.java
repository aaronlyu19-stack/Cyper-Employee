package cn.caijiajia.channelcore.difference.fql.constants.authority;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * @description: 场景
 * @author: xiajiyun
 * @createDate: 2023-04-06 10:50 上午
 */
@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum SceneEnum {

    LOAN_AUTHENTICATION(1, "借款鉴权"),
    REPAY_AUTHENTICATION(2, "还款鉴权"),
    ;

    private Integer value;
    private String desc;


    private static Map<Integer, SceneEnum> mappings = new HashMap<>();

    static {
        Arrays.stream(SceneEnum.values())
                .forEach(anEnum -> mappings.put(anEnum.getValue(), anEnum));

    }

    public static SceneEnum resolve(Integer businessCode) {
        return mappings.get(businessCode);
    }


}
