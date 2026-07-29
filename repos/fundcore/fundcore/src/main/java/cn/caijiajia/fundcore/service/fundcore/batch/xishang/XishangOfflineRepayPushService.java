package cn.caijiajia.fundcore.service.fundcore.batch.xishang;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.IReconciliationService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.CommonReconService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.service.recon.file.parser.repay.impl.XishangRebateAnalysisService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundrecon.bo.RepayReconInfo;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static java.util.stream.Collectors.toList;

/**
 * 分润业务流推送
 *
 * @author machi
 */
@Slf4j
@Service
public class XishangOfflineRepayPushService extends CommonReconService implements IReconciliationService {

    private static final Integer THREAD_NUM = 5;

    @Autowired
    private TaskExecutor taskExecutor;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private XishangRebateAnalysisService xishangRebateAnalysisService;
    @Autowired
    private Configs configs;
    @Autowired
    private ObtainUserInfoService ObtainUserInfoService;
    @Autowired
    private ObtainCardService cardService;

    @Autowired
    private S3Service s3Service;


    private static final String bsKey = "fundcore_xishang_offline_repay";

    @Value("${aws.s3.bucketName.filegw}")
    private String bucketName;

    @Override
    public void begin(Date orderDate, String type) {
        //1.获取文件
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String dateStr = sdf.format(orderDate);
        String fileStr = findReconFile(dateStr, type);
        if (fileStr != null) {
            //2.解析文件
            List<JSONObject> list = xishangRebateAnalysisService.parseFile(fileStr, type);
            //3.推送分润数据
            pushRebateData(list, orderDate);
        } else {
            log.warn("锡商分润文件获取失败,文件不存在!");
            throw new CjjClientException(ErrorResponse.FILE_GET_ERR_CODE, ErrorResponse.FILE_GET_ERR_MSG);
        }
    }

    /**
     * 2023.03.30 ducx 修改读取文件方式,支持从目录下一次性读取指定日期的所有文件,合并内容后返回
     * @date 2023-03-30
     * @param dateStr
     * @param type
     * @return
     */
    @Override
    public String findReconFile(String dateStr, String type) {
        try {
            // 约定下载路径为：accountsettlement/interestMargin/20220113/XISHANG20220113.txt
            // 1.拼接目录
            String path = "accountsettlement/interestMargin/" + dateStr;
            // 2.读取目录下所有文件,并过滤掉非XISHANG开头的文件
            List<String> fileList = listS3Files(bucketName, path);
            if (fileList.isEmpty()) {
                throw new RuntimeException("对账文件获取失败,文件不存在,bucketName=" + bucketName + ",path={}" + path);
            }
            StringBuilder stringBuffer = new StringBuilder("");
            for (String fileName : fileList) {
                String content = downFilefromS3(bucketName, fileName);
                stringBuffer.append(content).append(System.lineSeparator());
            }
            String fileContent = stringBuffer.toString();
//            log.info("{}下载对账文件内容：{}", path, fileContent);
            return fileContent;
        } catch (Exception e) {
            log.warn("对账文件获取失败", e);
            throw new CjjServerException(e);
        }
    }

    /**
     * 根据桶名,路径获取,该路径下所有文件
     * @author bazhandao
     * @date 2023-03-30
     * @param bucketName
     * @param path
     * @return
     */
    private List<String> listS3Files(String bucketName, String path) {
        ObjectListing listing = s3Service.listObjects(bucketName, path);
        if (listing.getObjectSummaries().isEmpty()) {
            return new ArrayList<>();
        }
        return listing.getObjectSummaries().stream().map(OSSObjectSummary::getKey).collect(Collectors.toList());
    }



    protected void pushRebateData(List<JSONObject> list, Date orderDate) {
        ConcurrentLinkedQueue<JSONObject> queue = new ConcurrentLinkedQueue<>();
        queue.addAll(list);

        CountDownLatch countDownLatch = new CountDownLatch(THREAD_NUM);

        // 在每个线程中添加线程变量，以确保查找正确的数据源
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        for (int i = 0; i < THREAD_NUM; i++) {
            taskExecutor.execute(new RepayPushThread(queue, orderDate, countDownLatch, bank));
        }
        awaitLatchCountToZero(countDownLatch);
    }

