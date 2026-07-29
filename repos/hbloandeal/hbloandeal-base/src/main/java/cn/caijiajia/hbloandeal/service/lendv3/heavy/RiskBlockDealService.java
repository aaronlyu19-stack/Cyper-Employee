package cn.caijiajia.hbloandeal.service.lendv3.heavy;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbapplycollector.common.vo.loan.supplement.CommonInfoPageItem;
import cn.caijiajia.hbapplycollector.common.vo.loan.supplement.ContactParam;
import cn.caijiajia.hbapplycollector.common.vo.loan.supplement.LoanSupplementFormReq;
import cn.caijiajia.hbapplycollector.common.vo.loan.supplement.LoanSupplementItem;
import cn.caijiajia.hbloandeal.bo.*;
import cn.caijiajia.hbloandeal.bo.supplement.SupplementBlockInfo;
import cn.caijiajia.hbloandeal.bo.supplement.SupplementUpperDegreeBo;
import cn.caijiajia.hbloandeal.common.constants.SupplementLoanConstants;
import cn.caijiajia.hbloandeal.common.constants.SwitchConstants;
import cn.caijiajia.hbloandeal.configuration.AppVersionConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.lend.v2.common.*;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.SupplementConfigService;
import cn.caijiajia.hbloandeal.service.SupplementLoanService;
import cn.caijiajia.hbloandeal.service.cache.CacheService;
import cn.caijiajia.hbloandeal.service.lend.LoanAccountFunctionService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.util.LoandealUtils;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.lendfacade.common.bo.ExecutionItem;
import cn.caijiajia.lendfacade.common.bo.LendBlockInfo;
import cn.caijiajia.lendfacade.common.constans.ExecutionItemType;
import cn.caijiajia.loanproduct.common.Resp.OrderInfoResp;
import cn.caijiajia.loanproduct.common.Resp.StageOrderInfoResp;
import cn.caijiajia.loanproduct.common.constant.StageOrderStatus;
import cn.caijiajia.riskbizcore.common.bo.ContactSupplementResBo;
import cn.caijiajia.riskbizcore.common.constant.BlockSupplementInfoType;
import cn.caijiajia.riskbizcore.common.resp.RiskBizBlockResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static cn.caijiajia.hbloandeal.service.lendv3.common.LendV3Constants.*;

@Slf4j
@Service
public class RiskBlockDealService {

    @Autowired
    private SupplementConfigService supplementConfigService;

    @Autowired
    private CacheService cacheService;

    @Autowired
    private SupplementLoanService supplementLoanService;

    @Autowired
    private Configs configs;

    @Autowired
    private LoanAccountFunctionService loanAccountFunctionService;

    @Autowired
    private LendPrepositionRecordService recordService;

    @Autowired
    private LendV2CacheService lendV2CacheService;

    /**
     * 需要补件项数目只有1个
     */
    private static final Integer ONLY_SINGLE_SUPPLEMENT_NUM = 1;

    /**
     * 解析处理风险阻断结果
     * 阻断项处理：
     * 1. 解析出来强制补件 和 非强制补件
     * 2. 剔除通讯录；个数：1 单个;>1 列表处理
     **/
    public SupplementCommonBo dealRiskBlock(SupplementBlockInfo supplementBlockInfo, String uid, SupplementLoanLogBo bo) {
        log.info("{}_全链路:_风险阻断信息:{}", uid, JSON.toJSONString(supplementBlockInfo));
        List<ExecutionItem> supplementItems = supplementBlockInfo.getSupplementItems();
        int forceSupplementNum = (int) supplementItems.stream().filter(x -> x.getType().equals(ExecutionItemType.FORCE.name())).count();
        int optionalSupplementNum = (int) supplementItems.stream().filter(x -> x.getType().equals(ExecutionItemType.COMMON.name())).count();
        int totalSupplementNum = forceSupplementNum + optionalSupplementNum;
        if (totalSupplementNum < ONLY_SINGLE_SUPPLEMENT_NUM) {
            return null;
        }
        if (ONLY_SINGLE_SUPPLEMENT_NUM == totalSupplementNum) {
            return getSingleSupplementInfo(uid, supplementBlockInfo, forceSupplementNum == ONLY_SINGLE_SUPPLEMENT_NUM, bo);
        } else {
            return getListSupplementInfo(uid, supplementBlockInfo, bo);
        }
    }

    /**
     * 单个补件-根据风险阻断返回具体补件项返回具体补件提示信息
     *
     * @param uid
     * @param force
     * @return
     */
    private TryLendV2Resp getSingleSupplementInfo(String uid, SupplementBlockInfo supplementBlockInfo, boolean force, SupplementLoanLogBo bo) {
        List<ExecutionItem> supplementItems = supplementBlockInfo.getSupplementItems();
        ExecutionItem supplementItem;
        if (force) {
            // 强制补件项列表
            supplementItem = supplementItems.stream().filter(x -> x.getType().equals(ExecutionItemType.FORCE.name())).collect(Collectors.toList()).get(0);
        } else {
            // 可选补件项列表
            supplementItem = supplementItems.stream().filter(x -> x.getType().equals(ExecutionItemType.COMMON.name())).collect(Collectors.toList()).get(0);
        }
        BlockSupplementInfoType type = BlockSupplementInfoType.valueOf(supplementItem.getCode());
        SupplementInLoaningConfig supplementInLoaningConfig = supplementConfigService.getSupplementInLoaningConfig(type);

        // 单个页面补件灰度开关
        boolean typeSwitchOn = supplementInLoaningConfig != null
                && SwitchConstants.SUPPLEMENT_IN_LOAING_FOR_TYPE_SWITCH_ON == supplementInLoaningConfig.getSupplementSwitch();
        if (typeSwitchOn) {
            if (force) {
                log.info("{}_全链路:单个页面强制补充资料:{}", uid, type);
                return getSingleSupplementInfoByBlockType(true, type, bo, supplementBlockInfo);
            } else {
                SupplementUpperDegreeBo supplementUpperDegreeBo = haveTimeInOptionItems(uid, supplementInLoaningConfig, bo);
                //
                Boolean haveTimes = supplementUpperDegreeBo.getHaveTimes();
                // 【可选】补件项补件次数未达上限
                if (Boolean.TRUE.equals(haveTimes)) {
                    if (supplementBlockInfo.getIsOptionalSupplement() != null && supplementBlockInfo.getIsOptionalSupplement()) {
                        log.info("全链路:是否从贷中补件可选弹窗来：{}", supplementBlockInfo.getIsOptionalSupplement());
                        //【可选】且【尝试次数】达上限，记录为 无需补件、默认跳过
                        buildSupplementLoan(type, bo, supplementBlockInfo, false, false);
                        supplementLoanService.recordSupplementLoanInfo(bo);
                        return null;
                    }
                    return getSingleSupplementInfoByBlockType(false, type, bo, supplementBlockInfo);
                }
                //【可选】且【尝试次数】达上限，记录为 无需补件、默认跳过
                buildSupplementLoan(type, bo, supplementBlockInfo, false, false);
                supplementLoanService.recordSupplementLoanInfo(bo);
            }
        }

        return null;
    }

