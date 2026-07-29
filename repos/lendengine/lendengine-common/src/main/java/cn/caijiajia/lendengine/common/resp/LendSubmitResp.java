package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.lendengine.common.bo.AssetBank;
import cn.caijiajia.lendengine.common.bo.UserCardBo;
import cn.caijiajia.lendengine.common.constant.VcodeSceneCode;
import cn.caijiajia.lendengine.common.constant.VcodeTemplate;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Auther: houjun
 * @Date: 2018/6/8 14:51
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("借款申请提交响应")
public class LendSubmitResp extends LendengineBaseResp {

    //动码发送方
    @Deprecated
    @ApiModelProperty(value = "动码发送方")
    private VcodeSceneCode vcodeScene;
    /**
     * 借款卡信息
     */
    @ApiModelProperty(value = "借款卡信息")
    private UserCardBo lendCard;
    /**
     * 放款方
     */
    @ApiModelProperty(value = "资方")
    private String assetBank;
    /**
     * 放款方产品
     */
    @ApiModelProperty(value = "资金包")
    private String assetProductId;
    /**
     * vcode模板
     */
    @ApiModelProperty(value = "vcode模板")
    private VcodeTemplate vcodeTemplate;
    /**
     * 动码手机号
     */
    @ApiModelProperty(value = "动码手机号")
    private String vcodeMobile;

    /**
     * 是否勾选协议
     */
    @ApiModelProperty(value = "是否勾选协议")
    private Boolean needSelectContract;

    /**
     * 是否显示放款方
     */
    @ApiModelProperty(value = "是否显示放款方")
    private Boolean needShowAssetBank;

    @ApiModelProperty(value = "账户类型")
    private String accountType;

    //资方列表
    @ApiModelProperty(value = "资方列表")
    private List<AssetBank> assetBanks;

    /**
     * 网络代理
     */
    @ApiModelProperty(value = "网络代理")
    private NetworkProxy networkProxy;

    @ApiModelProperty("借款风险/资方阻断响应")
    private LendRiskBlockRespForLendSubmit lendRiskBlockResp;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("借款申请提交响应")
    public static class NetworkProxy {

        /**
         * 是否需要网络代理
         */
        @ApiModelProperty(value = "是否需要网络代理")
        private Boolean enabled;

        /**
         * 网络代理编码
         */
        @ApiModelProperty(value = "网络代理编码")
        private String proxyCode;

        /**
         * 编码描述信息
         */
        @ApiModelProperty(value = "编码描述信息")
        private String codeDesc;

    }

    @ApiModel("借款风险阻断响应「LendSubmit」")
    public static class LendRiskBlockRespForLendSubmit extends LendRiskBlockCommonResp {
    }

}
