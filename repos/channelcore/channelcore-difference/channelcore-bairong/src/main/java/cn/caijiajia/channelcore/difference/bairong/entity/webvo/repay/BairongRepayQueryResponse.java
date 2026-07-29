package cn.caijiajia.channelcore.difference.bairong.entity.webvo.repay;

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
public class BairongRepayQueryResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 2581838436543314468L;
    private Integer status;
    private String remark;
    @JSONField(serializeUsing = MoneyParser.class)
    private int amount;
    private Long successTime;

}
