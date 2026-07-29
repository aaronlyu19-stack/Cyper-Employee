package cn.caijiajia.hbloandeal.lend.v3;

import cn.caijiajia.hbloandeal.lend.v2.common.RepaymentInfoDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;


@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayPlanLightInfo {


    @ApiModelProperty("还款计划")
    private String repayPlanKey;

    @ApiModelProperty("还款方式列表")
    private List<RepaymentMethodLightInfo> repaymentMethodLightList;

    @ApiModelProperty("试算还款信息")
    private RepaymentInfoDto repayDetailBo;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public  static class RepaymentMethodLightInfo {
        /** 标题*/
        private String title;

        /** 还款方式下方的提示*/
        private String tips;

        private boolean defaultSelected;

        private String repaymentWayType;
    }


}
