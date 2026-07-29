package cn.caijiajia.hbloandeal.common.resp.enjoypay;

import cn.caijiajia.hbloandeal.common.bo.repay.PopInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author shehong
 * @date 2020-03-18
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnjoyPayPreSubmitResp {

    @ApiModelProperty("弹框信息")
    private PopInfo popInfo;

    @ApiModelProperty("需要客服审核的订单号/帐期号集合")
    private List<String> earlySettleOrderNoList;

    @ApiModelProperty("是否展示弹框")
    private boolean showDialog = false;
}
