package cn.caijiajia.channelcore.difference.yzf.entity.webvo.repay;

import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang.StringEscapeUtils;

import java.util.List;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class YzfDeductQueryResponse {

    private String errorCode;
    private String errorMsg;
    private Rssult result;
    private String success;

    @Builder
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Rssult{
        private String message;
    }



    @Builder
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Message{
        private String orderNo;
        private String outOrderNo;
        private String outRepayNo;
        private String processStatus;
        private String status;
        private Integer startPeriod;
        private Integer endPeriod;

        private List<RepayDetail> repayDetails;

    }


    @Builder
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayDetail{
        private String repayNo;
        private Long amount;
        private String currentStatus;
        private String repayStartTime;
        private String repayEndTime;
        private Integer period;


    }

}
