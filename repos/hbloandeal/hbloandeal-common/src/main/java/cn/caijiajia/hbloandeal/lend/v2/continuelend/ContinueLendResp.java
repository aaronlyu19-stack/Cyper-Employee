package cn.caijiajia.hbloandeal.lend.v2.continuelend;

import cn.caijiajia.hbloandeal.common.bo.LoanTyingSwitchBo;
import cn.caijiajia.hbloandeal.common.bo.TrialSchemeHalfScreenPageInfo;
import cn.caijiajia.hbloandeal.lend.layout.LendLayoutComponent;
import cn.caijiajia.hbloandeal.lend.v2.common.CardListSwitch;
import cn.caijiajia.hbloandeal.lend.v2.common.LendCardDto;
import cn.caijiajia.hbloandeal.lend.v2.common.RepaymentInfoDto;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2RespForClient;
import cn.caijiajia.hbloandeal.lend.v3.BankLightBorrowInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author: 黄昊
 * @date: 2025/12/4 11:34 AM
 * @description: 连续借款请求返回信息
 * @see TrialSchemeV2RespForClient 参考借款试算返回信息，剔除了不需要的一些返回字段
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ContinueLendResp {

    @ApiModelProperty("是否支持再借一笔")
    private Boolean supportContinueLend;

    @ApiModelProperty("轻重标识")
    private String accountType;

    @ApiModelProperty("本次借款流程流水号")
    private String loanLifeToken;

    @ApiModelProperty("业务类型")
    private String bizType;

    @ApiModelProperty("借款类型类型 LOAN")
    private String lendType;

    @ApiModelProperty("资金方")
    private String bank;

    @ApiModelProperty("资金包")
    private String assetId;

    @ApiModelProperty("当前是否轻资产流程")
    private Boolean lightProcess;

    @ApiModelProperty("再借一笔试算页面展示信息")
    private ContinueLendPageInfo continueLendPageInfo;

    @ApiModelProperty("试算页面栏位开关汇总")
    private ContinueLendPageSwitch continueLendPageSwitch;

    @ApiModelProperty("组件化列表信息")
    private List<LendLayoutComponent> layoutComponentList;

    @ApiModelProperty("试算页半屏弹窗页面配置信息")
    private TrialSchemeHalfScreenPageInfo halfScreenPageInfo;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ContinueLendPageInfo{

        @ApiModelProperty("顶部跑马灯提示信息")
        private String lendNotice;

        @ApiModelProperty("提示信息点击跳转链接")
        private String lendNoticeUrl;

        @ApiModelProperty("借款标题（借多少）")
        private String lendAmountPlaceholder;

        @ApiModelProperty("轻资产借款资方卡片信息")
        private BankLightBorrowInfo bankBorrowInfo;

        @ApiModelProperty("借款卡信息")
        private LendCardDto lendCardInfoResp;

        @ApiModelProperty("借款单位步长")
        private Integer minUnit;

        @ApiModelProperty("是否使用储蓄卡借款")
        private Boolean useDebitCardLend;

        @ApiModelProperty("试算还款信息")
        private RepaymentInfoDto repayDetailBo;

        @ApiModelProperty("埋点名称，前端上报用")
        private String trackName;
    }


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ContinueLendPageSwitch {

        @ApiModelProperty("卡栏位是否放在固定区")
        private boolean cardItemFixed = false;

        @ApiModelProperty("优惠券、优惠总计栏位是否独立展示")
        private boolean couponItemIndependent = false;

        @ApiModelProperty("是否走组件化标准流程")
        private boolean needComponentProcess = false;

        @ApiModelProperty("借款流程搭售开关配置")
        private LoanTyingSwitchBo loanTyingSwitch;

        @ApiModelProperty("卡列表功能开关")
        private CardListSwitch cardListSwitch;

    }


}
