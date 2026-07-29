package cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

/**
 * @author wuxiaoxing
 * @date 2022/12/12 17:02
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SkzxLendSubmitResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 1820299838223781503L;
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
     * 合作方内部借款申请单号，多用 于问题排查
     */
    private String partnerLoanNo;

    /**
     * 结果
     * S：调用成功
     * F：调用失败，不处理其他业务数 据
     */
    private String applyResult;

    /**
     * 放款状态
     * S：成功
     * F：失败
     * P：处理中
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
     * oanStatus 失败有值
     * (通知客户失败原因)
     */
    private String reasonMsg;

}
