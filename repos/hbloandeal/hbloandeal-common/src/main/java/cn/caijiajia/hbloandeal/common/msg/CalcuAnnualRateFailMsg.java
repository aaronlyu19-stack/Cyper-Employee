package cn.caijiajia.hbloandeal.common.msg;

import lombok.*;

/**
 * @author shehong
 * @date 2019/9/24
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CalcuAnnualRateFailMsg {

    private String uid;

    private String cjjId;

    private String bank;

    private String repaymentWayType;

}
