package cn.caijiajia.fundcore.service;


import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.customercenter.base.enums.CustomerEventType;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.CustomerInfoUpdateBo;
import cn.caijiajia.fundcore.bo.config.BankInfoConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.req.CommFundWallReq;
import cn.caijiajia.fundcore.bo.req.FileOperateReq;
import cn.caijiajia.fundcore.configuration.BankInfoConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.FileOperateEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.customerinfo.CustomerInfoAssembleService;
import cn.caijiajia.fundcore.service.customerinfo.impl.DefaultCustomerInfoAssembleServiceImpl;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.esign.recharge.ContractRechageFileOperateService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Objects;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * fundwall 接收到消息后，转发给 相关的 fundcore 进行处理
 * @author huchen
 * @date 2024/10/25
 */
@Slf4j
@Service
public class FundWallMessageService {
    @Resource
    private Configs configs;
    @Resource
    private CreditInfoService creditInfoService;
    @Resource
    private BizFlowFactory bizFlowFactory;
    @Resource
    private TransLogService transLogService;
    @Resource
    private SequenceUtil sequenceUtil;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private ObtainCardService cardService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private List<CustomerInfoAssembleService> customerInfoAssembleServices;
    @Autowired
    private DefaultCustomerInfoAssembleServiceImpl defaultCustomerInfoAssembleService;

    @Autowired
    private BankInfoConfigs bankInfoConfigs;
    private static final String CUSTOMER_INFO_CHANGE_BIZ_KEY = "PF-fundaccount-fundcore_standard_customer_info_update";
    @Autowired
    private ContractRechageFileOperateService contractRechageFileOperateService;

    /**
     * 接受身份证影像变更
     *
     * @param req req
     */
    public void receiveIdCardPhotoChange(CommFundWallReq req) {
        log.info("接收到用户身份证变更消息msg=[{}]", JSON.toJSONString(req));
        String bank = req.getBank();
        DbKeyThreadlocalStore.setBankThreadLocal(StringUtils.trim(bank));
        Map<String, String> idCardChangeNotifyBzKeys = configs.getIdCardChangeNotifyBzKeys();
        JSONObject msg = JSON.parseObject(req.getContent());
        String uid = msg.getString("uid");
        String bzKey = idCardChangeNotifyBzKeys.containsKey(StringUtils.trim(bank))
                ? idCardChangeNotifyBzKeys.get(StringUtils.trim(bank)) : idCardChangeNotifyBzKeys.get("DEFAULT");
        BankInfoConfig bankInfoConfig = bankInfoConfigs.getBankInfoConfig().getOrDefault(bank, new BankInfoConfig());
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(uid, bank, null, null);
        StageOrder order = stageOrderService.getSuccessStageOrderByUidLimitByIdDesc(uid);
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(uid);
        if (userInfo != null && checkCreditInfoNeedNotify(creditInfo, bankInfoConfig, order)) {
            // 授信成功放款失败的 取授信失败的订单号
            if (order == null && creditInfo != null) {
                order = stageOrderService.getStageOrderBizSerial(creditInfo.getRsv3());
            }
            // 使用授信环节的流水号生成方式，无需再次配置
            String applyNo = sequenceUtil.getSeqNo(bank, BizSupportEnum.CREDIT);
            JSONObject dataJson = buildDataJson(creditInfo, applyNo);
            LendTransBo lendTransBo = buildImageChangeLendTransBo(creditInfo, order, applyNo, bank, uid, msg, dataJson, userInfo);
            TransLog transLog = buildTransLog(lendTransBo, BizSupportEnum.ID_CARD_CHANGE_NOTIFY.name(), applyNo);
            insertLogAndRunBizFlow(lendTransBo, transLog, bzKey, null);
        }

    }

    /**
     * 构造上下文参数
     *
     * @param creditInfo
     * @param order
     * @param applyNo
     * @return
     */
    private LendProcessParam buildLendProcessParam(CreditInfo creditInfo, StageOrder order, String applyNo) {
        String rsv1 = creditInfo != null ? creditInfo.getRsv1() : null;
        return LendProcessParam.builder()
                .stageOrder(order != null ? order.getStageOrderNo() : "")
                .creditApplyNo(rsv1)
                .creditResult(CreditApplyResult.builder()
                        .applyNo(rsv1)
                        .build())
                .applyNo(applyNo)
                .build();
    }

    /**
     * 构造影像件变更扩展字段
     *
     * @param creditInfo
     * @param applyNo
     * @return
     */
    private JSONObject buildDataJson(CreditInfo creditInfo, String applyNo) {
        JSONObject dataJson = new JSONObject();
        dataJson.put("creditInfo", JSON.toJSONString(creditInfo));
        dataJson.put("applyNo", applyNo);
        dataJson.put("idCardChangeApplyDate", DateUtils.dateToString(DateTime.now().toDate(), DateStyle.YYYY_MM_DD));
        return dataJson;
    }

