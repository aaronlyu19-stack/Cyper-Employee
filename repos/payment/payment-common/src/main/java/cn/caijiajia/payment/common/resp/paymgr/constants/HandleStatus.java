package cn.caijiajia.payment.common.resp.paymgr.constants;

import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2019-04-28
 */
public enum HandleStatus {

    /**
     * HandleStatus
     */
    SUCCESS("处理成功"),
    FAILURE("处理失败"),
    ;

    @Getter
    private String caption;

    HandleStatus(String caption) {
        this.caption = caption;
    }
}
