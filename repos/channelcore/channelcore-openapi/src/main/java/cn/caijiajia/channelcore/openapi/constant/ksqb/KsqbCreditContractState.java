package cn.caijiajia.channelcore.openapi.constant.ksqb;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 授信状态
 *
 * @author wuxiaoxing
 * @date 2024/5/9 15:55
 */
@Getter
@AllArgsConstructor
public enum KsqbCreditContractState {
    ACTIVE("正常"),
    EXPIRED("失效"),
    FROZEN("冻结"),
    ;

    private String desc;

}
