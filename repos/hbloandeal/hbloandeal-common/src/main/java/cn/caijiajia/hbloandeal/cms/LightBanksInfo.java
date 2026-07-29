package cn.caijiajia.hbloandeal.cms;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;


@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "轻资产资方列表")
public class LightBanksInfo {

    @ApiModelProperty("资方列表")
    private List<LightBankInfo> lightBanksInfo;


    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LightBankInfo{

        @ApiModelProperty("资金方名称")
        private String bankName;

        @ApiModelProperty("资金方编号")
        private String bankCode;

        @ApiModelProperty("资金方产品名称")
        private String assetName;

        @ApiModelProperty("资金方产品编号")
        private String assetId;

        @ApiModelProperty("是否为准入的资方，true是，false否")
        private boolean accessAsset = true;

        @ApiModelProperty("跳转链接")
        private String jumpUrl;
    }
}
