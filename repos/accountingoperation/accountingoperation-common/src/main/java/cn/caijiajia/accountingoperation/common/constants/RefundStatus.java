package cn.caijiajia.accountingoperation.common.constants;


import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
public enum RefundStatus {
    INIT("初始"),
    AUDITING("审批中"),
    APPROVED("通过"),
    REJECTED("拒绝"),
    ;
    @Getter
    private String desc;
}
