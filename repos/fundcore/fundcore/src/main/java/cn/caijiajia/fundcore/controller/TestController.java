package cn.caijiajia.fundcore.controller;


import cn.caijiajia.bankgateway.common.bo.NeedFaceDetectReq;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bankgateway.common.resp.NeedFaceDetectResp;
import cn.caijiajia.bankgateway.common.resp.RepayResp;
import cn.caijiajia.bizflow.common.api.BizFlowTask;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.filegw.common.req.FileGwNotifyReq;
import cn.caijiajia.fundcore.bo.common.CustomerInfoUpdateBo;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.filetransform.FileReTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.obtaindata.ObtainParamBo;
import cn.caijiajia.fundcore.context.SpringApplicationContextManager;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.feign.customercenter.FundCoreCustomerCardService;
import cn.caijiajia.fundcore.feign.customercenter.bo.CustomerCardInfoBo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.infrustracture.mq.consumer.customerinfo.CustomerInfoUpdateConsumer;
import cn.caijiajia.fundcore.infrustracture.mq.consumer.idcard.CommonIdCardPhotoChangeConsumer;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.job.bybank.qinnobank.ContractSyncJob;
import cn.caijiajia.fundcore.job.cert.CertTransferJob;
import cn.caijiajia.fundcore.job.cert.HistoryCertTransferJob;
import cn.caijiajia.fundcore.job.certificate.FundCertificateJob;
import cn.caijiajia.fundcore.job.certificate.FundCertificateResultFileTransferJob;
import cn.caijiajia.fundcore.job.certificate.FundCertificateResultProcessJob;
import cn.caijiajia.fundcore.job.file.hamibank.HamiBankPostLoanUploadJob;
import cn.caijiajia.fundcore.job.fix.StageOrderSetFailedJob;
import cn.caijiajia.fundcore.job.ipGps.ProvinceDataLoadJob;
import cn.caijiajia.fundcore.job.stopOrder.StopOrderEmailSendJob;
import cn.caijiajia.fundcore.job.withhold.dybank.DybankWithHoldJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.BobankFileGWCallBackService;
import cn.caijiajia.fundcore.service.applyprop.IpGpsService;
import cn.caijiajia.fundcore.service.fundcore.FundCoreService;
import cn.caijiajia.fundcore.service.fundcore.batch.xishang.XishangOfflineRepayFixJob;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileTransferService;
import cn.caijiajia.fundcore.service.fundcore.lend.pre.IPreLendService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.standard.FundStandardObtainDataService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.CommonOrderQueryService;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepayService;
import cn.caijiajia.fundcore.service.gateway.fundgw.callback.FundGatewayCallback;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.service.pipeline.certapply.jointloan.JointLoanCertGenerateApplyProcess;
import cn.caijiajia.fundcore.service.pipeline.certapply.jointloan.JointLoanCertGenerateQueryProcess;
import cn.caijiajia.fundcore.service.pipeline.v2.file.FileAnalysisProcess;
import cn.caijiajia.fundcore.support.BfTaskThreadFactory;
import cn.caijiajia.fundcore.support.BizFlowEnhanceClient;
import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;
import cn.caijiajia.fundgwcommon.bo.MessageRequestHead;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.text.ParseException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Author wangjingyuan
 * @Date 2019-12-20 09:58
 * @Version 1.0
 **/
@Slf4j
@RestController
public class TestController {

    @Autowired
    private IPreLendService preLendService;
    @Autowired
    private BizFlowEnhanceClient bizFlowClient;
    @Autowired
    private BobankFileGWCallBackService bobankFileGWCallBackService;
    @Autowired
    private FileTransferService fileTransferService;
    @Autowired
    private IRepayService repayService;
    @Autowired
    private FundCoreService fundCoreService;
    @Autowired
    private CustomerInfoUpdateConsumer customerInfoUpdateConsumer;

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Autowired
    private StopOrderEmailSendJob stopOrderEmailSendJob;