    /**
     * 处理列表补件页
     *
     * @param uid
     * @param supplementBlockInfo
     * @param bo
     * @return
     */
    private TryLendV2Resp getListSupplementInfo(final String uid, SupplementBlockInfo supplementBlockInfo, SupplementLoanLogBo bo) {
        List<ExecutionItem> supplementItems = supplementBlockInfo.getSupplementItems();
        // 强制补件项列表
        final List<ExecutionItem> forceSupplementList = supplementItems.stream().filter(x -> x.getType().equals(ExecutionItemType.FORCE.name())).collect(Collectors.toList());
        // 可选补件项列表
        final List<ExecutionItem> optionalSupplementList = supplementItems.stream().filter(x -> x.getType().equals(ExecutionItemType.COMMON.name())).collect(Collectors.toList());
        Set<ExecutionItem> forceSupplementSet = Sets.newLinkedHashSet(forceSupplementList);
        Set<ExecutionItem> optionalSupplementSet = Sets.newLinkedHashSet(optionalSupplementList);
        if (CollectionUtils.isEmpty(forceSupplementSet) && CollectionUtils.isEmpty(optionalSupplementSet)) {
            return null;
        }
        return getBothForceAndOptionalListSupplementInfo(uid, supplementBlockInfo, bo);

    }

    /**
     * 处理强制阻断-管制码
     */
    public TryLendV2Resp dealBlockCodes(LendBlockInfo lendBlockInfo, String uid, LendPrepositionRecord record) {
        List<String> blockCodes = lendBlockInfo.getBlockCodeList();
        String channel = ParameterThreadLocal.getRequestChannel();
        if (channel == null || channel.contains("hb")) {
            channel = "hb";
        }
        JSONObject blockReturn = configs.getAccountBtBlock().get(blockCodes.get(0));
        //当风险返回的管制码未在配置中，返回默认兜底话术
        if (null == blockReturn) {
            blockReturn = configs.getAccountBtBlock().get(RISK_BLOCK_DEFAULT);
        }
        Map<String, Map<String, Object>> contract = (Map<String, Map<String, Object>>) blockReturn.get(channel);
        Map<String, Object> orders = loanAccountFunctionService.getOrders(uid, null, null, RISK_BLOCK_FALSE);
        Map<String, Object> message = contract.get(RISK_BLOCK_DEFAULT);
        StageOrderInfoResp orderList = JSON.parseObject(JSON.toJSONString(orders), StageOrderInfoResp.class);
        List<String> status = Lists.newArrayList();
        for (OrderInfoResp stageOrder : orderList.getOrderInfoList()) {
            status.add(stageOrder.getLendStatus());
        }
        if (status.contains(StageOrderStatus.EXCEED.toString()) && contract.containsKey(RISK_BLOCK_EXCEED)) {
            message = contract.get(RISK_BLOCK_EXCEED);
        } else if (status.contains(StageOrderStatus.LENDING.toString()) && contract.containsKey(RISK_BLOCK_LENDING)) {
            message = contract.get(RISK_BLOCK_LENDING);
        }
        record.setReasonCode(JSON.toJSONString(blockCodes));
        record.setReasonDesc(RISK_BLOCK_FORCE_TEXT);
        recordService.sendMetricsLogger(record);
        if (message.containsKey(BUTTON_REDIRECT) && message.containsKey(BUTTON_BLOCK)) {
            ConfirmInfo confirmInfo = ConfirmInfo.builder().message(String.valueOf(message.get(BLOCK_MESSAGE)))
                    .title(String.valueOf(message.get(BLOCK_TITLE)))
                    .positiveInfo(ConfirmInfo.PositiveInfo.builder().text(String.valueOf(message.get(BUTTON_BLOCK))).url(String.valueOf(message.get(BUTTON_REDIRECT))).build())
                    .negativeInfo(ConfirmInfo.NegativeInfo.builder().text(NEGATIVE_TEXT).url("").build())
                    .trackName(TRACK_NAME_BLOCK)
                    .build();
            return TryLendV2Resp.builder()
                    .nextStep(TryLendV2NextStep.NEXT_STEP_CONFIRM_TOOLTIP)
                    .confirmInfo(confirmInfo)
                    .build();
        } else {
            AlertInfo alertInfo = AlertInfo.builder().message(String.valueOf(message.get(BLOCK_MESSAGE)))
                    .title(String.valueOf(message.get(BLOCK_TITLE)))
                    .trackName(TRACK_NAME_BLOCK).build();
            return TryLendV2Resp.builder()
                    .nextStep(TryLendV2NextStep.NEXT_STEP_ALERT_TOOLTIP)
                    .alertInfo(alertInfo).build();
        }
    }


