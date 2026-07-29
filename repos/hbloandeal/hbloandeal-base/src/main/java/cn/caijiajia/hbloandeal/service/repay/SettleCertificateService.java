package cn.caijiajia.hbloandeal.service.repay;

import cn.caijiajia.applycenter.common.constant.SceneEnum;
import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.customersystem.common.resp.settlement.QuerySettledHistoryResp;
import cn.caijiajia.customersystem.feignclient.SettlementFeignClient;
import cn.caijiajia.esign.common.bo.BatchCreateSnapshotRequest;
import cn.caijiajia.esign.common.bo.BatchCreateSnapshotResp;
import cn.caijiajia.esign.common.bo.CreateSnapshotReq;
import cn.caijiajia.esign.common.bo.UserInfoBo;
import cn.caijiajia.esign.feignclient.EsignFeignDelegator;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.hbloandeal.common.bo.SettleCertPageConfBo;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.constants.MsgTopic;
import cn.caijiajia.hbloandeal.common.enums.SettleCertTypeEnums;
import cn.caijiajia.hbloandeal.common.enums.SettleIssueStatusEnums;
import cn.caijiajia.hbloandeal.common.enums.StageOrderStatus;
import cn.caijiajia.hbloandeal.common.req.CertIssueSubmitReq;
import cn.caijiajia.hbloandeal.common.resp.CertIssueLogResp;
import cn.caijiajia.hbloandeal.common.resp.CertIssueSubmitResp;
import cn.caijiajia.hbloandeal.common.resp.SettleCertPageQueryResp;
import cn.caijiajia.hbloandeal.common.resp.SettleOrderdResp;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.SettleCertificateConfig;
import cn.caijiajia.hbloandeal.contants.SwitchConstant;
import cn.caijiajia.hbloandeal.domain.SettleCertInfo;
import cn.caijiajia.hbloandeal.domain.SettleCertIssueLog;
import cn.caijiajia.hbloandeal.producer.HbLoanDealProducer;
import cn.caijiajia.hbloandeal.repay.req.SettleCertificateReq;
import cn.caijiajia.hbloandeal.repay.resp.SettleCertificateQueryResp;
import cn.caijiajia.hbloandeal.repay.resp.SettleCertificateResp;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.service.SettleCertInfoService;
import cn.caijiajia.hbloandeal.service.SettleCertIssueLogService;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.service.impl.PersonalInformationService;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.MoneyUtils;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.messagecenter.service.AttachmentClientService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.switchs.starter.core.SwitchContext;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.task.TaskExecutor;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import javax.annotation.Resource;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

import static java.util.regex.Pattern.compile;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.service.repay
 * @date:2020/11/30
 **/
@Slf4j
@Service
public class SettleCertificateService {

    @Autowired
    private Configs configs;

    @Autowired
    private EsignFeignDelegator esignFeignDelegator;

    @Autowired
    private LoanFeignClientProxy loanFeignClient;

    @Autowired
    private AssetBankConfigService bankConfigService;

    @Autowired
    private SwitchContext switchContext;


    @Autowired
    private TaskExecutor taskExecutor;

    @Autowired
    private S3Service s3Service;

    @Autowired
    private SettleCertIssueLogService settleCertIssueLogService;

    @Autowired
    private SettleCertInfoService settleCertInfoService;

    @Autowired
    private AttachmentClientService attachmentClientService;

    @Autowired
    private HbLoanDealProducer hbLoanDealProducer;

    @Value("${aws.s3.bucketName.esign}")
    private String esginHbBucketName;

    @Value("${messagecenter.attachment.bucketname}")
    private String messageCenterBucketName;

    @Resource(name = "primaryTxManager")
    private DataSourceTransactionManager txManager;

    @Autowired
    private SettlementFeignClient settlementFeignClient;

    @Autowired
    private PersonalInformationService personalInformationService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private TnqBillClientV2 tnqBillClientV2;

    @Resource
    private CustomerSdkSupportService customerSdk;

    private static final String TEMPLATE_CODE = "HBJQZM";
    private static final String TRIGGER = "trigger";
    private static final String FAILED = "FAILED";