    private static void awaitLatchCountToZero(CountDownLatch countDownLatch) {
        try {
            countDownLatch.await(10, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CjjServerException(10000, "线程中断", e);
        }
    }

    private class RepayPushThread implements Runnable {
        private ConcurrentLinkedQueue<JSONObject> queue;
        private Date orderDate;
        private CountDownLatch countDownLatch;
        private String bank;

        RepayPushThread(ConcurrentLinkedQueue<JSONObject> queue, Date orderDate, CountDownLatch countDownLatch, String bank) {
            this.queue = queue;
            this.orderDate = orderDate;
            this.countDownLatch = countDownLatch;
            this.bank = bank;
        }

        @Override
        public void run() {
            JSONObject object = null;
            try {
                DbKeyThreadlocalStore.setBankThreadLocal(bank);
                while ((object = queue.poll()) != null) {
                    RepayReconInfo repayReconInfo = JSONObject.parseObject(JSON.toJSONString(object), RepayReconInfo.class);
                    StageOrder order = stageOrderService.getStageOrderByStageOrderNo(repayReconInfo.getStageOrder());
                    if (Objects.isNull(order)) {
                        log.warn("锡商还款业务流订单号{}不存在", repayReconInfo.getStageOrder());
                        continue;
                    }

                    //订单是否提前结清，如果是提前结清，但不是最后一期，过滤
                    boolean isSettle = Objects.equals(repayReconInfo.getReconType(), "0") ? Boolean.FALSE : Boolean.TRUE;
                    if (isSettle){
                        Integer stageNo = Integer.valueOf(repayReconInfo.getStage());
                        if (!order.getTotalStage().equals(stageNo)){
                            continue;
                        }
                    }
                    //校验是否应推送资方
                    if (repayCheck(order, repayReconInfo)) {
                        continue;
                    }

                    Integer minStage;
                    Integer maxStage;
                    String bizSerial = UUID.randomUUID().toString();
                    //组装请求参数
                    List<RepayReq.StagePlanBo> stagePlanBos = new ArrayList<>();
                    if (isSettle) {
                        StagePlanExample example = new StagePlanExample();
                        example.createCriteria().andStageOrderNoEqualTo(order.getStageOrderNo())
                                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name())
                                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name());
                        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(example);
                        //升序排列，取最小分期数
                        stagePlans.sort(Comparator.comparing(StagePlan::getStageNo));
                        minStage = stagePlans.get(0).getStageNo();
                        maxStage = order.getTotalStage();
                        IntStream.range(stagePlans.get(0).getStageNo(), order.getTotalStage() + 1)
                                .forEach(i -> {
                                    RepayReq.StagePlanBo stagePlanBo = RepayReq.StagePlanBo.builder()
                                            .stageOrderNo(order.getStageOrderNo())
                                            .totalStage(order.getTotalStage())
                                            .stage(i).build();
                                    stagePlanBos.add(stagePlanBo);
                                });
                    } else {
                        minStage = Integer.valueOf(repayReconInfo.getStage());
                        maxStage = Integer.valueOf(repayReconInfo.getStage());
                        RepayReq.StagePlanBo stagePlanBo = RepayReq.StagePlanBo.builder()
                                .stageOrderNo(order.getStageOrderNo())
                                .totalStage(order.getTotalStage())
                                .stage(Integer.parseInt(repayReconInfo.getStage())).build();
                        stagePlanBos.add(stagePlanBo);
                    }

                    //获取卡号
//                    UserApplyInfoResp userInfo = ObtainUserInfoService.getUserInfo(order.getUid());
                    String cardNo = order.getLendCardNo();
//                    if (StringUtils.isBlank(cardNo)){
//                        CardVo cardVo = cardService.getCardInfoByUid(order.getUid());
//                        cardNo = cardVo.getCardNo();
//                    }

                    //记录translog
                    insertTransLog(order, repayReconInfo, bizSerial, cardNo, minStage, maxStage);

                    RepayReq repayReq = RepayReq.builder()
                            .repayTotal(repayReconInfo.getTotalAmount().intValue()) //还款总金额
                            .cardNo(cardNo)
                            .stagePlans(stagePlanBos)
                            .uid(order.getUid())
                            .bizSerial(bizSerial)
                            .build();
                    RepayTransBo bo = RepayTransBo.builder().bizSupport(BizSupportEnum.REPAY)
                            .bizSerial(bizSerial)
                            .loanNo(order.getLoanReceiptNo())
                            .assetId(order.getAssetId())
                            .settle(isSettle)
                            .uid(order.getUid())
                            .repayReq(repayReq)
                            .online(false)
                            .bank(bank)
                            .stageNoList(Lists.newArrayList(IntStream.range(minStage, maxStage+1).boxed().collect(toList())))
                            .orderNo(order.getStageOrderNo())
                            .onLineRepay(false)
                            .dataJson(new JSONObject()).build();

                    log.info("创建还款业务流成功：{}", JSONObject.toJSONString(bo));
                    bizFlowFactory.createBizFlow(bsKey, bizSerial, new HashMap<>(), bo);
                }
            } catch (Exception e) {
                log.warn("锡商还款业务流创建失败，请求数据{}", JSONObject.toJSONString(object));
            } finally {
                DbKeyThreadlocalStore.clearBankThreadLocal();
                countDownLatch.countDown();
            }
        }

