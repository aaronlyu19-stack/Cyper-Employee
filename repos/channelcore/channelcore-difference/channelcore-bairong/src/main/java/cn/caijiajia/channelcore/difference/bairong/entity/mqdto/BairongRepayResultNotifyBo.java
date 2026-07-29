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
public class BairongRepayResultNotifyBo extends RestFulRequestBody {
    private static final long serialVersionUID = 2581838436543314468L;
    private Integer loanId;
    private String swiftNumber;
    /**
     * 8001-还款成功
     * 8003-还款失败
     */
    private Integer status;
    /**
     * 1-主动还款
     * 2-自动批扣
     * 3-线下还款
     * 4-其他
     */
    private Integer repaymentType;
    private String periods;
    private String remark;
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer amount;
    private Long successTime;
}
