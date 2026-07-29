package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.lendengine.common.bo.RepayPlanBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Auther: houjun
 * @Date: 2018/5/19 14:11
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetUserLendDataResp extends LendengineBaseResp {
    private String bizType;
    private String lendCardId;
    private Integer maxLendAmount;
    private String assetBank;
    private String assetProductId;
    private List<Integer> stages;
    private Integer currentStage;
    private Integer lendAmount;
    private String feeType;
    private String feeRate;

    private List<RepayPlanBo> repayPlans;
    private Integer totalRepayAmount;
    private Integer totalPrinciple;
    private Integer totalFee;
    private Integer rewardAmount;


}
