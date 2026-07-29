package cn.caijiajia.hbloandeal.bo.preloan.resp;

import cn.caijiajia.hbloandeal.bo.layout.LendLayoutComponent;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 预借款试算返回
 *
 * @author gyk
 * @date 2022/8/25 2:31 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PreSchemeResp {

    @ApiModelProperty("业务类型")
    private String bizType;

    @ApiModelProperty("借款生命周期")
    private String loanLifeToken;

    @ApiModelProperty("三代埋点-试算业务流水")
    private String bizSchemeTrackId;

    @ApiModelProperty("试算全局埋点")
    private String trackName;

    @ApiModelProperty("组件列表")
    private List<LendLayoutComponent> layoutComponentList;

    @ApiModelProperty("利率优化灰度")
    private boolean preRateGray;

    @ApiModelProperty("是否需要走组件化流程")
    private boolean needComponentProcess = true;

    @ApiModelProperty("预借款卡栏位是否放在固定区")
    private boolean cardItemFixed = false;


}
