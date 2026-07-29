package cn.caijiajia.hbloandeal.service.lendv3.trialScheme;


import cn.caijiajia.hbloandeal.bo.RepayMethodConfigInfo;
import cn.caijiajia.hbloandeal.bo.configs.H5LendPageConfig;
import cn.caijiajia.hbloandeal.configuration.LendSchemeConfigs;
import cn.caijiajia.hbloandeal.lend.h5.H5RepaymentMethodInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.RepaymentMethodInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2Info;
import cn.caijiajia.hbloandeal.service.lendv3.LendH5Manage;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.MoneyUtil;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;
import cn.caijiajia.pricing.common.req.UserPricingGetReq;
import cn.caijiajia.pricing.common.vo.UserLevelPricingBo;
import cn.caijiajia.pricing.feignclient.PricingFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 试算流程还款方式：试算页面服务
 *
 * @author gyk
 * @date 2024/03/19 17:11 下午
 */
@Slf4j
@Service
public class RepayMethodSchemePageService {

    @Autowired
    private LendSchemeConfigs schemeConfigs;

    @Autowired
    private LendH5Manage lendH5Manage;

    @Autowired
    private PricingFeignClient pricingFeignClient;

    @Autowired
    private RepayMethodService repayMethodService;


    /**
     * 构建是试算页的还款方式信息
     *
     * @param uid                 用户ID
     * @param stage               方案阶段
     * @param loanLifeToken       借款生命周期token
     * @param methodInfo          还款方法信息对象
     * @param h5Repayment         H5还款配置信息
     * @param tryLendV2Info       尝试借款V2信息
     * @param lendSchemeTrailResp 借款方案追踪响应信息
     * @return 返回构建好的H5RepaymentMethodInfo对象
     */
    public H5RepaymentMethodInfo buildSchemePageRepayMethod(String uid, Integer stage, String loanLifeToken,
                                                            H5RepaymentMethodInfo methodInfo, H5LendPageConfig.H5Repayment h5Repayment,
                                                            TryLendV2Info tryLendV2Info, LendSchemeTrailResp lendSchemeTrailResp) {
        // 设置还款方式的展示描述
        methodInfo.setShowDesc(getShowDesc(h5Repayment.getFreeRepayPlanRichText(), lendSchemeTrailResp));

        // 获取配置
        Map<String, RepayMethodConfigInfo> repayMethodConfigInfoMap = schemeConfigs.getLendAnyRepayConfigInfo();

        // 初始化还款方式信息列表
        List<H5RepaymentMethodInfo.RepayWayInfo> repayWayInfoList = Lists.newArrayList();

        // 构建每种还款方式的详细信息
        List<RepaymentMethodInfo.RepaymentMethodDetail> repaymentMethodDetails = tryLendV2Info.getRepaymentMethodInfo().getRepaymentMethodList();
        Optional.ofNullable(repaymentMethodDetails).orElse(Collections.emptyList()).forEach(detail -> {
            repayWayInfoList.add(buildSchemePageRepayWayInfo(uid, repayMethodConfigInfoMap, stage, loanLifeToken, detail));
        });
        methodInfo.setRepayWayInfoList(repayWayInfoList);

        // 设置还款版本
        methodInfo.setFreeRepayVersion(2);
        methodInfo.setPeriodFontProminence(true);
        return methodInfo;
    }

