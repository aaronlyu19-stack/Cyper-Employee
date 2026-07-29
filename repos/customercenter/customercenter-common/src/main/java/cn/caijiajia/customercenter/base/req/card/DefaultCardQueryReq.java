package cn.caijiajia.customercenter.base.req.card;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 默认卡查询req
 *
 * @author 黄昊
 * @date 2024/6/3 2:22 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DefaultCardQueryReq {

    @ApiModelProperty("用户id")
    @NotNull(message = "uid不能为空")
    private String uid;

    @ApiModelProperty("绑定渠道")
    @NotNull(message = "bindChannel不能为空")
    private String bindChannel;

    @ApiModelProperty("资方信息列表")
    private List<AssetBank> assetBankList;

    @ApiModelProperty("业务类型")
    private List<String> busiTypeList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AssetBank {

        @ApiModelProperty("资方bank")
        private String assetBank;

        @ApiModelProperty("资金包")
        private String assetId;
    }

}
