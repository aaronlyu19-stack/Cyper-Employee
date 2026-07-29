package cn.caijiajia.fundcore.service;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.bo.CardBo;
import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bankgateway.common.msg.CompensateIncomeMsg;
import cn.caijiajia.bankgateway.common.req.AccountTradeReq;
import cn.caijiajia.bankgateway.common.req.QuerySupportBankReq;
import cn.caijiajia.bankgateway.common.resp.QuerySupportBankResp;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.global.AppInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.income.HxbIncomeNotify;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.feign.loan.LoanClient;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.common.*;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loanutil.enums.IncomeTradeType;
import cn.caijiajia.loanutil.enums.TradeTypeEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.redis.client.RedisClient;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.*;
import java.math.BigDecimal;
import java.util.*;

import static cn.caijiajia.fundcore.constant.ContractConstant.*;
import static cn.caijiajia.fundcore.util.DateStyle.YYYY_MM_DD_HH_MM_SS;

/**
 * Created by huangshimin on 2019-06-25.
 */
@Slf4j
@Service
public class CommonService {
    private static final String INCOME_NOTIFY_PROCESS = "fundcore_income_notify";

    private static final String SPLIT_DOT = ".";

    @Autowired
    private Configs configs;
    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;
    @Autowired
    private S3Service s3Service;
    @Resource(name = "fundcore")
    private RedisClient client;
    @Autowired
    private ContractSignLogService contractSignLogService;
    @Value("${aws.s3.bucketName.bankgateway}")
    private String bankGatewayBucketName;
    @Resource
    private BizFlowFactory bizFlowFactory;
    @Resource
    private BankBizDecisionService bankBizDecisionService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private IncomeNotifyRecordService incomeNotifyRecordService;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private BankDockingProducer bankDockingProducer;
    @Autowired
    private LoanClient loanClient;
    @Autowired
    private AppInfo appInfo;

    @Autowired
    private LoanIncomeInfoService loanIncomeInfoService;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private ConfigurationService configurationService;
    @Autowired
    private BfFlowService bfFlowService;

    public boolean isDarkPeriod(String bank, String assetId, String bizType) {
        if (Strings.isNullOrEmpty(assetId)) {
            log.warn("通过资金配置中心获取黑暗期配置，assetId为空，bank为{}, bizType为{}", bank, bizType);
        }
        boolean darkness = configurationService.isDarkness(bank, assetId, bizType);
        log.info("黑暗期判断进去新逻辑，请求参数,bank={},assetId={},bizType={},darkness={}", bank, assetId, bizType, darkness);
        return darkness;
    }

    /**
     * 判断是否在指定的黑暗期区间
     */
    public boolean inSpecificDarkPeriod(String bank) {
        return inSpecificDarkPeriod(bank, null);
    }

    /**
     * 判断是否在指定的黑暗期区间
     */
    public boolean inSpecificDarkPeriod(String bank, String bizType) {
        StringBuilder sb = new StringBuilder(bank);
        if (StringUtils.isNotBlank(bizType)) {
            sb.append(SPLIT_DOT).append(bizType);
        }
        Map<String, Map<String, String>> fundSpecificDarkPeriod = configs.getFundSpecificDarkPeriod();
        Map<String, String> specificDark = Optional.ofNullable(fundSpecificDarkPeriod.get(sb.toString())).orElseGet(() -> fundSpecificDarkPeriod.get(bank));
        return Optional.ofNullable(specificDark).map(darkMap -> {
            Date beginTime = DateUtils.stringToDate(darkMap.get("begin"), YYYY_MM_DD_HH_MM_SS);
            Date endTime = DateUtils.stringToDate(darkMap.get("end"), YYYY_MM_DD_HH_MM_SS);
            if (beginTime != null && endTime != null) {
                return new DateTime(beginTime).isBeforeNow() && new DateTime(endTime).isAfterNow();
            } else {
                return false;
            }
        }).orElse(false);
    }

    /**
     * 获取资方黑暗期
     *
     * @return
     */
    public Boolean isDarkness(String bank) {
        return isDarkness(bank, null);
    }

