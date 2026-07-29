package cn.caijiajia.payment.common.req.paymgr.account;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 账户交易相关文件请求
 */
@Data
@ApiModel(value = "账户交易相关文件请求")
public class AccountTransParseRuleFileUploadReq extends UploadFileReq {

    /**
     * 创建人
     */
    @ApiModelProperty(value = "创建人")
    private String createdBy;

    /**
     * 更新人
     */
    private String updatedBy;

}
