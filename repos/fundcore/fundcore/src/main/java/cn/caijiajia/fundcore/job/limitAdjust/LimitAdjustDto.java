package cn.caijiajia.fundcore.job.limitAdjust;

import lombok.*;

import java.util.List;

/**
 * 调额dto
 *
 * @author liuhai
 * @date 2025/06/17
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class LimitAdjustDto {
    private String bank;
    private List<String> uidList;
    private String startDate;
    private String endDate;
    private Integer segmentDays;
}
