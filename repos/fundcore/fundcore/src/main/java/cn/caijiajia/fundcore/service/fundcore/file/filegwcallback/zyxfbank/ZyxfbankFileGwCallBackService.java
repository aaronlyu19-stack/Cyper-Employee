package cn.caijiajia.fundcore.service.fundcore.file.filegwcallback.zyxfbank;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.filegw.common.req.FileGwNotifyReq;
import cn.caijiajia.filegw.common.resp.RespCode;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.LprQueryResult;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.FileTransferConfigs;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.FoundConfigGwCallBackService;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.ClearingRepayReconAgentAdapter;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.support.BfFlowParam;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Optional;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

import static cn.caijiajia.fundcore.constant.SplitAmountConstant.SPLIT_SYMBOL_2;

@Slf4j
@Service
public class ZyxfbankFileGwCallBackService extends FoundConfigGwCallBackService {

    private static final String D_CONTRACT_FILE = "d.zyxfbank.contract.01";

    private static final String D_LPR_FILE = "d.zyxfbank.lpr.file";

    private static final String D_REPAYPLAN_FILE = "d.zyxfbank.repayPlan.file";

    @Resource(name = "fundcore")
    private RedisClient redisClient;

    @Autowired
    private CommonService commonService;

    @Autowired
    private BizFlowFactory bizFlowFactory;
    private static final ThreadLocal<String> DATE_STR = new ThreadLocal<>();
    @Autowired
    private FileTransferConfigs fileTransferConfigs;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private S3FileTransferService s3FileTransferService;
    @Autowired
    private Configs configs;
    @Autowired
    private ClearingRepayReconAgentAdapter clearingRepayReconAgentAdapter;

    @Override
    public RespCode service(FileGwNotifyReq fileGwNotifyReq) {
        log.info("文件网关回灌处理：{}", fileGwNotifyReq.getInterfaceId());

        try {
            DbKeyThreadlocalStore.setBankThreadLocal(getBank());
            String interfaceId = fileGwNotifyReq.getInterfaceId();
            String resultPath = fileGwNotifyReq.getResultPath();
            switch (interfaceId) {
                case D_CONTRACT_FILE:
                    handleContractFile(fileGwNotifyReq);
                    break;
                case D_LPR_FILE:
                    handleLprFile(commonService.findFileStr(resultPath));
                    break;
                case D_REPAYPLAN_FILE:
                    handleRepayPlan(commonService.findFileStr(resultPath));
                    break;
                default:
            }
        } catch (Exception e) {
            log.warn("中原分润文件解析失败", e);
            return RespCode.EXCEPT;
        }
        return RespCode.SUCCESS;
    }

