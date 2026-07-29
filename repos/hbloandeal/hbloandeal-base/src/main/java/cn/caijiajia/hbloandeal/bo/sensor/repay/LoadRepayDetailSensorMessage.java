package cn.caijiajia.hbloandeal.bo.sensor.repay;

import lombok.*;

/**
 * Created by Terry on 2019/10/28.
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoadRepayDetailSensorMessage extends BaseRepaySensorMessage {
    private String orderNo;
}
