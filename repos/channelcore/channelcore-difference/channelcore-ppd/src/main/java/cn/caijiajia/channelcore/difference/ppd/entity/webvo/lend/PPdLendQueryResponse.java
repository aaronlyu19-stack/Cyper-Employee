package cn.caijiajia.channelcore.difference.ppd.entity.webvo.lend;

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
public class PPdLendQueryResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 111345222222311L;
    @JSONField(name = "order_no")
    private String orderNo;

    @JSONField(name = "loan_no")
    private String loanNo;

    @JSONField(name = "order_status")
    private Integer orderStatus;

    @JSONField(name = "asset_type")
    private Integer assetType;

    @JSONField(name = "asset_status")
    private String assetStatus;

    @JSONField(name = "sub_status")
    private Integer subStatus;

    @JSONField(name = "loan_amount", serializeUsing = MoneyParser.class)
    private Integer loanAmount;

    @JSONField(name = "loan_period")
    private Integer loanPeriod;

    @JSONField(name = "update_time")
    private Long updateTime;

    private String reason;

    @JSONField(name = "add_product_order_no")
    private String addProductOrderNo;

    @JSONField(name = "can_apply_time")
    private Long canApplyTime;

    private String remark;

}
