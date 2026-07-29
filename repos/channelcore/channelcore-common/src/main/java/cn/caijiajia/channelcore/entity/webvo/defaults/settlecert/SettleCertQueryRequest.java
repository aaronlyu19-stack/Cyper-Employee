package cn.caijiajia.channelcore.entity.webvo.defaults.settlecert;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 结清证明查询请求
 *
 * @author liuchenglong
 * @date 2025-09-03 11:05
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class SettleCertQueryRequest extends RestFulRequestBody {
    private static final long serialVersionUID = -1075208439906474496L;

    /**
     * 申请流水号
     */
    private String applySerial;

    /**
     * 借款流水号
     */
    private String channelLendSerial;

    /**
     * 渠道订单号
     */
    private String channelLoanId;

}
