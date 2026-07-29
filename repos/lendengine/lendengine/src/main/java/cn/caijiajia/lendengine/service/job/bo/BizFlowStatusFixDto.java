package cn.caijiajia.lendengine.service.job.bo;

import lombok.Data;

import java.time.ZonedDateTime;

/**
 * @author limingliang
 */
@Data
public class BizFlowStatusFixDto {

    private ZonedDateTime startTime;

    private ZonedDateTime endTime = ZonedDateTime.now().minusMinutes(10);

    private int intervalDay = 3;
}