    /**
     * 获取资方黑暗期
     *
     * @param bank
     * @param bizType
     * @return
     */
    public Boolean isDarkness(String bank, String bizType) {
        StringBuilder sb = new StringBuilder(bank);
        if (!Strings.isNullOrEmpty(bizType)) {
            sb.append(SPLIT_DOT).append(bizType);
        }
        JSONObject darknessTime = configs.getFundDarkness().getJSONObject(sb.toString());
        // 当未查询到，且业务值不等于资方名称则查询资方对应的黑暗期
        darknessTime = darknessTime == null && !bank.equalsIgnoreCase(sb.toString()) ?
                configs.getFundDarkness().getJSONObject(bank) : darknessTime;
        // 当未配置时使用资方
        if (darknessTime != null) {
            Integer beginHour = darknessTime.getJSONObject("begin").getInteger("hour");
            Integer beginMinute = darknessTime.getJSONObject("begin").getInteger("minute");
            Integer endHour = darknessTime.getJSONObject("end").getInteger("hour");
            Integer endMinute = darknessTime.getJSONObject("end").getInteger("minute");
            DateTime now = new DateTime();
            return now.getHourOfDay() > beginHour ||
                    ((now.getHourOfDay() == beginHour && now.getMinuteOfHour() >= beginMinute)) ||
                    now.getHourOfDay() < endHour ||
                    (now.getHourOfDay() == endHour && now.getMinuteOfHour() <= endMinute);
        } else {
            return false;
        }
    }

    public Boolean isDarknessByTimeFrame(String bank, String bizType) {
        StringBuilder sb = new StringBuilder(bank);
        if (!Strings.isNullOrEmpty(bizType)) {
            sb.append(SPLIT_DOT).append(bizType);
        }
        if (configs.getFundTimeFrameDarkness().containsKey(sb.toString())) {
            JSONObject jsonObject = configs.getFundTimeFrameDarkness().getJSONObject(sb.toString());
            JSONArray jsonBegin = jsonObject.getJSONArray("begin");
            JSONArray jsonEnd = jsonObject.getJSONArray("end");
            for (int i = 0; i < jsonBegin.size(); i++) {
                if (DateUtils.isTimeRange(jsonBegin.getString(i), jsonEnd.getString(i))) {
                    return true;
                }
            }
        }
        return false;
    }

    @Transactional(rollbackFor = Throwable.class)
    public void incomeNotify(IncomeNotify incomeNotify) {
        try {
            distributedLock.lock(incomeNotify.getBank() + ":repayDetail" + incomeNotify.getBizSerial());
            if (CollectionUtils.isEmpty(incomeNotify.getNotifyPlans())) {
                log.warn("接收到入账失败消息 请求参数={}", JSONObject.toJSONString(incomeNotify));
                return;
            }
            StageOrder order = stageOrderService.getStageOrderByStageOrderNoThrowError(incomeNotify.getStageOrderNo());
            if (StringUtils.isBlank(incomeNotify.getUid())) {
                incomeNotify.setUid(order.getUid());
            }
            List<LoanIncomeInfoLog> loanIncomeInfoLogs = Lists.newArrayList();
            List<TransLog> transLogs = Lists.newArrayList();
            List<IncomeNotify.NotifyPlan> notifyPlans = incomeNotify.getNotifyPlans();
            for (IncomeNotify.NotifyPlan notifyPlan : notifyPlans) {
                LoanIncomeInfoLog loanIncomeInfoLog = loanIncomeInfoService.queryIncomeInfoByOrderNoAndStageNoNotAndBizSerial(notifyPlan.getStageOrderNo(), notifyPlan.getStageNo(), incomeNotify.getBizSerial());
                if (loanIncomeInfoLog == null) {
                    loanIncomeInfoLogs.add(buildIncomeLog(incomeNotify, notifyPlan, order));
                }
            }
            //华夏这里只记录入账信息
            if (configs.getIncomeNeedTranslogList().contains(incomeNotify.getBank())) {
                transLogs.add(buildTransLog(incomeNotify, order));
                incomeNotifyRecordService.recoredIncomeNotify(incomeNotify);
            }
            insertLogs(loanIncomeInfoLogs, transLogs);
            createIncomeNotifyAndRun(incomeNotify);
        } finally {
            distributedLock.unlock(incomeNotify.getBank() + ":repayDetail" + incomeNotify.getBizSerial());
        }
    }