    /**
     * 构造业务流上下文
     *
     * @param creditInfo
     * @param order
     * @param applyNo
     * @param bank
     * @param uid
     * @param msg
     * @param dataJson
     * @return
     */
    private LendTransBo buildImageChangeLendTransBo(CreditInfo creditInfo, StageOrder order, String applyNo,
                                                    String bank, String uid,
                                                    JSONObject msg, JSONObject dataJson, UserApplyInfoResp userInfo) {
        LendForm lendForm = new LendForm();
        lendForm.setUid(uid);
        lendForm.setAssetId(msg.getString("assetId"));
        lendForm.setBank(StringUtils.trim(bank));
        String bizSerial = UUID.randomUUID().toString();
        lendForm.setBizSerial(bizSerial);
        String cardNo = userInfo.getDebitCardNo();
        if (StringUtils.isBlank(cardNo)) {
            CardVo cardVo = cardService.getCardInfoByUid(uid);
            if (cardVo != null) {
                cardNo = cardVo.getCardNo();
            }
        }
        lendForm.setDebitCardNo(cardNo);
        lendForm.setCreditCardNo(cardNo);
        lendForm.setIdNo(userInfo.getIdentificationNo());
        List<StageOrder> stageOrders = stageOrderService.querySortStageOrderByUid(uid);
        if (CollectionUtils.isNotEmpty(stageOrders)) {
            lendForm.setAssetId(stageOrders.get(0).getAssetId());
        }

        return LendTransBo.builder()
                .bank(StringUtils.trim(bank)).bizSupport(BizSupportEnum.ID_CARD_CHANGE_NOTIFY).lendForm(lendForm)
                .lendProcess(buildLendProcessParam(creditInfo, order, applyNo))
                .dataJson(dataJson)
                .shareGroup(creditInfo != null ? creditInfo.getShareGroup() : null)
                .build();
    }


    /**
     * 接受客户信息变更消息
     *
     * @param req 客户信息变更请求对象
     */
    public void receiveCustomerInfoChange(CommFundWallReq req) {
        log.info("接收到客户信息变更消息msg=[{}]", JSON.toJSONString(req));
        String bank = req.getBank();

        BankInfoConfig bankInfoConfig = bankInfoConfigs.getBankInfoConfig().getOrDefault(bank, new BankInfoConfig());
        JSONObject msg = JSON.parseObject(req.getContent());
        CustomerInfoUpdateBo customerInfoUpdateBo = JSON.parseObject(req.getContent(), CustomerInfoUpdateBo.class);
        CustomerInfoAssembleService assembleService =
                ServiceSupportUtils.getAnalysisService(customerInfoAssembleServices, BankEnum.valueOf(bank),
                        defaultCustomerInfoAssembleService);
        String eventType = customerInfoUpdateBo.getEventType();
        String uid = customerInfoUpdateBo.getUid();
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(uid);
        // 新增判断
        if (userInfo == null || StringUtils.isAnyBlank(userInfo.getName(), userInfo.getMobile(), userInfo.getIdentificationNo())) {
            log.warn("{} 客户信息变更信息不完善，无需推送", uid);
            return;
        }
        // 将影像件变更 收缩到客户信息变更里
        if (Objects.equal(eventType, CustomerEventType.CHANGE_CERTIFICATE.name())
                || Objects.equal(eventType, CustomerEventType.REAPPLY.name())) {
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(uid, bank, null, null);
            StageOrder order = stageOrderService.getSuccessStageOrderByUidLimitByIdDesc(uid);
            if (checkCreditInfoNeedNotify(creditInfo, bankInfoConfig, order)) {
                // 授信成功放款失败的 取授信失败的订单号
                if (order == null && creditInfo != null) {
                    order = stageOrderService.getStageOrderBizSerial(creditInfo.getRsv3());
                }
                // 使用授信环节的流水号生成方式，无需再次配置
                String applyNo = sequenceUtil.getSeqNo(bank, BizSupportEnum.CREDIT);
                JSONObject dataJson = buildDataJson(creditInfo, applyNo);
                LendTransBo lendTransBo = buildImageChangeLendTransBo(creditInfo, order, applyNo, bank, uid, msg, dataJson, userInfo);
                TransLog transLog = buildTransLog(lendTransBo, BizSupportEnum.ID_CARD_CHANGE_NOTIFY.name(), applyNo);
                Map<String, Object> facts = new HashMap<>(4);
                facts.put(DecisionInputConstant.BIZ_SUPPORT, BizSupportEnum.ID_CARD_CHANGE_NOTIFY.name());
                insertLogAndRunBizFlow(lendTransBo, transLog, CUSTOMER_INFO_CHANGE_BIZ_KEY, facts);
            }
            return;
        }

        // 兼容老的百信银行
        customerInfoUpdateBo.setUserObtainInfo(userInfo);
        // 判断此次变更 该资方是否需要通知 默认9要素变更需要
        if (!assembleService.needNotify(customerInfoUpdateBo)) {
            return;
        }

        CreditInfo creditInfo = creditInfoService.queryCreditInfo(uid, bank, null, null);
        StageOrder order = stageOrderService.getSuccessStageOrderByUidLimitByIdDesc(uid);

        // 判断是否需要通知资方
        if (checkCreditInfoNeedNotify(creditInfo, bankInfoConfig, order)) {

            LendTransBo lendTransBo = buildLendTransBo(bank, uid, order);
            TransLog transLog = buildTransLog(lendTransBo, customerInfoUpdateBo.getEventType(), null);

            // 兼容老的百信银行
            customerInfoUpdateBo.setUserObtainInfo(userInfo);
            customerInfoUpdateBo = JSON.parseObject(assembleService.assembleParam(customerInfoUpdateBo),
                    CustomerInfoUpdateBo.class);
            pushByCreditInfo(lendTransBo, transLog, creditInfo, customerInfoUpdateBo);
        }
    }

