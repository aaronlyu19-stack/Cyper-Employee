package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.hbloandeal.bo.h5.H5LendTrialPageInfoBo;
import cn.caijiajia.hbloandeal.bo.h5.H5PreLendPageInfoBo;
import cn.caijiajia.hbloandeal.bo.h5.component.*;
import cn.caijiajia.hbloandeal.common.bo.H5LendUserUseProfessionBo;
import cn.caijiajia.hbloandeal.common.bo.LendUseTypeBo;
import cn.caijiajia.hbloandeal.common.bo.RepayDetailBo;
import cn.caijiajia.hbloandeal.common.bo.UserProfessionVo;
import cn.caijiajia.hbloandeal.common.req.h5.H5PreLendReq;
import cn.caijiajia.hbloandeal.common.resp.h5.H5LendTrialResp;
import cn.caijiajia.hbloandeal.lend.h5.H5PbcAgreementResp;
import cn.caijiajia.hbloandeal.repay.bo.H5RepaySubmitCheckResultBo;
import cn.caijiajia.hbloandeal.repay.bo.PendingRepayTrialBo;
import cn.caijiajia.hbloandeal.repay.resp.PendingRepayCheckSubmitResp;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.MoneyUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 构建组件信息
 *
 * @author hh～～
 * @date 2022/2/25 下午6:23
 */
@Service
public class ComponentDataBuildService {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private H5LendCacheService h5LendCacheService;

    private static final String LEND_TRIAL_PAGE_HEAD_STEP = "LEND_TRIAL_PAGE_HEAD_STEP";

    private static final String LEND_TRIAL_PAGE_COMPLETION_RATIO = "LEND_TRIAL_PAGE_COMPLETION_RATIO";

    private static final String LEND_TRIAL_PAGE_LEND_AMT = "LEND_TRIAL_PAGE_LEND_AMT";

    private static final String LEND_TRIAL_PAGE_STAGE = "LEND_TRIAL_PAGE_STAGE";

    private static final String LEND_TRIAL_PAGE_REPAY_TYPE = "LEND_TRIAL_PAGE_REPAY_TYPE";

    private static final String LEND_TRIAL_PAGE_TOTAL_RATIO = "LEND_TRIAL_PAGE_TOTAL_RATIO";

    private static final String LEND_TRIAL_PAGE_COLLECTIOAN_CARD = "LEND_TRIAL_PAGE_COLLECTIOAN_CARD";

    private static final String LEND_TRIAL_PAGE_LEND_ORGANIZATION = "LEND_TRIAL_PAGE_LEND_ORGANIZATION";

    private static final String LEND_TRIAL_PAGE_CONSUME_USE = "LEND_TRIAL_PAGE_CONSUME_USE";

    private static final String LEND_TRIAL_PAGE_OCCUPATION = "LEND_TRIAL_PAGE_OCCUPATION";

    private static final String PRE_LEND_PAGE_DISPLAY_INFO = "PRE_LEND_PAGE_DISPLAY_INFO";

    private static final String PRE_LEND_PAGE_PROTOCOL = "PRE_LEND_PAGE_PROTOCOL";

    private static final String PRE_LEND_PAGE_SUPPLEMENT_ITEM = "PRE_LEND_PAGE_SUPPLEMENT_ITEM";

    private static final String KEY_WORD_LEND_AMT = "lendAmt";

    private static final String KEY_WORD_LEND_STAGE = "lendStage";

    private static final String KEY_WORD_REPAY_TYPE = "repayType";

    private static final String KEY_WORD_FIRST_REPAY_DATE = "firstRepayDate";

    private static final String KEY_WORD_DAY_RATIO = "dayRatio";

    private static final String KEY_WORD_YEAR_RATIO = "yearRatio";

    private static final String KEY_WORD_TOTAL_RATIO = "totalRatio";

    private static final String KEY_WORD_COLLECTION_ACCOUNT = "collectionAccount";

    private static final String KEY_WORD_START_END_TIME = "startEndTime";

    private static final String KEY_WORD_REPAY_DAY = "repayDay";

    private static final String KEY_WORD_LEND_PURPOSE = "lendPurpose";

    private static final String KEY_WORD_LEND_ORGANIZATION = "lendOrganization";
    /**
     * 还款确认页面处理
     */
    private static final String PENDING_CHECK_RESULT_TOTAL_AMT = "PENDING_CHECK_RESULT_TOTAL_AMT";
    private static final String PENDING_CHECK_RESULT_PRINCIPAL = "PENDING_CHECK_RESULT_PRINCIPAL";
    private static final String PENDING_CHECK_RESULT_INTEREST = "PENDING_CHECK_RESULT_INTEREST";
    private static final String PENDING_CHECK_RESULT_FEE = "PENDING_CHECK_RESULT_FEE";
    private static final String PENDING_CHECK_RESULT_WARRANTYFEE = "PENDING_CHECK_RESULT_WARRANTYFEE";
    private static final String PENDING_CHECK_RESULT_EARLYSETTLEFEE = "PENDING_CHECK_RESULT_EARLYSETTLEFEE";
    private static final String PENDING_CHECK_RESULT_LATEFEE = "PENDING_CHECK_RESULT_LATEFEE";
    private static final String PENDING_CHECK_RESULT_CARD_INFO = "PENDING_CHECK_RESULT_CARD_INFO";


