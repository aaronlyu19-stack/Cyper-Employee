package cn.caijiajia.channelcore.difference.bairong.entity.webvo.repay;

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
public class BairongRepaySubmitRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 1253948126009563628L;

    @NotNull(message = "平台借款流水号不能为空")
    private Integer loanId;

    @NotNull(message = "还款类型不能为空")
    private Integer repayType;//2-当期还款4-逾期还5-提前结清


    @NotBlank(message = "还款期数不能为空")
    private String periods;

    @NotBlank(message = "银行卡号不能为空")
    private String bankCardNum;

    @NotBlank(message = "预留手机号不能为空")
    private String phone;

    @NotBlank(message = "身份证号不能为空")
    private String cid;

    @NotBlank(message = "姓名不能为空")
    private String name;
}
