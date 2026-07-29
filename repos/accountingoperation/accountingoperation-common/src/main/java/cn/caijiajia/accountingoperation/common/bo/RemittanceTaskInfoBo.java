package cn.caijiajia.accountingoperation.common.bo;

import cn.caijiajia.accountingoperation.common.req.remittance.RemittanceStartReq;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * date 2019/8/27
 * time 下午1:54
 *
 * @author lilongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor

public class RemittanceTaskInfoBo {
    /**
     * 任务编号
     */
    private String taskNo;
    /**
     * 资金方
     */
    private String bank;
    /**
     * 放款笔数汇总
     */
    private Integer loanTimeSum;
    /**
     * 放款金额汇总
     */
    private Integer loanAmountSum;
    /**
     * 经办日期
     */
    private Date operatorDate;
    /**
     * 经办人
     */
    private String operator;
    /**
     * 审核人
     */
    private String approver;
    /**
     * 审核日期
     */
    private Date auditorDate;
    /**
     * 任务状态
     */
    private String taskStatus;

    /**
     * 发单参数和此时用的信息一致
     */
    private RemittanceStartReq remittanceStartReq;
}
