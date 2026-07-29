package cn.caijiajia.hbloandeal.service.lendv3.trialScheme;


import cn.caijiajia.hbloandeal.bo.configs.H5LendPageConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendSchemeConfigs;
import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import cn.caijiajia.hbloandeal.contants.RepaymentWay;
import cn.caijiajia.hbloandeal.lend.h5.H5RepaymentMethodInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.RepaymentMethodInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2Info;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.lend.v3.LendSchemeSceneEnum;
import cn.caijiajia.hbloandeal.lend.v3.LendV5SchemePageConfigInfo;
import cn.caijiajia.hbloandeal.service.LendV5SupportService;
import cn.caijiajia.hbloandeal.service.lendv3.LendH5Manage;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.MoneyUtil;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Optional;

/**
 * 借款试算页面-还款方式构建
 *
 * @author gyk
 * @date 2024/03/19 14:26
 */
@Slf4j
@Service
public class RepayMethodService {

    @Autowired
    private Configs configs;

    @Autowired
    private LendH5Manage lendH5Manage;

    /**
     * 构建还款方式信息方法
     *
     * @param tryLendV2Info       尝试借款的信息，包含借款人的相关信息
     * @param lendSchemeTrailResp 借款方案追踪响应，包含借款方案的相关信息
     * @param req                 借款请求，包含借款的场景和还款方式类型等信息
     * @return H5RepaymentMethodInfo 还款方式方法信息对象，如果不需要展示还款方式则返回null
     */
    public H5RepaymentMethodInfo buildRepayMethod(TryLendV2Info tryLendV2Info, LendSchemeTrailResp lendSchemeTrailResp, TrialSchemeV2Req req) {
        if (0 == configs.getH5LendGraySwitchConfig()) {
            return null;
        }
        // 构建还款方式
        H5LendPageConfig.H5Repayment h5Repayment = configs.getH5LendConfig().getH5Repayment();
        H5RepaymentMethodInfo methodInfo = new H5RepaymentMethodInfo();
        methodInfo.setShowKey(h5Repayment.getTitleKey());

        // 极速借款处理
        if (null != req.getScene() && LendSchemeSceneEnum.isConvenientLend(req.getScene().name())) {
            return buildConvenientRepayMethod(methodInfo, h5Repayment, tryLendV2Info, lendSchemeTrailResp, req.getRepaymentWayType());
        }

        // 构建h5还款方式信息
        return lendH5Manage.buildH5RepaymentInfo(tryLendV2Info, lendSchemeTrailResp, req);
    }

    /**
     * 极速借款流程
     *
     * @param methodInfo          H5还款方法信息对象，用于存储构建后的信息。
     * @param h5Repayment         H5贷款页面配置中的还款对象，包含还款计划的丰富文本等信息。
     * @param tryLendV2Info       尝试贷款的V2版本信息，包含贷款相关的详细信息。
     * @param lendSchemeTrailResp 贷款方案追踪响应，用于获取贷款方案的详细信息。
     * @param repaymentWayType    还款方式类型，用于确定如何展示还款信息。
     * @return 返回构建完成的H5RepaymentMethodInfo对象。
     */
    public H5RepaymentMethodInfo buildConvenientRepayMethod(H5RepaymentMethodInfo methodInfo, H5LendPageConfig.H5Repayment h5Repayment,
                                                            TryLendV2Info tryLendV2Info, LendSchemeTrailResp lendSchemeTrailResp, String repaymentWayType) {
        methodInfo.setShowDesc(getShowDesc(h5Repayment.getRepayPlanRichText(), lendSchemeTrailResp));
        methodInfo.setShowValue(getConvenientShowValue(repaymentWayType, h5Repayment));
        // 获取已经封装好的客户端原生的RepaymentMethodInfo，用来填充h5repayWayInfoList
        lendH5Manage.buildRepayWayInfoList(tryLendV2Info, methodInfo, h5Repayment);
        return methodInfo;
    }

    /**
     * 构建基础还款方式方式信息
     *
     * @param detail        还款方法的详细信息，包含是否默认选中、还款方式类型、是否禁用和提示信息等。
     * @param rePayWayTitle 还款方式的标题。
     * @return 返回构建好的H5RepaymentMethodInfo.RepayWayInfo对象，包含是否选中、标题、代码、是否禁用和描述等信息。
     */
    public H5RepaymentMethodInfo.RepayWayInfo buildBaseRepayWayInfo(RepaymentMethodInfo.RepaymentMethodDetail detail, String rePayWayTitle) {
        return H5RepaymentMethodInfo.RepayWayInfo.builder()
                .selected(detail.isDefaultSelected())
                .rePayWayTitle(rePayWayTitle)
                .rePayWayCode(detail.getRepaymentWayType())
                .disabled(detail.isDisabled())
                .rePayWayDesc(detail.getTips())
                .build();
    }


    /**
     * 构建还款方式描述信息
     *
     * @param richText            富文本格式字符串，包含需要替换的占位符，例如 "%s/%s"。
     *                            第一个占位符用于插入首次还款日期，第二个占位符用于插入首次还款金额。
     * @param lendSchemeTrailResp 贷款方案详情响应对象，包含还款计划等信息。
     * @return 格式化后的还款描述信息字符串。
     */
    public String getShowDesc(String richText, LendSchemeTrailResp lendSchemeTrailResp) {
        String firstRepayAmount = lendH5Manage.buildFirstRepayAmount(lendSchemeTrailResp);
        String firstRepayDate = DateUtil.convert2Str(lendSchemeTrailResp.getRepayPlans().get(0).getRepayDate(), DateUtil.MD);
        return String.format(richText, firstRepayDate, firstRepayAmount);
    }


    /**
     * 构建极速借款还款方式value
     *
     * @param repaymentWayType 还款方式类型，用于判断具体的还款方式。
     * @param h5Repayment      H5贷款页面配置中的还款对象，提供不同还款方式的展示标题值。
     * @return 返回根据还款方式不同而定的方便展示的还款方式值。
     */
    private String getConvenientShowValue(String repaymentWayType, H5LendPageConfig.H5Repayment h5Repayment) {
        if (RepaymentWay.isRepayAny(repaymentWayType)) {
            return h5Repayment.getAnyRepayTitleValue();
        } else if (RepaymentWay.isFreeRepay(repaymentWayType)) {
            return RepaymentWay.FREE_REPAY.getCaption();
        } else {
            return h5Repayment.getTitleValue();
        }
    }

}
