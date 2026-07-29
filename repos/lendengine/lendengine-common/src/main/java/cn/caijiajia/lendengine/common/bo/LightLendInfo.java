package cn.caijiajia.lendengine.common.bo;

import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 轻资产借款信息
 */
@Data
@ApiModel(value = "轻资产借款信息")
public class LightLendInfo {
    /**
     * 资方
     */
    @ApiModelProperty(value = "资方")
    private String assetBank;

    /**
     * 资方产品
     */
    @ApiModelProperty(value = "资金包")
    private String assetProductId;

    /**
     * 轻资产需要；判断当前用户是否能借款
     * 0:不可借款
     * 1:可以借款
     */
    @ApiModelProperty(value = "轻资产需要；判断当前用户是否能借款\n" +
            "0:不可借款\n" +
            "1:可以借款")
    private String loanAllow;

    @ApiModelProperty(value = "轻资产需要\n" +
            "不可借款原因code码")
    private Integer loanCode;

    /**
     * 轻资产需要
     * 不可借款原因
     */
    @ApiModelProperty(value = "轻资产需要\n" +
            "不可借款原因")
    private String loanMsg;

    /**
     * 轻资产预借款二期
     * 轻资产是否开户
     */
    @ApiModelProperty(value = "轻资产是否开户")
    private boolean hasLightAccount;

    /**
     * 轻资产资方信息
     */
    @ApiModelProperty(value = "轻资产资方信息")
    private List<BankInfoBo> banksInfo;

    /**
     * 轻资产透传
     */
    @ApiModelProperty(value = "轻资产透传")
    private List<String> resultNo;

    /**
     * APP上是否展示卡片位 ，Y就是展示，N就是不展示,仅轻资产有值
     */
    @ApiModelProperty(value = "APP上是否展示卡片位 ，Y就是展示，N就是不展示,仅轻资产有值")
    private String appLayout;

    public void inject(LendRouteV3Resp lendRouteV3Resp) {
        if (lendRouteV3Resp == null) {
            return;
        }
        this.setAssetBank(lendRouteV3Resp.getAssetBank());
        this.setAssetProductId(lendRouteV3Resp.getAssetProductId());
        this.setLoanAllow(lendRouteV3Resp.getLoanAllow());
        this.setLoanMsg(lendRouteV3Resp.getLoanMsg());
        this.setLoanCode(lendRouteV3Resp.getLoanCode());
        this.setBanksInfo(lendRouteV3Resp.getBanksInfo());
        this.setResultNo(lendRouteV3Resp.getResultNo());
        this.setAppLayout(lendRouteV3Resp.getAppLayout());
    }
}
