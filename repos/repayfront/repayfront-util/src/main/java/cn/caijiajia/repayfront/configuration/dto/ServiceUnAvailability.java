package cn.caijiajia.repayfront.configuration.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by zengxiaojie on 2019/07/15.
 * 服务暂不可用
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceUnAvailability {

    /**
     * 服务不可用话术
     */
    private String guideWords;

    /**
     * 服务不可用开始时间
     */
    private String startTime;

    /**
     * 服务不可用结束时间
     */
    private String endTime;

}
