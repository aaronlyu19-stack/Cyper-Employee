package cn.caijiajia.lendengine.common.preloan;

import lombok.*;


/**
 * 预借款状态job实体
 *
 * @author: 郭永康
 * @date 2024-04-23 17:08
 */
@Data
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
