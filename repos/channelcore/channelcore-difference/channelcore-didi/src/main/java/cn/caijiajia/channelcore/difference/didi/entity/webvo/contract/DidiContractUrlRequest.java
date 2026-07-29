package cn.caijiajia.channelcore.difference.didi.entity.webvo.contract;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DidiContractUrlRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 2253948123219563618L;

    private String applicationId;

    /**
     *
     * 授信申请(信贷) CREDIT
     * 支用申请(信贷) APPLY
     * 换绑卡页面(信贷) CHANGE_CARD
     *
     **/
    @NotBlank(message = "合同类型不能为空")
    private String contractType;

    /**
     * 扩展字段
     **/
    private ExtendInfo extendInfo;


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExtendInfo{
        /**用户姓名 */
        private String name;

        /**用户身份证号 */
        private String idNo;

        /**手机号 */
        private String mobile;

        /**收款银行卡号 */
        private String bankCardNo;

        /**借款金额(单位：分) */
        private Long loanAmount;

        /**借款期数 */
        private int loanNumbers;

        /**借款用途 */
        private String loanUsage;

    }

}
