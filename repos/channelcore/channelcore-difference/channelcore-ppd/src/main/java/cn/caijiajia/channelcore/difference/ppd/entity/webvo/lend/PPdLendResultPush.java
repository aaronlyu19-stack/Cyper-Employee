package cn.caijiajia.channelcore.difference.ppd.entity.webvo.lend;

import java.util.Map;
import com.alibaba.fastjson.annotation.JSONField;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.utils.MoneyParser;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PPdLendResultPush extends RestFulRequestBody {
	private static final long serialVersionUID = 2898146079691006026L;
	/** 订单编号 **/
	@JSONField(name = "order_no")
    private String orderNo;
	/** 借据号 **/
    @JSONField(name = "loan_no")
    private String loanNo;
    /** 订单状态 **/
    @JSONField(name = "order_status")
    private Integer orderStatus;
    /** 资产类型 **/
    @JSONField(name = "asset_type")
    private Integer assetType;
    /** 资产状态 **/
    @JSONField(name = "asset_status")
    private Map<String,Object> assetStatus;    
    /** 订单子状态 **/
    @JSONField(name = "sub_status")
    private Integer subStatus;
    /** 放款金额 **/
    @JSONField(name = "loan_amount", serializeUsing = MoneyParser.class)
    private Long loanAmount;
    /** 放款期数 **/
    @JSONField(name = "loan_period")
    private Integer loanPeriod;
    /** 订单变更时间 **/
    @JSONField(name = "update_time")
    private Long updateTime;
    /** 放款时间（必须到秒） **/
    @JSONField(name = "loan_time")
    private Long loanTime;
    /** 失败原因 **/
    @JSONField(name = "reason")
    private String reason;
    /** 附加产品订单编号 **/
    @JSONField(name = "add_product_order_no")
    private String addProductOrderNo;
    /** 可再次申请时间 **/
    @JSONField(name = "can_apply_time")
    private Long canApplyTime;
    /** 备注信息 **/
    @JSONField(name = "remark")
    private String remark;
    
}


