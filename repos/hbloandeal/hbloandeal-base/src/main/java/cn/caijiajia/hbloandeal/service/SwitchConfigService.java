package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.hbloandeal.common.bo.ContinueLendConfBo;
import cn.caijiajia.hbloandeal.common.constant.HbloandealConstants;
import cn.caijiajia.hbloandeal.common.enums.LendTypeEnum;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.switchs.starter.core.SwitchContext;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

/**
 * 新的开关相关的服务写在这里
 *
 * @author hh～～
 * @date 2021/11/5 下午5:30
 */
@Service
@Slf4j
public class SwitchConfigService {

    @Autowired
    private SwitchContext switchContext;

    @Autowired
    private Configs configs;

    /**
     * 预借款结果页开关
     */
    public static final String SIGN_ENTRY_PRE_LEND_RESULT_SWITCH = "SIGN_ENTRY_PRE_LEND_RESULT_SWITCH";

    /**
     * 老借款结果页开关
     */
    public static final String SIGN_ENTRY_OLD_LEND_RESULT_SWITCH = "SIGN_ENTRY_OLD_LEND_RESULT_SWITCH";
    /**
     * 轻重资产借款结果页开关
     */
    public static final String SIGN_ENTRY_HEAVY_LIGHT_LEND_RESULT_SWITCH = "SIGN_ENTRY_HEAVY_LIGHT_LEND_RESULT_SWITCH";
    /**
     * 待还页面
     */
    public static final String SIGN_ENTRY_PENDING_REPAY_SWITCH = "SIGN_ENTRY_PENDING_REPAY_SWITCH";

    /**
     * 动码发送
     */
    public static final String RESIGN_SEND_CODE_SWITCH = "RESIGN_SEND_CODE_SWITCH";

    public static final String LEND_LOCATION = "LEND_LOCATION";

    public static final String PROTOCOL_SIGN_SPARKLING = "PROTOCOL_SIGN_SPARKLING";


    /**
     * 无可用卡toast提示优化 & 角标
     */
    public static final String CARD_NO_AVAILABLE_TOAST = "CARD_NO_AVAILABLE_TOAST";

    /**
     * 一键绑卡自动跳转
     */
    public static final String ADD_CARD_AUTO_JUMP = "ADD_CARD_AUTO_JUMP";

    public static final String ALL = "ALL";

    /**
     * 耗时优化-借款第一步-获取订单
     */
    public static final String TB_TL_GET_STAGE_ORDERS = "trylend_getStageOrders";

    /**
     * 耗时优化-借款第一步-去除events返回
     */
    public static final String TB_TL_REMOVE_ENENTS = "trylend_removeEvents";

    /**
     * 试算耗时优化-银行卡过滤策略调用切换开关
     */
    public static final String TB_CARD_FILTER_STRATEGY = "cardFilterStrategy";

    /**
     * 试算耗时优化-优惠券并行调用切换开关
     */
    public static final String TB_TS_COUPON_SCHEME_PARALLEL = "tryScheme_couponParallel";

    /**
     * 耗时优化-无资方优惠券试算下线开关
     */
    public static final String TB_TS_ROUTE_COUPON = "trialscheme_route_coupon";

    /**
     * 耗时优化-试算获取业务数据并行开关
     */
    public static final String TB_TS_DATA_PARALLEL = "tryScheme_dataParallel";

    /**
     * 耗时优化- 试算页面卡列表优化
     */
    public static final String TB_TS_CARD_LIST = "trialscheme_cardList";

    /**
     * 试算耗时优化-借款居住地策略调用切换开关
     */
    public static final String TB_LEND_LOCATION_STRATEGY = "lendLocationStrategy";

    /**
     * 试算耗时优化-营销优惠券场景策略调用切换开关
     */
    public static final String TB_COUPON_MARKET_SCENE_STRATEGY = "couponMarketSceneStrategy";

    /**
     * 试算耗时优化-营销优惠券结果策略调用切换开关
     */
    public static final String TB_COUPON_MARKET_RESULT_STRATEGY = "couponMarketResultStrategy";

    private static final String DEFAULT = "DEFAULT";

    /**
     * debitaccount下线接口切换开关
     *
     * @return
     */
    public Boolean offlineDebiatccountSwitch() {
        return 1 == switchContext.getSwitch("creditpay_offline_debitaccount_switch", Integer.class, 0);
    }


