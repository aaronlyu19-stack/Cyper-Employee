package cn.caijiajia.payment.controller;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.payment.bo.baidupay.BaiduRequestBo;
import cn.caijiajia.payment.bo.cbs.CbsSyncJobParams;
import cn.caijiajia.payment.client.feign.dataphin.IDataPhinClient;
import cn.caijiajia.payment.client.wrapper.dataphin.CloseDPTaskRequest;
import cn.caijiajia.payment.client.wrapper.dataphin.CloseDPTaskResponse;
import cn.caijiajia.payment.client.wrapper.dataphin.QueryDPTaskExecLogRequest;
import cn.caijiajia.payment.client.wrapper.dataphin.QueryDPTaskExecLogResponse;
import cn.caijiajia.payment.client.wrapper.dataphin.QueryDPTaskResultReponse;
import cn.caijiajia.payment.client.wrapper.dataphin.QueryDPTaskResultRequest;
import cn.caijiajia.payment.client.wrapper.dataphin.SubmitDPTaskRequest;
import cn.caijiajia.payment.client.wrapper.dataphin.SubmitDPTaskResponse;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.enums.ValidationResultEnum;
import cn.caijiajia.payment.common.req.ThirdPayParamsForm;
import cn.caijiajia.payment.domain.bo.common.PayChannelBankInfo;
import cn.caijiajia.payment.domain.bo.common.account.SyncAccountTransInfoReq;
import cn.caijiajia.payment.domain.bo.common.bizflow.PaymentTransBo;
import cn.caijiajia.payment.domain.bo.common.card.SyncBindCardResultParam;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.domain.bo.common.log.LogPayLoad;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayForm;
import cn.caijiajia.payment.domain.bo.merchpay.SyncChannelAccountInfoReq;
import cn.caijiajia.payment.domain.bo.signcontract.QuerySignContractInfoInput;
import cn.caijiajia.payment.domain.bo.userpay.TransResult;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawApplyJobReq;
import cn.caijiajia.payment.domain.dto.PaymentTransDo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.job.*;
import cn.caijiajia.payment.job.event.AliPayAppSyncResultJob;
import cn.caijiajia.payment.job.event.SignContractSyncResultJob;
import cn.caijiajia.payment.job.event.SyncAccountTransInfoEventJob;
import cn.caijiajia.payment.job.event.UserPaySDKSyncResultJob;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.PaymentTransExample;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.dto.converter.PaymentContractInfoConverter;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.repository.manager.master.signcontract.ISignContractRepository;
import cn.caijiajia.payment.repository.master.PaymentTransMapper;
import cn.caijiajia.payment.repository.master.TransLogMapper;
import cn.caijiajia.payment.service.cbs.CbsSyncService;
import cn.caijiajia.payment.service.channel.PaymentService;
import cn.caijiajia.payment.service.cmbc.CmbcPayRateLimitHandle;
import cn.caijiajia.payment.service.cmbc.bo.CmbcPayRateLimitHandleReq;
import cn.caijiajia.payment.service.common.HbCodeConvertService;
import cn.caijiajia.payment.service.common.IPayChannelInfoService;
import cn.caijiajia.payment.service.common.PaymentTransService;
import cn.caijiajia.payment.service.common.cache.IRedisCacheService;
import cn.caijiajia.payment.service.common.mail.PaymentEmailService;
import cn.caijiajia.payment.service.common.paychannel.AppPayService;
import cn.caijiajia.payment.service.paychannel.baidupay.payconfig.BaiduConfigAdapter;
import cn.caijiajia.payment.service.paychannel.baofoo.service.share.BaofooShareBillService;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.CmbcPayClient;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.req.DirectPayReq;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.req.DirectPayResultReq;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.resp.DirectPayResp;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.resp.DirectPayResultResp;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.ILianLianPayClient;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.req.InstantPayResultReq;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.req.InstantPayToCorporateReq;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.resp.InstantPayResultResp;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.resp.InstantPayToCorporateResp;
import cn.caijiajia.payment.service.paychannel.yqb.IYqbDelegator;
import cn.caijiajia.payment.service.paychannel.yqb.bo.resp.YqbMerchantAmountResp;
import cn.caijiajia.payment.service.paychannel.yqb.impl.YqbDelegatorImpl;
import cn.caijiajia.payment.service.signcontract.ISignContractService;
import cn.caijiajia.payment.service.signcontract.impl.SignContractServiceImpl;
import cn.caijiajia.payment.service.synctransresult.SyncPaymentTransResultService;
import cn.caijiajia.payment.service.synctransresult.bo.SyncTransResultReq;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 测试
 *
 * @author chencheng
 * @date 2016年11月22日上午11:59:06
 */
