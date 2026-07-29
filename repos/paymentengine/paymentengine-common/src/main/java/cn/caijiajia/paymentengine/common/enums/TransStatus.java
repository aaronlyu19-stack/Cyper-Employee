package cn.caijiajia.paymentengine.common.enums;

import lombok.Getter;

/**
 * @description: 绑卡状态
 * @author: wuqingwu
 * @create: 2021/11/02 16:11
 */
public enum TransStatus {
    INIT("受理成功"),
    ABORT("绑卡提交失败"),
    PROCESSING("处理中"),
    SUCCESS("绑卡成功"),
    FAILURE("绑卡失败");

    @Getter
    private String caption;

    TransStatus(String caption) {
        this.caption = caption;
    }


    public boolean isFinishedStatus() {
        return SUCCESS.equals(this) || FAILURE.equals(this) || ABORT.equals(this);
    }
    public boolean isSuccessStatus() {
        return SUCCESS.equals(this);
    }

    public boolean isCompleteStatus() {
        return SUCCESS.equals(this) || FAILURE.equals(this);
    }
}
