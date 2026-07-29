package cn.caijiajia.lendfacade.common.resp;

import cn.caijiajia.lendfacade.common.bo.BankInfoBo;
import cn.caijiajia.lendfacade.common.bo.LendQuestion;
import cn.caijiajia.lendfacade.common.bo.RepayTypeBo;
import cn.caijiajia.lendfacade.common.bo.StageBo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(value = "借款路由请求")
public class LendRouteResponse extends LendFacadeBaseResp{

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
     * 下限
     */
    @ApiModelProperty(value = "金额下限")
    private Integer minLend;

    /**
     * 上限
     */
    @ApiModelProperty(value = "金额上限")
    private Integer maxLend;

    /**
     * 借款账户类型(BT,TT_CREDITED,TT_NO_CREDIT)
     */
    @ApiModelProperty(value = "借款账户类型(BT,TT_CREDITED,TT_NO_CREDIT)")
    private String lendAccountType;

    /**
     * 问卷
     */
    @ApiModelProperty(value = "问卷")
    private List<LendQuestion> loanQuestions;

    /**
     * 资方期数
     */
    @ApiModelProperty(value = "资方期数")
    private List<StageBo> stageList;

    /**
     * 还款方式
     */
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

    /**
     * 断直连模式
     */
    @ApiModelProperty(value = "断直连模式")
    private String businessModel;

    /**
     * 资方放款模式
     */
    @ApiModelProperty(value = "资方放款模式")
    private String fundLendMode;

}