    public static final String SETTLE_CERTIFICATE_CLICK = "SETTLE_CERTIFICATE_CLICK";

    public static final String SETTLE_CERTIFICATE_SENDING = "SETTLE_CERTIFICATE_SENDING";

    public static final String SETTLE_CERTIFICATE_SEND_SUCCESS = "SETTLE_CERTIFICATE_SEND_SUCCESS";

    /**
     * 获取结清原因，email信息
     *
     * @return
     */
    public SettleCertificateQueryResp settleCertificateQuery() {
        SettleCertificateConfig settleCertificateConfig = configs.getSettleCertificateConfig();
        // 客户中心sdk迁移
        List<UserApplyInfoResp> userApplyInfo = customerSdk.getUserApplyInfo(UserApplyInfoReq.builder().uid(ParameterThreadLocal.getUid()).build());
        String email = "";
        if (CollectionUtils.isNotEmpty(userApplyInfo)) {
            email = userApplyInfo.get(0).getEmail();
        }
        if (settleCertificateConfig != null && CollectionUtils.isNotEmpty(settleCertificateConfig.getSettleReason())) {

            sendSettleCertificateStepMsg(SETTLE_CERTIFICATE_CLICK);

            return SettleCertificateQueryResp.builder()
                    .settleReason(settleCertificateConfig.getSettleReason())
                    .email(email)
                    .build();
        }
        return null;
    }

    /**
     * 发送结清证明开具步骤消息
     *
     * @param step
     */
    public void sendSettleCertificateStepMsg(String step) {
        Map<String, Object> messageMap = Maps.newHashMap();
        messageMap.put(TRIGGER, MsgTopic.EXCHANGE_SETTLE_CERTIFICATE_SENSOR);
        messageMap.put("uid", ParameterThreadLocal.getUid());
        messageMap.put("step", step);
        hbLoanDealProducer.sendSettleCertificateSensor(messageMap);
    }

    /**
     * 生产pdf，并发送邮件
     *
     * @return
     */
    public SettleCertificateResp settleCertificate(SettleCertificateReq settleCertificateReq) {

        sendSettleCertificateStepMsg(SETTLE_CERTIFICATE_SENDING);
        if (StringUtils.isEmpty(settleCertificateReq.getEmail())
                || StringUtils.isEmpty(settleCertificateReq.getOrderNo())) {
            throw new CjjClientException();
        }
        if (!compile("[\\w!#$%&'*+/=?^_`{|}~-]+(?:\\.[\\w!#$%&'*+/=?^_`{|}~-]+)*@(?:[\\w](?:[\\w-]*[\\w])?\\.)+[\\w](?:[\\w-]*[\\w])?").matcher(settleCertificateReq.getEmail()).matches()) {
            return SettleCertificateResp.builder()
                    .status(FAILED)
                    .message("请填写正确的邮箱地址").build();
        }
        // 客户中心sdk迁移
        List<UserApplyInfoResp> userApplyInfo = customerSdk.getUserApplyInfo(UserApplyInfoReq.builder().uid(ParameterThreadLocal.getUid()).build());
        if (CollectionUtils.isNotEmpty(userApplyInfo)) {
            StageOrdersResp ordersInfo = loanFeignClient.getOrdersInfo(ParameterThreadLocal.getUid(), null, Lists.newArrayList(settleCertificateReq.getOrderNo()), null, false, false);
            if (ordersInfo != null && CollectionUtils.isNotEmpty(ordersInfo.getOrdersInfoList())) {
                if (!StageOrderStatus.PAY_OFF.name().equals(ordersInfo.getOrdersInfoList().get(0).getLendStatus())) {
                    return SettleCertificateResp.builder()
                            .status(FAILED)
                            .message("订单未结清无法发送结清证明").build();
                }
                buildSettleCertificate(userApplyInfo.get(0), ordersInfo.getOrdersInfoList().get(0), settleCertificateReq.getEmail());
                if (StringUtils.isNotEmpty(settleCertificateReq.getEmail())) {
                    personalInformationService.saveEmailManage(ParameterThreadLocal.getUid(),
                            settleCertificateReq.getEmail(), settleCertificateReq.getOrderNo(), SceneEnum.SETTLE_CERTIFICATE_EMAIL.name());
                }

                sendSettleCertificateStepMsg(SETTLE_CERTIFICATE_SEND_SUCCESS);

                return SettleCertificateResp.builder()
                        .status("SUCCESS")
                        .message("结清证明发送成功").build();
            }
        }
        return SettleCertificateResp.builder()
                .status(FAILED)
                .message("结清证明发送失败").build();
    }