@Profile({"local", "dev", "sit"})
@RestController
@Slf4j
@RequestMapping("/test")
public class TestController {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private PaymentService paymentService;

    @Resource(type = YqbDelegatorImpl.class)
    private IYqbDelegator yqbDelegator;

    @Autowired
    private CmbcPayClient cmbcPayClient;

    @Autowired
    private ILianLianPayClient lianLianPayClient;

    @Autowired
    private BaofooShareBillService baofooShareBillService;

    @Autowired
    private S3Service s3Service;

    @Autowired
    private PaymentEmailService paymentEmailService;

    @Autowired
    private MarketingBalancePollingJob marketingBalancePollingJob;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    IPaymentTransRepository PaymentTransRepositoryImpl;

    @Autowired
    ISignContractRepository signContractRepositoryImpl;

    @Autowired
    private SignContractServiceImpl signContractService;

    @Autowired
    SyncSuccessContractInfoJob ossDataSyncJob;


    @Autowired
    private AppPayService appPayService;

    @Autowired
    private CbsSyncService cbsSyncService;

    @RequestMapping(value = "/email", method = RequestMethod.GET)
    public String sendEmail(String addressList, String title, String content) {
        paymentEmailService.sendEmail(Lists.newArrayList(StringUtils.split(addressList, ",")), title, content);
        return "SUCCESS";
    }

    @RequestMapping(value = "/marketingBalancePollingJob", method = RequestMethod.GET)
    public JobResult marketingBalancePollingJob() {
        return marketingBalancePollingJob.execute(null);
    }

    /**
     * 直接从s3上下载文件到本地
     */
    @RequestMapping(value = "/downloadFromS3", method = RequestMethod.GET)
    public String downloadFromS3(String bucketName, String localPath, String s3Path, String fileName) throws IOException {
        Path localFile = Paths.get(localPath, fileName);
        InputStream inputStream = s3Service.downloadFile(bucketName, s3Path, fileName);
        Files.copy(inputStream, localFile);
        return localFile.toString();
    }

    /**
     * 三方支付交易同步
     */
    @RequestMapping(value = "/syncShareBillStatus", method = RequestMethod.GET)
    public String syncShareBillStatus(String dateStr) {
        baofooShareBillService.syncShareBillStatus(dateStr);
        return "SUCCESS";
    }

    @RequestMapping(value = "/instantPayResult", method = RequestMethod.POST)
    public InstantPayResultResp instantPayResult(@RequestBody @Valid InstantPayResultReq req) {
        return lianLianPayClient.instantPayResult(req);
    }

    @RequestMapping(value = "/instantPayToCorporate", method = RequestMethod.POST)
    public InstantPayToCorporateResp instantPayToCorporate(@RequestBody @Valid InstantPayToCorporateReq req) {
        return lianLianPayClient.instantPayToCorporate(req);
    }

    @RequestMapping(value = "/doDirectPay", method = RequestMethod.POST)
    public DirectPayResp doCmbcDirectPay(@RequestBody DirectPayReq req) {
        return cmbcPayClient.doDirectPay(req);
    }

    @RequestMapping(value = "/doDirectPayResult", method = RequestMethod.POST)
    public DirectPayResultResp doCmbcDirectPayResult(@RequestBody DirectPayResultReq req) {
        return cmbcPayClient.doDirectPayResult(req);
    }

    /**
     * 询问是否有渠道能扣满足该笔扣款
     */
    @RequestMapping(value = "/preUserPay", method = RequestMethod.POST)
    public Object preUserPay(@Valid @RequestBody UserPayForm form) {
        PAY_LOG.info(LogPayLoad.of("test/preUserPay", form), form.getUid());
        return paymentService.preUserPay(form);
    }

