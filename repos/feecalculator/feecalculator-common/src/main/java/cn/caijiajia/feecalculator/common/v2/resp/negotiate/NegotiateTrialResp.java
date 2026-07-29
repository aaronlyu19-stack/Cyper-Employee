package cn.caijiajia.feecalculator.common.v2.resp.negotiate;

import cn.caijiajia.feecalculator.common.v2.bo.NegotiateStagePlan;
import lombok.*;

import java.util.List;

/**
 * @author 1+7
 * @date 2023/11/23 下午3:43
 */
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class NegotiateTrialResp {

    private String uid;

    private Integer negotiateAmount;

    private List<NegotiateStagePlan> negotiateStagePlanList;
}