    @Autowired
    private HamiBankPostLoanUploadJob hamiBankPostLoanUploadJob;

    @Resource
    @Qualifier(value = "historyCertTransferJob")
    private HistoryCertTransferJob historyCertTransferJob;

    @Resource
    @Qualifier(value = "certTransferJob")
    private CertTransferJob certTransferJob;

    @Resource
    private XishangOfflineRepayFixJob xishangOfflineRepayFixJob;

    @Resource
    private StageOrderSetFailedJob stageOrderSetFailedJob;

    @Autowired
    private DybankWithHoldJob dybankWithHoldJob;

    @Resource
    private FundCertificateJob fundCertificateJob;

    @Resource
    private FundCertificateResultProcessJob fundCertificateResultProcessJob;

    @Resource
    private FundCertificateResultFileTransferJob fundCertificateResultFileTransferJob;

    @Autowired
    private BfTaskThreadFactory bfTaskThreadFactory;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private ContractSyncJob contractSyncJob;

    /**
     * 协议号同步 Job 测试入口。
     * 示例：/testContractSyncJob?param=QINNOBANK,mode=retry
     */
    @GetMapping("/testContractSyncJob")
    public void testContractSyncJob(@RequestParam("param") String param) {
        contractSyncJob.executeInternal(param);
    }

    @GetMapping("/testHisCertJob")
    public void testHitCompensationCertJob(String param) {
        historyCertTransferJob.execute(param);
    }

    @GetMapping("/testCertJob")
    public void testCompensationCertJob(String param) {
        certTransferJob.execute(param);
    }

    /**
     * 测试放款
     *
     * @param lendForm
     */
    @PostMapping("/testLend")
    public Map<String, Object> testLend(@RequestBody LendForm lendForm) {
        DbKeyThreadlocalStore.setBankThreadLocal(lendForm.getBank());
        return preLendService.lend(lendForm);
    }

    @PostMapping("/testRepay")
    public RepayResp testRepay(@RequestBody RepayReq repayReq) {
        DbKeyThreadlocalStore.setBankThreadLocal(repayReq.getBank());
        return repayService.repay(repayReq);
    }

    @GetMapping("/retryBizFlow/{bank}")
    public void retryBizFlow(@PathVariable String bank, @RequestParam("bizKey") String bizKey, @RequestParam("bizSerial") String bizSerial) {
        DbKeyThreadlocalStore.setBankThreadLocal(bank);
        bfTaskThreadFactory.restoreTask(bizSerial, bizKey, bank);
    }

    @PostMapping("/testBobankGw")
    public void bobankGw(@RequestBody FileGwNotifyReq fileGwNotifyReq) {
        bobankFileGWCallBackService.service(fileGwNotifyReq);
    }

    @PostMapping("/testFileReTrans")
    public void testFileReTrans(@RequestBody FileReTransBo fileReTransBo) {
        DbKeyThreadlocalStore.setBankThreadLocal("FUQICBHB");
        fileTransferService.reTransResultBo(fileReTransBo);
    }

    @PostMapping(value = "/testNeedFaceDetect")
    public NeedFaceDetectResp testNeedFaceDetect(@RequestBody NeedFaceDetectReq needFaceDetectReq) {
        DbKeyThreadlocalStore.setBankThreadLocal("QHJT");
        return fundCoreService.needFaceDetect(needFaceDetectReq);
    }

    @Resource
    private CommonIdCardPhotoChangeConsumer commonIdCardPhotoChangeConsumer;

    @PostMapping("/testIdCardChange")
    public String testIdCardChange(@RequestBody Object message) {
        try {
            commonIdCardPhotoChangeConsumer.receiveIdCardPhotoChangeMsg(message);
        } catch (Exception ex) {
            log.warn("testIdCardChange发生异常", ex);
            return String.format("testIdCardChange发生异常,%s", Arrays.toString(ex.getStackTrace()));
        }
        return "SUCCESS";
    }