    /**
     * 填充借款试算页面组件数据
     *
     * @param componentCode
     * @param componentDataConfig
     * @param h5LendTrialPageInfoBo
     * @return
     */
    public H5LendTrialResp.ComponentInfo buildLendTrialComponentDataInfo(String componentCode, Map<String, Object> componentDataConfig, H5LendTrialPageInfoBo h5LendTrialPageInfoBo) {

        Object component = componentDataConfig.get(componentCode);
        switch (componentCode) {
            /**
             * 借款试算页头部步骤组件
             */
            case LEND_TRIAL_PAGE_HEAD_STEP:
                return buildLendTrialPageHead(component, h5LendTrialPageInfoBo.getCurrentStep());
            /**
             * 借款试算页进度组件
             */
            case LEND_TRIAL_PAGE_COMPLETION_RATIO:
                return buildLendTrialPageCompletionRatio(component, h5LendTrialPageInfoBo.getCompletionRatio());
            /**
             * 借款试算页借款金额
             */
            case LEND_TRIAL_PAGE_LEND_AMT:
                return buildLendTrialPageLendAmt(component, h5LendTrialPageInfoBo);
            /**
             *  借款试算页期数组件
             */
            case LEND_TRIAL_PAGE_STAGE:
                return buildLendTrialPageStage(component, h5LendTrialPageInfoBo);
            /**
             *  借款试算页还款方式组件
             */
            case LEND_TRIAL_PAGE_REPAY_TYPE:
                return buildLendTrialPageRepayWay(component, h5LendTrialPageInfoBo);
            /**
             *  借款试算页总利息组件
             */
            case LEND_TRIAL_PAGE_TOTAL_RATIO:
                return buildLendTrialPageTotalRatio(component, h5LendTrialPageInfoBo);
            /**
             * 借款试算页收款卡组件
             */
            case LEND_TRIAL_PAGE_COLLECTIOAN_CARD:
                return buildLendTrialPageCollectionCard(component, h5LendTrialPageInfoBo);
            /**
             * 借款试算页放款机构组件
             */
            case LEND_TRIAL_PAGE_LEND_ORGANIZATION:
                return buildLendTrialPageLendOrganization(component);
            /**
             * 借款试算页消费用途组件
             */
            case LEND_TRIAL_PAGE_CONSUME_USE:
                return buildLendTrialPageConsumeUse(component, h5LendTrialPageInfoBo);
            /**
             * 借款试算页职业组件
             */
            case LEND_TRIAL_PAGE_OCCUPATION:
                return buildLendTrialPageOccupation(component, h5LendTrialPageInfoBo);
            default:
                break;
        }
        return null;
    }


    /**
     * 构建prelend 页面组件信息
     *
     * @param componentCode
     * @param componentDataConfig
     * @param req
     * @return
     */
    public H5LendTrialResp.ComponentInfo buildPreLendComponentDataInfo(String componentCode, Map<String, Object> componentDataConfig, H5PreLendReq req, H5PreLendPageInfoBo h5PreLendPageInfoBo) {
        Object component = componentDataConfig.get(componentCode);
        switch (componentCode) {
            /**
             * 借款提交头部步骤组件
             */
            case LEND_TRIAL_PAGE_HEAD_STEP:
                return buildLendTrialPageHead(component, h5PreLendPageInfoBo.getCurrentStep());
            /**
             * 借款提交页进度组件
             */
            case LEND_TRIAL_PAGE_COMPLETION_RATIO:
                return buildLendTrialPageCompletionRatio(component, h5PreLendPageInfoBo.getCompletionRatio());
            /**
             * 预提交页主体页面信息
             */
            case PRE_LEND_PAGE_DISPLAY_INFO:
                return buildPreLendPageDisplayInfo(component, req);
            /**
             * 预提交页协议信息
             */
            case PRE_LEND_PAGE_PROTOCOL:
                return buildPreLendPageProtocol(component, h5PreLendPageInfoBo);
            /**
             * 预提交页补件信息
             */
            case PRE_LEND_PAGE_SUPPLEMENT_ITEM:
                return buildPreLendPageSupplementItem(component, h5PreLendPageInfoBo);
            default:
                break;
        }
        return null;
    }

    /**
     * 预提交页补件信息
     *
     * @param component
     * @param h5PreLendPageInfoBo
     * @return
     */
    private H5LendTrialResp.ComponentInfo buildPreLendPageSupplementItem(Object component, H5PreLendPageInfoBo h5PreLendPageInfoBo) {
        PreLendPageSupplementItemComponent preLendPageSupplementItemComponent = JSON.parseObject(JSON.toJSONString(component), PreLendPageSupplementItemComponent.class);
        PreLendPageSupplementItemComponent.SupplementItemComponent componentData = preLendPageSupplementItemComponent.getComponentData();
        componentData.setSupplementMessage(h5PreLendPageInfoBo.getSupplementMessage());
        componentData.setSupplementNegativeInfo(h5PreLendPageInfoBo.getSupplementNegativeInfo());
        componentData.setSupplementPositiveInfo(h5PreLendPageInfoBo.getSupplementPositiveInfo());
        preLendPageSupplementItemComponent.setComponentData(componentData);
        return JSON.parseObject(JSON.toJSONString(preLendPageSupplementItemComponent), H5LendTrialResp.ComponentInfo.class);

    }

