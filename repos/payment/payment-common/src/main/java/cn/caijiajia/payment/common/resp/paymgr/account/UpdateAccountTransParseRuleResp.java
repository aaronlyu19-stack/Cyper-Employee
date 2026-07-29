package cn.caijiajia.payment.common.resp.paymgr.account;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 解析规则更新结果
 */
@Data
@ApiModel(value = "解析规则更新结果")
public class UpdateAccountTransParseRuleResp {

    /**
     * 错误明细信息
     */
    @ApiModelProperty(value = "错误明细信息")
    private List<ErrorMessageResp> data;

}
