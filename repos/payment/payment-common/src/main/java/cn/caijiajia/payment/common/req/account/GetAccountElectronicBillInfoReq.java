package cn.caijiajia.payment.common.req.account;

import cn.caijiajia.payment.common.enums.AccountTypeV2Enum;
import cn.caijiajia.payment.common.enums.LoanTypeEnum;
import cn.caijiajia.payment.common.req.PageInfoReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.PastOrPresent;
import java.util.Date;

/**
 * @author GengZhuozhuo
 * @date 2021-01-06
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@ApiModel(value = "获取账户回执单信息")
public class GetAccountElectronicBillInfoReq {

    @NotNull(message = "分页信息不能为空")
    @ApiModelProperty(value = "分页信息")
    private PageInfoReq pageInfoReq = new PageInfoReq();

    @NotBlank(message = "账号不能为空")
    @ApiModelProperty(value = "账号", required = true)
    private String accountNo;

    @NotNull(message = "账号类型不能为空")
    @ApiModelProperty(value = "账号类型", required = true, example = "[{\"code\":\"PAYCHANNEL\",\"message\":\"商户号\"},{\"code\":\"BANK\",\"message\":\"银行账户\"},{\"code\":\"ACCOUNT_BOOK\",\"message\":\"账簿\"},{\"code\":\"ELECTRONIC_ACCOUNT\",\"message\":\"电子账户\"}]")
    private AccountTypeV2Enum accountType;

    @NotBlank(message = "分行号不能为空")
    @ApiModelProperty(value = "账户开户行编码", required = true)
    private String bankType;

    @NotNull(message = "起始日期不能为空")
    @PastOrPresent(message = "起始日期不能晚于当前日期")
    @ApiModelProperty(value = "起始日期", required = true)
    private Date startTime;

    @NotNull(message = "结束日期不能为空")
    @PastOrPresent(message = "结束日期不能晚于当前日期")
    @ApiModelProperty(value = "结束日期", required = true)
    private Date endTime;

    @ApiModelProperty(value = "借贷类型", example = "[{\"code\":\"BORROW\",\"message\":\"借币\"},{\"code\":\"LOAN\",\"message\":\"贷\"}]")
    private LoanTypeEnum loanType;

}