    @PostMapping("/testCustomerInfoUpdate")
    public String testCustomerInfoUpdate(@RequestBody CustomerInfoUpdateBo bo) {
        customerInfoUpdateConsumer.receiveCustomerInfoUpdateMsg(bo);
        return "SUCCESS";
    }

    @GetMapping("/testLoanLocation")
    public Object testLoanLocation(@RequestParam("uid") String uid) {
        return obtainUserInfoService.getLendLocation(uid);
    }

    @PostMapping("/jobtestemail")
    public void jobtest(@RequestBody String bank) {
        stopOrderEmailSendJob.execute("", bank);
    }

    @GetMapping("/testJob")
    public void testJob(@RequestParam("externalData") String externalData) {
        hamiBankPostLoanUploadJob.executeInternal(externalData);
    }

    /**
     * 测试XishangOfflineRepay分润
     * @author ducx
     * @date 2023-03-30
     * @param date
     * @throws ParseException
     */
    @GetMapping(value = "/testXishangOfflineRepayPushServiceBegin/{date}")
    public void testXishangOfflineRepayPushServiceBegin(@PathVariable(value = "date") String date) throws ParseException {
//        xishangOfflineRepayPushService.begin(DateUtils.parseDate(date), ReconciliationConstant.TYPE_REBATE);
    }

    /**
     * 测试锡商线下结清补账任务,支持同时提交多行
     * @author ducx
     * @date 2023-04-06
     * @param body
     */
    @PostMapping(value = "/testXishangOfflineRepayFixJob/9999")
    public void testXishangOfflineRepayFixJob(@RequestBody String body) {
        xishangOfflineRepayFixJob.executeInternal(body);
    }