    private void handleRepayPlan(String fileStr) {
        if (StringUtils.isBlank(fileStr)) {
            return;
        }
        log.info("中原分润获取还款计划信息，文件:{}", fileStr);
        StringBuilder fileContent = new StringBuilder();
        String date = DateUtils.dateToString(new Date(), DateStyle.YYYYMMDD);
        try (Scanner scanner = new Scanner(fileStr)) {
            int lineCount = 0;
            while (scanner.hasNextLine()) {
                String file = scanner.nextLine();

                if (!Strings.isNullOrEmpty(file)) {
                    /**
                     * 第一行是统计信息，过滤掉
                     */
                    if (lineCount == 0) {
                        lineCount++;
                        continue;
                    }
                    JSONObject fileInfo = JSONObject.parseObject(file);
                    String orderNo = getOrderNo(fileInfo.getString("loan_no"));
                    if (orderNo != null) {
                        // 订单号|分期号｜订单状态｜分期状态｜应还款日｜结清日期｜应还金额｜应还本金｜应还利息｜应还罚息｜应还费用金额｜应还违约金｜已还本金｜已还利息｜已还罚息｜已还费用金额｜已还违约金
                        JSONArray playAll = fileInfo.getJSONArray("play_all");
                        for (Object plan : playAll) {
                            JSONObject planJson = (JSONObject) plan;
                            StringBuilder repayInfo = new StringBuilder();
                            repayInfo.append(orderNo)
                                    .append(SPLIT_SYMBOL_2)
                                    .append(planJson.getString("ps_perd_no"))
                                    .append(SPLIT_SYMBOL_2)
                                    .append(fileInfo.getString("loan_debt_sts"))
                                    .append(SPLIT_SYMBOL_2)
                                    .append(getPalnStatus(planJson.getString("ps_sts")))
                                    .append(SPLIT_SYMBOL_2)
                                    .append(StringUtils.isNotEmpty(planJson.getString("ps_due_dt")) ? planJson.getString("ps_due_dt").replace("-", "") : "")
                                    .append(SPLIT_SYMBOL_2)
                                    .append(StringUtils.isNotEmpty(planJson.getString("last_setl_dt")) ? planJson.getString("last_setl_dt").replace("-", "") : "")
                                    .append(SPLIT_SYMBOL_2)
                                    .append(MoneyUtil.yuan2Fen(planJson.getBigDecimal("setl_instm_amt")))
                                    .append(SPLIT_SYMBOL_2)
                                    .append(MoneyUtil.yuan2Fen(planJson.getBigDecimal("ps_prcp_amt")))
                                    .append(SPLIT_SYMBOL_2)
                                    .append(MoneyUtil.yuan2Fen(planJson.getBigDecimal("ps_norm_int")))
                                    .append(SPLIT_SYMBOL_2)
                                    .append(MoneyUtil.yuan2Fen(planJson.getBigDecimal("ps_od_int_amt")))
                                    .append(SPLIT_SYMBOL_2)
                                    .append(MoneyUtil.yuan2Fen(planJson.getBigDecimal("fee_sum_amt")))
                                    .append(SPLIT_SYMBOL_2)
                                    .append(MoneyUtil.yuan2Fen(planJson.getBigDecimal("penal_fee_amt")))
                                    .append(SPLIT_SYMBOL_2)
                                    .append(MoneyUtil.yuan2Fen(planJson.getBigDecimal("setl_prcp")))
                                    .append(SPLIT_SYMBOL_2)
                                    .append(MoneyUtil.yuan2Fen(planJson.getBigDecimal("setl_norm_int")))
                                    .append(SPLIT_SYMBOL_2)
                                    .append(MoneyUtil.yuan2Fen(planJson.getBigDecimal("setl_od_int_amt")))
                                    .append(SPLIT_SYMBOL_2)
                                    .append(MoneyUtil.yuan2Fen(planJson.getBigDecimal("setl_fee_amt")))
                                    .append(SPLIT_SYMBOL_2)
                                    .append(MoneyUtil.yuan2Fen(planJson.getBigDecimal("setl_fee_amt2")));
                            fileContent.append(repayInfo.toString()).append(CommonConstant.LINE_SEPERATOR);

                            clearingRepayPlanRecon(fileInfo.getString("loan_no"),planJson);
                        }
                    }
                }
            }
//            log.info("还款计划信息fileContent:{}", fileContent);
            //上传文件
            updatePlanFile(fileContent.toString(), date);
        } catch (Exception e) {
            log.warn("还款计划文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }

    }

    private void clearingRepayPlanRecon(String loanNo, JSONObject planJson) {
        RepayReconInfo repayReconInfo = RepayReconInfo.builder()
                .transId(loanNo)
                .transStatus(TransResultStatus.SUCCESS)
                .reconType(ReconType.REPAY.toString())
                .stage(planJson.getString("ps_perd_no"))
                .transDate(planJson.getString("last_setl_dt"))
                .actualRepaidPrincipal(decimal2Int(planJson.getBigDecimal("setl_prcp")))
                .actualRepaidInterest(decimal2Int(planJson.getBigDecimal("setl_norm_int")))
                .actualRepaidPenalty(decimal2Int(planJson.getBigDecimal("setl_od_int_amt")))
                .actualRepaidFee(decimal2Int(planJson.getBigDecimal("setl_fee_amt")))
                .actualRepaidBreachEarlySettle(decimal2Int(planJson.getBigDecimal("setl_fee_amt2")))
                .build();

        if (StringUtils.isEmpty(repayReconInfo.getTransDate())) {
            return;
        }
        clearingRepayReconAgentAdapter.handle(JSONObject.parseObject(JSON.toJSONString(repayReconInfo)));

    }

    private Integer decimal2Int(BigDecimal decimal) {
        return Optional.ofNullable(decimal).orElse(BigDecimal.ZERO).multiply(new BigDecimal(100)).intValue();
    }

    private void updatePlanFile(String content, String date) {
        // 上传文件流 SHUHE/loancorejob/data/zyxf/daySettle/zyxf104_yyyymmdd
        StringBuilder fileNameBuilder = new StringBuilder();
        String filePath = configs.getBankProperties().get(BankEnum.ZYXFBANK.toString()).get("sysPlanFilePath").toString();
        String fileName = configs.getBankProperties().get(BankEnum.ZYXFBANK.toString()).get("sysPlanFileNamePrefix").toString() + date;
        fileNameBuilder.append(filePath).append(fileName);
        if (!s3FileTransferService.uploadStrings(fileNameBuilder.toString(),
                ReconciliationConstant.TYPE_SYNC_STAGE_PLAN, content)) {
            log.warn("planfile上传S3失败:{}", fileNameBuilder);
        } else {
            log.info("planfile上传S3成功:{}", fileNameBuilder);
        }
    }

    private String getPalnStatus(String psStatus) {
        if (psStatus.equals("3") || psStatus.equals("4")) {
            return StagePlanStatusEnum.PAY_OFF.toString();
        }
        return StagePlanStatusEnum.LENDING.toString();
    }

    private String getOrderNo(String loanNo) {
        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(loanNo);
        if (stageOrder != null) {
            return stageOrder.getStageOrderNo();
        }
        return null;
    }

    private void handleContractFile(FileGwNotifyReq fileGwNotifyReq) {
        genAndTransfer(getBank(), FileGenTypeEnum.CALLBACKCONTRACTRECHARGE, fileGwNotifyReq);
    }


    /**
     * 处理LPR文件
     *
     * @param fileStr
     */
    private void handleLprFile(String fileStr) {
        if (StringUtils.isBlank(fileStr)) {
            return;
        }
        log.info("中原分润获取LPR利率，文件:{}", fileStr);
        LprQueryResult lprQueryResult = new LprQueryResult();
        try (Scanner scanner = new Scanner(fileStr)) {
            int lineCount = 0;
            while (scanner.hasNextLine()) {
                String file = scanner.nextLine();
                if (!Strings.isNullOrEmpty(file)) {
                    /**
                     * 第一行是统计信息，过滤掉
                     */
                    if (lineCount == 0) {
                        lineCount++;
                        continue;
                    }
                    JSONObject fileInfo = JSONObject.parseObject(file);
                    if ("01".equals(fileInfo.getString("lpr_rate_type"))) {
                        lprQueryResult.setBaseRate(fileInfo.getString("lpr_issue_maprice"));
                        lprQueryResult.setPublishDate(fileInfo.getString("lpr_maprice_issue_dt"));
                    }
                }
            }
            // 更新redis中lpr信息
            String lprKey = String.join(":", "fundcore", "lprInfo", getBank());
            redisClient.getRedisOps().opsForValue().set(lprKey, JSONObject.toJSONString(lprQueryResult), 365, TimeUnit.DAYS);
            log.info("中原分润LPR利率，在redis中的值:{}", redisClient.get(lprKey));
        } catch (Exception e) {
            log.warn("lpr文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }

    public void genAndTransfer(String bank, FileGenTypeEnum fgType, FileGwNotifyReq fileGwNotifyReq) {
        try {
            Date execDt = new Date();
            String dateStr = DateUtils.dateToString(execDt, DateStyle.YYYYMMDD);
            DATE_STR.set(dateStr);

            // 创建文件生成决策流
            BfFlowParam param = createGenFlowParam(bank, fgType, fileGwNotifyReq);
            // 批量插入事务流（同事务）
            bizFlowFactory.runBizFlow(bank, param.getBsKey(), param.getBizSerial(), param.getFacts(), param.getBo());
        } finally {
            DATE_STR.remove();
        }
    }

    /**
     * 创建生成文件流参数
     *
     * @param bank
     * @param fgType
     * @return
     */
    private BfFlowParam createGenFlowParam(String bank, FileGenTypeEnum fgType, FileGwNotifyReq fileGwNotifyReq) {
        String fgTypeName = fgType.name().toLowerCase();
        /**
         * 文件生成决策流
         */
        log.info("文件配置内容:{},生成类型:{}", JSONObject.toJSONString(fileTransferConfigs.getGenAndTransferConfig()),
                fgTypeName);
        String bsKey = fileTransferConfigs.getGenAndTransferConfig().get(fgTypeName).getGen();
        String seqNo = sequenceUtil.getSequenceValue();
        String subBizSerial = String.format("FG_%s_%s", fgType, seqNo);
        log.info("文件配置内容subBizSerial:{}", subBizSerial);
        return BfFlowParam.builder().bsKey(bsKey)
                .bizSerial(subBizSerial)
                .facts(Maps.newHashMap())
                .bo(fileGwNotifyReq).build();
    }

    @Override
    protected String getBank() {
        return BankEnum.ZYXFBANK.name();
    }
}