    /**
     * 构建并返回一个特定还款方案的页面展示信息。
     *
     * @param uid                      用户ID，用于获取用户特定的利率信息。
     * @param repayMethodConfigInfoMap 包含各种还款方式配置信息的映射，键为还款方式类型。
     * @param stage                    还款阶段，用于确定当前还款所处的阶段。
     * @param loanLifeToken            贷款生命周期标识，用于区分不同的贷款。
     * @param detail                   还款方法的详细信息，包含还款方式等关键信息。
     * @return H5RepaymentMethodInfo.RepayWayInfo 对象，包含还款方式的页面展示信息。
     */
    private H5RepaymentMethodInfo.RepayWayInfo buildSchemePageRepayWayInfo(String uid, Map<String, RepayMethodConfigInfo> repayMethodConfigInfoMap, Integer stage, String loanLifeToken, RepaymentMethodInfo.RepaymentMethodDetail detail) {
        // 获取对应还款方式的配置信息
        RepayMethodConfigInfo repayMethodConfigInfo = repayMethodConfigInfoMap.get(detail.getRepaymentWayType());
        boolean isDisabled = detail.isDisabled();
        // 构建基础还款方式信息
        H5RepaymentMethodInfo.RepayWayInfo repayWayInfo = repayMethodService.buildBaseRepayWayInfo(detail, repayMethodConfigInfo.getRepayWayTitleV2());
        // 构建利率字段
        repayWayInfo.setRateDesc(getRateDesc(uid, isDisabled, stage, detail, loanLifeToken, repayMethodConfigInfo));
        // 构建角标
        if (!isDisabled) {
            repayWayInfo.setTag(repayMethodConfigInfo.getRepayWayTagV2());
        }
        return repayWayInfo;
    }

    /**
     * 获取利率描述信息。
     *
     * @param uid                   用户ID，用于查询用户级别定价信息。
     * @param isDisabled            是否禁用特定的还款方式。
     * @param stage                 还款阶段，用于特定阶段的利率描述。
     * @param detail                还款方法详情，包含还款方式类型等信息。
     * @param loanLifeToken         贷款生命周期令牌，用于标识特定贷款。
     * @param repayMethodConfigInfo 还款方法配置信息，包含利率描述等静态配置信息。
     * @return 根据条件返回相应的利率描述字符串。
     */
    private String getRateDesc(String uid, boolean isDisabled, Integer stage, RepaymentMethodInfo.RepaymentMethodDetail detail, String loanLifeToken, RepayMethodConfigInfo repayMethodConfigInfo) {
        // 如果还款方式被禁用，则直接返回禁用状态的副标题
        if (isDisabled) {
            return repayMethodConfigInfo.getDisabledSubTitle();
        }
        // 如果利率描述中包含特定标签，则逻辑生成利率描述
        if (repayMethodConfigInfo.getRateDesc().contains("#rate")) {
            return lendH5Manage.buildRepayWayRateDesc(stage, detail.getRepaymentWayType(), loanLifeToken, repayMethodConfigInfo.getRateDesc(), queryUserLevelPricingBos(uid));
        }
        // 如果上述条件都不满足，直接返回配置中的利率描述
        return repayMethodConfigInfo.getRateDesc();
    }


    /**
     * 查询指定用户的定价信息
     *
     * @param uid 用户的唯一标识符
     * @return 返回用户级别定价信息的列表。如果查询过程中出现异常，则返回null。
     */
    public List<UserLevelPricingBo> queryUserLevelPricingBos(String uid) {
        List<UserLevelPricingBo> userLevelPricingBos = null;
        try {
            userLevelPricingBos = pricingFeignClient.queryUserLevelPricing(UserPricingGetReq.builder().uid(uid).build());
        } catch (Exception e) {
            log.info("灵活还款二期-借款流程获取定价异常");
        }
        return userLevelPricingBos;
    }


    /**
     * 根据提供的富文本格式和贷款方案详情，生成还款描述信息。
     *
     * @param richText            富文本格式字符串，包含需要替换的还款日期和金额的占位符。
     * @param lendSchemeTrailResp 贷款方案详情响应对象，包含还款计划。
     * @return 格式化后的富文本字符串，其中占位符已被具体的还款日期和金额替换。
     */
    private String getShowDesc(String richText, LendSchemeTrailResp lendSchemeTrailResp) {
        String firstRepayAmount = MoneyUtil.fenInteger2YuanBigDecimal(lendSchemeTrailResp.getRepayPlans().get(0).getRepayAmount()).toString();
        String firstRepayDate = DateUtil.convert2Str(lendSchemeTrailResp.getRepayPlans().get(0).getRepayDate(), DateUtil.MD);
        return String.format(richText, firstRepayDate, firstRepayAmount);
    }
}
