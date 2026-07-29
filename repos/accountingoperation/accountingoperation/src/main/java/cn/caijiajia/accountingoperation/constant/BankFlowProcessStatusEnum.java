package cn.caijiajia.accountingoperation.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BankFlowProcessStatusEnum {

    INIT("初始状态"),
    FINISHED("处理完成"),
    REMOVED("剔除"),
    EXCEPTION("异常"),
    EXISTED("已存在");

    private String desc;

}
