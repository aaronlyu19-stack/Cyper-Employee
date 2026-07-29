package cn.caijiajia.lendengine.constant;

import lombok.Getter;

/**
 * @Auther: houjun
 * @Date: 2018/5/22 17:34
 * @Description:
 */
public enum TransStatusType {
    LEND_SUCCESS("借款成功"), LEND_UNKNOWN("借款处理中"), LEND_FAILED("借款失败");

    @Getter
    private String caption;

    TransStatusType(String caption) {
        this.caption = caption;
    }

}
