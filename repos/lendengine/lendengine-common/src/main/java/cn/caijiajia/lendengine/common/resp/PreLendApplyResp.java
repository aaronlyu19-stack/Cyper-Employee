package cn.caijiajia.lendengine.common.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PreLendApplyResp extends LendengineBaseResp {

    private String status;

    private String url;

    private String assetId;

    @ApiModelProperty("强制弹窗url地址")
    private String popupProtocolUrl;
}
