package cn.caijiajia.channelcore.openapi.constant.htjr;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 授信状态
 *
 * @author xiayu
 * @date 2024/5/9 15:55
 */
@Getter
@AllArgsConstructor
public enum HtjrCreditContractState {
    ACTIVE("正常"),
    EXPIRED("失效"),
    FREEZE("冻结"),
    ;

    private String desc;

}
