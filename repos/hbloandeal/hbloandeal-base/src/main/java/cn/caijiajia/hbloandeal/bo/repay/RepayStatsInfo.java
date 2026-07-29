package cn.caijiajia.hbloandeal.bo.repay;

import lombok.*;

/**
 * Created by Terry on 2019/11/12.
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayStatsInfo {
    private boolean hasPendingRepay;
    private boolean containsLightAssetRepay;
    private boolean exceeded;
    private Integer repayAmount;
    private Integer exceededAmount;
}
