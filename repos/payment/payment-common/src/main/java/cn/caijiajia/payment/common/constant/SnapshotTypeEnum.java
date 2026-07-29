package cn.caijiajia.payment.common.constant;

import lombok.Getter;

/**
 * Created by zengxiaojie on 2019/6/25.
 * 快照类型
 */
public enum SnapshotTypeEnum {

    BIZ_CODE("bizCode维护");

    @Getter
    private String message;

    SnapshotTypeEnum(String message) {
        this.message = message;
    }

}
