package cn.caijiajia.fundcore.job.esign.qinnobank;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.fundcore.bo.settlecert.SettleCertGwTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.ApplyTypeEnum;
import cn.caijiajia.fundcore.job.certificate.service.YillionCertificateHelperService;
import cn.caijiajia.fundcore.job.esign.qinnobank.qinnoService.QinoBankCertDto;
import cn.caijiajia.fundcore.job.lpr.aibank.AIBankExcelPropertyIndexMode;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.certdeal.CertDealBaseService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.EasyExcelUtil;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;


/**
 * @ClassName QinoBankCertificateFundJob
 * @Description 代偿结清放款凭证获取
 * @Author wangweiye
 * @Date 2023/5/5 14:08
 * @Version 1.0
 **/
@Slf4j
@JobInfo(jobName = "qinoBankCertificateFundJob")
public class QinoBankCertificateFundJob extends JobExecutor {

    private final String FIX_GENERATE_CONTRACT = "fundcore_settle_cert_qinno";
    private final String QINNO_LOGO_LENDING = "LOAN";
    private final String QINNO_LOGO_COMPEN = "COMPENSATION";
    private final String QINNO_LOGO_SETTLE = "SETTLE";
    public static final String OSS = "OSS";
    private final String DAY = "day";
    private final String DATE = "dateInterval";
    private static final List<String> bankSftpCollection = Lists.newArrayList(BankEnum.YILLION.name(), BankEnum.YLYXBANK.name());

    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private CertDealBaseService certDealBaseService;

    @Autowired
    private S3Service s3Service;

    @Autowired
    private Configs configs;

    //    @Resource
    private YillionCertificateHelperService yillionCertificateHelperService;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    private static final String FILTER_PROOF_ORDER = "filterProofOrder";


