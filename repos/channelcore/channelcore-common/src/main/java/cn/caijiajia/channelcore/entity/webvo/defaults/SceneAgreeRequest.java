package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SceneAgreeRequest extends RestFulRequestBody {
	private static final long serialVersionUID = 3516654081166682916L;

    @NotNull(message = "场景不能为空")
    @Valid
    private List<String> scenes;

    /** 用户id */
    private String userId;

    /** 用户uid */
    private String uid;

    /** 借款外部单号 */
    private String orderNo;

    /** 轻资产资方编号 */
    private String assetBank;

    /** 借款用途 */
    private String loanPurpose;

    /** 填充字段 */
    private PadFields padFields;

    /** 授信申请号 */
    private String outerCreditApplyNo;

    /**
     * 借款金额
     */
    private Integer lendAmount;
    /**
     * 借款试算流水号
     */
    private String lendToken;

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
        private PadFields amount;

        /** 借款期限 */
        private String period;

        /** 借款用途 */
        private String consumeType;

        /** 还款方式 */
        private String repaymentType;

    }
}