        private void insertTransLog(StageOrder order, RepayReconInfo reconInfo, String bizSerial,
                                    String cardNo, int minStage, int maxStage) {
            TransLog transLog = new TransLog();
            transLog.setTransSerial(bizSerial); //还款第三方扣款流水号
            transLog.setBizSerial(bizSerial); //业务流水号
            transLog.setUid(order.getUid());
            transLog.setBatchNo(bizSerial);
//            transLog.setAmount(reconInfo.getTotalAmount().intValue());
            transLog.setBeginStage(minStage);
            transLog.setEndStage(maxStage);
            transLog.setStageOrderNo(order.getStageOrderNo());
            transLog.setTransType(ReconciliationConstant.TYPE_REBATE);
            transLog.setMerchDate(new Date());
//            transLog.setDeductChannel(transLogs.get(0).getDeductChannel());
            transLog.setSubTransType(order.getFund() + "_" + ReconciliationConstant.TYPE_REBATE);
            transLog.setResult(TransResultStatus.UNKNOWN.toString());
            transLog.setBank(order.getFund());
            transLog.setCardNo(cardNo);
            transLog.setAssetId(order.getAssetId());
            transLogService.insertSelective(transLog);
        }

        private boolean repayCheck(StageOrder order, RepayReconInfo repayReconInfo) {
            //资方状态pay_off，不用推送
            StagePlanExample stagePlanExample = new StagePlanExample();
            stagePlanExample.createCriteria().andStageOrderNoEqualTo(order.getStageOrderNo())
                    .andStageNoEqualTo(Integer.valueOf(repayReconInfo.getStage()));
            List<StagePlan> stagePlans = stagePlanService.selectByExample(stagePlanExample);
            if (CollectionUtils.isEmpty(stagePlans) || StagePlanStatusEnum.PAY_OFF.name().equals(stagePlans.get(0).getFundStatus())){
                log.warn("订单号{}，期次号:{}，已结清，无需推送业务流", order.getStageOrderNo(), repayReconInfo.getStage());
                return true;
            }
            //代偿的数据不推送
            StagePlanExample planExample = new StagePlanExample();
            planExample.createCriteria().andStageOrderNoEqualTo(repayReconInfo.getStageOrder())
                    .andStageNoEqualTo(Integer.valueOf(repayReconInfo.getStage()));
            List<StagePlan> plans = stagePlanMapper.selectByExample(planExample);
            if (DateUtils.addDay(plans.get(0).getRepayDate(), configs.getFundcoreRepayGracePeriod().get(order.getFund()))
                    .before(DateTime.now().withTimeAtStartOfDay().toDate())) {
                log.warn("订单号{}，期次号:{}，已代偿，无需推送业务流", order.getStageOrderNo(), repayReconInfo.getStage());
                return true;
            }
            return false;
        }
    }

    @Override
    public boolean isHbDropped(Map<String, Object> map, ReconCounts reconCounts) {
        return false;
    }

    @Override
    public boolean compare(Map<String, Object> map, ReconCounts reconCounts) {
        return false;
    }

    @Override
    public void updateReconStatus(Map<String, Object> map) {

    }

    @Override
    public void bankDropped(ReconCounts reconCounts, Date orderDate) {

    }
}