    /**
     * 传入参数 并判断参数场景 拉起获取凭证业务流
     * bank  银行bank必传   onSettle true拉取结清证明   onLending true 拉取放款证明   onSubstitute  true 拉取代偿证明
     * 区间：bank dateFlag： dateInterval 并stareDate endDate 格式： yyyyMMdd
     * oss： bank ossFlag：OSS ossPath
     * 昨天：bank
     *
     * @param externalData
     * @return
     */
    @Override
    public JobResult execute(String externalData) {
        try {
            QinoBankCertDto qinoBankCertDto = JSONObject.toJavaObject(JSONObject.parseObject(externalData), QinoBankCertDto.class);
            if (qinoBankCertDto.isOnSubstitute() && !BankEnum.FMBANK.name().equals(qinoBankCertDto.getBank()) && !BankEnum.FMXWDBANK.name().equals(qinoBankCertDto.getBank())) {
                qinoBankCertDto.setOnSettle(false);
            }
            log.info("QinoBankCertificateFundJob-externalData={}", JSONObject.toJSON(qinoBankCertDto));
            if (StringUtils.isBlank(qinoBankCertDto.getBank())) {
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
            }
            if (isOss(qinoBankCertDto)) {
                List<String> ossOrderList = readOssFile(qinoBankCertDto.getOssPath());
                if (ossOrderList.isEmpty()) {
                    return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
                }
                createOrderListProcess(OSS, qinoBankCertDto, ossOrderList);
            }
            if (isDate(qinoBankCertDto)) {
                createOrderListProcess(DATE, qinoBankCertDto, null);
            }
            if (yestDay(qinoBankCertDto)) {
                createOrderListProcess(DAY, qinoBankCertDto, null);
            }
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.warn("拉取申请证明失败!", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    /**
     * 根据场景获取订单并拉起流
     *
     * @param scenesType      场景
     * @param qinoBankCertDto 场景参数
     * @param ossOrderList    oss订单列表
     */
    public void createOrderListProcess(String scenesType, QinoBankCertDto qinoBankCertDto, List<String> ossOrderList) {
        String bank = qinoBankCertDto.getBank();
        if (qinoBankCertDto.isOnLending()) {
            List<StageOrder> lendingOderList = getLendingStageOrder(scenesType, qinoBankCertDto, ossOrderList);
            lendingOderList = filterOrderNo(lendingOderList, bank);
            log.info("QinoBankCertificateFundJob-LendingOderList={}", lendingOderList.size());
            if (!lendingOderList.isEmpty()) {
                if (bankSftpCollection.contains(qinoBankCertDto.getBank())) {
                    updateOssFile(lendingOderList, qinoBankCertDto);
                }
                for (StageOrder order : lendingOderList) {
                    if (certDealBaseService.selectCertByOrderNo(order, QINNO_LOGO_LENDING)) {
                        generateContract(order, ApplyTypeEnum.LENDINGPROOF.getApplyType(), qinoBankCertDto.getBank());
                    }
                }

            }
        }
        if (qinoBankCertDto.isOnSubstitute()) {
            List<StageOrder> compenOderList = getRepurchaseOrder(scenesType, qinoBankCertDto, ossOrderList);
            compenOderList = filterOrderNo(compenOderList, bank);
            log.info("QinoBankCertificateFundJob-compenOderList={}", compenOderList.size());
            if (!compenOderList.isEmpty()) {
                if (bankSftpCollection.contains(qinoBankCertDto.getBank())) {
                    updateOssFile(compenOderList, qinoBankCertDto);
                }
                for (StageOrder order : compenOderList) {
                    if (certDealBaseService.selectCertByOrderNo(order, QINNO_LOGO_COMPEN)) {
                        generateContract(order, ApplyTypeEnum.SUBSTITUTIONPROOF.getApplyType(), qinoBankCertDto.getBank());
                    }
                }

            }
        }
        if (qinoBankCertDto.isOnSettle()) {
            List<StageOrder> settleStageOrderList = getSettleStageOrder(scenesType, qinoBankCertDto, ossOrderList);
            settleStageOrderList = filterOrderNo(settleStageOrderList, bank);
//            if (BankEnum.FMBANK.name().equals(qinoBankCertDto.getBank()) || BankEnum.FMXWDBANK.name().equals(qinoBankCertDto.getBank())) {
//                //过滤出uid 判定该用户是否还有未结清的订单
//                settleStageOrderList = settleStageOrderList.stream().filter(v -> {
//                    return stageOrderService.queryStageOrderByUid(v.getUid()).stream().filter(orderVal -> StageOrderStatus.LENDING.name().equals(orderVal.getFundStatus())).collect(Collectors.toList()).size() == 0;
//                }).collect(Collectors.toList());
//            }
            log.info("QinoBankCertificateFundJob-settleStageOrderList={}", settleStageOrderList.size());
            if (!settleStageOrderList.isEmpty()) {
                if (bankSftpCollection.contains(qinoBankCertDto.getBank())) {
                    updateOssFile(settleStageOrderList, qinoBankCertDto);
                }
                for (StageOrder order : settleStageOrderList) {
                    if (certDealBaseService.selectCertByOrderNo(order, QINNO_LOGO_SETTLE)) {
                        generateContract(order, ApplyTypeEnum.SETTLEMENTPROOF.getApplyType(), qinoBankCertDto.getBank());
                    }
                }

            }
        }
    }

    @SuppressWarnings("unchecked")
    private List<StageOrder> filterOrderNo(List<StageOrder> orderList, String bank) {
        if (CollectionUtils.isEmpty(orderList)) {
            return Lists.newArrayList();
        }
        Map<String, Object> filterProofOrderMap = configs.getBankProperties().get(FILTER_PROOF_ORDER);
        if (MapUtils.isEmpty(filterProofOrderMap)) {
            return orderList;
        }
        if (filterProofOrderMap.containsKey(bank)) {
            if (filterProofOrderMap.get(bank) instanceof List) {
                List<String> list = (List<String>) filterProofOrderMap.get(bank);
                return orderList.stream()
                        .filter(order -> !list.contains(order.getAssetId()))
                        .collect(Collectors.toList());
            }
        }
        return orderList;
    }

    /**
     * 获取代偿订单  getRepurchaseOrder
     *
     * @param scenesType      场景类型
     * @param qinoBankCertDto 场景参数
     * @param ossOrderList    oss订单号
     * @return
     */
    private List<StageOrder> getRepurchaseOrder(String scenesType, QinoBankCertDto qinoBankCertDto, List<String> ossOrderList) {
        List<StageOrder> stageOrder;
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.valueOf(qinoBankCertDto.getBank()).name());
        if (scenesType.equals(OSS)) {
            stageOrder = stageOrderService.queryOrdersByOrderOnAndPayOff(ossOrderList);
        } else if (scenesType.equals(DATE)) {
            Date strDate = DateTime.parse(qinoBankCertDto.getStareDate()).toDate();
            Date endDate = DateTime.parse(qinoBankCertDto.getEndDate()).plusDays(1).toDate();
            stageOrder = stageOrderService.queryOrdersByLoanAndPayOffBetween(strDate, endDate, qinoBankCertDto.getBank());
        } else {
            Date strDate = DateUtils.getMinusMillisDate(1);
            Date endDate = DateUtils.getMinusMillisDate(0);
            stageOrder = stageOrderService.queryOrdersByLoanAndPayOffBetween(strDate, endDate, qinoBankCertDto.getBank());
        }
        //增加筛选逻辑，筛选分期最后一期是代偿结清的订单。
        List<StageOrder> StageOrders = stageOrder.stream().filter(order -> stagePlanService.getLastStagePlansIsMarginBystageOrderNo(order.getStageOrderNo(), order.getTotalStage())).collect(Collectors.toList());

        return Optional.ofNullable(StageOrders).orElse(new ArrayList<>());
    }

    /**
     * 代偿
     *
     * @param scenesType
     * @param qinoBankCertDto
     * @param ossOrderList
     * @return
     */
    private List<StageOrder> getCompenStageOrder(String scenesType, QinoBankCertDto qinoBankCertDto, List<String> ossOrderList) {
        List<StagePlan> stagePlans;
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.valueOf(qinoBankCertDto.getBank()).name());
        if (scenesType.equals(OSS)) {
            stagePlans = stagePlanService.getStagePlansIsMarginBystageOrderNos(ossOrderList);
        } else if (scenesType.equals(DATE)) {
            Date strDate = DateTime.parse(qinoBankCertDto.getStareDate()).toDate();
            Date endDate = DateTime.parse(qinoBankCertDto.getEndDate()).plusDays(1).toDate();
            stagePlans = stagePlanService.queryOrdersByStatusisAndMarginAndRepaidTimeBetween(strDate, endDate);
        } else {
            Date strDate = DateUtils.getMinusMillisDate(1);
            Date endDate = DateUtils.getMinusMillisDate(0);
            stagePlans = stagePlanService.queryOrdersByStatusisAndMarginAndRepaidTimeBetween(strDate, endDate);
        }
        //获取计划表订单
        Set<String> orderNos = stagePlans.parallelStream().collect(Collectors.groupingBy(StagePlan::getStageOrderNo, Collectors.collectingAndThen(Collectors.reducing((a, b) -> a.getFundRepaidTime().after(b.getFundRepaidTime()) ? a : b), Optional::get))).keySet();
        List<StageOrder> StageOrders = stageOrderService.queryOrdersNotNull(orderNos.stream().collect(Collectors.toList()));
        return Optional.ofNullable(StageOrders).orElse(new ArrayList<>());
    }


    private List<StagePlan> getLastCompenSationStagePlans(List<StagePlan> stagePlans) {
        return stagePlans.stream()
                .filter(stagePlan -> {
                    String stageOrderNo = stagePlan.getStageOrderNo();
                    StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
                    return Objects.equals(stagePlan.getStageNo(), stageOrder.getTotalStage());
                })
                .collect(Collectors.toList());
    }

    /**
     * 获取结清订单
     *
     * @param scenesType      场景类型
     * @param qinoBankCertDto 场景参数
     * @param ossOrderList    oss列表
     * @return
     */
    private List<StageOrder> getSettleStageOrder(String scenesType, QinoBankCertDto qinoBankCertDto, List<String> ossOrderList) {
        List<StageOrder> stageOrder;
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.valueOf(qinoBankCertDto.getBank()).name());
        if (scenesType.equals(OSS)) {
            stageOrder = stageOrderService.queryOrdersByOrderOnAndPayOff(ossOrderList);
        } else if (scenesType.equals(DATE)) {
            Date strDate = DateTime.parse(qinoBankCertDto.getStareDate()).toDate();
            Date endDate = DateTime.parse(qinoBankCertDto.getEndDate()).plusDays(1).toDate();
            stageOrder = stageOrderService.queryOrdersByLoanAndPayOffBetween(strDate, endDate, qinoBankCertDto.getBank());
        } else {
            Date strDate = DateUtils.getMinusMillisDate(1);
            Date endDate = DateUtils.getMinusMillisDate(0);
            stageOrder = stageOrderService.queryOrdersByLoanAndPayOffBetween(strDate, endDate, qinoBankCertDto.getBank());
        }
        return Optional.ofNullable(stageOrder).orElse(new ArrayList<>());
    }