    /**
     * 重资产预借款结果页协议签约露出开关
     *
     * @return
     */
    public Boolean signEntryPreLendResultSwitch(String type) {
        return 1 == configs.getSignEntrySwitchConfig().get(type);

    }

    /**
     * 借款环节人行协议强制阅读改造开关
     *
     * @return
     */
    public Boolean judgeLendPbcAgreementPopupSwitch() {
        return 1 == switchContext.getSwitch("hbloandeal_judge_lend_pbc_agreement_popup_switch", Integer.class, 0);
    }

    /**
     * 协议异步获取开关
     *
     * @param assetBank
     * @return
     */
    public Boolean asyncBuildAgreementSwitch(String assetBank) {
        return CollectionUtils.isNotEmpty(configs.getProtcolAsyncBanks()) && configs.getProtcolAsyncBanks().contains(assetBank);
    }

    /**
     * cardnegine下线终极版开关
     *
     * @return
     */
    public Boolean offlineCardengineV2Switch() {
        return 1 == switchContext.getSwitch("hbloandeal_offline_cardengine_v2_switch", Integer.class, 0);
    }


    /**
     * cardengine 下线接口配合迁移改造开关
     *
     * @return
     */
    public Boolean cardenegineOfflineSwitch() {
        return 1 == switchContext.getSwitch("hbloandeal_cardenegine_offline_switch", Integer.class, 0);
    }

    /**
     * fix 绑卡busiType
     *
     * @return
     */
    public Boolean fixBindCardBusiTypeSwitch() {
        return 1 == switchContext.getSwitch("hbloandeal_fix_bind_card_busitype_switch", Integer.class, 0);
    }

    /**
     * 借款协议签约改造开关
     *
     * @return
     */
    public Boolean protocolSignSwitch() {
        return 1 == switchContext.getSwitch("hbloandeal_protocol_sign_switch", Integer.class, 0);
    }


    /**
     * 绑卡场景更换子场景码
     *
     * @return
     */
    public Boolean bindCardSubSceneCodeSwitch() {
        return 1 == switchContext.getSwitch("hbloandeal_bind_card_sub_scene_code_switch", Integer.class, 0);
    }

    /**
     * 银行卡详情详情页新老流程页面切换开关
     *
     * @return
     */
    public Boolean cardPageDetailsNewProcessSwitch() {
        return 1 == switchContext.getSwitch("hbloandeal_card_page_details_new_process_switch", Integer.class, 0);
    }

    /**
     * paymentCore下线开关
     *
     * @return
     */
    public Boolean paymentCoreOfflineSwitch() {
        return 1 == switchContext.getSwitch("hbloandeal_paymentcore_offline_switch", Integer.class, 0);
    }

    /**
     * 结清证明v2切换开关
     *
     * @return
     */
    public Boolean settleIssueV2Swtich() {
        return 1 == switchContext.getSwitch("hbloandeal_settle_issue_v2_swtich", Integer.class, 0);
    }

    public Boolean apiRepayCardListHotFix() {
        return 1 == switchContext.getSwitch("hbloandeal_api_card_list_hotfix_switch", Integer.class, 0);
    }

    /**
     * 解决bizflow升级facts问题。升级完毕可删
     *
     * @return
     */
    public Boolean bizFlowUpgradeFactsFixSwitch() {
        return 1 == switchContext.getSwitch("hbloandeal_bizflow_upgrade_facts_fix_switch", Integer.class, 0);
    }

    /**
     * 还款页面优化开关
     *
     * @return
     */
    public Boolean repayPageBetterSwitch() {
        return 1 == switchContext.getSwitch("hbloandeal_repay_page_better_switch", Integer.class, 0);
    }

    /**
     * 新解绑卡逻辑开关
     *
     * @return
     */
    public Boolean unbindJudgeSwitch() {
        return 1 == switchContext.getSwitch("hbloandeal_unbind_judge_switch", Integer.class, 0);
    }

