package cn.caijiajia.accountingoperation.bo.reserverepay;

import lombok.Data;

import java.util.Date;

/**
 * @description: 订单分期排序Bo
 * @author: xiajiyun
 * @createDate: 2021-11-02 7:59 下午
 */
@Data
public class OrderNoPlanSortBo {

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 分期号
     */
    private String planNo;

    /**
     * 还款日期
     */
    private Date repayDate;

    /**
     * 排序值，升序，数值越小排前面
     */
    private Integer sort;
}
