package cn.caijiajia.channelcore.difference.yzf.entity.mqdto;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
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
public class YzfRepayResultPushBo extends RestFulRequestBody {
	private static final long serialVersionUID = 4521126561831213730L;
    private String repayNo;

    @JSONField(serializeUsing = MoneyParser.class)
    private Integer totalAmount;

    @JSONField(serializeUsing = MoneyParser.class)
    private Integer actualAmount;

    @JSONField(serializeUsing = MoneyParser.class)
    private Integer couponAmount;

    private String repayStatus;

    private String failReason;

    private String failCode;

    private String repayTime;
}
