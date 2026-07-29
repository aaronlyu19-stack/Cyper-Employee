package cn.caijiajia.channelcore.difference.tckj.constants.http;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2022/11/15 17:33
 */
@Getter
@AllArgsConstructor
public enum TckjLendAuditStatusEnum {
    SUCCESS(0, "借款审核成功"),
    FAIL(1, "借款审核失败"),
    PROCESSING(2, "借款审核中"),
    SUPPLEMENTS(3, "需要增验信息"),
    AGAIN_ROUTE(4, " 重路由资方"),
    ;

    private Integer code;
    private String desc;
}
