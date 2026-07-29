package cn.caijiajia.fundcore.bo.reconciliation;

import cn.caijiajia.fundcore.annotation.ArrayMappingBean;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Created by zhanghao on 2019/8/1.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MucfcRepayFileBo {

    /**
     * 订单号
     */
    @ArrayMappingBean
    private String orderNo;

    /**
     * 还款日
     */
    @ArrayMappingBean
    private String repayTime;

    /**
     * 还款期数--次字段不准确
     */
    @ArrayMappingBean
    private String repayStage;

    /**
     * 还款本金（单位：元）
     */
    @ArrayMappingBean
    private String paidPrinAmt;

    /**
     * 还款利息（单位：元）
     */
    @ArrayMappingBean
    private String paidIntAmt;

    /**
     * 还款罚息（单位：元）
     */
    @ArrayMappingBean
    private String paidOvdIntAmt;

    /**
     * 还款结果（0-还款成功，1-还款失败，2-已还款）
     */
    @ArrayMappingBean
    private String repayStatus;

    /**
     * 扣款类型(1-正常还 2-提前部分还 3-提前结清 4-担保或保险代偿 5-逾期还)
     */
    @ArrayMappingBean
    private String repayType;

    /**
     * 还款结果说明
     */
    @ArrayMappingBean
    private String repayResultDesc;

}
