package cn.caijiajia.accountingoperation.common.constants;


import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum RefundType {
    SINGLE_REFUND("单笔","accountingoperation_refund_single"),
    BATCH_REFUND("批量","accountingoperation_refund_batch"),
    COMPENSATION_REFUND("补偿","accountingoperation_refund_compensation"),
    ;
    private String desc;
    private String seqName;
}