    /**
     * 判断是否需要通知资方
     *
     * @param creditInfo
     * @param bankInfoConfig
     * @param order
     * @return
     */
    private boolean checkCreditInfoNeedNotify(CreditInfo creditInfo, BankInfoConfig bankInfoConfig, StageOrder order) {
        // 如果配置了全部通知，直接返回true
        if (bankInfoConfig.isAllCustomerInfoChangeNotify()) {
            return true;
        }
        // 授信记录存在并且是成功过，或者订单不为空(针对没有授信的资方，比如单笔单批历史资方没有授信记录 使用订单信息)
        boolean needNotify = creditInfo != null && StringUtils.equals(CreditStatusEnum.SUCCESS.name(), creditInfo.getCreditStatus());
        if (needNotify || order != null) {
            return true;
        }

        return false;
    }

    /**
     * 有授信记录的处理方式
     * 有可能第一次授信成功，后续授信失败了，需要再次判断下是否有订单存在
     *
     * @param lendTransBo
     * @param transLog
     * @param creditInfo
     * @param customerInfoUpdateBo
     */
    private void pushByCreditInfo(LendTransBo lendTransBo, TransLog transLog, CreditInfo creditInfo,
                                  CustomerInfoUpdateBo customerInfoUpdateBo) {
        lendTransBo.getDataJson().put("customerInfo", customerInfoUpdateBo);
        lendTransBo.getDataJson().put("creditInfo", creditInfo);
        lendTransBo.getDataJson().put("userInfo", customerInfoUpdateBo.getUserObtainInfo());
        //申请时间
        lendTransBo.getDataJson().put("customerInfoUpdateApplyDate", DateUtils.dateToString(DateTime.now().toDate(), DateStyle.YYYY_MM_DD));
        Optional.ofNullable(creditInfo).ifPresent(v -> {
            transLog.setSerialNo(v.getRsv1());
            transLog.setBatchNo(v.getRsv1());
        });
        insertLogAndRunBizFlow(lendTransBo, transLog, CUSTOMER_INFO_CHANGE_BIZ_KEY, null);
    }

    private void insertLogAndRunBizFlow(LendTransBo lendTransBo, TransLog transLog, String bzKey, Map<String, Object> facts) {
        transLogService.insertTransLog(transLog);
        bizFlowFactory.runBizFlow(lendTransBo.getBank(), bzKey, lendTransBo.getLendForm().getBizSerial(),
                facts != null ? facts : Maps.newHashMap(), lendTransBo);
    }

    /**
     * 构造交易记录
     *
     * @param lendTransBo
     * @param transType
     * @return
     */
    private TransLog buildTransLog(LendTransBo lendTransBo, String transType, String applyNo) {
        String bizSerial = lendTransBo.getBizSerial();
        TransLog transLog = new TransLog();
        transLog.setTransSerial(bizSerial);
        transLog.setBizSerial(bizSerial);
        transLog.setTransType(StringUtils.isBlank(transType) ? BizSupportEnum.ACCOUNT_CHANGE.name() : transType);
        transLog.setResult(TransResultStatus.UNKNOWN.name());
        transLog.setUid(lendTransBo.getUid());
        transLog.setBank(lendTransBo.getBank());
        transLog.setBatchNo(applyNo);

        return transLog;
    }

    /**
     * 构造业务流上下文
     *
     * @param bank
     * @param uid
     * @param order
     * @return
     */
    private LendTransBo buildLendTransBo(String bank, String uid, StageOrder order) {
        String bizSerial = UUID.randomUUID().toString();

        LendForm lendForm = new LendForm();
        lendForm.setUid(uid);
        lendForm.setBank(bank);
        lendForm.setBizSerial(bizSerial);
        Optional.ofNullable(order).ifPresent(o -> {
            lendForm.setAssetId(order.getAssetId());
            lendForm.setStageOrderNo(order.getStageOrderNo());
        });

        return LendTransBo.builder()
                .bank(bank)
                .dataJson(new JSONObject())
                .bizSupport(BizSupportEnum.ACCOUNT_CHANGE)
                .lendForm(lendForm)
                .build();

    }

    /**
     * 文件处理
     *
     * @param fileOperateReq
     */
    public void fileOperateSummary(FileOperateReq fileOperateReq) {
        //协议回灌
        if (Objects.equal(fileOperateReq.getFileOperate(), FileOperateEnum.CONTRACT_RECHARGE.name())) {
            contractRechageFileOperateService.contractRechargeFileOperate(fileOperateReq);
        }
    }


}
