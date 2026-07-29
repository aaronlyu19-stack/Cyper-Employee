package cn.caijiajia.channelcore.difference.skzx.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

/**
 * @author wuxiaoxing
 * @date 2022/12/13 10:33
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SkzxRepayTrialResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 5028464224584741619L;
    /**
     * 用户 ID
     * 智信引擎分配的合作方用户 ID
     */
    private String userId;

    /**
     * 试算申请单号
     * 智信引擎还款申请单号
     */
    private String repayApplyNo;

    /**
     * 结果
     * S 成功 F 失败
     */
    private String result;

    /**
     * 原因码
     */
    private String reasonCode;

    /**
     * 原因描述
     * 失败有值
     */
    private String reasonMsg;

    /**
     * 金额描述
     * 对金额明细的补充说明， 会在前 端展示给用户
     * 如 总还 xxx,其中包括 xxx
     */
    private String amtGuide;

    /**
     * 应还总额
     * result 成功有值， 没有此费用 项，则为 0
     */
    @Builder.Default
    private String totalAmt = "0.00";

    /**
     * 应还本金
     * result 成功有值， 没有此费用 项，则为 0
     */
    @Builder.Default
    private String prinAmt = "0.00";

    /**
     * 应还利息
     * result 成功有值， 没有此费用 项，则为 0
     * 如有减免金额，该字段为减免后 的金额
     */
    @Builder.Default
    private String intAmt = "0.00";

    /**
     * 应还罚息
     * result 成功有值， 没有此费用 项，则为 0
     */
    @Builder.Default
    private String ointAmt = "0.00";

    /**
     * 应还手续费
     * 提前结清手续费等
     * result 成功有值， 没有此费用 项，则为 0
     */
    @Builder.Default
    private String feeAmt = "0.00";

    /**
     * 应还违约金
     * result 成功有值， 没有此费用 项，则为 0
     */
    @Builder.Default
    private String lateFeeAmt = "0.00";

    /**
     * 其他应还
     * 再贷服务费等
     * result 成功有值， 没有此费用 项，则为 0
     */
    @Builder.Default
    private String otherAmt = "0.00";

    /**
     * 担保费
     * result 成功有值， 没有此费用 项，则为 0
     */
    @Builder.Default
    private String guaranteeAmt = "0.00";

    /**
     * 咨 询 费 ( 担 保)
     * result 成功有值， 没有此费用 项，则为 0
     */
    @Builder.Default
    private String adviceAmt = "0.00";

    /**
     * 保险费
     * result 成功有值， 没有此费用 项，则为 0
     */
    @Builder.Default
    private String insureAmt = "0.00";

    /**
     * 减免金额
     * result 成功有值， 没有此费用 项，则为 0
     */
    @Builder.Default
    private String deductAmt = "0.00";

    /**
     * 鉴权代码
     * 用于绑卡补鉴权，直接返回repayApplyNo
     */
    private String certificationCode;
}
