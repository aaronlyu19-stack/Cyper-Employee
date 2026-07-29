package cn.caijiajia.channelcore.openapi.constant.ksqb;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 老客状态
 *
 * @author wuxiaoxing
 * @date 2024/5/9 15:55
 */
@Getter
@AllArgsConstructor
public enum KsqbRepeatCustomerState {
    INFO_COMPLETED("信息完善"),
    NEED_SUPPLE_IDENTITY("需补充身份信息"),

    ;

    private String desc;

}