    /**
     * 生成结清证明
     *
     * @param userApplyInfo
     * @param orderInfo
     */
    public void
    buildSettleCertificate(UserApplyInfoResp userApplyInfo, OrdersInfo orderInfo, String email) {
        List<CreateSnapshotReq> createSnapshotReqList = Lists.newArrayList();
        // 协议参数
        Map<String, String> param = Maps.newHashMap();
        param.put("userName", userApplyInfo.getName());
        param.put("userIdNo", userApplyInfo.getIdentificationNo());
        param.put("loanStartDate", DateUtil.convert2Str(orderInfo.getFirstInterestDate(), DateUtil.NYR));
        param.put("bankName", bankConfigService.getBankName(orderInfo.getBank()));
        param.put("orderNo", orderInfo.getOrderNo());
        param.put("capitalPrinciple", MoneyUtils.fenInteger2YuanStr(orderInfo.getPrincipal()));
        param.put("loanClearDate", DateUtil.convert2Str(orderInfo.getSettleDate(), DateUtil.NYR));
        param.put("signDay", DateUtil.convert2Str(new Date(), DateUtil.NYR));

        String borrowerUid = orderInfo.getCusOrderNo();
        int uidChange = switchContext.getSwitch(SwitchConstant.SETTLE_CERTIFICATE_UID, Integer.class, SwitchConstant.ON);
        if (1 == uidChange) {
            borrowerUid = orderInfo.getUid();
        }
        CreateSnapshotReq createSnapshotReq = CreateSnapshotReq
                .builder()
                .repair("true")
                .templateCode(TEMPLATE_CODE)
                .param(param)
                .bizSerial(orderInfo.getCusOrderNo())
                .borrowerUid(borrowerUid)
                .build();
        createSnapshotReqList.add(createSnapshotReq);
        List<BatchCreateSnapshotResp> batchCreateSnapshotResps = esignFeignDelegator.batchCreateSnapshot(BatchCreateSnapshotRequest.builder()
                .createSnapshotReqList(createSnapshotReqList)
                .userBo(UserInfoBo.builder()
                        .uid(ParameterThreadLocal.getUid())
                        .mobile(userApplyInfo.getMobile())
                        .name(userApplyInfo.getName())
                        .identificationNo(userApplyInfo.getIdentificationNo())
                        .build())
                .build());
        if (batchCreateSnapshotResps == null
                || CollectionUtils.isEmpty(batchCreateSnapshotResps)
                || batchCreateSnapshotResps.get(0).getResCode() != 200) {
            throw new CjjClientException(ErrorResponseConstants.SETTLE_CERTIFICATE_SEND_ERROR_CODE, ErrorResponseConstants.SETTLE_CERTIFICATE_SEND_ERROR_MSG);
        } else {
            sendSettleCertificate(ParameterThreadLocal.getUid(), userApplyInfo.getName(), email, batchCreateSnapshotResps.get(0).getContractPath(), orderInfo.getCusOrderNo());
            taskExecutor.execute(() ->
                    sendSettleCertificateToCustomerService(ParameterThreadLocal.getUid(), orderInfo.getOrderNo(), email, batchCreateSnapshotResps.get(0).getContractPath()));
        }
    }

