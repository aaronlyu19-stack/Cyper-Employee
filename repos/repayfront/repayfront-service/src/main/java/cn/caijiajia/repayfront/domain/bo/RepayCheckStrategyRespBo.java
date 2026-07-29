package cn.caijiajia.repayfront.domain.bo;

import lombok.*;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/07/28 11:41
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayCheckStrategyRespBo {

    private String orderNo;
    private String stagePlanNo;
    private String refusedFlag; // Y-是，N-否
}
