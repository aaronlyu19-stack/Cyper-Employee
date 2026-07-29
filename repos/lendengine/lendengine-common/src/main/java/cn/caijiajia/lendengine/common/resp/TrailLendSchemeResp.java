package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.lendengine.common.bo.RepayPlanBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Auther: houjun
 * @Date: 2018/5/23 10:25
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrailLendSchemeResp extends LendengineBaseResp {
    private List<RepayPlanBo> repayPlans;
    private Integer totalRepayAmount;
    private Integer totalPrinciple;
    private Integer totalFee;
    private String feeRate;
    private Integer rewardAmount;
}
