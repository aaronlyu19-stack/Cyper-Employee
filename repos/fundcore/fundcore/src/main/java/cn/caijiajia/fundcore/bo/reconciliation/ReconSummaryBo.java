package cn.caijiajia.fundcore.bo.reconciliation;

import lombok.*;

import java.util.Date;

/**
 * @author wangyue
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReconSummaryBo {

    /**
     * 对账日期
     */
    private String summaryDate;

    /**
     * 资金方
     */
    private String fund;

    /**
     * 对账类型
     */
    private String reconType;

    /**
     * 还呗订单笔数
     */
    private Integer hbOrderCount;

    /**
     * 还呗总金额
     */
    private Long hbTotalAmount;

    /**
     * 资金方订单笔数
     */
    private Integer fundOrderCount;

    /**
     * 资金方总金额
     */
    private Long fundTotalAmount;

    /**
     * 差异订单笔数
     */
    private Integer diffOrderCount;

    /**
     * 差异金额
     */
    private Long diffAmount;

    /**
     * 对账结果 1-对账一致 0-对账不一致
     */
    private String reconResult;

    /**
     * 差异处理状态 0-待处理 1-处理中 2-已处理
     */
    private String diffProcessStatus;

    /**
     * 创建时间
     */
    private String createAt;

    /**
     * 更新时间
     */
    private String updateAt;

    /**
     * 修改时间
     */
    private Date modifyDate;

    //==========================额外返回字段=====================
    /**
     * 对账订单时间
     */
    private String summaryOrderDate;

    /**
     * 资金方掉单数
     */
    private Integer singleOutCountBank;

    /**
     * 还呗掉单数
     */
    private Integer singleOutCountHb;

    /**
     * 对账成功数
     */
    private Integer successCount;

    /**
     * 还呗总金额
     */
    private Long amountHb;

    /**
     * 资金方总金额
     */
    private Long amountBank;

}
