package cn.caijiajia.channelcore.difference.didi.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanResponse;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class DidiPlanResponse extends DefaultResponseBody {
    private static final long serialVersionUID = -6151838436543314468L;
    private List<RepayPlanResponse> repayPlanResponses;


}
