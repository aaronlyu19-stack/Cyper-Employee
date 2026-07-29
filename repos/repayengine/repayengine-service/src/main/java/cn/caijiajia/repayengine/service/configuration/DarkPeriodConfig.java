package cn.caijiajia.repayengine.service.configuration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author chencheng
 * @date 2018/1/22
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DarkPeriodConfig {
    private String guideWords;
    private String nightStartTime;
    private String morningEndTime;
}