    private void createIncomeNotifyAndRun(IncomeNotify incomeNotify) {
        // 资方业务流输入项
        HxbIncomeNotify hxbIncomeNotify = new HxbIncomeNotify();
        hxbIncomeNotify.copy(incomeNotify);
        Map<String, Object> facts = bankBizDecisionService.getBankBizDecision(incomeNotify.getBank());
        bizFlowFactory.createBizFlow(INCOME_NOTIFY_PROCESS, incomeNotify.getBizSerial(), facts, hxbIncomeNotify);
    }

    private TransLog buildTransLog(IncomeNotify incomeNotify, StageOrder order) {
        List<IncomeNotify.NotifyPlan> notifyPlans = incomeNotify.getNotifyPlans();
        notifyPlans.sort((o1, o2) -> o1.getStageNo() - o2.getStageNo());
        TransLog transLog = new TransLog();
        transLog.setTransSerial(UUID.randomUUID().toString());
        transLog.setBizSerial(incomeNotify.getBizSerial());
        transLog.setTransType(TransType.INCOME.toString());
        //入账不需要这个类型
        transLog.setStageOrderNo(incomeNotify.getStageOrderNo());
        transLog.setBeginStage(notifyPlans.get(0).getStageNo());
        transLog.setEndStage(notifyPlans.get(notifyPlans.size() - 1).getStageNo());
        transLog.setResult(TransResultStatus.SUCCESS.toString());
        transLog.setUid(incomeNotify.getUid());
        transLog.setAmount(getRealRepayAmount(incomeNotify));
        transLog.setReconState(ReconResultStatus.UNRECON.toString());
        transLog.setBank(incomeNotify.getBank());
        transLog.setDeductChannel(incomeNotify.getDeductChannel());
        transLog.setRespInfo(JSONObject.toJSONString(incomeNotify));
        transLog.setAssetId(order.getAssetId());
        return transLog;
    }

    private Integer getRealRepayAmount(IncomeNotify incomeNotify) {
        Integer repayTotal = 0;
        for (IncomeNotify.NotifyPlan notifyPlan : incomeNotify.getNotifyPlans()) {
            repayTotal += notifyPlan.getRealRepayAmount();
        }
        return repayTotal;
    }


    private LoanIncomeInfoLog buildIncomeLog(IncomeNotify incomeNotify, IncomeNotify.NotifyPlan notifyPlan, StageOrder order) {
        LoanIncomeInfoLog log = new LoanIncomeInfoLog();
        log.setAmount(notifyPlan.getRealRepayAmount());
        log.setBizSeiral(incomeNotify.getBizSerial());
        log.setStage(notifyPlan.getStageNo());
        log.setStageOrderNo(notifyPlan.getStageOrderNo());
        log.setBank(incomeNotify.getBank());
        log.setDeductChannel(incomeNotify.getDeductChannel());
        log.setAssetId(order.getAssetId());
        return log;
    }

    @Transactional
    protected void insertLogs(List<LoanIncomeInfoLog> loanIncomeInfoLogs, List<TransLog> transLogs) {
        for (LoanIncomeInfoLog loanIncomeInfoLog : loanIncomeInfoLogs) {
            loanIncomeInfoService.insertSelective(loanIncomeInfoLog);
        }
        for (TransLog transLog : transLogs) {
            transLogService.insertSelective(transLog);
        }
    }