    /**
     * 商户支付－向用户卡中打钱
     */
    @RequestMapping(value = "/merchPayV2", method = RequestMethod.POST)
    public TransResult merchPayV2(@Valid @RequestBody MerchPayForm form) {
        PAY_LOG.info(LogPayLoad.of("/merchPayV2", form), form.getUid());
        form.setTransLogTransSerial(IDUtils.genUUID());
        return paymentTransService.merchPay(form);
    }

    /**
     * 用户支付－从用户卡中扣钱
     */
    @RequestMapping(value = "/userPay", method = RequestMethod.POST)
    public TransResult userPay(@Valid @RequestBody UserPayForm form) {
        PAY_LOG.info(LogPayLoad.of("test/userPay", form), form.getUid());
        return paymentService.userPay(form);
    }

    /**
     * 用户支付－从用户卡中扣钱
     */
    @RequestMapping(value = "/asyncUserPay", method = RequestMethod.POST)
    public TransResult asyncUserPay(@Valid @RequestBody UserPayForm form) {
        PAY_LOG.info(LogPayLoad.of("test/asyncUserPay", form), form.getUid());
        return paymentService.asyncUserPay(form);
    }

    /**
     * 垫资余额查询
     */
    @RequestMapping(value = "/systemMerchantAmount", method = RequestMethod.GET)
    public YqbMerchantAmountResp merchantAmount() {
        return yqbDelegator.systemMerchantAmount();
    }

    @Autowired
    private PaymentTransService paymentTransService;

    @RequestMapping(value = "testPaymentTrans/{count}", method = RequestMethod.GET)
    public List<PaymentTrans> testPaymentTrans(@PathVariable Integer count) {
        return paymentTransService.selectNeedHandleAsyncRepay(count);
    }

    @Autowired
    private SyncPaymentTransResultService syncPaymentTransResultService;
    @RequestMapping(value = "/testSharingAsyncRepayV2Job", method = RequestMethod.POST)
    public void testSyncPaymentTransResultV2Job(@RequestBody SyncTransResultReq syncTransResultReq) {
        // 同步交易状态
        syncPaymentTransResultService.doSyncResultV2(syncTransResultReq);
    }

    @Autowired
    private TransLogMapper transLogMapper;

    @RequestMapping(value = "/testInsert", method = RequestMethod.POST)
    public void testInsertSelectiveTransLog(@RequestBody TransLog transLog) {
        transLogMapper.insertSelective(transLog);
    }

    @Autowired
    private CmbcPayRateLimitHandle cmbcPayRateLimitHandle;

    @RequestMapping(value = "/testCmbcDoPayQuery", method = RequestMethod.POST)
    public void testCmbcDoPayQuery(@RequestBody CmbcPayRateLimitHandleReq cmbcPayRateLimitHandleReq) {
        cmbcPayRateLimitHandle.doPayQuery(cmbcPayRateLimitHandleReq);
    }

    @RequestMapping(value = "/testCmbcDoPayApply", method = RequestMethod.POST)
    public void testCmbcDoPayApply(@RequestBody CmbcPayRateLimitHandleReq cmbcPayRateLimitHandleReq) {
        cmbcPayRateLimitHandle.doPayApply(cmbcPayRateLimitHandleReq);
    }

    @Autowired
    private PaymentTransMapper paymentTransMapper;

    @RequestMapping(value = "/testSelectPaymentTrans/{uid}", method = RequestMethod.GET)
    public List<PaymentTrans> testSelectPaymentTrans(@PathVariable String uid) {
        PaymentTransExample example = new PaymentTransExample();
        example.createCriteria()
                .andUidEqualTo(uid);

        return paymentTransMapper.selectByExample(example);
    }

    @Autowired
    private HbCodeConvertService hbCodeConvertService;

    @RequestMapping(value = "/testGetHBCodeByRespMessage", method = RequestMethod.GET)
    public Integer testGetHBCodeByRespMessage(@RequestParam("result") ValidationResultEnum result,
                                              @RequestParam("thirdPartyMessage") String thirdPartyMessage,
                                              @RequestParam("thirdPartyChannel") String thirdPartyChannel) {
        return hbCodeConvertService.getHBCodeByRespMessage(result, thirdPartyMessage, thirdPartyChannel);
    }

    @Autowired
    private BizFlowClient bizFlowClient;

