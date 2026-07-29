package cn.caijiajia.hbloandeal.common.resp.h5;

import cn.caijiajia.hbapplycollector.common.vo.SupplementItemVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * h5借款prelend返回
 *
 * @author hh～～
 * @date 2022/2/28 下午6:07
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class H5PreLendResp extends H5BaseResp {

    @ApiModelProperty("页面组件信息")
    private List<H5LendTrialResp.ComponentInfo> componentList;

    @ApiModelProperty("下一步信息")
    private String lendSubmitNextStep;

    @ApiModelProperty("风险补件项列表，预留口子")
    private List<SupplementItemVo.RaiseCreditGroup> loanSupplementList;
}