    /**
     * repaycheck 页面信息
     *
     * @param componentCode
     * @param componentDataConfig
     * @return
     */
    public H5LendTrialResp.ComponentInfo buildRepayCheckSubmitResultPage(String componentCode, Map<String, Object> componentDataConfig, H5RepaySubmitCheckResultBo h5RepaySubmitCheckResultBo) {
        Object component = componentDataConfig.get(componentCode);
        switch (componentCode) {
            case PENDING_CHECK_RESULT_TOTAL_AMT:
                return buildRepayPendingCheckTotalAmount(component, h5RepaySubmitCheckResultBo);
            case PENDING_CHECK_RESULT_PRINCIPAL:
                return buildRepayPendingCheckPrincipal(component, h5RepaySubmitCheckResultBo);
            //罚息
            case PENDING_CHECK_RESULT_INTEREST:
                return buildRepayPendingCheckInterest(component, h5RepaySubmitCheckResultBo);
            case PENDING_CHECK_RESULT_FEE:
                return buildRepayPendingCheckFee(component, h5RepaySubmitCheckResultBo);
            case PENDING_CHECK_RESULT_WARRANTYFEE:
                return buildRepayPendingCheckWarrantyFee(component, h5RepaySubmitCheckResultBo);
            case PENDING_CHECK_RESULT_EARLYSETTLEFEE:
                return buildRepayPendingCheckEarlySettleFee(component, h5RepaySubmitCheckResultBo);
            case PENDING_CHECK_RESULT_LATEFEE:
                return buildRepayPendingCheckLateFee(component, h5RepaySubmitCheckResultBo);
            case PENDING_CHECK_RESULT_CARD_INFO:
                return buildRepayPendingCheckCard(component, h5RepaySubmitCheckResultBo);
            default:
                break;
        }
        return null;
    }


    /**
     * 还款提交校验总金额
     *
     * @param component
     * @param h5RepaySubmitCheckResultBo
     * @return
     */
    private H5LendTrialResp.ComponentInfo buildRepayPendingCheckTotalAmount(Object component, H5RepaySubmitCheckResultBo h5RepaySubmitCheckResultBo) {
        PendingRepayCheckSubmitResultComponent pendingRepayCheckSubmitResultComponent = JSON.parseObject(JSON.toJSONString(component), PendingRepayCheckSubmitResultComponent.class);
        PendingRepayCheckSubmitResp pendingRepayCheckSubmitResp = h5RepaySubmitCheckResultBo.getPendingRepayCheckSubmitResp();
        pendingRepayCheckSubmitResultComponent.getComponentData().setValue(MoneyUtil.fenInteger2YuanStr(pendingRepayCheckSubmitResp.getActualRepayAmount()));
        return JSON.parseObject(JSON.toJSONString(pendingRepayCheckSubmitResultComponent), H5LendTrialResp.ComponentInfo.class);
    }

    /**
     * 还款提交校验本金
     *
     * @param component
     * @param h5RepaySubmitCheckResultBo
     * @return
     */
    private H5LendTrialResp.ComponentInfo buildRepayPendingCheckPrincipal(Object component, H5RepaySubmitCheckResultBo h5RepaySubmitCheckResultBo) {
        PendingRepayCheckSubmitResultComponent pendingRepayCheckSubmitResultComponent = JSON.parseObject(JSON.toJSONString(component), PendingRepayCheckSubmitResultComponent.class);
        PendingRepayTrialBo pendingRepayTrialBo = h5RepaySubmitCheckResultBo.getPendingRepayTrialBo();
        //计算本金
        Integer principal = pendingRepayTrialBo.getRepayOrderInfoList().stream()
                .mapToInt(repayOrderInfo -> repayOrderInfo.getStageRepayInfoList().stream()
                        .mapToInt(stageRepayInfo -> Optional.ofNullable(stageRepayInfo.getLeftPrincipal()).orElse(0)).sum()).sum();
        if (principal == 0) {
            return null;
        }
        pendingRepayCheckSubmitResultComponent.getComponentData().setValue(MoneyUtil.fenInteger2YuanStr(principal));
        return JSON.parseObject(JSON.toJSONString(pendingRepayCheckSubmitResultComponent), H5LendTrialResp.ComponentInfo.class);
    }

    /**
     * 还款提交校验利息
     *
     * @param component
     * @param h5RepaySubmitCheckResultBo
     * @return
     */
    private H5LendTrialResp.ComponentInfo buildRepayPendingCheckFee(Object component, H5RepaySubmitCheckResultBo h5RepaySubmitCheckResultBo) {
        PendingRepayCheckSubmitResultComponent pendingRepayCheckSubmitResultComponent = JSON.parseObject(JSON.toJSONString(component), PendingRepayCheckSubmitResultComponent.class);
        PendingRepayTrialBo pendingRepayTrialBo = h5RepaySubmitCheckResultBo.getPendingRepayTrialBo();

        //计算息费
        Integer fee = pendingRepayTrialBo.getRepayOrderInfoList().stream()
                .mapToInt(repayOrderInfo -> repayOrderInfo.getStageRepayInfoList().stream()
                        .mapToInt(stageRepayInfo -> Optional.ofNullable(stageRepayInfo.getLeftFee()).orElse(0)).sum()).sum();
        if (fee == 0) {
            return null;
        }

        pendingRepayCheckSubmitResultComponent.getComponentData().setValue(MoneyUtil.fenInteger2YuanStr(fee));
        return JSON.parseObject(JSON.toJSONString(pendingRepayCheckSubmitResultComponent), H5LendTrialResp.ComponentInfo.class);
    }