    public TryLendV2Resp buildConfirmBlockInfo(Map<String, RiskForceBlockAlertV2Info> blockAlertInfo, String uid, RiskBizBlockResp resp) {
        Map<String, Object> orders = loanAccountFunctionService.getOrders(uid, null, null, RISK_BLOCK_FALSE);
        RiskForceBlockAlertV2Info info = blockAlertInfo.get(RISK_BLOCK_DEFAULT);
        StageOrderInfoResp orderList = JSON.parseObject(JSON.toJSONString(orders), StageOrderInfoResp.class);
        List<String> status = Lists.newArrayList();
        for (OrderInfoResp stageOrder : orderList.getOrderInfoList()) {
            status.add(stageOrder.getLendStatus());
        }
        if (status.contains(StageOrderStatus.EXCEED.toString()) && blockAlertInfo.containsKey(RISK_BLOCK_EXCEED)) {
            info = blockAlertInfo.get(RISK_BLOCK_EXCEED);
        } else if (status.contains(StageOrderStatus.LENDING.toString()) && blockAlertInfo.containsKey(RISK_BLOCK_LENDING)) {
            info = blockAlertInfo.get(RISK_BLOCK_LENDING);
        }
        if (StringUtil.isNotEmpty(info.getButtonRedirect()) && StringUtil.isNotEmpty(info.getBlockButton())) {
            ConfirmInfo confirmInfo = ConfirmInfo.builder().message(info.getBlockMessage())
                    .title(info.getBlockTitle())
                    .positiveInfo(ConfirmInfo.PositiveInfo.builder().text(info.getBlockButton()).url(info.getButtonRedirect()).build())
                    .negativeInfo(ConfirmInfo.NegativeInfo.builder().text(NEGATIVE_TEXT).url("").build())
                    .trackName(TRACK_NAME_BLOCK)
                    .build();
            return TryLendV2Resp.builder()
                    .nextStep(TryLendV2NextStep.NEXT_STEP_CONFIRM_TOOLTIP)
                    .confirmInfo(confirmInfo)
                    .build();
        } else if (info.getBlockMessage().contains(RISK_BLOCK_SYMBOL)) {
            //由于策略问题，风险有可能不返回RBDays/RBendDays，此时默认禁申期30天
            Integer prohibitDay = 0;
            if (ObjectUtils.isEmpty(resp.getExtendInfoMap().get(RISK_BLOCK_RB_DAYS)) || ObjectUtils.isEmpty(resp.getExtendInfoMap().get(RISK_BLOCK_RB_END_DAYS))) {
                prohibitDay = 30;
            } else {
                Integer iRBDays = Integer.valueOf((String) resp.getExtendInfoMap().get(RISK_BLOCK_RB_DAYS));
                Integer iRBedDays = Integer.valueOf((String) resp.getExtendInfoMap().get(RISK_BLOCK_RB_END_DAYS));
                prohibitDay = iRBDays - iRBedDays;
            }
            ConfirmInfo confirmInfo = ConfirmInfo.builder().message(String.format(info.getBlockMessage(), prohibitDay))
                    .title(info.getBlockTitle())
                    .positiveInfo(ConfirmInfo.PositiveInfo.builder().text(info.getBlockButton()).url(info.getButtonRedirect()).build())
                    .negativeInfo(ConfirmInfo.NegativeInfo.builder().text(NEGATIVE_TEXT).url("").build())
                    .trackName(TRACK_NAME_BLOCK)
                    .build();
            return TryLendV2Resp.builder()
                    .nextStep(TryLendV2NextStep.NEXT_STEP_CONFIRM_TOOLTIP)
                    .confirmInfo(confirmInfo).build();
        } else {
            AlertInfo alertInfo = AlertInfo.builder().message(info.getBlockMessage())
                    .title(info.getBlockTitle())
                    .trackName(TRACK_NAME_BLOCK).build();
            return TryLendV2Resp.builder()
                    .nextStep(TryLendV2NextStep.NEXT_STEP_ALERT_TOOLTIP)
                    .alertInfo(alertInfo).build();
        }
    }

    private void replaceUrl(SupplementInLoanConfirmInfo supplementInLoanConfirmInfo, BlockSupplementInfoType type, String loanLifeToken) {
        if (lendV2CacheService.getH5LendBlockPostSign(loanLifeToken)) {
            if (BlockSupplementInfoType.EMAIL.equals(type) || BlockSupplementInfoType.NEW_CONTACT_INFO.equals(type)) {
                SupplementInLoanConfirmInfo.PositiveInfo positiveInfo = supplementInLoanConfirmInfo.getPositiveInfo();
                positiveInfo.setUrl("huanbei://mPaaS/loanSupplementForm");
                supplementInLoanConfirmInfo.setPositiveInfo(positiveInfo);
            } else if (BlockSupplementInfoType.IDENTIFICATION_INFO.equals(type)) {
                SupplementInLoanConfirmInfo.PositiveInfo positiveInfo = supplementInLoanConfirmInfo.getPositiveInfo();
                positiveInfo.setUrl("huanbei://mPaaS/loanSupplementIDVerify");
                supplementInLoanConfirmInfo.setPositiveInfo(positiveInfo);
            }
        }
    }

    public void replaceUrlForList(String loanLifeToken, SupplementItemInfo supplementItemInfo, LoanSupplementItem loanSupplementItem) {
        if (lendV2CacheService.getH5LendBlockPostSign(loanLifeToken)) {
            if (null == supplementItemInfo) {
                return;
            }
            if (LoanSupplementItem.IDENTIFICATION.equals(loanSupplementItem)) {
                supplementItemInfo.setJumpUrl("huanbei://mPaaS/loanSupplementIDVerify");
            } else if (LoanSupplementItem.COMMON_INFO.equals(loanSupplementItem) || LoanSupplementItem.CONTACT.equals(loanSupplementItem)) {
                supplementItemInfo.setJumpUrl("huanbei://mPaaS/loanSupplementForm");
            }

        }
    }


    public TryLendV2Resp getSingleSupplementInfoByBlockType(boolean force, BlockSupplementInfoType type, SupplementLoanLogBo bo, SupplementBlockInfo supplementBlockInfo) {
        SupplementInLoanConfirmInfo supplementInLoanConfirmInfo = configs.getSingleSupplementInfoMap().get(type);

        //H5后置补件需替换跳转链接
        replaceUrl(supplementInLoanConfirmInfo, type, supplementBlockInfo.getLoanLifeToken());

        SupplementInLoaningConfig supplementInLoaningConfig = supplementConfigService.getSupplementInLoaningConfig(type);
        LoanSupplementItem loanSupplementItem = supplementConfigService.getLoanSupplementItem(type);
        ConfirmInfo confirmInfo = new ConfirmInfo();
        // 单个补件项-通讯录，只返借款下一步信息即可
        if (BlockSupplementInfoType.CONTACT_INFO == type) {

            buildSupplementLoan(type, bo, supplementBlockInfo, force, !force);
            supplementLoanService.recordSupplementLoanInfo(bo);

            return TryLendV2Resp.builder()
                    .nextStep(TryLendV2NextStep.NEXT_STEP_CONTACT_SUPPLEMENT)
                    .contactInfo(ContactInfo.builder()
                            .uploadContactDetail(SwitchConstants.SUPPLEMENT_FOR_CONTACT_UPLOAD_DETAIL_SWITCH_ON == supplementInLoaningConfig.getSupplementUploadDetailSwitch())
                            .forceSupplement(force)
                            .build())
                    .loanSupplementUniqueId(bo.getLoanSupplementUniqueId())
                    .loanLifeToken(bo.getLoanLifeToken())
                    .build();
        }

        buildSupplementLoan(type, bo, supplementBlockInfo, force, !force);
        supplementLoanService.recordSupplementLoanInfo(bo);

        String jumpUrl = getExtraSupplementInfo(loanSupplementItem, bo.getLoanSupplementUniqueId(), supplementInLoanConfirmInfo.getPositiveInfo().getUrl(), supplementBlockInfo, !force, true);
        supplementInLoanConfirmInfo.getPositiveInfo().setUrl(jumpUrl);
        buildSingleSupplementConfirmInfoV2(supplementInLoanConfirmInfo, confirmInfo, force, supplementBlockInfo);
        return TryLendV2Resp.builder()
                .nextStep(TryLendV2NextStep.NEXT_STEP_CONFIRM_TOOLTIP)
                .confirmInfo(confirmInfo)
                .exitInterceptInfo(configs.getExitInterceptInfoMap().get(loanSupplementItem))
                .loanSupplementUniqueId(bo.getLoanSupplementUniqueId())
                .loanLifeToken(bo.getLoanLifeToken())
                .build();
    }


