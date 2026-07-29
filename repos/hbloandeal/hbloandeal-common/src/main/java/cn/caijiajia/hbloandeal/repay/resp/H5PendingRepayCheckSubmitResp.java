package cn.caijiajia.hbloandeal.repay.resp;

import cn.caijiajia.hbloandeal.common.bo.repay.RepayInfoBo;
import cn.caijiajia.hbloandeal.common.resp.h5.H5LendTrialResp;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * h5 我的待还页-还款校验返回参数
 *
 * @author hh～～
 * @date 2022/3/4 下午5:35
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class H5PendingRepayCheckSubmitResp {

    @ApiModelProperty("还款token")
    private String repayToken;

    @ApiModelProperty("还款提交分期信息")
    private List<RepayInfoBo> repayInfoBoList;

    @ApiModelProperty("放款资方")
    private String assetBank;

    @ApiModelProperty("放款机构")
    private String assetId;

    @ApiModelProperty("还款页面组件信息")
    private List<H5LendTrialResp.ComponentInfo> componentList;

}