    /**
     * 还款提交提前结清手续费
     *
     * @param component
     * @param h5RepaySubmitCheckResultBo
     * @return
     */
    private H5LendTrialResp.ComponentInfo buildRepayPendingCheckEarlySettleFee(Object component, H5RepaySubmitCheckResultBo h5RepaySubmitCheckResultBo) {
        PendingRepayCheckSubmitResultComponent pendingRepayCheckSubmitResultComponent = JSON.parseObject(JSON.toJSONString(component), PendingRepayCheckSubmitResultComponent.class);
        PendingRepayTrialBo pendingRepayTrialBo = h5RepaySubmitCheckResultBo.getPendingRepayTrialBo();

        //计算提前结清手续费
        Integer earlySettleFee = pendingRepayTrialBo.getRepayOrderInfoList().stream()
                .mapToInt(repayOrderInfo -> repayOrderInfo.getStageRepayInfoList().stream()
                        .mapToInt(stageRepayInfo -> Optional.ofNullable(stageRepayInfo.getLeftEarlySettleFee()).orElse(0)).sum()).sum();
        if (earlySettleFee == 0) {
            return null;
        }

        pendingRepayCheckSubmitResultComponent.getComponentData().setValue(MoneyUtil.fenInteger2YuanStr(earlySettleFee));
        return JSON.parseObject(JSON.toJSONString(pendingRepayCheckSubmitResultComponent), H5LendTrialResp.ComponentInfo.class);
    }


    /**
     * 还款提交校验滞纳金
     *
     * @param component
     * @param h5RepaySubmitCheckResultBo
     * @return
     */
    private H5LendTrialResp.ComponentInfo buildRepayPendingCheckLateFee(Object component, H5RepaySubmitCheckResultBo h5RepaySubmitCheckResultBo) {
        PendingRepayCheckSubmitResultComponent pendingRepayCheckSubmitResultComponent = JSON.parseObject(JSON.toJSONString(component), PendingRepayCheckSubmitResultComponent.class);
        PendingRepayTrialBo pendingRepayTrialBo = h5RepaySubmitCheckResultBo.getPendingRepayTrialBo();

        //计算滞纳金
        Integer lateFee = pendingRepayTrialBo.getRepayOrderInfoList().stream()
                .mapToInt(repayOrderInfo -> repayOrderInfo.getStageRepayInfoList().stream()
                        .mapToInt(stageRepayInfo -> Optional.ofNullable(stageRepayInfo.getLeftLateFee()).orElse(0)).sum()).sum();
        if (lateFee == 0) {
            return null;
        }

        pendingRepayCheckSubmitResultComponent.getComponentData().setValue(MoneyUtil.fenInteger2YuanStr(lateFee));
        return JSON.parseObject(JSON.toJSONString(pendingRepayCheckSubmitResultComponent), H5LendTrialResp.ComponentInfo.class);
    }


    /**
     * 还款提交校验担保费
     *
     * @param component
     * @param h5RepaySubmitCheckResultBo
     * @return
     */
    private H5LendTrialResp.ComponentInfo buildRepayPendingCheckWarrantyFee(Object component, H5RepaySubmitCheckResultBo h5RepaySubmitCheckResultBo) {
        PendingRepayCheckSubmitResultComponent pendingRepayCheckSubmitResultComponent = JSON.parseObject(JSON.toJSONString(component), PendingRepayCheckSubmitResultComponent.class);
        PendingRepayTrialBo pendingRepayTrialBo = h5RepaySubmitCheckResultBo.getPendingRepayTrialBo();

        //计算担保费
        Integer warrantyFee = pendingRepayTrialBo.getRepayOrderInfoList().stream()
                .mapToInt(repayOrderInfo -> repayOrderInfo.getStageRepayInfoList().stream()
                        .mapToInt(stageRepayInfo -> Optional.ofNullable(stageRepayInfo.getLeftWarrantyFee()).orElse(0)).sum()).sum();
        if (warrantyFee == 0) {
            return null;
        }

        pendingRepayCheckSubmitResultComponent.getComponentData().setValue(MoneyUtil.fenInteger2YuanStr(warrantyFee));
        return JSON.parseObject(JSON.toJSONString(pendingRepayCheckSubmitResultComponent), H5LendTrialResp.ComponentInfo.class);
    }

    /**
     * 还款提交校验罚息
     *
     * @param component
     * @param h5RepaySubmitCheckResultBo
     * @return
     */
    private H5LendTrialResp.ComponentInfo buildRepayPendingCheckInterest(Object component, H5RepaySubmitCheckResultBo h5RepaySubmitCheckResultBo) {
        PendingRepayCheckSubmitResultComponent pendingRepayCheckSubmitResultComponent = JSON.parseObject(JSON.toJSONString(component), PendingRepayCheckSubmitResultComponent.class);
        PendingRepayTrialBo pendingRepayTrialBo = h5RepaySubmitCheckResultBo.getPendingRepayTrialBo();
        //计算罚息
        Integer interest = pendingRepayTrialBo.getRepayOrderInfoList().stream()
                .mapToInt(repayOrderInfo -> repayOrderInfo.getStageRepayInfoList().stream()
                        .mapToInt(stageRepayInfo -> Optional.ofNullable(stageRepayInfo.getLeftInterest()).orElse(0)).sum()).sum();
        if (interest == 0) {
            return null;
        }
        pendingRepayCheckSubmitResultComponent.getComponentData().setValue(MoneyUtil.fenInteger2YuanStr(interest));
        return JSON.parseObject(JSON.toJSONString(pendingRepayCheckSubmitResultComponent), H5LendTrialResp.ComponentInfo.class);
    }