    /**
     * 根据【是否强制】构建 单个补件项确认框信息
     *
     * @param origin
     * @param target
     * @param force  是否强制标识
     */
    private void buildSingleSupplementConfirmInfoV2(SupplementInLoanConfirmInfo origin, ConfirmInfo target, boolean force, SupplementBlockInfo supplementBlockInfo) {
        target.setTitle(origin.getTitle());


        if (force) {
            target.setForce(true);
            target.setMessage(getSuppleMessage(supplementBlockInfo.getSupplementItems().get(0), origin.getForceMessage(), SupplementLoanConstants.SUPPLEMENT_SINGLE));
            String url = "";
            origin.getNegativeInfo().setUrl(url);
        } else {
            target.setMessage(getSuppleMessage(supplementBlockInfo.getSupplementItems().get(0), origin.getOptionalMessage(), SupplementLoanConstants.SUPPLEMENT_SINGLE));

            String url = origin.getNegativeInfo().getUrl();
            String negativeInfoUrl = url.replace("${bizType}", supplementBlockInfo.getBizType());
            origin.getNegativeInfo().setUrl(negativeInfoUrl);
        }
        target.setPositiveInfo(JSON.parseObject(JSON.toJSONString(origin.getPositiveInfo()), ConfirmInfo.PositiveInfo.class));
        target.setNegativeInfo(JSON.parseObject(JSON.toJSONString(origin.getNegativeInfo()), ConfirmInfo.NegativeInfo.class));
        target.setTrackName(origin.getTrackName());
    }

    /**
     * 获取话术
     * reason
     *
     * @param executionItem 风控的执行项
     * @param message       默认的话术
     * @return
     */
    public String getSuppleMessage(ExecutionItem executionItem, String message, String type) {
        if (null == executionItem) {
            return message;
        }

        if (StringUtils.isEmpty(executionItem.getReason()) || !BlockSupplementInfoType.IDENTIFICATION_INFO.name().equals(executionItem.getCode())) {
            return message;
        }
        try {
            Map<String, Map<String, String>> lendV3SupplementReasonConfig = configs.getLendV3SupplementReason();
            Map<String, String> reasonMapInfo = lendV3SupplementReasonConfig.get(type);
            log.info("获取原因码话术{}:{}", ParameterThreadLocal.getUid(), JSON.toJSONString(reasonMapInfo));
            if (null != reasonMapInfo.get(executionItem.getReason())) {
                return reasonMapInfo.get(executionItem.getReason());
            } else {
                return message;
            }
        } catch (Exception err) {
            log.warn("{}获取原因码话术失败", ParameterThreadLocal.getUid());
            return message;
        }


    }

    /**
     * 根据补件类型构建补件记录信息
     *
     * @param type
     * @param bo
     * @param force
     */
    public void buildSupplementLoan(BlockSupplementInfoType type, SupplementLoanLogBo bo, SupplementBlockInfo supplementBlockInfo, boolean force, boolean optional) {
        LoanSupplementItem loanSupplementItem = supplementConfigService.getLoanSupplementItem(type);
        boolean notSkip = (force || optional);
        String optionStr = optional ? SupplementLoanConstants.OPTIONAL_SUPPLEMENT_IN_LOAN : SupplementLoanConstants.NOT_SUPPLEMENT_IN_LOAN;
        String notSkipStr = notSkip ? SupplementLoanConstants.SUPPLEMENT_NOT_SKIP : SupplementLoanConstants.SUPPLEMENT_SKIP;

        switch (loanSupplementItem) {
            case IDENTIFICATION:
                bo.setIdtSupp(optionStr);
                if (force) {
                    bo.setIdtSupp(SupplementLoanConstants.FORCE_SUPPLEMENT_IN_LOAN);
                }

                bo.setIdtPassFlag(notSkipStr);
                break;
            case CONTACT:
                bo.setContactSupp(optionStr);
                if (force) {
                    bo.setContactSupp(SupplementLoanConstants.FORCE_SUPPLEMENT_IN_LOAN);
                }
                if (notSkip) {
                    ContactSupplementResBo contactSupplementResBo = supplementBlockInfo.getContact();
                    if (null != contactSupplementResBo) {
                        bo.setContactSuppForceNo(contactSupplementResBo.getForceContactCount());
                        bo.setContactSuppOptionalNo(contactSupplementResBo.getOptionalContactCount());
                    }
                }
                bo.setContactPassFlag(notSkipStr);
                break;
            case COMMON_INFO:
                bo.setInfoSupp(optionStr);
                if (force) {
                    bo.setInfoSupp(SupplementLoanConstants.FORCE_SUPPLEMENT_IN_LOAN);
                }
                if (notSkip) {
                    if (StringUtils.isEmpty(bo.getInfSuppContent())) {
                        bo.setInfSuppContent(type.toString());
                    } else {
                        bo.setInfSuppContent(bo.getInfSuppContent() + "," + type);
                    }
                }
                bo.setInfoPassFlag(notSkipStr);
                break;
            case ADDRESS_BOOK:
                bo.setPhonelistSupp(optionStr);
                if (force) {
                    bo.setPhonelistSupp(SupplementLoanConstants.FORCE_SUPPLEMENT_IN_LOAN);
                }
                bo.setPhonelistPassFlag(notSkipStr);
                break;
            default:
                break;
        }
    }


