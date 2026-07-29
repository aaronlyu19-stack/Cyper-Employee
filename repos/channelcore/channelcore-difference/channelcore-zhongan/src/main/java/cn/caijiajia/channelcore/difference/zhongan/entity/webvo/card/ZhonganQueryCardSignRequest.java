package cn.caijiajia.channelcore.difference.zhongan.entity.webvo.card;

import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganRequestBody;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ZhonganQueryCardSignRequest extends ZhonganRequestBody {
    private static final long serialVersionUID = 1121212333430000L;

    @NotBlank(message = "证件号码不能为空")
    private String certiNo;

    @NotBlank(message = "卡号不能为空")
    private String cardNo;

    //阶段
    private String stage;

    //授信申请号
    private String outerCreditApplyNo;

    /** 金额*/
    private BigDecimal loanAmount;

    /** 分期期数*/
    private Integer totalInstallmentNo;

    /** 外部借款流水号*/
    private String loanOuterNo;


}
