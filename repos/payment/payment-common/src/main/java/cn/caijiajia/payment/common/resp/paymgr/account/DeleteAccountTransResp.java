package cn.caijiajia.payment.common.resp.paymgr.account;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 账户交易删除响应
 */
@Data
@ApiModel(value = "账户交易相关文件请求")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DeleteAccountTransResp {

    /**
     * 总记录数
     */
    @ApiModelProperty(value = "总记录数")
    private int total;

}