    /**
     * 获取放款订单
     *
     * @param scenesType      场景类型
     * @param qinoBankCertDto 场景参数
     * @param ossOrderList    OSS列表
     * @return 订单列表
     */
    private List<StageOrder> getLendingStageOrder(String scenesType, QinoBankCertDto qinoBankCertDto, List<String> ossOrderList) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.valueOf(qinoBankCertDto.getBank()).name());
        List<StageOrder> stageOrdersByExample;
        if (scenesType.equals(OSS)) {
            stageOrdersByExample = stageOrderService.listByOrderNo(ossOrderList);
        } else if (scenesType.equals(DATE)) {
            Date strDate = DateTime.parse(qinoBankCertDto.getStareDate()).toDate();
            Date endDate = DateTime.parse(qinoBankCertDto.getEndDate()).toDate();
            stageOrdersByExample = stageOrderService.getOrderByStatusAndBizDateBetween(strDate, endDate, qinoBankCertDto.getBank());
        } else {
            Date strDate = DateUtils.getMinusMillisDate(1);
            Date endDate = DateUtils.getMinusMillisDate(1);
            stageOrdersByExample = stageOrderService.getOrderByStatusAndBizDateBetween(strDate, endDate, qinoBankCertDto.getBank());
        }
        return stageOrdersByExample;
    }

    /**
     * 创建业务流
     *
     * @param order 订单
     * @param type  场景类型
     */
    void generateContract(StageOrder order, String type, String bank) {
        String bizSerial = UuidUtils.getUuid();
        SettleCertGwTransBo transBo = SettleCertGwTransBo.builder()
                .uid(order.getUid())
                .bank(bank)
                .bizSerial(bizSerial)
                .data((JSONObject) JSONObject.toJSON(order))
                .orderNo(order.getStageOrderNo())
                .statusType(type)
                .build();

        log.info("qinoBankCertificateFundJob-transBo=,{}", JSONObject.toJSON(transBo));
        bizFlowFactory.createBizFlow(FIX_GENERATE_CONTRACT, bizSerial, Maps.newHashMap(), transBo);
    }

    /**
     * 校验oss场景参数
     *
     * @param qinoBankCertDto 场景参数
     * @return 校验值
     */
    private boolean isOss(QinoBankCertDto qinoBankCertDto) {
        if (!StringUtils.isBlank(qinoBankCertDto.getOssFlag())) {
            return OSS.equals(qinoBankCertDto.getOssFlag());
        }
        return false;
    }

    /**
     * 校验区间参数
     *
     * @param qinoBankCertDto 场景参数
     * @return 校验值
     */
    private boolean isDate(QinoBankCertDto qinoBankCertDto) {
        String path = "^(?:(?:1[6-9]|[2-9]\\d)\\d{2})-(?:0?[1-9]|1[0-2])-(?:0?[1-9]|[12]\\d|3[01])$";
        if (!StringUtils.isBlank(qinoBankCertDto.getDateFlag())) {
            return Pattern.matches(path, qinoBankCertDto.getStareDate()) && Pattern.matches(path, qinoBankCertDto.getEndDate());
        }
        return false;
    }

    /**
     * 校验获取昨天类型
     *
     * @param qinoBankCertDto
     * @return
     */
    private boolean yestDay(QinoBankCertDto qinoBankCertDto) {
        if (StringUtils.isBlank(qinoBankCertDto.getDateFlag()) && StringUtils.isBlank(qinoBankCertDto.getOssPath())) {
            return true;
        }
        return false;
    }

    /**
     * 读取oss文件列
     *
     * @param filePath 文件路径
     * @return oss订单列表
     */
    private List<String> readOssFile(String filePath) {
        boolean isExist = s3Service.doesObjectExist(bucketName, filePath);
        log.info("读取文件是否存在，文件{}, {},{}", filePath, isExist, bucketName);
        if (isExist) {
            InputStream inputStream = s3Service.downloadFile(bucketName, filePath);
            List<Object> objectList = EasyExcelUtil.readExcelWithModel(inputStream, AIBankExcelPropertyIndexMode.class, ExcelTypeEnum.XLSX);
            List<AIBankExcelPropertyIndexMode> aiBankFileExcelList = (List) objectList;
            return aiBankFileExcelList.stream().map(AIBankExcelPropertyIndexMode::getOuterOrderId).collect(Collectors.toList());
        }
        return new ArrayList<>();
    }


    public void updateOssFile(List<StageOrder> orderList, QinoBankCertDto qinoBankCertDto) {
        StringBuilder ossString = new StringBuilder();
        String filePath;
        if (qinoBankCertDto.isOnLending()) {
            for (StageOrder order : orderList) {
                if (certDealBaseService.selectCertByOrderNo(order, QINNO_LOGO_LENDING)) {
                    // 产品编码PRODUCT_CODE  借据编号CONTRACT_NO
                    ossString.append(yillionCertificateHelperService.buildLoanLine(order)).append("\n");
                }
            }
            filePath = yillionCertificateHelperService.buildLoanFilePath(qinoBankCertDto.getBank());
        } else if (qinoBankCertDto.isOnSettle()) {
            for (StageOrder order : orderList) {
                if (certDealBaseService.selectCertByOrderNo(order, QINNO_LOGO_LENDING)) {
                    //CERT_TYPE	证件类型  "I"  CERT_NO证件编号  PRODUCT_CD产品编号 SETTLE_TYPE结清类型 尾缀
                    ossString.append(yillionCertificateHelperService.buildSettleLine(order)).append("\n");
                }
            }
            filePath = yillionCertificateHelperService.buildSettleLinePath(qinoBankCertDto.getBank());
        } else if (qinoBankCertDto.isOnSubstitute()) {
            for (StageOrder order : orderList) {
                if (certDealBaseService.selectCertByOrderNo(order, QINNO_LOGO_LENDING)) {
                    //LOI_TYPE	开立类型  NAME	借款人名称  ID_NO	借款人证件号码  LOAN_NO	借据编号
                    ossString.append(yillionCertificateHelperService.buildCompensationLine(order)).append("\n");
                }
            }
            filePath = yillionCertificateHelperService.buildCompensationPath(qinoBankCertDto.getBank());
        } else {
            throw new RuntimeException("未找对应的文件类型!!!");
        }

        boolean isExist = s3Service.doesObjectExist(bucketName, filePath);
        log.info("读取文件是否存在，文件: {}/{}, {}", bucketName, filePath, isExist);
        if (!isExist) {
            s3Service.uploadFile(bucketName, filePath, new ByteArrayInputStream(ossString.toString().trim().getBytes(StandardCharsets.UTF_8)), "text/plain");
            s3Service.uploadFile(bucketName, filePath + ".ok", new ByteArrayInputStream("".getBytes(StandardCharsets.UTF_8)), "text/plain");
        }
    }
}
