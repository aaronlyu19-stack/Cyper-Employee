package cn.caijiajia.hbloandeal.bo.layout;

import cn.caijiajia.hbloandeal.bo.CouponBuildInfo;
import cn.caijiajia.hbloandeal.common.bo.ItemBo;
import cn.caijiajia.hbloandeal.lend.resp.AssetLoanAgreementResp;
import cn.caijiajia.hbloandeal.lend.v2.common.RepaymentInfoDto;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2Info;
import cn.caijiajia.hbloandeal.lend.v3.RaiseWithReductionBo;
import cn.caijiajia.hbloandeal.service.lendv2.trialscheme.LendV2CardService;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;
import cn.caijiajia.loanutil.bo.CardBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LendDataSource {

    //基本数据源-路由信息
    private TryLendV2Info tryLendV2Info;

    //基本数据源-优惠券相关信息
    private CouponBuildInfo couponBuildInfo;

    //基本数据源-试算相关信息
    private LendSchemeTrailResp lendSchemeTrailResp;

    //试算流程-还款计划
    private RepaymentInfoDto trialSchemeRepaymentInfo;

    //试算流程-卡信息
    private LendV2CardService.LendAndRepayCardDto lendAndRepayCardDto;

    //试算流程-协议信息
    private AssetLoanAgreementResp assetLoanAgreementResp;

    //结果页流程-卡信息
    private CardBo cardBo;

    //轻资产提额降息
    private RaiseWithReductionBo raiseWithReductionBo;

    // 结果页配置信息
    private Map<String, ItemBo> lendInfo;

    // 协议是否强弹
    private Boolean agreementPopup;
}
