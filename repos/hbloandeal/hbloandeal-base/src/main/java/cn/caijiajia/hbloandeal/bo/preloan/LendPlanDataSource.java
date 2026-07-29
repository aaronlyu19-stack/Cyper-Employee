package cn.caijiajia.hbloandeal.bo.preloan;

import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.couponfront.common.vo.CouponInfoVo;
import cn.caijiajia.hbloandeal.bo.PbcAgreementPopBo;
import cn.caijiajia.hbloandeal.bo.PersonalInformationItem;
import cn.caijiajia.hbloandeal.common.resp.ResignEntryHandleResp;
import cn.caijiajia.hbloandeal.lend.resp.AssetLoanAgreementResp;
import cn.caijiajia.lendengine.common.resp.LendGetUserCardDataResp;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.concurrent.Future;

/**
 * 预借款数据源
 *
 * @author gyk
 * @date 2022/8/25 5:25 PM
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LendPlanDataSource {

    // 借款生命周期
    private String loanLifeToken;

    // 业务类型
    private String bizType;

    // 借款撮合结果
    private LendMatchV2Resp matchV2Resp;

    // 借款试算返回
    private LendSchemeTrailResp lendSchemeTrailResp;

    // 重新签约信息
    private Future<ResignEntryHandleResp> resignEntryHandleRespFuture;

    // 风险授信状态
    private String auditStatus;

    // 预借款试算-8.99%返回
    private LendSchemeTrailResp lowLendSchemeTrailResp;

    // 预借款试算-35.99%返回
    private LendSchemeTrailResp upLendSchemeTrailResp;

    // 预借款利率改造灰度
    private boolean preRateGray = false;

    // 协议相关信息
    private PbcAgreementPopBo licenseAgreement;

    // 协议优化
    private AssetLoanAgreementResp assetLoanAgreementResp;

    // 卡列表信息
    private LendGetUserCardDataResp lendGetUserCardDataResp;

    // 优惠券信息
    private List<CouponInfoVo> couponInfoVos;

    // 用户个人信息
    private List<UserApplyInfoResp> userApplyInfoRespList;

    // 职业信息
    private PersonalInformationItem personalInformationItem;

    // 结果页信息
    private CardWrapper cardWrapper;
}
