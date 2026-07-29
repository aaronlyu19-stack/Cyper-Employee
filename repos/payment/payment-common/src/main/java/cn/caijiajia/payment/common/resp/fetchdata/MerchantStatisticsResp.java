package cn.caijiajia.payment.common.resp.fetchdata;

import cn.caijiajia.payment.common.constant.PayStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2019/12/6
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MerchantStatisticsResp {

    private PayStatus status;

    /**
     * 交易数量
     */
    private Long transCount;

    /**
     * 交易金额「单位分」
     */
    private Long transAmountSum;
}
