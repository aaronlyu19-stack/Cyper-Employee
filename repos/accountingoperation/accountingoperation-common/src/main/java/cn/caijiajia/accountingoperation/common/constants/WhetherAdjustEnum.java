package cn.caijiajia.accountingoperation.common.constants;


import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum WhetherAdjustEnum {

    ADJUST("调账"),
    NO_ADJUST("不调账");

    private String desc;
}