    /**
     * 还款提交校验卡相关信息
     *
     * @param component
     * @param h5RepaySubmitCheckResultBo
     * @return
     */
    private H5LendTrialResp.ComponentInfo buildRepayPendingCheckCard(Object component, H5RepaySubmitCheckResultBo h5RepaySubmitCheckResultBo) {
        PendingRepayCheckSubmitCardResultComponent pendingRepayCheckSubmitResultComponent = JSON.parseObject(JSON.toJSONString(component), PendingRepayCheckSubmitCardResultComponent.class);
        PendingRepayCheckSubmitResp pendingRepayCheckSubmitResp = h5RepaySubmitCheckResultBo.getPendingRepayCheckSubmitResp();

        PendingRepayCheckSubmitCardResultComponent.RepayAccount repayAccount = PendingRepayCheckSubmitCardResultComponent.RepayAccount.builder()
                .value(pendingRepayCheckSubmitResp.getCards())
                .keyName(pendingRepayCheckSubmitResultComponent.getComponentData().getKeyName()).build();
        pendingRepayCheckSubmitResultComponent.setComponentData(repayAccount);
        return JSON.parseObject(JSON.toJSONString(pendingRepayCheckSubmitResultComponent), H5LendTrialResp.ComponentInfo.class);
    }

    /**
     * 预提交页协议信息
     *
     * @param component
     * @param h5PreLendPageInfoBo
     * @return
     */
    private H5LendTrialResp.ComponentInfo buildPreLendPageProtocol(Object component, H5PreLendPageInfoBo h5PreLendPageInfoBo) {
        PreLendPageProtocolComponent preLendPageProtocolComponent = JSON.parseObject(JSON.toJSONString(component), PreLendPageProtocolComponent.class);
        PreLendPageProtocolComponent.H5PbcAgreementData componentData = preLendPageProtocolComponent.getComponentData();
        H5PbcAgreementResp pbcAgreementResp = h5PreLendPageInfoBo.getPbcAgreementResp();
        componentData.setAssetLoanAgreement(pbcAgreementResp.getAssetLoanAgreement());
        componentData.setPbcAgreement(pbcAgreementResp.getPbcAgreement());
        componentData.setCheckDesc(pbcAgreementResp.getCheckDesc());
        componentData.setDefaultCheck(pbcAgreementResp.getDefaultCheck());
        componentData.setForcePopUp(pbcAgreementResp.getForcePopUp());
        componentData.setNeedCheckBox(pbcAgreementResp.getNeedCheckBox());
        componentData.setTipForUnchecked(pbcAgreementResp.getTipForUnchecked());
        preLendPageProtocolComponent.setComponentData(componentData);
        return JSON.parseObject(JSON.toJSONString(preLendPageProtocolComponent), H5LendTrialResp.ComponentInfo.class);
    }

    /**
     * 预提交页主体页面信息
     *
     * @param component
     * @param req
     * @return
     */
    private H5LendTrialResp.ComponentInfo buildPreLendPageDisplayInfo(Object component, H5PreLendReq req) {

        PreLendPageDisplayInfoComponent preLendPageDisplayInfoComponent = JSON.parseObject(JSON.toJSONString(component), PreLendPageDisplayInfoComponent.class);
        PreLendPageDisplayInfoComponent.PreLendPageDisplayInfoComponentData preLendPageDisplayInfoComponentData = preLendPageDisplayInfoComponent.getComponentData();
        List<PreLendPageDisplayInfoComponent.TabBaseInfo> accountData = preLendPageDisplayInfoComponentData.getContent();
        H5LendTrialPageInfoBo h5LendTrialPageInfoBo = h5LendCacheService.h5LendTrialPageInfoBo(req.getLoanLifeToken());
        String repayStartTime = buildRepayTime(req.getRepayStartTime());
        String repayEndTime = buildRepayTime(req.getRepayEndTime());
        accountData.stream().forEach(tabBaseInfo -> {
            String keyWord = tabBaseInfo.getKeyWord();
            switch (keyWord) {
                case KEY_WORD_LEND_AMT:
                    tabBaseInfo.setValue(MoneyUtil.decimalFormatForYuan(req.getLendAmount()) + "元");
                    break;
                case KEY_WORD_LEND_STAGE:
                    tabBaseInfo.setValue(req.getStage() + "期");
                    break;
                case KEY_WORD_REPAY_TYPE:
                    tabBaseInfo.setValue(req.getRepayWay());
                    break;
                case KEY_WORD_FIRST_REPAY_DATE:
                    tabBaseInfo.setValue(repayStartTime);
                    break;
                case KEY_WORD_DAY_RATIO:
                    tabBaseInfo.setValue(h5LendTrialPageInfoBo.getDayRate());
                    break;
                case KEY_WORD_YEAR_RATIO:
                    tabBaseInfo.setValue(h5LendTrialPageInfoBo.getYearRate());
                    break;
                case KEY_WORD_TOTAL_RATIO:
                    tabBaseInfo.setValue(req.getTotalFee());
                    break;
                case KEY_WORD_COLLECTION_ACCOUNT:
                    tabBaseInfo.setValue(req.getBankName() + "(" + req.getShortCardNo() + ")");
                    break;
                case KEY_WORD_LEND_PURPOSE:
                    tabBaseInfo.setValue(req.getLendPurpose());
                    break;
                case KEY_WORD_START_END_TIME:
                    tabBaseInfo.setValue(repayStartTime + " 至 " + repayEndTime);
                    break;
                case KEY_WORD_REPAY_DAY:
                    String day = String.format(tabBaseInfo.getValue(), DateUtil.getDayOfDate(DateUtil.String2Date(req.getRepayStartTime(), DateUtil.DATE_FORMAT_WITH_HYPHEN)));
                    tabBaseInfo.setValue(day);
                    break;
                default:
                    break;
            }
        });
        preLendPageDisplayInfoComponentData.setContent(accountData);
        preLendPageDisplayInfoComponent.setComponentData(preLendPageDisplayInfoComponentData);
        return JSON.parseObject(JSON.toJSONString(preLendPageDisplayInfoComponent), H5LendTrialResp.ComponentInfo.class);
    }

