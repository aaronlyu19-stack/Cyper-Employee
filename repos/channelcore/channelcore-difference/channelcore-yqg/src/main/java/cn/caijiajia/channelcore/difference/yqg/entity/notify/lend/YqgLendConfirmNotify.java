package cn.caijiajia.channelcore.difference.yqg.entity.notify.lend;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

/**
 * @author wuxiaoxing
 * @date 2023/5/25 18:11
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YqgLendConfirmNotify extends RestFulResponseBody {

    private static final long serialVersionUID = 7693582862365890417L;
    /**
     * 授信编号
     */
    @JSONField(name = "credit_no")
    private String creditNo;

    /**
     * 机构订单编号
     */
    @JSONField(name = "agency_order_no")
    private String agencyOrderNo;

    /**
     * 选择金额
     */
    @JSONField(name = "amount",serializeUsing = MoneyParser.class)
    private Integer amount;

    /**
     * 选择期限
     */
    @JSONField(name = "period")
    private Integer period;

    /**
     * 借款确认时间
     */
    @JSONField(name = "process_time")
    private Long processTime;

    /**
     * 备注信息
     */
    @JSONField(name = "remark")
    private String remark;

}
