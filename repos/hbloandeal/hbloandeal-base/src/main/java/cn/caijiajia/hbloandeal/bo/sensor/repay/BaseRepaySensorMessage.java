package cn.caijiajia.hbloandeal.bo.sensor.repay;

import cn.caijiajia.hbloandeal.bo.sensor.BaseSensorMessage;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Created by Terry on 2019/10/25.
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class BaseRepaySensorMessage extends BaseSensorMessage {
    private RepayFrom repayFrom;

    public enum RepayFrom {
        PACK_REPAY, DETAIL_REPAY
    }
}