    /**
     * 时间格式转换
     * 2022-02-12 - > 2022年02月12日
     *
     * @param timeStr
     * @return
     */
    private String buildRepayTime(String timeStr) {
        Date time = DateUtil.conver2Date(timeStr);
        return DateUtil.convert2Str(time, DateUtil.YMD);
    }


    /**
     * 借款提交头部步骤组件
     *
     * @param component
     * @param h5PreLendPageInfoBo
     * @return
     */
    private H5LendTrialResp.ComponentInfo buildPreLendPageHead(Object component, H5PreLendPageInfoBo h5PreLendPageInfoBo) {
        LendTrialPageHeadStepComponent lendTrialPageHeadStepComponent = JSON.parseObject(JSON.toJSONString(component), LendTrialPageHeadStepComponent.class);
        lendTrialPageHeadStepComponent.getComponentData().setCurrentStep(h5PreLendPageInfoBo.getCurrentStep());
        return modelMapper.map(lendTrialPageHeadStepComponent, H5LendTrialResp.ComponentInfo.class);
    }

    /**
     * 构建还款方式组件
     *
     * @param component
     * @param h5LendTrialPageInfoBo
     * @return
     */
    private H5LendTrialResp.ComponentInfo buildLendTrialPageRepayWay(Object component, H5LendTrialPageInfoBo h5LendTrialPageInfoBo) {

        LendTrialPageRepayWayComponent lendTrialPageRepayWayComponent = JSON.parseObject(JSON.toJSONString(component), LendTrialPageRepayWayComponent.class);
        LendTrialPageRepayWayComponent.LendTrialPageRepayWayComponentInfo componentData = lendTrialPageRepayWayComponent.getComponentData();
        // 构建还款方式列表
        List<LendTrialPageRepayWayComponent.RepayInfo> repayInfoList = Lists.newArrayList();
        h5LendTrialPageInfoBo.getH5RepayWayList().stream().map(h5RepayWay -> repayInfoList.add(LendTrialPageRepayWayComponent.RepayInfo.builder()
                .repayTypeCode(h5RepayWay.getRepayTypeCode())
                .repayTypeName(h5RepayWay.getRepayTypeName())
                .repayDesc(h5RepayWay.getRepayDesc())
                .selectDefault(h5RepayWay.getSelectDefault())
                .build()
        )).collect(Collectors.toList());

        // 构建分期还款计划
        List<LendTrialPageRepayWayComponent.RepayPlanInfo> repayPlanInfoList = Lists.newArrayList();
        List<RepayDetailBo.RepayPlanInfo> repayPlanInfos = h5LendTrialPageInfoBo.getRepayPlanInfo();
        if (CollectionUtils.isNotEmpty(repayPlanInfos)) {
            repayPlanInfos.stream().forEach(repayPlanInfo -> {
                String repayDesc = StringUtils.isBlank(repayPlanInfo.getWarrantyFee()) ? String.format(componentData.getRepayDescBaseInfo(), repayPlanInfo.getPrincipal(), repayPlanInfo.getFee()) : String.format(componentData.getRepayDescBaseInfoWithWarrantyFee(), repayPlanInfo.getPrincipal(), repayPlanInfo.getFee(), repayPlanInfo.getWarrantyFee());
                String stageNo = 1 == repayPlanInfo.getStageIdx() ? "首期" : repayPlanInfo.getStageIdx() + "期";
                repayPlanInfoList.add(LendTrialPageRepayWayComponent.RepayPlanInfo.builder()
                        .leftAmountStr(repayPlanInfo.getAmount())
                        .repayDesc(repayDesc)
                        .stageNo(stageNo)
                        .repayDate(repayPlanInfo.getRepaymentDate())
                        .build());
            });
        }

        if (h5LendTrialPageInfoBo.getLendAmount() > 0) {
            String totalAmt = MoneyUtil.decimalFormatFromFen(h5LendTrialPageInfoBo.getLendAmount() + h5LendTrialPageInfoBo.getTotalFee());
            // 获取首次还款信息
            RepayDetailBo.RepayPlanInfo repayInfo = h5LendTrialPageInfoBo.getRepayPlanInfo().stream().filter(repayPlanInfo -> 1 == repayPlanInfo.getStageIdx()).findFirst().get();
            String firstRepayDate = repayInfo.getRepaymentDate();
            componentData.setRepayBaseInfo(String.format(componentData.getRepayBaseInfo(), firstRepayDate, totalAmt));
        } else {
            // 针对随借随还的特有话术
            componentData.setRepayBaseInfo("每⽉固定⾦额还款，提前还款⽆⼿续费");
        }

        componentData.setRepayWayList(repayInfoList);
        componentData.setRepayPlanList(repayPlanInfoList);
        lendTrialPageRepayWayComponent.setComponentData(componentData);
        return JSON.parseObject(JSON.toJSONString(lendTrialPageRepayWayComponent), H5LendTrialResp.ComponentInfo.class);
    }