    /**
     * 发送邮件
     *
     * @param uid
     * @param email
     * @param path
     */
    private void sendSettleCertificate(String uid, String name, String email, String path, String orderId) {
        Preconditions.checkState(StringUtils.isNotBlank(path),
                "没有可以发送的结清证明凭证", 9026);
        String filepath;
        String[] split = path.split("\\/");
        String fileName = split[split.length - 1];

        try (InputStream inputStream = s3Service.downloadFile(esginHbBucketName, path)) {
            filepath = attachmentClientService.uploadEmailAttachment(inputStream, fileName);
        } catch (Exception e) {
            throw new CjjClientException(ErrorResponseConstants.SETTLE_CERTIFICATE_SEND_ERROR_CODE, ErrorResponseConstants.SETTLE_CERTIFICATE_SEND_ERROR_MSG);
        }

        Map<String, Object> messageMap = Maps.newHashMap();
        messageMap.put(TRIGGER, MsgTopic.EXCHANGE_SETTLE_CERTIFICATE);
        messageMap.put("uid", uid);
        messageMap.put("name", name);
        messageMap.put("email", email);
        messageMap.put("orderId", orderId);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日");
        messageMap.put("date", sdf.format(new Date()));

        List<Map<String, String>> list = Lists.newArrayList();
        Map<String, String> attachmentMap = Maps.newHashMap();
        attachmentMap.put("filePath", filepath);
        attachmentMap.put("fileName", fileName);
        list.add(attachmentMap);
        messageMap.put("attachments", list);

        hbLoanDealProducer.sendSettleCertificate(messageMap);
    }

    /**
     * 结清证明到客服系统
     *
     * @param uid
     * @param orderId
     * @param email
     * @param path
     */
    private void sendSettleCertificateToCustomerService(String uid, String orderId, String email, String path) {
        try {
            Map<String, Object> messageMap = Maps.newHashMap();
            messageMap.put("uid", uid);
            messageMap.put("orderId", orderId);
            messageMap.put("email", email);
            messageMap.put("path", path);
            messageMap.put("bucketName", esginHbBucketName);
            messageMap.put("certificateCreateTime", new Date());
            hbLoanDealProducer.sendSettleCertificateToCustomerService(messageMap);
        } catch (Exception e) {
            log.warn("uid {} 发送结清证明到客服系统出现错误，错误信息：[{}]", uid, e.getMessage());
        }
    }

    /**
     * 结清证明页信息查询
     */
    public SettleCertPageQueryResp settleCertPageQuery() {
        SettleCertPageConfBo settleCertPageConfBo = configs.getSettleCertPageConfBo();
        SettleCertPageQueryResp settleCertPageQueryResp = modelMapper.map(settleCertPageConfBo, SettleCertPageQueryResp.class);
        sendSettleCertificateStepMsg(SETTLE_CERTIFICATE_CLICK);
        return settleCertPageQueryResp;
    }

    /**
     * 可开具结清证明的订单列表
     *
     * @return
     */
    public SettleOrderdResp settleOrdersQuery() {
        String uid = ParameterThreadLocal.getUid();
        SettleCertPageConfBo settleCertPageConfBo = configs.getSettleCertPageConfBo();
        SettleOrderdResp settleOrderdResp = SettleOrderdResp.builder()
                .cueSpeech(settleCertPageConfBo.getCueSpeech())
                .notExistOderTips(settleCertPageConfBo.getNotExistOderTips())
                .emailTips(settleCertPageConfBo.getEmailTips())
                .emailSuffixes(settleCertPageConfBo.getEmailSuffixes())
                .build();
        // 查询用户结清订单
        TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
        tnqBillReqFeign.setUid(uid);
        tnqBillReqFeign.setRange("T");
        tnqBillReqFeign.setStatuses(Arrays.asList("S"));
        TnqBillRespFeignV2 tnqBillRespFeignV2 = tnqBillClientV2.tnqBillV2(tnqBillReqFeign);
        if (Objects.isNull(tnqBillRespFeignV2) || CollectionUtils.isEmpty(tnqBillRespFeignV2.getLoanList())) {
            return settleOrderdResp;
        }
        // 组装结清订单信息
        List<SettleOrderdResp.OrderInfo> orderInfos = buildSettleOrders(tnqBillRespFeignV2);

        // 查询用户个人信息 客户中心sdk迁移
        List<UserApplyInfoResp> userApplyInfo = customerSdk.getUserApplyInfo(UserApplyInfoReq.builder().uid(uid).build());
        if (CollectionUtils.isEmpty(userApplyInfo)) {
            throw new CjjClientException(ErrorResponseConstants.USER_APPLY_INFO_NOT_EXIST_CODE, ErrorResponseConstants.USER_APPLY_INFO_NOT_EXIST_MSG);
        }
        UserApplyInfoResp userApplyInfoResp = userApplyInfo.get(0);
        settleOrderdResp.setOrderInfos(orderInfos);
        settleOrderdResp.setEmail(userApplyInfoResp.getEmail());
        settleOrderdResp.setIdentityNumber(StringUtil.identificationNoHide(userApplyInfoResp.getIdentificationNo()));
        settleOrderdResp.setName(StringUtil.nameHide(userApplyInfoResp.getName()));
        settleOrderdResp.setMobile(StringUtil.stringHide(userApplyInfoResp.getMobile(), 3, 4));
        return settleOrderdResp;
    }