    @GetMapping(value = "/testJob1")
    public void testJob1(@RequestParam("externalData") String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.DYBANK.name());
        dybankWithHoldJob.executeInternal(externalData);
    }

    /**
     * 放款结清证明请求job
     * @param body
     */
    @PostMapping(value = "/testQinoBankCertificateFundJob")
    public void testQinoBankCertificateFundJob(@RequestBody String body) {
        fundCertificateJob.execute(body);
    }

    /**
     * 放款结清证明结果job
     * @param body
     */
    @PostMapping(value = "/testFundCertificateResultProcessJob")
    public void testFundCertificateResultProcessJob(@RequestBody String body) {
        fundCertificateResultProcessJob.execute(body);
    }

    /**
     * 放款凭证转存job测试
     * @param body
     * @return
     */
    @PostMapping(value = "/testFundCertificateResultFileTransferJob")
    public String testFundCertificateResultFileTransferJob(@RequestBody String body) {
        fundCertificateResultFileTransferJob.execute(body);
        return "ok";
    }

    @Autowired
    private CreditInfoService creditInfoService;

    /**
     * 放款凭证转存job测试
     * @param body
     * @return
     */
    @PostMapping(value = "/testQueryCreditInfo")
    public CreditInfo testQueryCreditInfo(@RequestBody Map<String, String> body) {
        DbKeyThreadlocalStore.setBankThreadLocal(body.get("bank"));
        LendForm lendForm = new LendForm();
        lendForm.setUid(body.get("uid"));
        LendTransBo lendTransBo = LendTransBo.builder()
                .bank(body.get("bank"))
                .assetId(body.get("assetId"))
                .lendForm(lendForm)
                .build();
        return creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
    }

    /**
     * 通用job任务测试接口
     * @author bazhandao
     * @date 2023-07-07
     * @param map
     */
    @PostMapping(value = "/test-job")
    public Object testJob(@RequestBody Map<String, String> map) throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        String jobId = map.get("jobId");
        String externalData = map.get("externalData");
        JobExecutor executor = SpringApplicationContextManager.getApplicationContext().getBean(jobId, JobExecutor.class);
        if (executor instanceof FundcoreJobExecutor) {
            // 设置银行DB key
            Method method = FundcoreJobExecutor.class.getDeclaredMethod("analysisDbKey", String.class);
            method.setAccessible(true);
            method.invoke(executor, externalData);
            // 执行任务
            method = FundcoreJobExecutor.class.getDeclaredMethod("executeInternal", String.class);
            method.setAccessible(true);
            method.invoke(executor, externalData);
            return "ok";
        } else {
            return executor.execute(externalData);
        }
    }

    @Autowired
    private FileAnalysisProcess fileAnalysisProcess;

    @PostMapping(value = "/test-file")
    public void testJob(@RequestBody FileTransferBo fileGenBo) {
        ProcessContext<FileTransferBo> context = new ProcessContext<FileTransferBo>() {
            @Override
            public boolean isLastTimeExecute() {
                return false;
            }

            @Override
            public boolean isFirstTimeExecute() {
                return false;
            }

            @Override
            public String getBizKey() {
                return null;
            }

            @Override
            public String getBizSerial() {
                return null;
            }

            @Override
            public FileTransferBo getRequestParam() {
                return null;
            }

            @Override
            public ProcessInfo<FileTransferBo> getProcessInfo() {
                return null;
            }

            @Override
            public BizFlowTask getBizFlowTask() {
                return null;
            }

            @Override
            public void addFact(String s, Object o) {

            }

            @Override
            public void addFacts(Map<String, Object> map) {

            }

            @Override
            public Map<String, Object> getFacts() {
                return null;
            }
        };
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.XZTRUST.name());
        fileAnalysisProcess.doProcess(context, fileGenBo);
    }


    @GetMapping(value = "/testCustomercenterInfo")
    public UserApplyInfoResp testCustomercenterInfo(@RequestParam String uid, @RequestParam String bank) {
        DbKeyThreadlocalStore.setBankThreadLocal(bank);
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(uid);
        return userInfo;
    }

    @Autowired
    private ObtainDataFlowService obtainDataFlowService;

    @GetMapping(value = "/testCustomercenterMagicApi")
    public JSONObject testCustomercenterMagicApi(@RequestParam String uid, @RequestParam String bank, @RequestParam ObtainTypeEnum obtainTypeEnum) {
        DbKeyThreadlocalStore.setBankThreadLocal(bank);
        Map<String, Object> initParams = new HashMap<>();
        initParams.put("uid", uid);
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(uid);

        return obtainDataFlowService.obtainData(bank, obtainTypeEnum, initParams);

    }

    @Autowired
    private FundCoreCustomerCardService fundCoreCustomerCardService;

    @GetMapping(value = "/testCardNo")
    public CardBo testCardNo(@RequestParam String uid, @RequestParam String cardNo) {
        CustomerCardInfoBo cardByCardNo = fundCoreCustomerCardService.getCardByCardNo(uid, cardNo);
        return JSONObject.parseObject(JSONObject.toJSONString(cardByCardNo), CardBo.class);
    }

    @Autowired
    private FundGatewayCallback fundGatewayCallback;

    @PostMapping("/testFundGwCallBackReceive")
    public void testFundGwCallBackReceive(@RequestBody GateWayMessageRequest req) {
        MessageRequestHead head = req.getHead();
        String jsonString = JSONObject.toJSONString(head);
        Map<String, Object> map = JSONObject.parseObject(jsonString);
        Map<String, String> headMap = new HashMap<>();
        map.forEach((k, v) -> headMap.put(k, v.toString()));
        fundGatewayCallback.receive(req, headMap);
    }

    @Autowired
    private JointLoanService jointLoanService;

    @GetMapping("/testJointLoanContract")
    public void testFundGwCallBackReceive(@RequestParam String bank, @RequestParam String orderNo,
                                          @RequestParam BizSupportEnum bizSupport) {
        DbKeyThreadlocalStore.setBankThreadLocal(bank);
        StageOrder order = stageOrderService.getStageOrderWithBLOBByStageOrderNo(orderNo);
        jointLoanService.executeContractNotify(order, bizSupport, null, null);
    }

    @Autowired
    private JointLoanCertGenerateApplyProcess fundStandJointLoanCertGenerateApplyProcess;

    @Autowired
    private JointLoanCertGenerateQueryProcess fundStandJointLoanCertGenerateQueryProcess;

    @PostMapping("/testJointBankCert/{type}")
    public void testJointBankCert(@PathVariable String type, @RequestBody LendTransBo lendTransBo) {
        DbKeyThreadlocalStore.setBankThreadLocal(lendTransBo.getBank());
    }

    @Autowired
    private CommonOrderQueryService commonOrderQueryService;

    @GetMapping("/testSyncStagePlan")
    public void testSyncStagePlan(@RequestParam String stageOrderNo, @RequestParam String bank) {
        DbKeyThreadlocalStore.setBankThreadLocal(bank);
        StageOrder order = stageOrderService.getStageOrderWithBLOBByStageOrderNo(stageOrderNo);
        commonOrderQueryService.syncLoanStage(order, false);
    }


    @Autowired
    private FundStandardObtainDataService fundStandardObtainDataService;

    @PostMapping("/testObtainDataService")
    public Object testFeignInvoker(@RequestBody JSONObject jsonObject) {
        JSONObject json = jsonObject.getJSONObject("config");
        String uid = jsonObject.getString("uid");
        String bank = jsonObject.getString("bank");
        String assetId = jsonObject.getString("assetId");
        Integer amount = jsonObject.getInteger("amount");
        String cardNo = jsonObject.getString("cardNo");
        return fundStandardObtainDataService.standardObtainData(json, ObtainParamBo.builder()
                .uid(uid)
                .cardNo(cardNo)
                .bank(bank)
                .assetId(assetId)
                .lendAmount(amount)
                .build());
    }

    @PostMapping("/testObtainDataServiceByOldKey")
    public Object testObtainDataServiceByOldKey(@RequestBody JSONObject jsonObject) {
        JSONObject json = jsonObject.getJSONObject("config");
        List<String> oldKeyList = jsonObject.getJSONArray("oldKeyList").toJavaList(String.class);
        String uid = jsonObject.getString("uid");
        String bank = jsonObject.getString("bank");
        String assetId = jsonObject.getString("assetId");
        Integer amount = jsonObject.getInteger("amount");
        String cardNo = jsonObject.getString("cardNo");
        return fundStandardObtainDataService.standardObtainDataByOldKeyList(oldKeyList, ObtainParamBo.builder()
                .uid(uid)
                .cardNo(cardNo)
                .bank(bank)
                .assetId(assetId)
                .lendAmount(amount)
                .build());
    }

    @Autowired
    private ProvinceDataLoadJob provinceDataLoadJob;

    @GetMapping("/testProvinceDataLoadJob")
    public void testProvinceDataLoadJob(@RequestParam("externalData") String externalData) {
        provinceDataLoadJob.executeInternal(externalData);
    }

    @Autowired
    private IpGpsService ipGpsService;

    @PostMapping("/testResetIpOrGps")
    public Map<String, String> testResetIpOrGps(@RequestBody LendTransBo lendTransBo) {
        return ipGpsService.resetIpOrGps(lendTransBo);
    }

    @PostMapping("/resetIpOrGpsFromFacts")
    public void resetIpOrGpsFromFacts(@RequestBody LendTransBo lendTransBo) {
        Map<String, String> randomPropMap = ipGpsService.resetIpOrGps(lendTransBo);
        Map<String, Object> facts = new HashMap<>();
        //放款申请的时候需要用到
        if (randomPropMap != null && !randomPropMap.isEmpty()) {
            facts.putIfAbsent("randomIpGpsMap", randomPropMap);
        }
        ipGpsService.resetIpOrGpsFromFacts(lendTransBo, facts);
    }
}

