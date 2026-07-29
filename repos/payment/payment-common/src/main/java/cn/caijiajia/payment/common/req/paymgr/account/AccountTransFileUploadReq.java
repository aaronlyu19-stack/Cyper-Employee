package cn.caijiajia.payment.common.req.paymgr.account;

import cn.caijiajia.payment.common.enums.mgr.account.AccountTransInfoImportRuleTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 账户交易流水相关文件请求
 */
@Data
@ApiModel(value = "账户交易流水相关文件请求")
public class AccountTransFileUploadReq extends UploadFileReq {

    /**
     * 导入规则类型
     */
    private AccountTransInfoImportRuleTypeEnum ruleTypeEnum = AccountTransInfoImportRuleTypeEnum.BANK;

    /**
     * 银行编码
     */
    @ApiModelProperty(value = "银行编码")
    @NotBlank(message = "银行编码不能为空")
    private String bankCode;

}