    /**
     * 构建借款试算页面职业信息
     *
     * @param component
     * @param h5LendTrialPageInfoBo
     * @return
     */
    private H5LendTrialResp.ComponentInfo buildLendTrialPageOccupation(Object component, H5LendTrialPageInfoBo h5LendTrialPageInfoBo) {

        LendTrialPageOccupationComponent lendTrialPageOccupationComponent = JSON.parseObject(JSON.toJSONString(component), LendTrialPageOccupationComponent.class);
        LendTrialPageOccupationComponent.LendTrialPageOccupationComponentInfo componentData = lendTrialPageOccupationComponent.getComponentData();
        List<H5LendUserUseProfessionBo> h5UserProfessionBoList = buildH5UserProfession(h5LendTrialPageInfoBo.getUserProfessionList());
        componentData.setValue(h5UserProfessionBoList);
        return H5LendTrialResp.ComponentInfo.builder()
                .componentData(JSON.parseObject(JSON.toJSONString(componentData)))
                .componentKey(lendTrialPageOccupationComponent.getComponentKey())
                .componentType(lendTrialPageOccupationComponent.getComponentType())
                .build();

    }

    /**
     * 职业信息转换 （解决返回乱码问题）
     *
     * @param userProfessionList
     * @return
     */
    private List<H5LendUserUseProfessionBo> buildH5UserProfession(List<UserProfessionVo> userProfessionList) {
        if (CollectionUtils.isEmpty(userProfessionList)) {
            return null;
        }
        return userProfessionList.stream().map(userProfession ->
                H5LendUserUseProfessionBo.builder()
                        .key(userProfession.getKey())
                        .label(userProfession.getLabel())
                        .selected(userProfession.isSelected())
                        .code(userProfession.getOccupationCode())
                        .build()
        ).collect(Collectors.toList());
    }

    /**
     * 构建借款试算页面消费用途组件
     *
     * @param component
     * @param h5LendTrialPageInfoBo
     * @return
     */
    private H5LendTrialResp.ComponentInfo buildLendTrialPageConsumeUse(Object component, H5LendTrialPageInfoBo h5LendTrialPageInfoBo) {

        LendTrialPageConsumeUseComponent lendTrialPageConsumeUseComponent = JSON.parseObject(JSON.toJSONString(component), LendTrialPageConsumeUseComponent.class);
        LendTrialPageConsumeUseComponent.LendTrialPageConsumeUseComponentInfo componentData = lendTrialPageConsumeUseComponent.getComponentData();
        List<H5LendUserUseProfessionBo> h5LendUserUseProfessionBoList = buildH5LendUserUseProfession(h5LendTrialPageInfoBo.getLendUseTypeBoList());
        componentData.setValue(h5LendUserUseProfessionBoList);
        lendTrialPageConsumeUseComponent.setComponentData(componentData);
        return JSON.parseObject(JSON.toJSONString(lendTrialPageConsumeUseComponent), H5LendTrialResp.ComponentInfo.class);
    }

    /**
     * 构建消费用途
     *
     * @param lendUseTypeBoList
     * @return
     */
    private List<H5LendUserUseProfessionBo> buildH5LendUserUseProfession(List<LendUseTypeBo> lendUseTypeBoList) {
        if (CollectionUtils.isEmpty(lendUseTypeBoList)) {
            return null;
        }
        return lendUseTypeBoList.stream().map(lendUseTypeBo ->
                H5LendUserUseProfessionBo.builder()
                        .key(lendUseTypeBo.getKey())
                        .label(lendUseTypeBo.getLabel())
                        .selected(lendUseTypeBo.isSelected())
                        .build()
        ).collect(Collectors.toList());
    }

    /**
     * 借款试算页放款机构组件
     *
     * @param component
     * @return
     */
    private H5LendTrialResp.ComponentInfo buildLendTrialPageLendOrganization(Object component) {

        LendTrialPageLendOrganizationComponent lendTrialPageLendOrganizationComponent = JSON.parseObject(JSON.toJSONString(component), LendTrialPageLendOrganizationComponent.class);
        return JSON.parseObject(JSON.toJSONString(lendTrialPageLendOrganizationComponent), H5LendTrialResp.ComponentInfo.class);
    }


    /**
     * 构建收款卡列表组件
     *
     * @param component
     * @param h5LendTrialPageInfoBo
     * @return
     */
    private H5LendTrialResp.ComponentInfo buildLendTrialPageCollectionCard(Object component, H5LendTrialPageInfoBo h5LendTrialPageInfoBo) {

        LendTrialPageCollectionCardComponent lendTrialPageCollectionCardComponent = JSON.parseObject(JSON.toJSONString(component), LendTrialPageCollectionCardComponent.class);

        LendTrialPageCollectionCardComponent.LendTrialPageCollectionCardComponentInfo componentData = lendTrialPageCollectionCardComponent.getComponentData();
        componentData.setValue(h5LendTrialPageInfoBo.getDebitCardInfoList());
        lendTrialPageCollectionCardComponent.setComponentData(componentData);
        return JSON.parseObject(JSON.toJSONString(lendTrialPageCollectionCardComponent), H5LendTrialResp.ComponentInfo.class);
    }

