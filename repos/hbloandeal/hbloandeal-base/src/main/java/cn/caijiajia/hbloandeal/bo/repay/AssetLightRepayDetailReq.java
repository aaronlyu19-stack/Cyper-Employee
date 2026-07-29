package cn.caijiajia.hbloandeal.bo.repay;

import lombok.*;

/**
 * @author shehong
 * @date 2019/3/4
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssetLightRepayDetailReq {
    String bank;

    String orderNo;

    Integer startStage;

    Integer endStage;
}
