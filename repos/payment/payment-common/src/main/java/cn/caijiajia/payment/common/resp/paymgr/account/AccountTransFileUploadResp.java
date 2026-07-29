package cn.caijiajia.payment.common.resp.paymgr.account;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 账户交易相关文件请求
 */
@Data
@ApiModel(value = "账户交易相关文件请求")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AccountTransFileUploadResp {

    /**
     * 错误明细信息
     */
    @ApiModelProperty(value = "错误明细信息")
    private List<ErrorMessageResp> data;

}
