package cn.caijiajia.accountingoperation.common.constants;


import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
public enum RemarkEnum {

    FAILED_ORDER_REBUILD("失败订单重建");

    @Getter
    private String desc;
}
