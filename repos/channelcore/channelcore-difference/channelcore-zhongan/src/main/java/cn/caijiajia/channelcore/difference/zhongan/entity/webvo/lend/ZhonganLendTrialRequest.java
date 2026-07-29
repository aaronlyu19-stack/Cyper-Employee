package cn.caijiajia.channelcore.difference.zhongan.entity.webvo.lend;

import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganRequestBody;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZhonganLendTrialRequest extends ZhonganRequestBody {

    private static final long serialVersionUID = -1245648490957713035L;
    @NotNull(message = "‘分期期数’必填")
    private Integer totalInstallmentNo;
    /**
     * 借款金额
     **/
    @NotNull(message = "‘借款金额’必填")
    @JSONField(deserializeUsing = MoneyParser.class)
    private Integer loanAmount;
    @NotBlank(message = "‘还款方式’必填")
    private String repayWay;
    //授信申请号
    private String outerCreditApplyNo;
}
