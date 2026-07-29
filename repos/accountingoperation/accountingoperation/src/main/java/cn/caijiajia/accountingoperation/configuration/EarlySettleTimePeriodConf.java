package cn.caijiajia.accountingoperation.configuration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 可提前结清时间范围
 *
 * @author GengZhuozhuo
 * @date 2019-04-28
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EarlySettleTimePeriodConf {
    private Integer beginHour;
    private Integer endHour;
}
