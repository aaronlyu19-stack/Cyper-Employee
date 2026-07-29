package cn.caijiajia.channelcore.difference.tcfq.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wangtaotao
 */
@Data
@NoArgsConstructor
public class TcfqRepayTrialResponse extends DefaultResponseBody {

    private static final long serialVersionUID = -3887664528290532624L;
    /**
     * 合作方用户号
     */
    private String userId;
    /**
     * 第三方订单号
     */
    private String thirdOrderNo;
    /**
     * 应还总额/分
     */
    private int amount;
    /**
     * 应还本金/分
     */
    private int principal;
    /**
     * 应还利息/分
     */
    private int fee;
    /**
     * 应还担保费/分
     */
    private int warrantyFee = 0;
    /**
     * 应还罚息/分
     */
    private int interest = 0;
    /**
     * 应还滞纳金/分
     */
    private int lateFee = 0;
    /**
     * 应还提前结清违约金/分
     */
    private int prepaymentFee = 0;
    /**
     * 费用明细注意：此字段内容金额单位为（元）
     */
    private String remark;
}