    /**
     * 查询支持的卡列表
     *
     * @param querySupportBankReq
     * @return
     */
    public QuerySupportBankResp querySupportBank(QuerySupportBankReq querySupportBankReq) {
        List<CardBo> cardBos = querySupportBankReq.getCardBos();
        JSONArray jsonArray = configs.getCardSupportBanks().getJSONArray(querySupportBankReq.getBankEnum().toString());
        List<QuerySupportBankResp.SupportBank> supportBanks = Lists.newArrayList();
        for (CardBo cardBo : cardBos) {
            boolean isSupport = false;
            if (cardBo.getCardType().equals(CardType.CREDIT)) {
                isSupport = true;
            } else {
                for (Object bankName : jsonArray) {
                    if (cardBo.getBankName().equals(bankName)) {
                        isSupport = true;
                    }
                }
            }
            supportBanks.add(QuerySupportBankResp.SupportBank.builder()
                    .cardNo(cardBo.getCardNo())
                    .bankName(cardBo.getBankName())
                    .cardType(cardBo.getCardType())
                    .isSupport(isSupport)
                    .build());
        }
        return QuerySupportBankResp.builder()
                .supportBanks(supportBanks)
                .build();
    }

    public String findFileStr(String resultPath) throws IOException {
        log.info("当前oss路径：{}",resultPath);
        try (InputStream in = s3Service.downloadFile(bucketName, resultPath);
             BufferedReader reader = new BufferedReader(new InputStreamReader(in))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append(CommonConstant.LINE_SEPERATOR);
            }
            return sb.toString();
        } catch (Exception e) {
            throw new CjjClientException(ErrorResponse.FTP_DOWNLOAD_FILE_ERR_CODE, ErrorResponse.FTP_DOWNLOAD_FILE_ERR_MSG);
        }
    }

    /**
     * 招联专用，公用库不用修改
     *
     * @param execDt
     * @return
     */
    @Deprecated
    public List<StagePlan> getZhaolianPlans(Date execDt) {
//
//        //招联修复数据使用
//        if (configs.getMucfcFixData() != null && CollectionUtils.isNotEmpty(configs.getMucfcFixData())) {
//            List<String> orders = configs.getMucfcFixData();
//            List<StagePlan> stagePlanList = new ArrayList<>();
//            for (String order : orders) {
//                StagePlanExample stagePlanExample = new StagePlanExample();
//                stagePlanExample.createCriteria().andStageOrderNoEqualTo(order)
//                        .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name())
//                        .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name());
//                stagePlanList.addAll(stagePlanMapper.selectByExample(stagePlanExample));
//            }
//            return stagePlanList;
//        }
//
//        // 每期的还款
//        //【repay_date, repay_date+宽限期】
//        // todo 招联专用不用改
//        Integer compensateDays = configs.getFundcoreRepayGracePeriod().get(BankEnum.MUCFC.toString());
//        Date startDate = new DateTime(execDt).withTimeAtStartOfDay().minusDays(compensateDays).toDate();
//        Date endDate = new DateTime(execDt).withTimeAtStartOfDay().toDate();
//        StagePlanExample stagePlanExample = new StagePlanExample();
//        stagePlanExample.createCriteria()
//                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
//                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
//                .andHbRepaidTimeLessThan(new DateTime(execDt).withTimeAtStartOfDay().plusDays(1).toDate())
//                .andRepayDateBetween(startDate, endDate);
//        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
//
//        // 提前结清还款
//        //获取结清的订单信息
//        List<StageOrder> earlySettleOrder = getEarlySettle(execDt);
//        for (StageOrder stageOrder : earlySettleOrder) {
//            stagePlanExample = new StagePlanExample();
//            stagePlanExample.createCriteria()
//                    .andStageOrderNoEqualTo(stageOrder.getStageOrderNo())
//                    .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
//                    .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString());
//            stagePlans.addAll(stagePlanMapper.selectByExample(stagePlanExample));
//        }
//
//
//        //获取代偿的分期 T+3代偿，T+4传输文件
//        stagePlanExample = new StagePlanExample();
//        stagePlanExample.createCriteria()
//                .andHbStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
//                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
//                .andRepayDateEqualTo(new DateTime(execDt).minusDays(compensateDays).toDate())
//                .andIsMarginIsNull();
//        stagePlans.addAll(stagePlanMapper.selectByExample(stagePlanExample));
//
//        stagePlanExample = new StagePlanExample();
//        stagePlanExample.createCriteria()
//                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
//                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
//                .andRepayDateEqualTo(new DateTime(execDt).minusDays(compensateDays).toDate())
//                .andIsMarginIsNull();
//        stagePlans.addAll(stagePlanMapper.selectByExample(stagePlanExample));
//
//        Set<String> planNoList = new HashSet<>();
//        Iterator<StagePlan> iterator = stagePlans.iterator();
//        while (iterator.hasNext()) {
//            StagePlan plan = iterator.next();
//            if (!planNoList.contains(plan.getStagePlanNo())) {
//                planNoList.add(plan.getStagePlanNo());
//            } else {
//                iterator.remove();
//            }
//        }
//
//
//        return stagePlans;
        return null;
    }


    //查询提前结清的订单表数据
    // todo 招联用，不用改
    /*private List<StageOrder> getEarlySettle(Date date) {
        Date startDate = new DateTime(date).withTimeAtStartOfDay().minusDays(2).toDate();
        Date endDate = new DateTime(date).withTimeAtStartOfDay().plusDays(1).toDate();
        StageOrderExample stageOrderExample = new StageOrderExample();
        stageOrderExample.createCriteria().andHbStatusEqualTo(StageOrderStatus.PAY_OFF.toString())
                .andFundStatusEqualTo(StageOrderStatus.LENDING.toString())
                .andSettleUpAtBetween(startDate, endDate);

        return stageOrderMapper.selectByExample(stageOrderExample);
    }*/

    public boolean checkReChargeStatus(String tmplCode, String bank, String orderNo) {
        ContractSignLog signLog = contractSignLogService.queryContractSignByOrderNOAndTemCode(orderNo, tmplCode);
        if (null != signLog) {
            //存在的话，判断是否回灌成功
            if (ESignStateEnum.SUCCESS.name().equals(signLog.getContractStatus())) {
                return true;
            }
        } else {
            //不存在，新增记录
            contractSignLogService.insertSelectiveByContractSignLog(orderNo, tmplCode, bank);
        }
        return false;
    }

    public String getAccessToken(String bank) {
        String tokenKey = String.join(":", "fundcore", "token", bank);
        return client.getRedisOps().opsForValue().get(tokenKey);
    }

    public String getIdCardValidTime(String cardValidDate, Integer type) {
        try {
            return cardValidDate.split("-")[type].replace(".", "-");
        } catch (Exception e) {
            return "长期";
        }
    }

    public void insertRepayTcCode(JSONObject info, TradeTypeEnum tradeTypeEnum, StagePlan stagePlan) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
        Date date = DateUtils.stringToDate(info.getString("marginDate"), DateStyle.YYYY_MM_DD);
        AccountTradeReq accountTrade = new AccountTradeReq();
        accountTrade.setHbOrderNo(stageOrder.getStageOrderNo());
        accountTrade.setHbPlanNo(stagePlan.getStagePlanNo());
        accountTrade.setFundReceiptNo(stageOrder.getLoanReceiptNo());
        accountTrade.setStage(stagePlan.getStageNo());
        accountTrade.setType(tradeTypeEnum.toString());
        accountTrade.setDirection(tradeTypeEnum.getDirection().toString());
        accountTrade.setTcCode(tradeTypeEnum.getTcCode());
        accountTrade.setAmount(MoneyUtil.yuan2Fen(new BigDecimal(info.getString("marginAmt"))));
        accountTrade.setBizSerial(stagePlan.getBizSerial());
        accountTrade.setTradeType(IncomeTradeType.NN.toString());
        accountTrade.setFund(stageOrder.getFund());
        accountTrade.setTradeAt(date);
        bankDockingProducer.sendProfitAccountTrade(accountTrade);
        bankDockingProducer.sendCompensateIncomeMsg(CompensateIncomeMsg.builder()
                .stageOrderNo(stagePlan.getStageOrderNo()).stageNo(stagePlan.getStageNo())
                .date(date)
                .build());
    }

    /**
     * 内外部拒绝原因
     * 撞库拒绝，算是内部原因
     * 影像不存在、卡不存在，内部原因
     * 资方查询返回的原因都是资方原因
     * 如果bank是空的，就是内部原因，否则就是资方原因
     *
     * @param message
     * @return
     */
    public String buildReason(String message, String bank) {
        // 区分内外部原因
        if (StringUtils.isNotBlank(message)) {
            message = Strings.isNullOrEmpty(bank) ? INSIDE_REASON + message : FUND_REASON + message;
            return message.length() >= 45 ? message.substring(0, 45) : message;
        }
        return "";
    }

    public String getLocalPath(String filePath) {
        String path = String.format(TEMP_BASE_PATH, DbKeyThreadlocalStore.getBankThreadLocal(), filePath);
        fileProber(new File(path));
        return path;
    }

    private void fileProber(File dirFile) {
        File parentFile = dirFile.getParentFile();
        if (!parentFile.exists()) {
            // 递归寻找上级目录
            fileProber(parentFile);
            parentFile.mkdir();
        }
    }

    public void deleteTempFile(String localPath) {
        if (StringUtils.isBlank(localPath)) {
            return;
        }

        try {
            File file = new File(localPath);
            deleteAllFiles(file);
        } catch (Exception e) {
            log.warn("删除本地临时文件出错:{}", localPath, e);
        }
    }

    private void deleteAllFiles(File root) {
        String path = root.getPath();
        if (!path.startsWith("/temp")) {
            log.warn(String.format("只能删除临时目录%s下的文件, %s", TEMP_BASE_PATH, path));
            return;
        }

        if (StringUtils.isEmpty(path) || !root.exists()) {
            return;
        }
        if (root.isFile()) {
            root.delete();
            log.info("delete file:" + path);
        } else if (root.isDirectory()) {
            File[] files = root.listFiles();
            if (files != null) {
                for (File f : files) {
                    deleteAllFiles(f);
                    f.delete();
                }
            }
            root.delete();
            log.info("delete dir: " + root.getPath());
        }

    }

    /**
     * 用于查询对客的还款计划
     * @param uid
     * @param orderNo
     * @return
     */
    public StageOrdersResp getLoanOrdersInfo(String uid, String orderNo) {
        Map<String, String> map = new HashMap<>(16);
        map.put("uid", uid);
        map.put("orderNo", orderNo);
        map.put("includePlan", "true");
        StageOrdersResp loanOrdersInfo = loanClient.getLoanOrdersInfo(map);
        if (loanOrdersInfo!=null && CollectionUtils.isNotEmpty(loanOrdersInfo.getOrdersInfoList())
                && CollectionUtils.isNotEmpty(loanOrdersInfo.getOrdersInfoList().get(0).getPlanInfoList())){
            return loanOrdersInfo;
        }
        throw new CjjClientException(ErrorResponse.UNKNOWN_ERROR_CODE, "查询loan对客还款日期失败");
    }
    /**
     * 用于查询对客的还款计划
     * @param uid
     * @param orderNo
     * @return
     */
    public TnqBillRespFeignV2 getLoanOrdersInfoNew(String uid, String orderNo) {
        Map<String, String> map = new HashMap<>();
        map.put("uid", uid);
        map.put("orderNo", orderNo);
        TnqBillRespFeignV2 tnqBillRespFeignV2 = loanClient.getLoanOrdersInfoV2(map);
        log.info("查询loan对客还款日期返回:{}", JSON.toJSONString(tnqBillRespFeignV2));
        if (tnqBillRespFeignV2!=null && CollectionUtils.isNotEmpty(tnqBillRespFeignV2.getLoanList())
                && CollectionUtils.isNotEmpty(tnqBillRespFeignV2.getLoanList().get(0).getTermList())){
            return tnqBillRespFeignV2;
        }
        throw new CjjClientException(ErrorResponse.UNKNOWN_ERROR_CODE, "查询loan对客还款日期失败");
    }

    /**
     * 超时校验
     * @param
     * @return
     */
    public boolean verifyTimeOut(ProcessContext<LendTransBo> context, LendForm lendForm, String beanName) {
        return bfFlowService.checkCurrentProcessExecuteTime(lendForm.getBizSerial(), beanName, context.getFacts(), null);
    }
}
