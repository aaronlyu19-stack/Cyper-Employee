package cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend;

import cn.caijiajia.channelcore.difference.skzx.entity.webvo.equity.MemBenefits;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.equity.ServiceFeePlanInfo;
import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2022/12/13 10:13
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SkzxLendQueryResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 2009676982342070332L;
    /**
     * 用户 ID
     * 智信引擎分配的合作方用户 ID
     */
    private String userId;

    /**
     * 申请单号
     * 同入参 申请单号
     */
    private String loanApplyNo;

    /**
     * 合作方借款流水
     * 合作方内部借款申请单号，多用于问题排查
     */
    private String partnerLoanNo;

    /**
     * 结果
     * S：查询成功
     * F：查询失败
     * U：该申请号不存在(掉单)
     */
    private String applyResult;

    /**
     * 放款状态
     * S:成功
     * F:失败
     * P:处理中
     */
    private String loanStatus;

    /**
     * 原因码
     * loanStatus 失败必填：
     * ICE3699 审核不通过
     * ICE3698 通道失败
     */
    private String reasonCode;

    /**
     * 原因描述
     * loanStatus 失败有值
     * (通知客户失败原因)
     */
    private String reasonMsg;

    /**
     * 借据信息
     * 放款成功有值
     */
    private LoanInfo loanInfo;

    /**
     * 还款计划
     * 放款成功有值
     */
    private List<PlanInfo> planInfoList;

    /**
     * 协议参数
     * 放款成功有值
     */
    private List<Agreement> agreementList;

    /**
     * 权益信息
     * checkModel = OB 放款成功时必填
     */
    private MemBenefits memBenefits;

    /**
     * 权益还款计划
     * 放款成功且 checkModel = OB下必填
     */
    private List<ServiceFeePlanInfo> serviceFeePlanInfoList;
}
