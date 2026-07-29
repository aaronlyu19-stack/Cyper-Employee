package cn.caijiajia.hbloandeal.lend.resp;

import cn.caijiajia.hbloandeal.common.bo.repay.PopInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @author shehong
 * @date 2020-03-20
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayAuditResp {

    @ApiModelProperty("弹框信息")
    private PopInfo popInfo;

    @ApiModelProperty("是否展示弹框")
    private boolean showDialog = false;
}
