package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class YzfWithHoldResultResp extends DefaultResponseBody {
    private static final long serialVersionUID = 412143081233766510L;

    private String orderNo;
    private String deductSeqNo;
    private List<RepayDetail> repayDetails;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RepayDetail{
        private Integer stageNo;
        private Long repayAmount;
        private String currentStatus;
    }

}
