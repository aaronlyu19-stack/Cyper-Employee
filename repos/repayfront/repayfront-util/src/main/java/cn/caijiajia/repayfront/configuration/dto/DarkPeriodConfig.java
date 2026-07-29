package cn.caijiajia.repayfront.configuration.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DarkPeriodConfig {

    /**
     * 黑暗期引导语
     */
    private String guideWords;

    /**
     * 黑暗期早上开始时间
     */
    private String morningEndTime;

    /**
     * 黑暗期晚上结束时间
     */
    private String nightStartTime;

}
