package cn.caijiajia.channelcore.difference.ppd.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PPdLendCheckResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 1121211222222311L;
    @JSONField(name = "can_loan")
    private Boolean canLoan;

    private Integer reason;

    private List<Integer> periods;

    @JSONField(name = "total_amount", serializeUsing = MoneyParser.class)
    private Integer totalAmount;

    @JSONField(name = "available_amount", serializeUsing = MoneyParser.class)
    private Integer availableAmount;

    @JSONField(name = "single_amount", serializeUsing = MoneyParser.class)
    private Integer singleAmount;

}
