package cn.caijiajia.accountingoperation.common.resp;

import lombok.*;

import java.util.List;

/**
 * @program accountingoperation
 * @description:
 * @author: moruihai
 * @create: 2020/03/17 10:53
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class RecreateOrderProcessInfoResp {

    private List<PipelineProcessDetail> pipelineProcessDetails;


    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PipelineProcessDetail {
        private int step;

        private String stepName;

        private String startTime;

        private String endTime;

        private String processStatus;

        private String message;

        private String taskSerial;
    }
}
