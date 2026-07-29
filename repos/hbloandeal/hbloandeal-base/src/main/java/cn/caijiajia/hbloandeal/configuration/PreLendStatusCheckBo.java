package cn.caijiajia.hbloandeal.configuration;

import lombok.*;

/**
 * 预借款状态job实体
 *
 * @author gyk
 * @date 2022/10/10 10:12 AM
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PreLendStatusCheckBo {

    private String startDateStr;

    private String limit;

    private Integer preLoanExpireDay;

    private Integer noOrderNoEndCount = 30;

    private Integer noOrderNoStartCount = 1;
}
