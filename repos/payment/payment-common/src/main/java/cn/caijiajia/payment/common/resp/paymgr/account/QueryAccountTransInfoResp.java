package cn.caijiajia.payment.common.resp.paymgr.account;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 银行流水信息
 */
@Data
@ApiModel(value = "银行流水信息")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QueryAccountTransInfoResp {

    /**
     * 总记录数
     */
    @ApiModelProperty(value = "总记录数")
    private long total;

    /**
     * 银行流水明细
     */
    @ApiModelProperty(value = "银行流水明细")
    private List<AccountTransInfoResp> data;

}