    /**
     * 预借款借款卡
     *
     * @param scene 功能场景
     * @return
     */
    public Boolean preLoanTrialSchemeOptimizeSwitch(String scene) {
        try {
            Map<String, Boolean> trialSchemeOptimizeConf = configs.getTrialSchemeOptimizeConf();
            if (Objects.isNull(trialSchemeOptimizeConf)) {
                return false;
            }
            if (Objects.nonNull(trialSchemeOptimizeConf.get(scene))) {
                return trialSchemeOptimizeConf.get(scene);
            } else {
                return false;
            }
        } catch (Exception e) {
            log.warn("trialSchemeOptimizeSwitch error", e);
            return false;
        }
    }

    /**
     * 未实名用户卡列表展示优化开关
     *
     * @return
     */
    public Boolean notRealUserCardBetterFixSwitch() {
        return 1 == switchContext.getSwitch("hbloandeal_not_real_user_card_better_fix_switch", Integer.class, 0);
    }

    /**
     * 主营借款卡
     *
     * @param scene 功能场景
     * @return
     */
    public Boolean loanTrialSchemeOptimizeSwitch(String scene) {
        try {
            Map<String, Boolean> trialSchemeOptimizeConf = configs.getLoanTrialSchemeOptimizeConf();
            if (Objects.isNull(trialSchemeOptimizeConf)) {
                return false;
            }
            if (Objects.nonNull(trialSchemeOptimizeConf.get(scene))) {
                return trialSchemeOptimizeConf.get(scene);
            } else {
                return false;
            }
        } catch (Exception e) {
            log.warn("loanTrialSchemeOptimizeSwitch error", e);
            return false;
        }
    }


    /**
     * 借款卡试算总开关
     *
     * @param scene     功能场景
     * @param lendScene 借款场景
     * @return
     */
    public Boolean trialSchemeOptimizeMainSwitch(String scene, String lendScene) {
        if (LendTypeEnum.isHeavyPreLoan(lendScene)) {
            return preLoanTrialSchemeOptimizeSwitch(scene);
        }
        if (LendTypeEnum.LOAN.name().equals(lendScene)) {
            return loanTrialSchemeOptimizeSwitch(scene);
        }
        return false;
    }

    /**
     * 支付方式传卡可用数量开关
     *
     * @return
     */
    public Boolean repayToolCardNumSwitch() {
        return 1 == switchContext.getSwitch("hbloandeal_repay_tool_card_num_switch", Integer.class, 0);
    }

    /**
     * 默认卡设置优化开关
     *
     * @return
     */
    public Boolean defaultCardSetCheckSwitch() {
        return 1 == switchContext.getSwitch("hbloandeal_default_card_set_check_switch", Integer.class, 0);
    }

    /**
     * 还款可用优惠券获取开关
     *
     * @return
     */
    public Boolean repayAvailableCouponsGetSwitch() {
        return 1 == switchContext.getSwitch("hbloandeal_repay_available_coupons_get_switch", Integer.class, 0);
    }

    /**
     * 线下还款调用接口迁移开关
     *
     * @return
     */
    public Boolean offlineRepayMoveSwitch() {
        return 1 == switchContext.getSwitch("hbloandeal_offline_repay_move_switch", Integer.class, 0);
    }

    /**
     * 资方下线-线上还款标准化改造
     *
     * @return
     */
    public Boolean noncooperationAssetRepaySwitch() {
        return 1 == switchContext.getSwitch("hbloandeal_noncooperation_asset_repay_switch", Integer.class, 0);
    }

    /**
     * 还款支持api卡开关
     *
     * @return
     */
    public Boolean repaySupportApiCardSwitch() {
        return 1 == switchContext.getSwitch("hbloandeal_repay_support_api_card_switch", Integer.class, 0);
    }

    /**
     * 还款-借款详情页样式改动开关
     *
     * @return true/false
     */
    public Boolean repayLendDetailsStyleSwitch() {
        return 1 == switchContext.getSwitch("hbloandeal_repay_lend_details_style_switch", Integer.class, 0);
    }

    /**
     * 还款-借款详情页字段取值更改
     *
     * @return true/false
     */
    public Boolean repayLendDetailsFieldsSwitch() {
        return 1 == switchContext.getSwitch("hbloandeal_repay_lend_details_fields_switch", Integer.class, 0);
    }

    /**
     * 还款记录列表页展示ao预约记录开关 REQ-29177
     *
     * @return 0关/1开
     */
    public Boolean repayPageBetterV2Switch() {
        return 1 == switchContext.getSwitch("hbloandeal_repay_page_better_v2_switch", Integer.class, 0);
    }

