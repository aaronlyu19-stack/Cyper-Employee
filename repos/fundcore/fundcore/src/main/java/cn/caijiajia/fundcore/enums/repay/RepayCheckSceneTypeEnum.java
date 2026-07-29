package cn.caijiajia.fundcore.enums.repay;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 线上扣款规则，按照常见的类型，排序校验
 *
 * Created by huangshimin on 2024/2/19.
 */
@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum RepayCheckSceneTypeEnum {

    BASIS_CHECK(6, "基础校验（状态/切扣时间等校验）"),
    ANY_REPAY(7, "灵活还款金额校验配置"),
    NORMAL_REPAY(8, "正常还款（还款日还款）"),
    REPAY_ADVANCE(9, "提前还当期"),
    EARLY_SETTLE(10, "提前结清"),
    OVERDUE_REPAY(11, "逾期还款"),
    MULTI_EARLY_REPAY(12, "多期提前还款"),
    DEDUCT_CHANNEL(13, "协议号校验"),



    ;
    private int sort;
    private String msg;




    ;
}
