package cn.caijiajia.hbloandeal.bo.loan;

import lombok.*;

/**
 * Created by chencheng on 2018/1/22.
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DarkPeriodConfig {
    private String guideWords;
    private String nightStartTime;
    private String morningEndTime;
}