    @PostMapping(value = "/testBizFlow")
    public BizflowResp testBizFlow(@RequestBody Object requestParam, @RequestParam(name = "bizKey") String bizKey,
                                   @RequestParam(name = "bizSerial") String bizSerial,
                                   @RequestParam(name = "requestParamClassName") String requestParamClassName,
                                   @RequestParam(name = "stateLess", required = false) Boolean stateLess) throws Exception {
        BizFlowReq executeReq = new BizFlowReq();
        executeReq.setBizKey(bizKey);
        executeReq.setBizSerial(bizSerial);
        Class<?> requestParamClass = Class.forName(requestParamClassName);
        executeReq.setRequestParam(JSON.parseObject(JSON.toJSONString(requestParam), requestParamClass));
        return bizFlowClient.runBizFlow(executeReq, stateLess);
    }

    @GetMapping(value = "/bizFlow/restore")
    public BizflowResp restoreBizFlow(@RequestParam("key") String key, @RequestParam("bizSerial") String bizSerial) {
        BizFlowReq req = new BizFlowReq();
        req.setBizKey(key);
        req.setBizSerial(bizSerial);
        return bizFlowClient.runBizFlow(req);
    }

    @Autowired
    private AliPayAppSyncResultJob aliPayAppSyncResultJob;
    @GetMapping(value = "/testBizFlow/{eventNo}")
    public void testBizFlow(@PathVariable String eventNo) {
        aliPayAppSyncResultJob.handleEventByEventNo(eventNo);
    }

    @Autowired
    private IPayChannelInfoService payChannelInfoService;
    @GetMapping(value = "testPayChannelBankInfo/{bankCode}/{payChannel}")
    public PayChannelBankInfo testPayChannelBankInfo(@PathVariable String bankCode, @PathVariable String payChannel) {
        return payChannelInfoService.getMappingBankInfo(bankCode, PayChannelEnum.valueOf(payChannel));
    }

    @Autowired
    private BaiduConfigAdapter baiduConfigAdapter;
    @GetMapping("/testBaiduPayConfigOfMerchantId/{merchId}")
    public BaiduRequestBo testBaiduPayConfigOfMerchantId(@PathVariable String merchId) {
        return baiduConfigAdapter.baiduPayConfigOfMerchantId(merchId);
    }

    @Autowired
    private SyncBindCardResultJob syncBindCardResultJob;
    @PostMapping(value = "/testSyncBindCard")
    public void testSyncBindCard(@RequestBody SyncBindCardResultParam syncBindCardResultParam) {
        syncBindCardResultJob.execute(JSON.toJSONString(syncBindCardResultParam));
    }

    @Autowired
    private CmbcMergePayHandleJob cmbcMergePayHandleJob;
    @PostMapping(value = "/testCmbcMergePayHandleJob")
    public JobResult testCmbcMergePayHandleJob(@RequestParam(name = "externalData") String externalData) {

        JobResult jobResult = cmbcMergePayHandleJob.execute(externalData);
        return jobResult;
    }

    @Autowired
    private CmbcPayHandleJob cmbcPayHandleJob;
    @PostMapping(value = "/testCmbcPayHandleJob")
    public JobResult testCmbcPayHandleJob(@RequestParam(name = "externalData") String externalData) {

        JobResult jobResult = cmbcPayHandleJob.execute(externalData);
        return jobResult;
    }

    @Autowired
    private IRedisCacheService redisCacheService;

    @GetMapping(value = "/incrementExpireAt/{key}")
    public long incrementExpireAt(@PathVariable String key) {

        return redisCacheService.incrementExpireAt(key, 10, 1);
    }

    @GetMapping(value = "/getKeyValue/{key}")
    public String getKeyValue(@PathVariable String key) {

        Optional<String> optional = redisCacheService.get(key);
        return optional.get();
    }

    @Autowired
    private SyncAbortedSignContractHandleSharingJob syncAbortedSignContractHandleSharingJob;
    @PostMapping(value = "/testSyncAbortedSignContractHandleSharingJob")
    public JobResult testSyncAbortedSignContractHandleSharingJob(@RequestParam(name = "externalData") String externalData) {

        ShardingContext shardingContext = ShardingContext.builder()
                .shardingTotal(2)
                .shardingItem(1)
                .build();
        JobResult jobResult = syncAbortedSignContractHandleSharingJob.execute(shardingContext, externalData);
        return jobResult;
    }

