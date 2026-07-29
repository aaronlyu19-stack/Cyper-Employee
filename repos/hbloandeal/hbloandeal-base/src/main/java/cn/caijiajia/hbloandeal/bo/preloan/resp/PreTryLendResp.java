package cn.caijiajia.hbloandeal.bo.preloan.resp;

import cn.caijiajia.event.common.BFFEventDto;
import cn.caijiajia.hbloandeal.bo.layout.LendLayoutComponent;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 预借款第一步返回
 *
 * @author gyk
 * @date 2022/8/25 2:31 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PreTryLendResp {

    @ApiModelProperty("业务类型")
    private String bizType;

    @ApiModelProperty("借款生命周期")
    private String loanLifeToken;

    @ApiModelProperty("默认期限")
    private Integer defaultStage;

    @ApiModelProperty("默认还款方式")
    private String defaultRepayType;

    @ApiModelProperty("是否自动试算")
    private boolean needAutoTrialScheme = false;

    @ApiModelProperty("自动试算金额")
    private Integer autoTrialSchemeAmount;

    @ApiModelProperty("借款第一步全局埋点")
    private String trackName;

    @ApiModelProperty("组件列表")
    private List<LendLayoutComponent> layoutComponentList;

    @ApiModelProperty("是否需要走组件化流程")
    private boolean needComponentProcess = true;

    @ApiModelProperty("预借款试算页第三代埋点下发")
    private List<BFFEventDto> events;
}
