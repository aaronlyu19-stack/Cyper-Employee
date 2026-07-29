package cn.caijiajia.channelcore.difference.ppd.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PPdRepayTrialResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 121212123212121211L;
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer amount;

    private String remark;


}
