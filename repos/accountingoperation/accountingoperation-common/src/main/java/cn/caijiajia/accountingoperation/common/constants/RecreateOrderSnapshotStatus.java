package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public enum RecreateOrderSnapshotStatus {
    PROCESSING("处理中"),
    FAILURE("失败"),
    SUCCESS("成功");
    private String desc;
}