    /**
     * 账单还款校验接入账务车间开关
     *
     * @return
     */
    public Boolean billRepayCheckSwitch() {
        return 1 == switchContext.getSwitch("hbloandeal_bill_repay_check_switch", Integer.class, 0);
    }

    /**
     * 会员开通下沉到LE灰度开关
     *
     * @return true:灰度内|false：灰度外
     */
    public Boolean vipOpenUndertakesByLE() {
        return 1 == switchContext.getSwitch("hbloandeal_open_vip_undertakes_by_le", Integer.class, 0);
    }

    /**
     * 提额降息功能开关支持by资方配置
     *
     * @param assetBank 资方bank
     * @return true 打开/false 关闭
     */
    public Boolean userDiscountGraySwitch(String assetBank) {
        try {
            Map<String, Boolean> userDiscountGrayConf = configs.getUserDiscountGray();
            if (userDiscountGrayConf.containsKey(assetBank)) {
                return BooleanUtils.isTrue(userDiscountGrayConf.get(assetBank));
            } else {
                return BooleanUtils.isTrue(userDiscountGrayConf.get(HbloandealConstants.DEFAULT));
            }
        } catch (Exception e) {
            log.error("提额降息功能开关支持by资方配置获取异常：", e);
            return false;
        }
    }

    /**
     * 新的协议获取流程切换开关
     *
     * @param assetBank 资方bank
     * @return 是否走新的协议获取流程
     */
    public Boolean getAgreementConfBetterSwitch(String assetBank) {
        try {
            Map<String, Integer> agreementConfBetterConf = configs.getAgreementConfBetterSwitch();
            // 判断是否全开
            Integer allFlag = agreementConfBetterConf.get(ALL);
            if (1 == allFlag) {
                return true;
            }

            // 获取资方配置
            if (Objects.nonNull(agreementConfBetterConf.get(assetBank))) {
                return 1 == agreementConfBetterConf.get(assetBank);
            }
            return false;
        } catch (Exception e) {
            log.error("新的协议获取流程切换开关：{}", assetBank, e);
            return false;
        }
    }


    /**
     * 借款提交强弹多份协议开关
     *
     * @return 强弹多份协议开关
     */
    public boolean popupManyAgreementSwitch() {
        return 1 == configs.getPopupManyAgreementConfig();
    }


    /**
     * 轻资产连续借款开关
     *
     * @return true/false
     */
    public boolean lightContinueLendSwitch() {
        try {
            ContinueLendConfBo continueLendConf = configs.getContinueLendConf();
            if (Objects.isNull(continueLendConf)) {
                return false;
            }
            return 1 == continueLendConf.getContinueLendSwitch();
        } catch (Exception e) {
            log.error("lightContinueLendSwitch异常", e);
            return false;
        }
    }

    /**
     * by资金包资方开关配置，有资金包先按照资金包读取，再按照资方读取，最后如果未读到则读default
     *
     * @param assetId   资金包
     * @param assetBank 资方
     * @param conf      开关配置信息
     * @return 开关是否命中 true打开/false关闭
     */
    public boolean confByAssetIdThenBank(String assetId, String assetBank, Map<String, Integer> conf) {
        try {
            if (MapUtils.isEmpty(conf)) {
                return false;
            }
            Integer flag = conf.get(assetId);
            if (Objects.isNull(flag)) {
                flag = conf.get(assetBank);
            }
            if (Objects.isNull(flag)) {
                flag = conf.get(DEFAULT);
            }
            return Objects.nonNull(flag) && 1 == flag;

        } catch (Exception e) {
            log.error("confByAssetIdThenBank error", e);
            return false;
        }
    }

    /**
     * 耗时优化开关
     *
     * @param scene 场景
     * @return true/false
     */
    public boolean timeBetterSwitch(String scene) {
        try {
            Map<String, Boolean> timeBetter = configs.getTimeBetterConf();
            if (MapUtils.isEmpty(timeBetter)) {
                return false;
            }
            Boolean open = timeBetter.get(scene);
            return BooleanUtils.isTrue(open);
        } catch (Exception e) {
            log.warn("耗时优化开关获取异常", e);
            return false;
        }
    }

}
