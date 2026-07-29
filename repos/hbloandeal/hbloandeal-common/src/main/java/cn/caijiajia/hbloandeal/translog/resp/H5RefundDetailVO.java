package cn.caijiajia.hbloandeal.translog.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class H5RefundDetailVO {


    private String repayStatus;

    private String repayStatusDesc;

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
    private String refundType;

    /**
     * 还款时间 2016.02.22
     */
    private String refundDate;

    /**
     * 借款金额
     */
    private String principal;

    /**
     * h5不支持多笔订单还款，所以只有一个订单
     */
    private String orderNo;


    private List<RefundVO> refundVOList;


}
