package cn.caijiajia.channelcore.difference.bairong.entity.mqdto;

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
public class BairongLendResultNotifyBo extends RestFulRequestBody {
    private static final long serialVersionUID = 2581838436543314468L;
    private Integer loanId;
    private Integer status;
    private String remark;
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer loanAmount;
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer repayAmount;
    private Long loanDate;
    private String yearRate;
    /**
     * 资金提供方名称
     */
    private String fundName;
    /**
     * 资金提供方说明
     */
    private String fundDesc;
}
