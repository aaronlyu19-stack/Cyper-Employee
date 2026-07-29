package cn.caijiajia.payment.common.req.account;

import javax.validation.constraints.NotNull;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.util.Date;
import lombok.Data;

import cn.caijiajia.payment.common.enums.AccountTypeV2Enum;
import cn.caijiajia.payment.common.req.PageInfoReq;

/**
 * GetAccountElectronicBillInnerPathInfoReq
 *
 * @author Chongming Zhou
 */
@Data
@ApiModel(value = "获取账户回单内部存储地址信息")
public class GetAccountElectronicBillInnerPathInfoReq {

    @NotNull(message = "分页信息不能为空")
    @ApiModelProperty(value = "分页信息")
    private PageInfoReq pageInfoReq = new PageInfoReq();

    @ApiModelProperty(value = "账号", required = true)
    private String accountNo;

    @ApiModelProperty(value = "账号类型", required = true, example = "[{\"code\":\"PAYCHANNEL\",\"message\":\"商户号\"},{\"code\":\"BANK\",\"message\":\"银行账户\"},{\"code\":\"ACCOUNT_BOOK\",\"message\":\"账簿\"},{\"code\":\"ELECTRONIC_ACCOUNT\",\"message\":\"电子账户\"}]")
    private AccountTypeV2Enum accountType;

    @NotNull(message = "起始日期不能为空")
    @ApiModelProperty(value = "起始日期", required = true)
    private Date startTime;

    @NotNull(message = "结束日期不能为空")
    @ApiModelProperty(value = "结束日期", required = true)
    private Date endTime;

    @ApiModelProperty(value = "单据编号（未传入账号信息时，使用此单号模糊匹配）")
    private String itemNo;

}
