package cn.caijiajia.hbloandeal.translog.resp;

import cn.caijiajia.hbloandeal.common.bo.ColorVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Created by qmac on 17/4/25.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RefundDetailVO {

    /**
     * 还款金额
     */
    private String refundAmount;

    /**
     * 支付方式 招商银行(1234)
     */
    private String payType;

    /**
     * 还款方式  主动还款，被动还款
     */
    private ColorVO refundType;

    /**
     * 还款时间 2016.02.22
     */
    private String refundDate;

    private List<RefundVO> refundVOList;


}
