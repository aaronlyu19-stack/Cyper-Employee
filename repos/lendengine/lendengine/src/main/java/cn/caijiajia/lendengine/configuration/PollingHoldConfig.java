package cn.caijiajia.lendengine.configuration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PollingHoldConfig {

    private Integer maxHoldDays = 3;

    private Integer intervalDays = 1;       //间隔触发切换订单的天数  1天

    private Integer dayOfHours = 8;

    private Integer hourOfMinutes = 0;

    private Integer minuteOfSecond = 0;

}