    @Autowired
    private UserPaySDKSyncResultJob userPaySDKSyncResultJob;
    @GetMapping(value = "/testUserPaySDKSyncResultJob/{eventNo}")
    public void testUserPaySDKSyncResultJob(@PathVariable String eventNo) {
        userPaySDKSyncResultJob.handleEventByEventNo(eventNo);
    }

    @Autowired
    private SignContractSyncResultJob signContractSyncResultJob;
    @GetMapping(value = "/testSignContractSyncResultJob/{eventNo}")
    public void testSignContractSyncResultJob(@PathVariable String eventNo) {
        signContractSyncResultJob.handleEventByEventNo(eventNo);
    }

    @Autowired
    private MerchPayMergePayHandleJob merchPayMergePayHandleJob;
    @GetMapping(value = "/merchPayMergePayHandleJob")
    public JobResult testMerchPayMergePayHandleJob(@RequestParam(name = "externalData") String externalData) {
        JobResult jobResult = merchPayMergePayHandleJob.execute(externalData);
        return jobResult;
    }

    @Autowired
    private SyncChannelAccountInfoJob syncChannelAccountInfoJob;
    @PostMapping(value = "/testSyncChannelAccountInfoJob")
    public JobResult testSyncChannelAccountInfoJob(@RequestBody SyncChannelAccountInfoReq syncChannelAccountInfoReq) {
        JobResult jobResult = syncChannelAccountInfoJob.execute(JSONObject.toJSONString(syncChannelAccountInfoReq));
        return jobResult;
    }

    @Autowired
    private SyncAccountTransInfoJob syncAccountTransInfoJob;
    @PostMapping(value = "/testSyncAccountTransInfoJob")
    public void testSyncAccountTransInfoJob(@RequestBody SyncAccountTransInfoReq syncAccountTransInfoReq) {
        syncAccountTransInfoJob.execute(JSONObject.toJSONString(syncAccountTransInfoReq));
    }

    @Autowired
    private SyncAccountTransInfoEventJob syncAccountTransInfoEventJob;
    @GetMapping(value = "/testSyncAccountTransInfoEventJob/{eventNo}")
    public void testSyncAccountTransInfoEventJob(@PathVariable String eventNo) {
        syncAccountTransInfoEventJob.handleEventByEventNo(eventNo);
    }

    @Autowired
    private IDataPhinClient dataPhinClient;
    @PostMapping(value = "/testSubmitTask")
    public SubmitDPTaskResponse testSubmitTask(@RequestBody SubmitDPTaskRequest submitDPTaskRequest) {
        return dataPhinClient.submitTask(submitDPTaskRequest);
    }

    @PostMapping(value = "/testQueryTaskExecLog")
    public QueryDPTaskExecLogResponse testQueryTaskExecLog(@RequestBody QueryDPTaskExecLogRequest queryDPTaskExecLogRequest) {
        return dataPhinClient.queryTaskExecLog(queryDPTaskExecLogRequest);
    }

    @PostMapping(value = "/testQueryTaskResult")
    public QueryDPTaskResultReponse testQueryTaskResult(@RequestBody QueryDPTaskResultRequest queryDPTaskResultRequest) {
        return dataPhinClient.queryTaskResult(queryDPTaskResultRequest);
    }

    @PostMapping(value = "/testCloseTask")
    public CloseDPTaskResponse testCloseTask(@RequestBody CloseDPTaskRequest closeDPTaskRequest) {
        return dataPhinClient.closeTask(closeDPTaskRequest);
    }

    @Autowired
    private UserPayCollectionAccountWithdrawJob userPayCollectionAccountWithdrawJob;
    @PostMapping(value = "/testUserPayCollectionAccountWithdrawJob")
    public void testUserPayCollectionAccountWithdrawJob(@RequestBody WithdrawApplyJobReq withdrawApplyJobReq) {
        userPayCollectionAccountWithdrawJob.execute(JSONObject.toJSONString(withdrawApplyJobReq));
    }

    @Autowired
    PaymentContractInfoConverter contractInfoConverter;
    /**
     * 测试更新 testUpdateByPrimaryKeySelective
     * @param paymentTrans 交易信息
     */
    @PostMapping("/testUpdateByPrimaryKeySelective")
    public void testUpdateByPrimaryKeySelective(@RequestBody PaymentTrans paymentTrans){
        PaymentTransInfo paymentTransInfo = contractInfoConverter.covertToPaymentTransInfo(paymentTrans);
        PaymentTransRepositoryImpl.updateByPrimaryKeySelective(paymentTransInfo);
    }