    /**
     * 组装结清订单展示信息
     *
     * @param tnqBillRespFeignV2
     * @return
     */
    private List<SettleOrderdResp.OrderInfo> buildSettleOrders(TnqBillRespFeignV2 tnqBillRespFeignV2) {

        List<SettleOrderdResp.OrderInfo> orderInfoList = Lists.newArrayList();
        List<LoanInfoNewItemFeignV2> loanList = tnqBillRespFeignV2.getLoanList();

        if (CollectionUtils.isEmpty(loanList)) {
            return orderInfoList;
        }

        // 根据创建时间排除很老的不能开具的订单
        List<LoanInfoNewItemFeignV2> filterLoanList = loanList.stream().filter(loanInfoNewItemFeignV2 -> {
            if (Objects.nonNull(loanInfoNewItemFeignV2.getCreatedAt()) && loanInfoNewItemFeignV2.getCreatedAt().after(DateUtil.conver2Date(configs.getSettleCertPageConfBo().getEarliestTime()))) {
                return true;
            } else {
                return false;
            }
        }).collect(Collectors.toList());

        if (CollectionUtils.isEmpty(filterLoanList)) {
            return orderInfoList;
        }

        // 按照结清日倒叙排序
        filterLoanList.stream()
                .filter(loanInfoNewItemFeignV2 -> configs.getSettleCertPageConfBo().getSupportCertBusType().contains(loanInfoNewItemFeignV2.getBusinessType()))
                .sorted(Comparator.comparing(LoanInfoNewItemFeignV2::getWithdrawDate).reversed())
                .collect(Collectors.toList())
                .forEach(loanInfoNewItemFeignV2 ->
                        orderInfoList.add(SettleOrderdResp.OrderInfo.builder()
                                .orderAmount(MoneyUtils.fenInteger2YuanBigDecimal(loanInfoNewItemFeignV2.getLoanPrin()).toString())
                                .stage(loanInfoNewItemFeignV2.getLoanTerm())
                                .orderNo(loanInfoNewItemFeignV2.getBillNo())
                                .lendDate(loanInfoNewItemFeignV2.getWithdrawDate())
                                .settledDate(loanInfoNewItemFeignV2.getPaidOutDate())
                                .build())
                );
        return orderInfoList;

    }

    /**
     * 结清证明开具提交接口
     *
     * @param certIssueSubmitReq
     * @return
     */
    public CertIssueSubmitResp certIssueSubmit(CertIssueSubmitReq certIssueSubmitReq) {

        certIssueSubmitReq.setUid(ParameterThreadLocal.getUid());
        // 数据校验
        submitPreCheck(certIssueSubmitReq);

        // 修改email信息
        if (certIssueSubmitReq.getEditEmail()) {
            personalInformationService.saveEmailManage(ParameterThreadLocal.getUid(),
                    certIssueSubmitReq.getEmail(), UUID.randomUUID().toString(),
                    SceneEnum.SETTLE_CERTIFICATE_EMAIL.name());
        }

        // 数据落表
        initSettleIssueInfo(certIssueSubmitReq);

        return CertIssueSubmitResp.builder()
                .resultTips(configs.getSettleCertPageConfBo().getResultTips())
                .build();
    }

