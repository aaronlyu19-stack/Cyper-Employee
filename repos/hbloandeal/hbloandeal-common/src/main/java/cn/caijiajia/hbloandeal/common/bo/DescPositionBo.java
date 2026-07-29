package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "借款试算页面各组件公告栏位位置信息")
public class DescPositionBo {

    @ApiModelProperty("借款居住地栏位")
    private PositionInfo lendLocation = new PositionInfo();

    @ApiModelProperty("职业信息栏位")
    private PositionInfo lendOccupation = new PositionInfo();

    @ApiModelProperty("借款用途栏位")
    private PositionInfo lendPurpose = new PositionInfo();


    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PositionInfo {

        @ApiModelProperty("上方")
        private boolean descPositionUp = true;

        @ApiModelProperty("下方")
        private boolean descPositionDown = false;
    }
}
