package cn.caijiajia.channelcore.difference.zhongan.entity.webvo.contract;

import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganRequestBody;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZhonganSceneAgreeRequest extends ZhonganRequestBody {

    private static final long serialVersionUID = 3121212333177101L;

    @NotBlank(message = "场景不能为空")
    /**
     * register	注册
     * bindDebitCard	绑卡
     * credit	授信
     * preLoan	预借款
     * loan	借款
     * loanSuccess	借款成功
     * creditEnhancement	增信
     * fundRoute	资金匹配
     *
     * 多场景逗号隔开
     *
     * */
    private String scene;

    /** 借款用途 */
    private String loanPurpose;

    /** 借款外部单号 */
    private String loanOuterNo;

    /** 授信申请号 */
    private PadFields padFields;

    /** 授信申请号 */
    private String outerCreditApplyNo;


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static final class PadFields{

        /** 借款人姓名 */
        private String borrower;

        /** 借款人身份证 */
        private String borrowerIdNo;

        /** 借款金额 */
        private String amount;

        /** 借款期限 */
        private String period;

        /** 借款用途 */
        private String consumeType;

        /** 还款方式 */
        private String repaymentType;

    }

}
