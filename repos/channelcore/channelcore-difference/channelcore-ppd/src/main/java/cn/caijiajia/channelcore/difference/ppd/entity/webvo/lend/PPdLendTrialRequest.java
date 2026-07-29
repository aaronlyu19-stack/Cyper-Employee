package cn.caijiajia.channelcore.difference.ppd.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PPdLendTrialRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 111111212222311L;
    @JSONField(name = "order_no")
    @NotBlank(message = "订单编号不能为空")
    private String orderNo;

    @JSONField(deserializeUsing = MoneyParser.class, serializeUsing = MoneyParser.class)
    @NotNull(message = "用户选择的金额不能为空")
    private Integer amount;

    @JSONField(name = "loan_type")
    @NotNull(message = "借款类型不能为空")
    private Integer loanType;

    @JSONField(name = "peroid_no")
    @NotNull(message = "用户选择的期数不能为空")
    private Integer peroidNo;

    @JSONField(name = "term_unit")
    @NotNull(message = "期限单位不能为空")
    private Integer termUnit;

    @NotNull(message = "用户借款期限不能为空")
    private Integer term;

    private String assetType;

}
