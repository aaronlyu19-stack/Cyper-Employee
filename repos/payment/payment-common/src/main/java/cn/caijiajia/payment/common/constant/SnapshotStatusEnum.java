package cn.caijiajia.payment.common.constant;

import lombok.Getter;

/**
 * Created by zengxiaojie on 2019/6/25.
 * 快照状态
 */
public enum SnapshotStatusEnum {

    INIT("初始化"),
    SUBMITTED("已提交"),
    DELETED("已删除");

    @Getter
    private String message;

    SnapshotStatusEnum(String message) {
        this.message = message;
    }

}
