package cn.caijiajia.channelcore.difference.ppd.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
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
public class PPdAdjustlimitAndFeeNotifyBo extends RestFulRequestBody {
    private static final long serialVersionUID = 2898146079691006026L;
    @JSONField(name = "order_no")
    private String orderNo;
    @JSONField(name = "amount_change_type")
    private String amountChangeType;
    @JSONField(name = "original_total_amount", serializeUsing = MoneyParser.class)
    private Integer originalTotalAmount;
    @JSONField(name = "current_total_amount", serializeUsing = MoneyParser.class)
    private Integer currentTotalAmount;
    @JSONField(name = "available_amount", serializeUsing = MoneyParser.class)
    private Integer availableAmount;
    @JSONField(name = "min_available_amount", serializeUsing = MoneyParser.class)
    private Integer minAmount;
    @JSONField(name = "rate_change_type")
    private String rateChangeType;
    @JSONField(name = "original_rate")
    private String originalRate;
    @JSONField(name = "current_rate")
    private String currentRate;
    @JSONField(name = "periods")
    private List<Integer> periods;
}