    /**
     * 根据补件类型返回额外的补件页列表的信息
     *
     * @param supplementItem
     * @param
     * @return
     */
    public String getExtraSupplementInfo(final LoanSupplementItem supplementItem,
                                         final String loanSupplementUniqueId,
                                         String jumpUrl,
                                         SupplementBlockInfo supplementBlockInfo,
                                         boolean skip,
                                         boolean single) {
        switch (supplementItem) {
            case IDENTIFICATION:
                return getExtraIdentificationSupplementInfo(loanSupplementUniqueId, jumpUrl, skip, single, supplementBlockInfo.getLoanLifeToken());
            case COMMON_INFO:
            case CONTACT:
                return getExtraCommonInfoSupplementInfo(loanSupplementUniqueId, supplementItem, jumpUrl, supplementBlockInfo, skip, single, supplementBlockInfo.getLoanLifeToken());
            default:
                return jumpUrl;
        }
    }

    /**
     * 构建身份证额外的补件页列表的信息
     *
     * @param loanSupplementUniqueId
     * @param jumpUrl
     * @param skip
     * @param single
     * @return
     */
    private String getExtraIdentificationSupplementInfo(final String loanSupplementUniqueId, String jumpUrl, boolean skip, boolean single, String loanLifeToken) {
        Map<String, Object> params = Maps.newHashMap();

        LoanSupplementFormReq req = LoanSupplementFormReq.builder()
                .item(LoanSupplementItem.IDENTIFICATION)
                .build();
        params.put("pageInitParam", req);
        params.put("allowSkip", skip ? SwitchConstants.SUPPLEMENT_ITEM_CAN_SKIP : SwitchConstants.SUPPLEMENT_ITEM_CAN_NOT_SKIP);
        params.put("onlyOneItem", single ? SwitchConstants.SUPPLEMENT_SINGLE_ITEM : SwitchConstants.SUPPLEMENT_LIST_ITEMS);
        params.put("loanSupplementUniqueId", loanSupplementUniqueId);
        params.put("loanLifeToken", loanLifeToken);
        return LoandealUtils.buildJumpUrl(jumpUrl, params);
    }


    /**
     * 构建个人信息和通讯录额外的补件页列表的信息
     *
     * @param loanSupplementUniqueId
     * @param supplementItem
     * @param jumpUrl
     * @param supplementBlockInfo
     * @param skip
     * @param single
     * @return
     */
    private String getExtraCommonInfoSupplementInfo(final String loanSupplementUniqueId,
                                                    final LoanSupplementItem supplementItem,
                                                    String jumpUrl,
                                                    SupplementBlockInfo supplementBlockInfo,
                                                    boolean skip,
                                                    boolean single,
                                                    String loanLifeToken) {
        Map<String, Object> params = Maps.newHashMap();
        LoanSupplementFormReq req = LoanSupplementFormReq.builder()
                .item(supplementItem)
                .build();
        switch (supplementItem) {
            case COMMON_INFO:
                req.setCommonInfoPageItems(Lists.newArrayList(CommonInfoPageItem.EMAIL));
                break;
            case CONTACT:
                ContactSupplementResBo bo = supplementBlockInfo.getContact();
                if (null != bo) {
                    req.setContactParam(ContactParam.builder()
                            .requireNum(bo.getForceContactCount())
                            .selectiveNum(bo.getOptionalContactCount())
                            .requireOrder(bo.getForceContactOrder())
                            .selectiveOrder(bo.getOptionalContactOrder())
                            .build());
                }
                break;
            default:
                return jumpUrl;
        }
        params.put("allowSkip", skip ? SwitchConstants.SUPPLEMENT_ITEM_CAN_SKIP : SwitchConstants.SUPPLEMENT_ITEM_CAN_NOT_SKIP);
        params.put("onlyOneItem", single ? SwitchConstants.SUPPLEMENT_SINGLE_ITEM : SwitchConstants.SUPPLEMENT_LIST_ITEMS);
        params.put("pageInitParam", req);
        params.put("loanSupplementUniqueId", loanSupplementUniqueId);
        params.put("loanLifeToken", loanLifeToken);

        return LoandealUtils.buildJumpUrl(jumpUrl, params);
    }


    /**
     * 获取 强制 和 可选 均有的补件页列表
     *
     * @param uid
     * @param
     * @return
     */
    private TryLendV2Resp getBothForceAndOptionalListSupplementInfo(final String uid, SupplementBlockInfo supplementBlockInfo, SupplementLoanLogBo bo) {
        List<ExecutionItem> supplementItems = supplementBlockInfo.getSupplementItems();
        // 强制补件set集
        Set<BlockSupplementInfoType> forceSupplementSet = supplementItems.stream().filter(x -> x.getType().equals(ExecutionItemType.FORCE.name())).map(supplementItem -> BlockSupplementInfoType.valueOf(supplementItem.getCode())).collect(Collectors.toSet());

        // 可选补件set集
        Set<BlockSupplementInfoType> optionalSupplementSet = supplementItems.stream().filter(x -> x.getType().equals(ExecutionItemType.COMMON.name())).map(supplementItem -> BlockSupplementInfoType.valueOf(supplementItem.getCode())).collect(Collectors.toSet());

        // 先处理通讯录补件逻辑
        SupplementInLoaningConfig contactSupplementConfig = supplementConfigService.getSupplementInLoaningConfig(BlockSupplementInfoType.CONTACT_INFO);
        boolean contactSupplementSwitchOn = contactSupplementConfig != null && SwitchConstants.SUPPLEMENT_IN_LOAING_FOR_TYPE_SWITCH_ON == contactSupplementConfig.getSupplementSwitch();
        //前置通讯录优化逻辑
        List<String> contactSupplementAppFilter = configs.getContactSupplementAppFilter();
        if (AppVersionConfig.supported(AppVersionEnum.CONTACT_SUPPLEMENT, configs)
                && (CollectionUtils.isNotEmpty(contactSupplementAppFilter) && contactSupplementAppFilter.contains(ParameterThreadLocal.getRequestChannel()))) {
            return contactSupplementOptimization(forceSupplementSet, optionalSupplementSet, uid, supplementBlockInfo, bo, contactSupplementConfig);

        }
        if (contactSupplementSwitchOn) {
            //【强制】补件项里是否有【通讯录】
            if (forceSupplementSet.contains(BlockSupplementInfoType.CONTACT_INFO)) {
                buildSupplementLoan(BlockSupplementInfoType.CONTACT_INFO, bo, supplementBlockInfo, true, false);
                supplementLoanService.recordSupplementLoanInfo(bo);

                return TryLendV2Resp.builder()
                        .nextStep(TryLendV2NextStep.NEXT_STEP_CONTACT_SUPPLEMENT)
                        .contactInfo(ContactInfo.builder()
                                .uploadContactDetail(SwitchConstants.SUPPLEMENT_FOR_CONTACT_UPLOAD_DETAIL_SWITCH_ON == contactSupplementConfig.getSupplementUploadDetailSwitch())
                                .forceSupplement(true)
                                .build())
                        .loanSupplementUniqueId(bo.getLoanSupplementUniqueId())
                        .loanLifeToken(bo.getLoanLifeToken())
                        .build();
            }
            //【可选剔除强制】补件项里是否有【通讯录】
            if (optionalSupplementSet.contains(BlockSupplementInfoType.CONTACT_INFO)) {
                SupplementUpperDegreeBo supplementUpperDegreeBo = haveTimeInOptionItems(uid, contactSupplementConfig, bo);
                Boolean haveTime = supplementUpperDegreeBo.getHaveTimes();
                if (Boolean.TRUE.equals(haveTime)) {
                    buildSupplementLoan(BlockSupplementInfoType.CONTACT_INFO, bo, supplementBlockInfo, false, true);
                    supplementLoanService.recordSupplementLoanInfo(bo);

                    return TryLendV2Resp.builder()
                            .nextStep(TryLendV2NextStep.NEXT_STEP_CONTACT_SUPPLEMENT)
                            .contactInfo(ContactInfo.builder()
                                    .uploadContactDetail(SwitchConstants.SUPPLEMENT_FOR_CONTACT_UPLOAD_DETAIL_SWITCH_ON == contactSupplementConfig.getSupplementUploadDetailSwitch())
                                    .forceSupplement(false)
                                    .build())
                            .loanSupplementUniqueId(bo.getLoanSupplementUniqueId())
                            .loanLifeToken(bo.getLoanLifeToken())
                            .build();
                }
                buildSupplementLoan(BlockSupplementInfoType.CONTACT_INFO, bo, supplementBlockInfo, false, false);

            }
        }

        // 去除【强制】和【可选】中的通讯录补件项
        forceSupplementSet.remove(BlockSupplementInfoType.CONTACT_INFO);
        optionalSupplementSet.remove(BlockSupplementInfoType.CONTACT_INFO);

        // 处理完通讯录补件，【强制】和【可选】其他补件项均没有，直接返空
        if (CollectionUtils.isEmpty(forceSupplementSet) && CollectionUtils.isEmpty(optionalSupplementSet)) {
            supplementLoanService.recordSupplementLoanInfo(bo);
            return null;
        }

        List<LoanSupplementInfo.SupplementInfoGroup> supplementGroupList = getLoanSupplementList(forceSupplementSet, optionalSupplementSet, uid, supplementBlockInfo, bo);
        return handleSupplementList(supplementGroupList, uid, bo);


    }


