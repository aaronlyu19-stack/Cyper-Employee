package cn.caijiajia.fundcore.bo.clearing;


import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author MJC
 * @create 2021/9/8 
 * @desc 二清 还款对账
 **/
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class ClearingRepayReconBo {
    /**
     * 借据号
     */
    private String transId;

    /**
     * 还款流水号
     */
    private String repayNo;

    /**
     * 交易日期
     */
    private Date transDate;
    /**
     * 期数
     */
    private String stage;
    /**
     * 原始字符串
     */
    private String originData;

    /**
     * 订单号
     */
    private String stageOrder;

    /**
     * 实打标 compensatory "应代偿" buyback "应回购" claim "应理赔"
     */
    private String actualLabel;

    /**
     * 资方状态
     */
    private ClearingRepayPlanStatusEnum fundStatus;

    /**
     * 交易金额项 实结
     */
    private RepayPlanAmountItemBo repayPlanAmountItem;

}