    /**
     * 初始化结清证明申请落表
     *
     * @param certIssueSubmitReq
     */
    private void initSettleIssueInfo(CertIssueSubmitReq certIssueSubmitReq) {

        DefaultTransactionDefinition def = new DefaultTransactionDefinition();
        def.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        TransactionStatus status = txManager.getTransaction(def);
        try {
            String bizSerial = UUID.randomUUID().toString();
            // 落入log
            settleCertIssueLogService.initSettleCertIssueLog(bizSerial, certIssueSubmitReq);

            // 落入info信息
            settleCertInfoService.initSettleCertInfo(bizSerial, certIssueSubmitReq);

            txManager.commit(status);
        } catch (Exception ex) {
            log.error("初始化结清证明申请落表异常", ex);
            txManager.rollback(status);
            throw new CjjClientException(ErrorResponseConstants.SETTLE_CERT_ORDERS_ISSUE_SUBMIT_ERR_CODE, ErrorResponseConstants.SETTLE_CERT_ORDERS_ISSUE_SUBMIT_ERR_MSG);
        }
    }

    /**
     * 结清证明开具提交参数校验
     *
     * @param certIssueSubmitReq
     */
    private void submitPreCheck(CertIssueSubmitReq certIssueSubmitReq) {

        String uid = ParameterThreadLocal.getUid();
        if (CollectionUtils.isEmpty(certIssueSubmitReq.getOrderNoList())) {
            throw new CjjClientException(ErrorResponseConstants.SELECTED_SETTLE_CERT_ORDERS_IS_EMPTY_CODE, ErrorResponseConstants.SELECTED_SETTLE_CERT_ORDERS_IS_EMPTY_MSG);
        }

        // 校验开具频次
        SettleCertPageConfBo settleCertPageConfBo = configs.getSettleCertPageConfBo();
        String settleCertType = certIssueSubmitReq.getSettleCertType();
        int count = settleCertIssueLogService.queryTodayIssueTimes(uid, settleCertType);
        if (SettleCertTypeEnums.PLATFORM.name().equals(settleCertType) && count >= settleCertPageConfBo.getPlatformMaxTimes()) {
            // 平台开具版开具次数check
            throw new CjjClientException(ErrorResponseConstants.SETTLE_CERT_ISSUE_TIMES_MAX_TIMES_LIMIT_CODE, ErrorResponseConstants.SETTLE_CERT_ISSUE_TIMES_MAX_TIMES_LIMIT_MSG);
        }

        // 邮箱格式校验
        if (!StringUtil.compileEmail(certIssueSubmitReq.getEmail())) {
            throw new CjjClientException(ErrorResponseConstants.EMAIL_STYLE_ERROR_CODE, ErrorResponseConstants.EMAIL_STYLE_ERROR_MSG);
        }
    }

