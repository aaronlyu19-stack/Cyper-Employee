package cn.caijiajia.feecalculator.client.bankgateway;

import lombok.*;

/**
 * @desc：
 * @date：2019-06-25 18:08
 * @author：lujie
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BanKGateWayStageOrderTrialReq {
    private String uid;
    private String bank;
    private Integer amount;
    private Integer stage;
    private String assetId;//业务类型(无缝、导流)
    private String businessType;

}
