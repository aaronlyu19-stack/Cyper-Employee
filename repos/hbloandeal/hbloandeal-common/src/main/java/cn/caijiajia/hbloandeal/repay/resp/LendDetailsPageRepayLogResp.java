package cn.caijiajia.hbloandeal.repay.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author: 黄昊
 * @date: 2024/12/6 4:37 PM
 * @description: todo
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendDetailsPageRepayLogResp {

    @ApiModelProperty("是否有下一页")
    private Boolean hasNext;

    @ApiModelProperty("扩展信息，不需要任何处理，下次查询原样传入")
    private String extendInfo;

    @ApiModelProperty("还款记录列表")
    private List<LendRepayDetailV2Resp.RepayLog> repayLogItem;
}