    private TryLendV2Resp contactSupplementOptimization(Set<BlockSupplementInfoType> forceSupplementSet, Set<BlockSupplementInfoType> optionalSupplementSet,
                                                        final String uid, SupplementBlockInfo supplementBlockInfo, SupplementLoanLogBo bo, SupplementInLoaningConfig contactSupplementConfig) {

        String loanSupplementUniqueId = null;
        boolean needSupplementContact = false;
        ContactInfo contactInfo = null;
        if (forceSupplementSet.contains(BlockSupplementInfoType.CONTACT_INFO)) {
            loanSupplementUniqueId = bo.getLoanSupplementUniqueId();
            needSupplementContact = true;
            contactInfo = ContactInfo.builder()
                    .uploadContactDetail(SwitchConstants.SUPPLEMENT_FOR_CONTACT_UPLOAD_DETAIL_SWITCH_ON == contactSupplementConfig.getSupplementUploadDetailSwitch())
                    .forceSupplement(true)
                    .build();
        }
        if (optionalSupplementSet.contains(BlockSupplementInfoType.CONTACT_INFO)) {
            loanSupplementUniqueId = bo.getLoanSupplementUniqueId();
            needSupplementContact = true;
            contactInfo = ContactInfo.builder()
                    .uploadContactDetail(SwitchConstants.SUPPLEMENT_FOR_CONTACT_UPLOAD_DETAIL_SWITCH_ON == contactSupplementConfig.getSupplementUploadDetailSwitch())
                    .forceSupplement(false)
                    .build();
        }

        // 去除【强制】和【可选】中的通讯录补件项
        forceSupplementSet.remove(BlockSupplementInfoType.CONTACT_INFO);
        optionalSupplementSet.remove(BlockSupplementInfoType.CONTACT_INFO);
        // 处理完通讯录补件，【强制】和【可选】其他补件项均没有，直接返空
        if (CollectionUtils.isEmpty(forceSupplementSet) && CollectionUtils.isEmpty(optionalSupplementSet)) {
            supplementLoanService.recordSupplementLoanInfo(bo);
            return null;
        }
        //此时为非通讯录补件项列表
        List<LoanSupplementInfo.SupplementInfoGroup> supplementGroupList = getLoanSupplementList(forceSupplementSet, optionalSupplementSet, uid, supplementBlockInfo, bo);
        TryLendV2Resp resp = handleSupplementList(supplementGroupList, uid, bo);
        if (null == resp) {
            return null;
        }
        //如果是包含通讯录的需要add通讯录相关信息
        if (needSupplementContact) {
            resp.setLoanSupplementUniqueId(loanSupplementUniqueId);
            resp.setNeedSupplementContact(needSupplementContact);
            resp.setContactInfo(contactInfo);
            return resp;
        }
        return resp;

    }

    /**
     * 获取部件列表内容
     *
     * @param forceSupplementSet
     * @param optionalSupplementSet
     * @param uid
     * @param supplementBlockInfo
     * @param bo
     * @return
     */
    private List<LoanSupplementInfo.SupplementInfoGroup> getLoanSupplementList(Set<BlockSupplementInfoType> forceSupplementSet, Set<BlockSupplementInfoType> optionalSupplementSet, String uid, SupplementBlockInfo supplementBlockInfo, SupplementLoanLogBo bo) {

        List<LoanSupplementInfo.SupplementInfoGroup> supplementGroupList = Lists.newArrayList();
        // 【强制】有补件项，组装【强制】补件页列表
        if (CollectionUtils.isNotEmpty(forceSupplementSet)) {
            LoanSupplementInfo.SupplementInfoGroup forceSupplementInfoGroup = getSupplementGroup(uid, forceSupplementSet, supplementBlockInfo, true, bo);
            if (null != forceSupplementInfoGroup) {
                supplementGroupList.add(forceSupplementInfoGroup);
            }
        }
        // 【可选】有补件项，组装【可选】补件页列表
        if (CollectionUtils.isNotEmpty(optionalSupplementSet)) {
            LoanSupplementInfo.SupplementInfoGroup optionalSupplementInfoGroup = getSupplementGroup(uid, optionalSupplementSet, supplementBlockInfo, false, bo);
            if (null != optionalSupplementInfoGroup) {
                supplementGroupList.add(optionalSupplementInfoGroup);
            }
        }

        supplementLoanService.recordSupplementLoanInfo(bo);

        log.info("{}_全链路:最终补件页列表需要补件信息:{}", uid, JSON.toJSONString(supplementGroupList));

        return supplementGroupList;
    }

