package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public enum RecreateRecordStatus {
    ERROR("错误"),
    SUCCESS("成功");
    private String desc;
}
