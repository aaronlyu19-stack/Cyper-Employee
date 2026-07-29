package cn.caijiajia.repayfront.constants;

import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2020/2/26
 */
public enum TradeStatus {

    /**
     * TradeStatus
     */
    SUCCESS("成功"),
    FAILURE("失败"),
    PROCESSING("处理中"),
    ;

    @Getter
    private String caption;

    TradeStatus(String caption) {
        this.caption = caption;
    }
}
