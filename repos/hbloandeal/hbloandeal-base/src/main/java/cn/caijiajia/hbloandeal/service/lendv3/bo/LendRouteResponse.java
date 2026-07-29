package cn.caijiajia.hbloandeal.service.lendv3.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 借款路由请求
 *
 * @author sjh
 * @date 2022/4/13 8:50 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "借款路由请求")
public class LendRouteResponse extends LendengineBaseResp {
    @ApiModelProperty(value = "借款类型，LOAN:正式借款；PRELOAN：重资产预借款（目前不会返回）;LIGHT_PRELOAN:轻资产预借款")
    private String lendType = "LOAN";

    @ApiModelProperty(value = "资方")
    private String assetBank;

    @ApiModelProperty(value = "资方产品")
    private String assetProductId;

    @ApiModelProperty(value = "金额下限")
    private Integer minLend;

    @ApiModelProperty(value = "金额上限")
    private Integer maxLend;

    @ApiModelProperty(value = "借款账户类型(BT,TT_CREDITED,TT_NO_CREDIT)")
    private String lendAccountType;

    @ApiModelProperty(value = "问卷")
    private List<LendQuestion> loanQuestions;

    @ApiModelProperty(value = "资方期数")
    private List<StageBo> stageList;


    @ApiModelProperty(value = "还款方式")
    private List<RepayTypeBo> repayTypeList;

    @ApiModelProperty(value = "产品")
    private String product;

    /**
     * 轻资产需要；判断当前用户是否能借款
     * 0:不可借款
     * 1:可以借款
     */
    @ApiModelProperty(value = "轻资产需要；判断当前用户是否能借款\n" +
            "0:不可借款\n" +
            "1:可以借款")
    private String loanAllow;

    /**
     * 轻资产需要
     * 不可借款原因
     */
    @ApiModelProperty(value = "轻资产需要\n" +
            "不可借款原因")
    private String loanMsg;

    @ApiModelProperty(value = "轻资产资方信息")
    private List<BankInfoBo> banksInfo;

    @ApiModelProperty(value = "轻资产透传")
    private List<String> resultNo;

    @ApiModelProperty(value = "APP上是否展示卡片位 ，Y就是展示，N就是不展示,仅轻资产有值")
    private String appLayout;
}
