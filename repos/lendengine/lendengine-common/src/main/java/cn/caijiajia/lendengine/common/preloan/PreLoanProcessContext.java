package cn.caijiajia.lendengine.common.preloan;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 预借款放款信息
 *
 * @author: 郭永康
 * @date 2024-04-15 15:48
 **/
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PreLoanProcessContext {

    // 审核状态
    private String auditStatus;

    // 借款第四步参数
    private PreLendExecutionReq preLendExecutionReq;

    // 预借款方案(用户预借款提交数据)
    private PendingLendRequestBo pendingLendRequestBo = new PendingLendRequestBo();

    // 资金断直连模式
    private String fundLendMode;

    // 可用额度
    private Integer availableLimit;
}


