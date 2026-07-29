package cn.caijiajia.payment.common.constant.inner;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

/**
 * 还款同步、异步标示
 *
 * @author GengZhuozhuo
 * @date 2020-07-15
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum AsyncFlag {

    ASYNC("async", "异步"),

    SYNC("sync", "同步")
    ;

    private String code;

    private String desc;

    /**
     * code 转 AsyncFlag
     *
     * @param code
     * @return
     */
    public static AsyncFlag getCode2AsyncFlag(String code) {
        if (StringUtils.isBlank(code)) {
            return null;
        }

        AsyncFlag[] asyncFlags = AsyncFlag.values();
        for (int i = 0; i < asyncFlags.length; i++) {
            AsyncFlag asyncFlag = asyncFlags[i];
            if (asyncFlag.getCode().equals(code)) {
                return asyncFlag;
            }
        }
        return null;
    }
}
