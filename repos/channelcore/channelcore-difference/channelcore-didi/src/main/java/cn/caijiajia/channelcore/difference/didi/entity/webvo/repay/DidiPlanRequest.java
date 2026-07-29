package cn.caijiajia.channelcore.difference.didi.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanRequest;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DidiPlanRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 5343948126009563628L;

    List<RepayPlanRequest> repayPlanRequests;
}