    /**
     * 处理需要部件列表
     *
     * @param supplementGroupList
     * @param uid
     * @param bo
     * @return
     */
    private TryLendV2Resp handleSupplementList(List<LoanSupplementInfo.SupplementInfoGroup> supplementGroupList, String uid, SupplementLoanLogBo bo) {
        if (supplementGroupList.size() < ONLY_SINGLE_SUPPLEMENT_NUM) {
            return null;
        }
        if (supplementGroupList.size() == ONLY_SINGLE_SUPPLEMENT_NUM && (null != supplementGroupList.get(0)) && supplementGroupList.get(0).getItems().size() == ONLY_SINGLE_SUPPLEMENT_NUM) {
            log.info("{}_全链路:最终补件页列表需要补件信息有且仅有1项", uid);
            return getSingleSupplementTransformedByListOnlyHaveOne(supplementGroupList.get(0).getItems().get(0), bo);
        }
        log.info("{}_全链路:最终补件页列表需要补件信息至少有2项:{}", uid, JSON.toJSONString(supplementGroupList));

        boolean noNeedSupplement = (CollectionUtils.isEmpty(supplementGroupList)) || (supplementGroupList.stream().allMatch(index -> (index == null) || (CollectionUtils.isEmpty(index.getItems()))));
        if (noNeedSupplement) {
            return null;
        }
        SupplementListPageConfig supplementListPageConfig = configs.getSupplementListPageConfig();
        LoanSupplementInfo loanSupplementInfo = LoanSupplementInfo.builder()
                .title(supplementListPageConfig.getTitle())
                .topInfo(supplementListPageConfig.getTopInfo())
                .bottomBtnInfo(supplementListPageConfig.getBottomBtnInfo())
                .build();

        loanSupplementInfo.setRaiseCreditGroups(supplementGroupList);
        return TryLendV2Resp.builder()
                .nextStep(TryLendV2NextStep.NEXT_STEP_SUPPLEMENT_LIST)
                .loanSupplementList(loanSupplementInfo)
                .loanSupplementUniqueId(bo.getLoanSupplementUniqueId())
                .loanLifeToken(bo.getLoanLifeToken())
                .build();
    }

    /**
     * 根据【补件类型】、【是否强制】获取补件列表页
     *
     * @param uid
     * @param blockType
     * @param force
     * @return
     */
    private LoanSupplementInfo.SupplementInfoGroup getSupplementGroup(final String uid,
                                                                      Set<BlockSupplementInfoType> blockType,
                                                                      SupplementBlockInfo supplementBlockInfo,
                                                                      boolean force,
                                                                      SupplementLoanLogBo bo) {
        LoanSupplementInfo.SupplementInfoGroup result = LoanSupplementInfo.SupplementInfoGroup.builder().build();

        List<LoanSupplementInfo.Item> forceSupplementItems = Lists.newArrayList();

        SupplementListPageConfig supplementListPageConfig = configs.getSupplementListPageConfig();
        result.setTitle(supplementListPageConfig.getOptionItemsTitle());
        boolean supplementSwitchOn;

        for (BlockSupplementInfoType type : blockType) {
            SupplementInLoaningConfig config = supplementConfigService.getSupplementInLoaningConfig(type);
            supplementSwitchOn = config != null && SwitchConstants.SUPPLEMENT_IN_LOAING_FOR_TYPE_SWITCH_ON == config.getSupplementSwitch();
            if (supplementSwitchOn) {
                if (force) {
                    result.setTitle(supplementListPageConfig.getForceItemsTitle());
                    forceSupplementItems.add(buildSupplementItem(supplementBlockInfo, true, bo, type));
                } else {
                    SupplementUpperDegreeBo supplementUpperDegreeBo = haveTimeInOptionItems(uid, config,bo);
                    Boolean haveTimes = supplementUpperDegreeBo.getHaveTimes();
                    if (Boolean.TRUE.equals(haveTimes)) {
                        forceSupplementItems.add(buildSupplementItem(supplementBlockInfo, false, bo, type));
                    } else {
                        //【可选】且【尝试次数】达上限，记录为 无需补、默认跳过
                        buildSupplementLoan(type, bo, supplementBlockInfo, false, false);
                    }
                }
            }
        }
        result.setItems(forceSupplementItems);

        // 补件项列表为空，group返回为null
        if (CollectionUtils.isEmpty(result.getItems())) {
            return null;
        }

        return result;
    }

    /**
     * 构建补件页列表每个补件项信息
     *
     * @param supplementBlockInfo
     * @param force
     * @param bo
     * @param type
     * @return
     */
    private LoanSupplementInfo.Item buildSupplementItem(SupplementBlockInfo supplementBlockInfo, boolean force, SupplementLoanLogBo bo, BlockSupplementInfoType type) {

        LoanSupplementItem loanSupplementItem = supplementConfigService.getLoanSupplementItem(type);

        SupplementItemInfo supplementItemInfo = configs.getListSupplementItemMap().get(loanSupplementItem);

        // 防止列表页补件项只有一个时，返回单个补件项弹窗
        SupplementInLoanConfirmInfo supplementInLoanConfirmInfo = configs.getSingleSupplementInfoMap().get(type);
        //H5后置补件需替换跳转链接
        replaceUrl(supplementInLoanConfirmInfo, type, supplementBlockInfo.getLoanLifeToken());
        replaceUrlForList(supplementBlockInfo.getLoanLifeToken(), supplementItemInfo, loanSupplementItem);

        String jumpUrl = getExtraSupplementInfo(loanSupplementItem, bo.getLoanSupplementUniqueId(), supplementInLoanConfirmInfo.getPositiveInfo().getUrl(), supplementBlockInfo, !force, true);
        supplementInLoanConfirmInfo.getPositiveInfo().setUrl(jumpUrl);
        ConfirmInfo confirmInfo = new ConfirmInfo();
        //单个补件且弱补时，需要走新流程
        buildSingleSupplementConfirmInfoV2(supplementInLoanConfirmInfo, confirmInfo, force, supplementBlockInfo);
        ExecutionItem executionItem = null;
        if (BlockSupplementInfoType.IDENTIFICATION_INFO == type) {
            executionItem = supplementBlockInfo.getSupplementItems().stream().filter(x -> BlockSupplementInfoType.IDENTIFICATION_INFO.name().equals(x.getCode())).findFirst().orElse(null);
        }
        String message = getSuppleMessage(executionItem, force ? supplementItemInfo.getForceDesc() : supplementItemInfo.getOptionalDesc(), SupplementLoanConstants.SUPPLEMENT_LIST);
        LoanSupplementInfo.Item item = LoanSupplementInfo.Item.builder()
                .title(supplementItemInfo.getTitle())
                .jumpTitle(supplementItemInfo.getJumpTitle())
                .jumpUrl(getExtraSupplementInfo(loanSupplementItem, bo.getLoanSupplementUniqueId(), supplementItemInfo.getJumpUrl(), supplementBlockInfo, !force, false))
                .imageUrl(supplementItemInfo.getImageUrl())
                .showEventID(supplementItemInfo.getShowEventId())
                .clickEventID(supplementItemInfo.getClickEventId())
                .desc(message)
                .optional(!force)
                .available(supplementItemInfo.isAvailable())
                .exitInterceptInfo(configs.getExitInterceptInfoMap().get(supplementConfigService.getLoanSupplementItem(type)))
                .confirmInfo(confirmInfo)
                .build();

        //此处进来该补件项一定不是默认跳过的
        buildSupplementLoan(type, bo, supplementBlockInfo, force, true);

        return item;
    }