    /**
     * 测试批量插入 testBatchInsert
     * @param paymentTransDos 交易信息
     *
     */
    @PostMapping("/testBatchInsert")
    public void testBatchInsert(@RequestBody List<PaymentTrans> paymentTransDos){
        List<PaymentTransDo> collect = paymentTransDos.stream().map(paymentTrans ->{
            PaymentTransDo map = modelMapper.map(paymentTrans, PaymentTransDo.class);
            map.setExtend(JSON.parseObject(paymentTrans.getExtend(), PaymentTransInfo.Extend.class));
        return map;
        }).collect(Collectors.toList());

        PaymentTransRepositoryImpl.batchInsert(collect);
    }

    /**
     * 测试批量更新 testGetUidCardNoChannelStatus
     *
     * @param uid               用户id
     * @param cardNo            cardNo 卡号
     * @param thirdPartyChannel thirdPartyChannel 三方渠道
     * @param statusEnum        status 状态
     * @return PaymentTransInfo 交易信息
     */
    @PostMapping("/testGetUidCardNoChannelStatus")
    public PaymentTransInfo  getUidCardNoChannelStatus(String uid, String cardNo, ThirdPartyChannel thirdPartyChannel, TransResultStatus statusEnum){
        PaymentTransInfo uidCardNoChannelStatus = signContractRepositoryImpl.getUidCardNoChannelStatus(uid, cardNo, thirdPartyChannel, statusEnum);
        signContractService.compareContractInfo(uidCardNoChannelStatus, uid, cardNo, thirdPartyChannel, statusEnum);
        return uidCardNoChannelStatus;
    }

    /**
     * 测试批量更新 testGetUidCardNoChannelStatus
     *
     * @param params               入参

     * @return List<PaymentTrans> 交易信息
     */
    @PostMapping("/testListUidCardNoStatus")
    public List<PaymentTrans> listUidCardNoStatus(String params) {
        JSONObject jsonObject = JSONObject.parseObject(params);
        String uid = jsonObject.getString("uid");
        List<String> cardNoList = jsonObject.getJSONArray("cardNoList").toJavaList(String.class);
        TransResultStatus statusEnum = TransResultStatus.valueOf(jsonObject.getString("statusEnum"));
        List<PaymentTrans> paymentTransList = signContractRepositoryImpl.listUidCardNoStatus(uid, cardNoList, statusEnum);
        signContractService.compareContractInfo(paymentTransList, uid, cardNoList, statusEnum);
        return paymentTransList;
    }

    /**
     * 测试批量更新 testGetUidCardNoChannelStatus
     *
     * @param querySignContractInfoInput  查询参数
     * @return List<PaymentTransInfo>  交易信息
     */
    @PostMapping("/testListDescLimit")
    public List<PaymentTransInfo>  listUidCardNoStatus(@RequestBody QuerySignContractInfoInput querySignContractInfoInput){
        List<PaymentTransInfo> paymentTransList = signContractRepositoryImpl.listDescLimit(querySignContractInfoInput);
        signContractService.compareContractInfo(paymentTransList, querySignContractInfoInput);
        return paymentTransList;
    }


    /**
     * 测试oss数据同步任务
     * @param data 参数
     */
    @GetMapping("/testOssDataSyncJob")
    public void testOssDataSyncJob(String data){
        ShardingContext shardingContext = ShardingContext.builder()
                .shardingId("testOssDataSyncJob")
                .shardingItem(0)
                .shardingTotal(1).build();
        ossDataSyncJob.execute(shardingContext,data);
    }

    /**
     * 测试用户支付任务
     * @param form 测试参数
     * @return String 决策结果
     */
    @GetMapping("/testBiz")
    public String testBiz(@RequestBody ThirdPayParamsForm form){
        return appPayService.getThirdAppPayFromBizSys(form);
    }

    /**
     * 测试cbs同步job
     * @param cbsSyncJobParams 测试参数
     */
    @PostMapping("/cbsSyncJob")
    public void  cbsSyncJob(@RequestBody CbsSyncJobParams cbsSyncJobParams){
      cbsSyncService.executeSync(cbsSyncJobParams);
    }
}