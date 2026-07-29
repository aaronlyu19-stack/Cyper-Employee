package cn.caijiajia.payment.bo.allinpay;

import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@AllArgsConstructor
@Getter
public enum AllInPayRespEnum {

    /**
     * AllInPayRespEnum
     */
    SUCCESS(Lists.newArrayList(0000), "成功"),
    UNKNOWN(Lists.newArrayList(2000, 2007, 2008, 0001, 1000, 1001, 1002, 1108), "中间状态"),
    FAIL(Lists.newArrayList(3043), "失败"),
    FASTTRXRET_UNKNOWN(Lists.newArrayList(2000, 2007, 2008), "需要发起交易查询"),
    ;


    private List<Integer> codes;
    private String desc;
}

