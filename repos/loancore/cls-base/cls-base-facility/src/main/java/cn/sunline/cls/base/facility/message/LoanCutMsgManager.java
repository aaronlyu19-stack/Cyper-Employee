package cn.sunline.cls.base.facility.message;

import cn.sunline.cls.base.facility.common.GrayUtilService;
import cn.sunline.cls.base.facility.config.CreateAccountConfig;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.event.EventManager;
import cn.sunline.cls.base.facility.message.dto.LoanChangeMsg;
import cn.sunline.cls.base.facility.message.dto.LoanChangeMsgEvent;
import cn.sunline.cls.base.facility.migrate.LedgerCommonUtil;
import cn.sunline.cls.base.facility.util.MathUtil;
import cn.sunline.cls.infrastructure.shared.model.Account;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.param.constants.ShuHeCommonConstans;
import cn.sunline.cls.param.enums.EventCode;
import cn.sunline.cls.param.enums.TagKind;
import cn.sunline.cls.param.enums.TagType;
import cn.sunline.cls.param.proto.tnt.AssetTagging;
import cn.sunline.common.KC;
import cn.sunline.common.constant.Constants;
import cn.sunline.common.enums.Indicator;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.querydsl.core.Tuple;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class LoanCutMsgManager {

    private final Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private LoanCoreAppConfig loanCoreAppConfig;

    @Autowired
    private MessageCommonUtil messageCommonUtil;
    @Autowired
    private EventManager eventManager;
    @Autowired
    private GrayUtilService grayUtilService;
    @Autowired
    private LedgerCommonUtil ledgerCommonUtil;

    private static final int ZERO = 0;
    private static final int ONE = 1;
    private static final int TWO = 2;
    private static final int THREE = 3;
    private static final int FOUR = 4;


    /**
     * 构建api_asset消息体
     *
     * @param uid
     * @param clsLoans
     * @return
     */
    public List<CutMessageItem> buildCutMessageItemForApi(String uid, List<ClsLoan> clsLoans) {
        List<CutMessageItem> cutMessageItems = new ArrayList<>();
        if (CollectionUtils.isEmpty(clsLoans)) {
            return cutMessageItems;
        }
        List<ClsLoan> filterClsLoans = clsLoans.stream().filter(item -> ShuHeCommonConstans.BUSINESS_TYPE_API_ASSET.equals(item.getBusinessType())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(filterClsLoans)) {
            return cutMessageItems;
        }
        Map<String, List<ClsLoan>> clsMap = filterClsLoans.stream().collect(Collectors.groupingBy(e -> e.getChannel()));
        for (Map.Entry<String, List<ClsLoan>> entry : clsMap.entrySet()) {
            CutMessageItem cutMessageItem = new CutMessageItem();
            cutMessageItem.setUid(uid);
            cutMessageItem.setBusinessType(ShuHeCommonConstans.BUSINESS_TYPE_API_ASSET);
            cutMessageItem.setChannel(entry.getKey());
            cutMessageItem.setMaxExceedStatus(buildMaxExceedStatus(entry));
            cutMessageItem.setMaxExceedDays(this.buildMaxExceedDays(entry));
            cutMessageItems.add(cutMessageItem);
        }
        return cutMessageItems;

    }

    /**
     * 构建消息体
     *
     * @param uid
     * @param accounts
     * @return
     */
    public List<CutMessageItem> buildCutMessageItem(String uid, List<Account> accounts) {
        if (CollectionUtils.isEmpty(accounts)) {
            return Lists.newArrayList();
        }
        return accounts.stream().map(
                account -> {
                    CutMessageItem cutMessageItem = new CutMessageItem();
                    cutMessageItem.setUid(uid);
                    cutMessageItem.setBusinessType(account.getBusinessType());
                    if (!StringUtils.isEmpty(account.getChannel())) {
                        cutMessageItem.setChannel(account.getChannel());
                    }
                    cutMessageItem.setMaxExceedStatus(account.getOverDueStage());
                    return cutMessageItem;
                }
        ).collect(Collectors.toList());
    }


    /**
     * 发送api_asset 消息
     *
     * @param uid
     * @param clsLoans
     */
    public void sendApiAssetMsg(String uid, List<ClsLoan> clsLoans) {
        CreateAccountConfig createAccountConfig = loanCoreAppConfig.getCreateAccountConfig();
        if (Objects.nonNull(createAccountConfig) && createAccountConfig.isSendMessageFlag()) {
            return;
        }
        List<CutMessageItem> cutMessageItems = buildCutMessageItemForApi(uid, clsLoans);
        for (CutMessageItem item : cutMessageItems) {
            messageCommonUtil.generateMessageRec(uid, JSONObject.toJSONString(item), MessageExcnangeConstant.LOANCORE_EXCHANGE_CHANNELUSEREXCEED, null);
        }
    }

    /**
     * 发送逾期最大消息
     *
     * @param uid
     * @param businessTypes
     * @param clsLoans
     */
    public void sendCutMsg(String uid, List<String> businessTypes, List<ClsLoan> clsLoans) {
        CreateAccountConfig createAccountConfig = loanCoreAppConfig.getCreateAccountConfig();
        if (Objects.nonNull(createAccountConfig) && createAccountConfig.isSendMessageFlag()) {
            return;
        }
        List<CutMessageItem> cutMessageItems = buildCutMessageItem(uid, businessTypes, clsLoans);
        for (CutMessageItem item : cutMessageItems) {
            messageCommonUtil.generateMessageRec(uid, JSONObject.toJSONString(item), MessageExcnangeConstant.LOAN_EXCHANGE_USEREXCEED, null);
            eventManager.eventProduce(EventCode.LOAN_USER_EXCEED.getCode(), item.getUid(), item);
        }
    }

    /**
     * 发送api_asset 消息
     *
     * @param uid
     * @param accounts
     */
    public void sendApiAssetMsgByAccounts(String uid, List<Account> accounts) {
        List<CutMessageItem> cutMessageItems = buildCutMessageItem(uid, accounts);
        for (CutMessageItem item : cutMessageItems) {
            messageCommonUtil.generateMessageRec(uid, JSONObject.toJSONString(item), MessageExcnangeConstant.LOANCORE_EXCHANGE_CHANNELUSEREXCEED, null);
        }
    }

    /**
     * 发送退汇消息
     *
     * @param uid      用户uid
     * @param paramMap key借据号 value 流水号
     * @param clsLoans 借款解决列表
     */
    public void sendLoanChangeMsgLendReverse(String uid, Map<String, String> paramMap, List<ClsLoan> clsLoans) {
        try {
            if (!grayUtilService.isGray(uid, GrayUtilService.SEND_MESSAGE_LEND_REVERSE)) {
                return;
            }
            if (CollectionUtils.isEmpty(clsLoans)) {
                return;
            }
            clsLoans.forEach(clsLoan -> {
                LoanChangeMsg item = new LoanChangeMsg(LoanChangeMsgEvent.ORDER_LEND_REVERSE, clsLoan.getBusinessType(), paramMap.get(clsLoan.getBillNo()), uid, clsLoan.getBillNo(), new Date(), null);
                if (grayUtilService.showMessage(GrayUtilService.SEND_MESSAGE_LEND_REVERSE)) {
                    logger.info("消息体:{}",JSONObject.toJSONString(item));
                }
                if(StringUtils.isEmpty(KC.threadLocal.getCurrentOrg())){
                    KC.threadLocal.setCurrentOrg(Constants.ORG);
                }
                messageCommonUtil.generateMessageRec(uid, JSONObject.toJSONString(item), MessageExcnangeConstant.LOANCORE_EXCHANGE_LOAN_CHANGE, null);
            });
        } catch (Exception e) {
            logger.warn("【SEND_MESSAGE_THROW_EXCEPTION】 发送退汇消息失败,用户uid:{}", uid, e);
            if (grayUtilService.isGray(uid, GrayUtilService.SEND_MESSAGE_THROW_EXCEPTION)) {
                throw e;
            }
        }
    }

    /**
     * 推送 Sold 消息
     *
     * @param uid              用户uid
     * @param loanAdjustId     交易流水号
     * @param assetTaggingList 打标明细
     * @param clsLoan          借据信息
     */
    public void sendLoanChangeMsgSold(String uid, String loanAdjustId, List<AssetTagging> assetTaggingList, ClsLoan clsLoan) {
        try {
            if (!grayUtilService.isGray(uid, GrayUtilService.SEND_MESSAGE_SOLD)) {
                return;
            }
            if (CollectionUtils.isEmpty(assetTaggingList)) {
                return;
            }
            // ~ 处置标判断
            Optional<AssetTagging> first = assetTaggingList.stream()
                    .filter(assetTagging -> TagType.SOLD.name().equals(assetTagging.getTagType()) && TagKind.H.equals(assetTagging.getTagKind()))
                    .findFirst();
            if (!first.isPresent()) {
                return;
            }
            AssetTagging assetTagging = first.get();
            LoanChangeMsg.ExtraInfo extraInfo = new LoanChangeMsg.ExtraInfo();
            extraInfo.setSoldTo((String) JSONObject.parseObject(assetTagging.getTagContent()).get("soldTo"));
            LoanChangeMsg item = new LoanChangeMsg(LoanChangeMsgEvent.SOLD, clsLoan.getBusinessType(),
                    loanAdjustId, uid, clsLoan.getBillNo(), assetTagging.getTagTime(), extraInfo);
            if (grayUtilService.showMessage(GrayUtilService.SEND_MESSAGE_SOLD)) {
                logger.info("消息体:{}",JSONObject.toJSONString(item));
            }
            if(StringUtils.isEmpty(KC.threadLocal.getCurrentOrg())){
                KC.threadLocal.setCurrentOrg(Constants.ORG);
            }
            messageCommonUtil.generateMessageRec(uid, JSONObject.toJSONString(item), MessageExcnangeConstant.LOANCORE_EXCHANGE_LOAN_CHANGE, null);
        } catch (Exception e) {
            logger.warn("【SEND_MESSAGE_THROW_EXCEPTION】 发送出让打标消息失败,用户uid:{}", uid, e);
            if (grayUtilService.isGray(uid, GrayUtilService.SEND_MESSAGE_THROW_EXCEPTION)) {
                throw e;
            }
        }
    }


    /**
     * 推送 Sold PayOff 消息
     *
     * @param soldPayoffDate 出让结清时间
     * @param clsLoan        借据信息
     */
    public void sendLoanChangeMsgPayOff(Date soldPayoffDate, ClsLoan clsLoan) {
        if (clsLoan == null) {
            logger.warn("借据为空");
            return;
        }
        try {
            if (!grayUtilService.isGray(clsLoan.getUid(), GrayUtilService.SEND_MESSAGE_SOLD_PAYOFF)) {
                return;
            }
            // ~ 处置标判断
            LoanChangeMsg item = new LoanChangeMsg(LoanChangeMsgEvent.SOLD_PAY_OFF, clsLoan.getBusinessType(),
                    clsLoan.getBillNo(), clsLoan.getUid(), clsLoan.getBillNo(), soldPayoffDate, null);
            if (grayUtilService.showMessage(GrayUtilService.SEND_MESSAGE_SOLD_PAYOFF)) {
                logger.info("消息体:{}",JSONObject.toJSONString(item));
            }
            if(StringUtils.isEmpty(KC.threadLocal.getCurrentOrg())){
                KC.threadLocal.setCurrentOrg(Constants.ORG);
            }
            messageCommonUtil.generateMessageRec(clsLoan.getUid(), JSONObject.toJSONString(item), MessageExcnangeConstant.LOANCORE_EXCHANGE_LOAN_CHANGE, null);
        } catch (Exception e) {
            logger.warn("【SEND_MESSAGE_THROW_EXCEPTION】 发送出让打标消息失败,用户uid:{}", clsLoan.getUid(), e);
            if (grayUtilService.isGray(clsLoan.getUid(), GrayUtilService.SEND_MESSAGE_THROW_EXCEPTION)) {
                throw e;
            }
        }
    }


    /**
     * 发送订单重建消息
     *
     * @param clsLoan      订单号
     * @param loanAdjustId 调账流水号
     */
    public void sendLoanChangeRebuild(ClsLoan clsLoan, String loanAdjustId, String rebuildBillNo) {
        if (clsLoan == null) {
            logger.warn("借据为空");
            return;
        }
        try {
            if (!grayUtilService.isGray(clsLoan.getUid(), GrayUtilService.SEND_MESSAGE_REBUILD)) {
                return;
            }
            LoanChangeMsg.ExtraInfo extraInfo = new LoanChangeMsg.ExtraInfo();
            extraInfo.setRebuildBillNo(rebuildBillNo);
            LoanChangeMsg item = new LoanChangeMsg(LoanChangeMsgEvent.LOAN_REBUILD, clsLoan.getBusinessType(),
                    loanAdjustId, clsLoan.getUid(), clsLoan.getBillNo(), new Date(), extraInfo);
            if (grayUtilService.showMessage(GrayUtilService.SEND_MESSAGE_REBUILD)) {
                logger.info("消息体:{}",JSONObject.toJSONString(item));
            }
            if(StringUtils.isEmpty(KC.threadLocal.getCurrentOrg())){
                KC.threadLocal.setCurrentOrg(Constants.ORG);
            }
            messageCommonUtil.generateMessageRec(clsLoan.getUid(), JSONObject.toJSONString(item), MessageExcnangeConstant.LOANCORE_EXCHANGE_LOAN_CHANGE, null);
        } catch (Exception e) {
            logger.warn("【SEND_MESSAGE_THROW_EXCEPTION】 发送订单重建消息失败,用户uid:{}", clsLoan.getUid(), e);
            if (grayUtilService.isGray(clsLoan.getUid(), GrayUtilService.SEND_MESSAGE_THROW_EXCEPTION)) {
                throw e;
            }
        }
    }




    /**
     * 发送订单重建消息
     *
     * @param clsLoan      订单号
     * @param loanAdjustId 调账流水号
     */
    public void sendLoanChangeAdjust(ClsLoan clsLoan, String loanAdjustId, List<ClsTerm> adjustPreClsTerm, List<ClsTerm> adjustPostClsTerm) {
        if (CollectionUtils.isEmpty(adjustPostClsTerm) || CollectionUtils.isEmpty(adjustPreClsTerm)) {
            return;
        }
        try {
            if (!grayUtilService.isGray(clsLoan.getUid(), GrayUtilService.SEND_MESSAGE_ADJUST)) {
                return;
            }

            LoanChangeMsg.ExtraInfo extraInfo = new LoanChangeMsg.ExtraInfo();

            Map<Integer, ClsTerm> postTermMap = adjustPostClsTerm.stream().collect(Collectors.toMap(ClsTerm::getTermNo, Function.identity()));
            Map<Integer, ClsTerm> preTermMap = adjustPreClsTerm.stream().collect(Collectors.toMap(ClsTerm::getTermNo, Function.identity()));
            extraInfo.setLoanPayOff(clsLoan.getLoanStatus().isEnd() ? Indicator.Y : Indicator.N);
            List<LoanChangeMsg.ExtraInfo.TermDetail> adjustTermDetails = generateAdjustTermDetails(postTermMap, preTermMap);
            extraInfo.setAdjustAmount(adjustTermDetails.stream().mapToInt(LoanChangeMsg.ExtraInfo.TermDetail::getAdjAmtAdjust).sum());
            extraInfo.setTermDetails(adjustTermDetails);
            LoanChangeMsg item = new LoanChangeMsg(LoanChangeMsgEvent.ADJUST, clsLoan.getBusinessType(),
                    loanAdjustId, clsLoan.getUid(), clsLoan.getBillNo(), new Date(), extraInfo);
            if (grayUtilService.showMessage(GrayUtilService.SEND_MESSAGE_ADJUST)) {
                logger.info("消息体:{}",JSONObject.toJSONString(item));
            }
            if(StringUtils.isEmpty(KC.threadLocal.getCurrentOrg())){
                KC.threadLocal.setCurrentOrg(Constants.ORG);
            }
            messageCommonUtil.generateMessageRec(clsLoan.getUid(), JSONObject.toJSONString(item), MessageExcnangeConstant.LOANCORE_EXCHANGE_LOAN_CHANGE, null);
        } catch (Exception e) {
            logger.warn("【SEND_MESSAGE_THROW_EXCEPTION】发送订单重建消息失败,用户uid:{}", clsLoan.getUid(), e);
            if (grayUtilService.isGray(clsLoan.getUid(), GrayUtilService.SEND_MESSAGE_THROW_EXCEPTION)) {
                throw e;
            }
        }
    }

    /**
     * 生成调整期次详情
     *
     * @param postTermMap 调整后期次信息
     * @param preTermMap  调整前期次信息
     * @return 调整期次详情
     */
    private List<LoanChangeMsg.ExtraInfo.TermDetail> generateAdjustTermDetails(Map<Integer, ClsTerm> postTermMap, Map<Integer, ClsTerm> preTermMap) {
        return postTermMap.entrySet().stream()
                .map(entry -> {
                    ClsTerm postTerm = entry.getValue();
                    ClsTerm preTerm = preTermMap.get(entry.getKey());
                    LoanChangeMsg.ExtraInfo.TermDetail adjustTermDetail = new LoanChangeMsg.ExtraInfo.TermDetail();
                    adjustTermDetail.setTermNo(entry.getKey());
                    adjustTermDetail.setPreSchdTotalPrin(MathUtil.intValue(preTerm.getSchdTotalPrin()));
                    adjustTermDetail.setPreSchdTotalInt(MathUtil.intValue(preTerm.getSchdTotalInt()));
                    adjustTermDetail.setPreSchdTotalGuarFee(MathUtil.intValue(preTerm.getSchdTotalGuarFee()));
                    adjustTermDetail.setPreSchdTotalPen(MathUtil.intValue(preTerm.getSchdTotalPen()));
                    adjustTermDetail.setPreSchdTotalPreFee(MathUtil.intValue(preTerm.getSchdTotalPreFee()));
                    adjustTermDetail.setPreSchdTotalAmount(MathUtil.intValue(preTerm.getSchdTotalAmt()));
                    adjustTermDetail.setAdjPrinAdjust(MathUtil.intValue(MathUtil.subtract(postTerm.getSchdTotalPrin(), preTerm.getSchdTotalPrin())));
                    adjustTermDetail.setAdjIntAdjust(MathUtil.intValue(MathUtil.subtract(postTerm.getSchdTotalInt(), preTerm.getSchdTotalInt())));
                    adjustTermDetail.setAdjGuarFeeAdjust(MathUtil.intValue(MathUtil.subtract(postTerm.getSchdTotalGuarFee(), preTerm.getSchdTotalGuarFee())));
                    adjustTermDetail.setAdjPenAdjust(MathUtil.intValue(MathUtil.subtract(postTerm.getSchdTotalPen(), preTerm.getSchdTotalPen())));
                    adjustTermDetail.setAdjPreFeeAdjust(MathUtil.intValue(MathUtil.subtract(postTerm.getSchdTotalPreFee(), preTerm.getSchdTotalPreFee())));
                    adjustTermDetail.setAdjAmtAdjust(MathUtil.intValue(MathUtil.subtract(postTerm.getSchdTotalAmt(), preTerm.getSchdTotalAmt())));
                    adjustTermDetail.setPostTermPayOff(postTerm.getTermStatus().isEnd() ? Indicator.Y : Indicator.N);
                    return adjustTermDetail;
                })
                .collect(Collectors.toList());
    }

    /**
     * 发送逾期最大消息
     *
     * @param uid
     * @param accounts
     */
    public void sendCutMsg(String uid, List<Account> accounts) {
        List<CutMessageItem> cutMessageItems = buildCutMessageItem(uid, accounts);
        for (CutMessageItem item : cutMessageItems) {
            messageCommonUtil.generateMessageRec(uid, JSONObject.toJSONString(item), MessageExcnangeConstant.LOAN_EXCHANGE_USEREXCEED, null);

        }
    }


    /**
     * 构建最大逾期消息体
     *
     * @param uid
     * @param businessTypes
     * @param clsLoans
     * @return
     */
    public List<CutMessageItem> buildCutMessageItem(String uid, List<String> businessTypes, List<ClsLoan> clsLoans) {
        List<CutMessageItem> cutMessageItems = new ArrayList<>();
        if (CollectionUtils.isEmpty(clsLoans)) {
            return cutMessageItems;
        }
        List<ClsLoan> filterClsLoans = clsLoans;
        if (!CollectionUtils.isEmpty(businessTypes)) {
            filterClsLoans = clsLoans.stream().filter(item -> businessTypes.contains(item.getBusinessType())).collect(Collectors.toList());

        }
        if (CollectionUtils.isEmpty(filterClsLoans)) {
            return cutMessageItems;
        }
        Map<String, List<ClsLoan>> clsMap = filterClsLoans.stream().collect(Collectors.groupingBy(ClsLoan::getBusinessType));
        for (Map.Entry<String, List<ClsLoan>> entry : clsMap.entrySet()) {
            CutMessageItem cutMessageItem = new CutMessageItem();
            cutMessageItem.setUid(uid);
            cutMessageItem.setBusinessType(entry.getKey());
            cutMessageItem.setMaxExceedStatus(buildMaxExceedStatus(entry));
            cutMessageItem.setMaxExceedDays(this.buildMaxExceedDays(entry));
            cutMessageItems.add(cutMessageItem);
        }
        return cutMessageItems;

    }

    public List<ClsLoan> convertClsLoan(List<Tuple> tuples) {
        if (CollectionUtils.isEmpty(tuples)) {
            return new ArrayList<>();
        }
        return tuples.stream().map(item -> {
            ClsLoan clsLoan = new ClsLoan();
            clsLoan.setUid(item.get(ZERO, String.class));
            clsLoan.setBusinessType(item.get(ONE, String.class));
            clsLoan.setChannel(item.get(TWO, String.class));
            clsLoan.setOverDueStage(item.get(THREE, String.class));
            clsLoan.setOverdueDays(item.get(FOUR, Integer.class));
            return clsLoan;
        }).collect(Collectors.toList());

    }

    private String buildMaxExceedStatus(Map.Entry<String, List<ClsLoan>> entry) {
        Optional<ClsLoan> optional = entry.getValue().stream()
                .filter(item -> !StringUtils.isEmpty(item.getOverDueStage()))
                .collect(Collectors.maxBy(Comparator.comparing((clsLoan) -> {
                    return clsLoan.getOverDueStage();
                })));
        String maxExceedStatus = "";
        if (optional.isPresent()) { // 判断是否有值
            maxExceedStatus = optional.get().getOverDueStage();
        }
        return maxExceedStatus;
    }

    /**
     * 最大逾期天数
     *
     * @param entry
     * @return
     */
    private Integer buildMaxExceedDays(Map.Entry<String, List<ClsLoan>> entry) {
        return entry.getValue().stream()
                .filter(item -> item.getOverdueDays() != null)
                .max(Comparator.comparing(ClsLoan::getOverdueDays))
                .map(ClsLoan::getOverdueDays)
                .orElse(0);
    }


}