    /**
     * 当需要补件的列表页中有且仅有1项需补件项时，按单个补件项返回处理
     *
     * @return
     */
    private TryLendV2Resp getSingleSupplementTransformedByListOnlyHaveOne(LoanSupplementInfo.Item item, SupplementLoanLogBo bo) {

        log.info("全链路:最终补件页列表需要补件信息至少有2项,confirmInfo:{},exitInfo:{}", JSON.toJSONString(item.getConfirmInfo()), JSON.toJSONString(item.getExitInterceptInfo()));
        return TryLendV2Resp.builder()
                .nextStep(TryLendV2NextStep.NEXT_STEP_CONFIRM_TOOLTIP)
                .confirmInfo(item.getConfirmInfo())
                .exitInterceptInfo(item.getExitInterceptInfo())
                .loanSupplementUniqueId(bo.getLoanSupplementUniqueId())
                .loanLifeToken(bo.getLoanLifeToken())
                .build();
    }

    /**
     * 根据配置SupplementInLoaningConfig，计算用户剩余是否【可选】补件项补件次数未达上限
     *
     * @param uid                       用户id
     * @param supplementInLoaningConfig 补件配置
     * @param bo                        补件日志
     * @return
     */
    public SupplementUpperDegreeBo haveTimeInOptionItems(String uid, SupplementInLoaningConfig supplementInLoaningConfig, SupplementLoanLogBo bo) {
        // 缓存获取【可选】补件项补件次数
        String optionalSupplementLimitKey = uid + supplementInLoaningConfig.getSupplementTypeKey();
        String optionalSupplementLimitData = cacheService.get(optionalSupplementLimitKey);
        int optionalSupplementTypeNum = 0;
        // 首次未取到设置【可选】补件项补件次数为 0
        if (StringUtils.isNotEmpty(optionalSupplementLimitData)) {
            optionalSupplementTypeNum = Integer.parseInt(optionalSupplementLimitData);
        }
        log.info("{}全链路:当前补件尝试完成的次数：{}", optionalSupplementLimitKey, optionalSupplementTypeNum);
        // 【可选】补件项补件次数未达上限，补件次数+1并返回需要补件对应信息
        Integer supplementUpperLimit = supplementInLoaningConfig.getSupplementUpperLimit();
        if (optionalSupplementTypeNum < supplementUpperLimit) {
            optionalSupplementTypeNum++;
            cacheService.set(optionalSupplementLimitKey, Integer.toString(optionalSupplementTypeNum), supplementInLoaningConfig.getSupplementTimeOut(), TimeUnit.DAYS);
            Integer supplementSkipUpperLimit = supplementUpperLimit - optionalSupplementTypeNum;
            log.info("补件剩余跳过次数:补件key-{},次数-{}", optionalSupplementLimitKey, supplementSkipUpperLimit);
            return SupplementUpperDegreeBo.builder().haveTimes(true).supplementSkipUpperLimit(supplementSkipUpperLimit).build();
        }
        // 跳过补件，记录跳过的补件类型
        recordSkipSupplementItem(bo, supplementInLoaningConfig);

        return SupplementUpperDegreeBo.builder()
                .haveTimes(false)
                .build();
    }

    /**
     * 记录跳过的补件类型
     *
     * @param bo                        补件日志
     * @param supplementInLoaningConfig 补件类型对应补件项配置
     */
    private void recordSkipSupplementItem(SupplementLoanLogBo bo, SupplementInLoaningConfig supplementInLoaningConfig) {

        if (Objects.isNull(bo)) {
            return;
        }

        // 根据配置反推跳过的补件项类型
        String supplementSkipItem = getSupplementSkipItem(supplementInLoaningConfig);
        if (StringUtils.isBlank(supplementSkipItem)) {
            return;
        }

        // 流程中跳过的补件项，记录在exemptSuppItem字段，以逗号分隔
        String exemptSuppItem = bo.getExemptSuppItem();
        if (StringUtils.isNotBlank(exemptSuppItem)) {
            exemptSuppItem = exemptSuppItem + "," + supplementSkipItem;
        } else {
            exemptSuppItem = supplementSkipItem;
        }
        bo.setExemptSuppItem(exemptSuppItem);
    }

    /**
     * 获取补件类型
     *
     * @param supplementInLoaningConfig 补件类型对应补件项配置
     * @return 补件类型
     */
    private String getSupplementSkipItem(SupplementInLoaningConfig supplementInLoaningConfig) {
        Map<LoanSupplementItem, SupplementInLoaningConfig> supplementMap = configs.getSupplementInLoaningConfig();
        String supplementTypeKey = supplementInLoaningConfig.getSupplementTypeKey();
        Optional<Map.Entry<LoanSupplementItem, SupplementInLoaningConfig>> optional = supplementMap.entrySet().stream().filter(entry -> entry.getValue().getSupplementTypeKey().equals(supplementTypeKey)).findFirst();
        return optional.map(supplementItm -> supplementItm.getKey().name()).orElse("");
    }

}