    /**
     * 结清证明开具记录
     *
     * @return
     */
    public CertIssueLogResp certIssueLog() {

        String uid = ParameterThreadLocal.getUid();
        List<CertIssueLogResp.IssueInfo> issueInfoList = Lists.newArrayList();
        // 查询用户个人信息 客户中心sdk迁移
        List<UserApplyInfoResp> userApplyInfo = customerSdk.getUserApplyInfo(UserApplyInfoReq.builder().uid(uid).build());
        if (CollectionUtils.isEmpty(userApplyInfo)) {
            throw new CjjClientException(ErrorResponseConstants.USER_APPLY_INFO_NOT_EXIST_CODE, ErrorResponseConstants.USER_APPLY_INFO_NOT_EXIST_MSG);
        }

        // 查询征信上报版
        List<QuerySettledHistoryResp> settledHistoryRespList = settlementFeignClient.getAssetSettledHistory(uid);
        if (CollectionUtils.isNotEmpty(settledHistoryRespList)) {
            settledHistoryRespList.forEach(settledHistoryResp -> {
                String issueOrganization = getIssueOrganization(settledHistoryResp.getOrderNo());
                issueInfoList.add(CertIssueLogResp.IssueInfo.builder()
                        .lendAmt(settledHistoryResp.getAmount())
                        .issueDate(DateUtil.convert2Str(settledHistoryResp.getApplyTime(), DateUtil.DATE_FORMAT_WITH_NYRSFM))
                        .email(settledHistoryResp.getEmail())
                        .issueOrganization(issueOrganization)
                        .issueStatus(settledHistoryResp.getStatus())
                        .issueDesc(settledHistoryResp.getScript())
                        .settleCertType(SettleCertTypeEnums.ORGANIZATION.getDesc())
                        .applyTime(settledHistoryResp.getApplyTime())
                        .build());
            });
        }

        // 查询平台开具版
        List<SettleCertIssueLog> settleCertInfoList = settleCertIssueLogService.queryIssueLogsByUid(uid);
        if (CollectionUtils.isNotEmpty(settleCertInfoList)) {
            settleCertInfoList.forEach(settleCertIssueLog -> {
                String lendAmt = buildSettleCertTotalAmt(settleCertIssueLog.getBizSerial());
                issueInfoList.add(CertIssueLogResp.IssueInfo.builder()
                        .lendAmt(lendAmt)
                        .issueDate(settleCertIssueLog.getIssueApplyDate())
                        .email(settleCertIssueLog.getEmail())
                        .issueOrganization(settleCertIssueLog.getIssueOrganization())
                        .issueStatus(SettleIssueStatusEnums.valueOf(settleCertIssueLog.getIssueStatus()).getDesc())
                        .settleCertType(SettleCertTypeEnums.valueOf(settleCertIssueLog.getSettleCertType()).getDesc())
                        .applyTime(settleCertIssueLog.getCreatedAt())
                        .issueDesc(configs.getSettleCertPageConfBo().getPaltformCertIssueDesc())
                        .build());
            });
        }
        // 按照时间倒叙排序
        List<CertIssueLogResp.IssueInfo> sortedIssueInfoList = issueInfoList.stream().sorted(Comparator.comparing(CertIssueLogResp.IssueInfo::getApplyTime).reversed()).collect(Collectors.toList());
        return CertIssueLogResp.builder()
                .topTips(configs.getSettleCertPageConfBo().getTopTips())
                .issueInfoList(sortedIssueInfoList)
                .build();
    }

    /**
     * 获取开具机构信息
     *
     * @param orderNo
     * @return
     */
    private String getIssueOrganization(String orderNo) {
        // 根据订单号获取订单信息
        StageOrdersResp ordersInfoList = loanFeignClient.getOrdersInfo(ParameterThreadLocal.getUid(), null, Lists.newArrayList(orderNo), null, false, false);

        if (Objects.nonNull(ordersInfoList) && CollectionUtils.isNotEmpty(ordersInfoList.getOrdersInfoList())) {
            OrdersInfo ordersInfo = ordersInfoList.getOrdersInfoList().get(0);
            return getDisplayNameToGuest(ordersInfo.getBank(), ordersInfo.getAssetId());
        } else {
            return "";
        }
    }

    /**
     * 计算当次开具凭证的总金额
     *
     * @param bizSerial
     * @return
     */
    private String buildSettleCertTotalAmt(String bizSerial) {
        List<SettleCertInfo> settleCertInfos = settleCertInfoService.queryIssueInfosByBizSerial(bizSerial);
        if (CollectionUtils.isEmpty(settleCertInfos)) {
            return null;
        } else {
            int totalAmt = settleCertInfos.stream().mapToInt(SettleCertInfo::getLendAmt).sum();
            return MoneyUtils.fenInteger2YuanStr(totalAmt);
        }
    }

    /**
     * 获取对客展示名称
     *
     * @param assetId
     */
    public String getDisplayNameToGuest(String bank, String assetId) {
        Map<String, LendRule> fundsPartnerConfig = configs.getFundsPartnerConfig();
        LendRule lendRule = null;
        String assetKey = bank + "-" + assetId;
        for (Map.Entry<String, LendRule> ruleEntry : fundsPartnerConfig.entrySet()) {
            if (ruleEntry.getKey().equals(assetKey)) {
                lendRule = ruleEntry.getValue();
                break;
            }
        }
        if (lendRule == null) {
            return null;
        }
        return lendRule.getDisplayNameToGuest();
    }
}
