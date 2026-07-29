package cn.caijiajia.hbloandeal.bo.preloan.resp;

import cn.caijiajia.event.common.BFFEventDto;
import cn.caijiajia.hbloandeal.bo.layout.LendLayoutComponent;
import cn.caijiajia.hbloandeal.common.enums.ConfirmLendNextStep;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 预借款确认返回
 *
 * @author gyk
 * @date 2022/8/25 2:31 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PreSureResp {

    @ApiModelProperty("下一步枚举")
    private ConfirmLendNextStep nextStepInfo;

    @ApiModelProperty("借款成功后是否显示快捷支付引")
    private boolean showFastPayAlert;

    @ApiModelProperty("借款结果页协议链接")
    private String userBrPayContractUrl;

    @ApiModelProperty("组件列表")
    private List<LendLayoutComponent> layoutComponentList;

    @ApiModelProperty("是否需要走组件化流程")
    private boolean needComponentProcess = true;

    @ApiModelProperty("预借款试算页第三代埋点下发")
    private List<BFFEventDto> events;
}