    /**
     * 借款试算页总利息组件
     *
     * @param component
     * @param h5LendTrialPageInfoBo
     * @return
     */
    private H5LendTrialResp.ComponentInfo buildLendTrialPageTotalRatio(Object component, H5LendTrialPageInfoBo h5LendTrialPageInfoBo) {

        LendTrialPageTotalRatioComponent lendTrialPageTotalRatioComponent = JSON.parseObject(JSON.toJSONString(component), LendTrialPageTotalRatioComponent.class);
        LendTrialPageTotalRatioComponent.LendTrialPageTotalRatioComponentInfo componentData = lendTrialPageTotalRatioComponent.getComponentData();
        componentData.setValue(h5LendTrialPageInfoBo.getTotalFee());
        lendTrialPageTotalRatioComponent.setComponentData(componentData);
        return JSON.parseObject(JSON.toJSONString(lendTrialPageTotalRatioComponent), H5LendTrialResp.ComponentInfo.class);
    }

    /**
     * 构建试算结果页期数组件信息
     *
     * @param component
     * @param h5LendTrialPageInfoBo
     * @return
     */
    private H5LendTrialResp.ComponentInfo buildLendTrialPageStage(Object component, H5LendTrialPageInfoBo h5LendTrialPageInfoBo) {

        LendTrialPageStageComponent lendTrialPageStageComponent = JSON.parseObject(JSON.toJSONString(component), LendTrialPageStageComponent.class);
        LendTrialPageStageComponent.LendTrialPageStageComponentInfo componentData = lendTrialPageStageComponent.getComponentData();
        Map<String, List<H5LendTrialPageInfoBo.StagInfo>> stageList = Maps.newHashMap();
        List<H5LendTrialPageInfoBo.H5RepayWay> h5RepayWayList = h5LendTrialPageInfoBo.getH5RepayWayList();
        h5RepayWayList.forEach(h5RepayWay -> {
            stageList.put(h5RepayWay.getRepayTypeCode(), h5RepayWay.getStageInfoMap());
        });
        componentData.setSelectedRepayWay(h5LendTrialPageInfoBo.getRepayWay());
        componentData.setStageInfo(stageList);
        lendTrialPageStageComponent.setComponentData(componentData);
        return JSON.parseObject(JSON.toJSONString(lendTrialPageStageComponent), H5LendTrialResp.ComponentInfo.class);
    }

    /**
     * 借款试算页借款金额
     *
     * @param component
     * @param h5LendTrialPageInfoBo
     * @return
     */
    private H5LendTrialResp.ComponentInfo buildLendTrialPageLendAmt(Object component, H5LendTrialPageInfoBo h5LendTrialPageInfoBo) {

        LendTrialPageLendAmtComponent lendTrialPageLendAmtComponent = JSON.parseObject(JSON.toJSONString(component), LendTrialPageLendAmtComponent.class);
        LendTrialPageLendAmtComponent.LendAmtInfo componentData = lendTrialPageLendAmtComponent.getComponentData();
        componentData.setMaxLimit(h5LendTrialPageInfoBo.getLendMaxLimit());
        componentData.setMinLimit(h5LendTrialPageInfoBo.getLendMinLimit());
        componentData.setValue(h5LendTrialPageInfoBo.getLendAmount());
        componentData.setNormalTips(String.format(componentData.getNormalTips(), MoneyUtil.decimalFormatForYuan(h5LendTrialPageInfoBo.getLendMinLimit()), MoneyUtil.decimalFormatForYuan(h5LendTrialPageInfoBo.getLendMaxLimit())));
        componentData.setUpperLimitTips(String.format(componentData.getUpperLimitTips(), MoneyUtil.decimalFormatForYuan(h5LendTrialPageInfoBo.getLendMaxLimit())));
        componentData.setLowerLimitTips(String.format(componentData.getLowerLimitTips(), MoneyUtil.decimalFormatForYuan(h5LendTrialPageInfoBo.getLendMinLimit())));
        lendTrialPageLendAmtComponent.setComponentData(componentData);
        return JSON.parseObject(JSON.toJSONString(lendTrialPageLendAmtComponent), H5LendTrialResp.ComponentInfo.class);

    }

    /**
     * 借款试算页进度组件
     *
     * @param component
     * @return
     */
    private H5LendTrialResp.ComponentInfo buildLendTrialPageCompletionRatio(Object component, String completionRatio) {
        LendTrialPageCompletionRatioComponent trialPageCompletionRatioComponent = JSON.parseObject(JSON.toJSONString(component), LendTrialPageCompletionRatioComponent.class);
        LendTrialPageCompletionRatioComponent.LendTrialPageCompletionRatioComponentData componentData = trialPageCompletionRatioComponent.getComponentData();
        componentData.setRatio(completionRatio);
        trialPageCompletionRatioComponent.setComponentData(componentData);
        return JSON.parseObject(JSON.toJSONString(trialPageCompletionRatioComponent), H5LendTrialResp.ComponentInfo.class);
    }

    /**
     * 借款试算页头部步骤组件
     *
     * @param component
     * @param currentStep
     * @return
     */
    private H5LendTrialResp.ComponentInfo buildLendTrialPageHead(Object component, String currentStep) {
        LendTrialPageHeadStepComponent lendTrialPageHeadStepComponent = JSON.parseObject(JSON.toJSONString(component), LendTrialPageHeadStepComponent.class);
        LendTrialPageHeadStepComponent.LendTrialPageHeadStepComponentData componentData = lendTrialPageHeadStepComponent.getComponentData();
        componentData.setCurrentStep(currentStep);
        lendTrialPageHeadStepComponent.setComponentData(componentData);
        return JSON.parseObject(JSON.toJSONString(lendTrialPageHeadStepComponent), H5LendTrialResp.ComponentInfo.class);
    }
}
