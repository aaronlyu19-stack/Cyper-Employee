package cn.caijiajia.paymentengine.common.enums;

import lombok.Getter;

/**
 * @description: try绑卡返回结果
 * @author: wuqingwu
 * @create: 2021/12/02 14:37
 */
public enum ChannelBindCardResult {

    PROCESS("处理中"),
    SUCCESS("成功"),
    FAILED("失败");

    @Getter
    private String caption;

    ChannelBindCardResult(String caption) {
        this.caption = caption;
    }

    public boolean isSuccessStatus() {
        return SUCCESS.equals(this);
    }
    public boolean isFailedStatus() {
        return FAILED.equals(this);
    }
    public boolean isFinishedStatus() {
        return SUCCESS.equals(this) || FAILED.equals(this);
    }
}
