package cn.caijiajia.fundcore.service;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.filegw.common.req.FileGwNotifyReq;
import cn.caijiajia.filegw.common.resp.RespCode;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.excel.CiticcfcCompensatoryInfo;
import cn.caijiajia.fundcore.configuration.FileTransferConfigs;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.clearing.ClearingReconConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.ClearingRepayReconAgentAdapter;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.support.BfFlowParam;
import cn.caijiajia.fundcore.support.BfTaskThreadFactory;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.*;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TradeTypeEnum;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

/**
 * Created by huangshimin on 2019-07-22.
 */
@Slf4j
@Service
public class CiticcfcFileGWCallBackService extends FoundConfigGwCallBackService {

    private static final String D_BATCH_FILE = "d.citiccfc.batch.file";
    private static final String D_BATCH_RESULT_FILE = "d.citiccfc.batchresultfile";
    private static final String D_MARGIN_FILE = "d.citiccfc.margin.file";

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;
    @Autowired
    private S3Service s3Service;
    @Autowired
    private FileTransferConfigs fileTransferConfigs;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private BfTaskThreadFactory threadFactory;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private CommonService commonService;
    @Autowired
    private ClearingRepayReconAgentAdapter clearingRepayReconAgentAdapter;


    @Override
    protected String getBank() {
        return BankEnum.CITICCFC.name();
    }

    @Override
    public RespCode service(FileGwNotifyReq fileGwNotifyReq) {
        String interfaceId = fileGwNotifyReq.getInterfaceId();
        String resultPath = fileGwNotifyReq.getResultPath();
        //增加配置时间，需要补传文件的时候用
        String dateStr = fileTransferConfigs.getCiticcfcAfreshDate().get(interfaceId);
        Date nowDate = StringUtils.isNotBlank(dateStr) ? DateUtils.stringToDate(dateStr, "yyyyMMdd") : DateTime.now().toDate();
        FileGenTypeEnum fileGenType;
        String fileStr;
        List<String> list = new ArrayList<>();
        try {
            DbKeyThreadlocalStore.setBankThreadLocal(getBank());
            //批扣文件
            if (interfaceId.equals(D_BATCH_FILE)) {
                fileGenType = FileGenTypeEnum.BATCHRESULTFILE;
//                fileStr = findFileStr(resultPath);
//                list = parseBatchFile(fileStr);
                createProcess(getBank(), fileGenType, nowDate, list);
                //还款明细文件
            } else if (interfaceId.equals(D_BATCH_RESULT_FILE)) {
                fileGenType = FileGenTypeEnum.REPAYDETAIL;
//                fileStr = findFileStr(resultPath);
//                list = parseBatchResultFile(fileStr);
                createProcess(getBank(), fileGenType, new DateTime(nowDate).minusDays(1).toDate(), list);
                //代偿文件
            } else if (interfaceId.equals(D_MARGIN_FILE)) {
                fileStr = findFileStr(resultPath);
                List<JSONObject> marginData = parseMarginFile(fileStr);
                if (CollectionUtils.isNotEmpty(marginData)) {
                    marginData.forEach(info -> {
                        if ("00000".equals(info.getString("result"))) {
                            StageOrder order = stageOrderService.getStageOrderLoanReceiptNo(info.getString("loanNo"));
                            StagePlan plan = stagePlanService.getStagePlanByStage(order.getStageOrderNo(), info.getInteger("stageNo"));
                            if (plan != null) {
                                StagePlan updatePlan = new StagePlan();
                                updatePlan.setId(plan.getId());
                                updatePlan.setIsMargin(true);
                                updatePlan.setReconState(ReconResultStatus.SUCCESS.toString());
                                updatePlan.setActualAmount(MoneyUtil.yuan2Fen(new BigDecimal(info.getString("marginAmt"))));
                                updatePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                                updatePlan.setFundRepaidTime(DateUtils.stringToDate(info.getString("marginDate"), "yyyy-MM-dd"));
                                stagePlanService.updateByPrimaryKeySelective(updatePlan);
                                if (plan.getStageNo().equals(order.getTotalStage()) && StagePlanStatusEnum.LENDING.name().equals(order.getFundStatus())) {
                                    StageOrder updateOrder = new StageOrder();
                                    updateOrder.setId(order.getId());
                                    updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
                                    updateOrder.setFundRepayTime(DateUtils.stringToDate(info.getString("marginDate"), "yyyy-MM-dd"));
                                    stageOrderService.updateByPrimaryKeySelective(updateOrder);
                                }

                                updateClearingCompensate(plan, updatePlan.getActualAmount(), info);

//                                commonService.insertRepayTcCode(info,TradeTypeEnum.COMPENSATE,plan);
                            }
                        }
                    });
                }
            }

            return RespCode.SUCCESS;
        } catch (Exception e) {
            log.warn("中信解析文件失败", e);
            return RespCode.EXCEPT;
        }
    }

    private void updateClearingCompensate(StagePlan plan, Integer actualAmount, JSONObject data) {
        data.put(ClearingReconConstant.ACTUAL_REPAID_PRINCIPAL, plan.getPrincipal());
        data.put(ClearingReconConstant.ACTUAL_REPAID_INTEREST, IntegerMathUtil.minus(actualAmount, plan.getPrincipal()));
        clearingRepayReconAgentAdapter.handleMargin(data, ClearingRepayLabelEnum.COMPENSATORY);
    }

    private List<JSONObject> parseMarginFile(String fileStr) {
        Scanner in = null;

        try {
            List<JSONObject> list = new ArrayList<>();
            in = new Scanner(fileStr.trim());
            while (in.hasNextLine()) {
                String str = in.nextLine();
                String[] dataStr = str.split("\\|");
                JSONObject marginFile = new JSONObject();
                marginFile.put("loanNo", dataStr[0]);
                marginFile.put("stageNo", dataStr[1]);
                marginFile.put("marginAmt", dataStr[2]);
                marginFile.put("result", dataStr[3]);
                marginFile.put("marginDate", dataStr[4]);
                marginFile.put("channel", dataStr[5]);
                list.add(marginFile);
            }
            return list;
        } catch (Exception e) {
            log.warn("代偿文件解析失败:", e);
            throw new cn.caijiajia.framework.exceptions.CjjServerException(ErrorResponse.FILE_ERR_CODE,
                    ErrorResponse.FILE_ERR_MSG);
        } finally {
            if (in != null) {
                in.close();
            }
        }
    }

//    /**
//     * 解析excel格式使用，中信暂时用不到，保留
//     * @param resultPath
//     * @return
//     */
//    private List<CiticcfcCompensatoryInfo> dowmloadMarginFile(String resultPath) {
//        if (s3Service.doesObjectExist(bucketName, resultPath)) {
//            try (InputStream in = s3Service.downloadFile(bucketName, resultPath)) {
//                List<Object> objects = EasyExcelUtil.readExcelWithModel(in, CiticcfcCompensatoryInfo.class, ExcelTypeEnum.XLSX);
//                List<CiticcfcCompensatoryInfo> marginFile = (List)objects;
//                return marginFile;
//            } catch (Exception e) {
//                throw new CjjClientException(ErrorResponse.FTP_DOWNLOAD_FILE_ERR_CODE, ErrorResponse.FTP_DOWNLOAD_FILE_ERR_MSG);
//            }
//        }
//        return Lists.newArrayList();
//    }

    private void createProcess(String bank, FileGenTypeEnum fileGenType, Date date, List<String> list) {
        BfFlowParam param = createGenFlowParam(getBank(), fileGenType, date, list);
        BfFlowParam ftParam = createMergeFlowParam(getBank(), fileGenType, param, date);
        bizFlowFactory.createBizFlowBatch(Lists.newArrayList(param, ftParam));

        threadFactory.runTask(param.getBizSerial(), param.getBsKey(), getBank());
        if (ftParam != null) {
            threadFactory.runTask(ftParam.getBizSerial(), ftParam.getBsKey(), getBank());
        }
    }

    private BfFlowParam createGenFlowParam(String bank, FileGenTypeEnum fgType, Date execDate, List<String> list) {
        String fgTypeName = fgType.name().toLowerCase();
        String dayStr = DateUtils.dateToString(execDate, "yyyyMMdd");

        log.info("文件配置内容:{},生成类型:{}", JSONObject.toJSONString(fileTransferConfigs.getGenAndTransferConfig()),
                fgTypeName);
        String bsKey = fileTransferConfigs.getGenAndTransferConfig().get(fgTypeName).getGen();
        String seqNo = sequenceUtil.getSequenceValue();
        String subBizSerial = String.format("FG_%s_%s_%s_%s", bank, fgType, dayStr, seqNo);
        String fileName = new StringBuilder().append(bank).append("/").append(fgType.getDesc()).append("/")
                .append(subBizSerial).append(".txt").toString().toLowerCase();
        FileTransferBo fileTransferBo = FileTransferBo.builder()
                .fileName(fileName).contentType("txt").bank(bank).fileContent(list)
                .fileGenType(fgType).execDate(execDate).build();
        return BfFlowParam.builder().bsKey(bsKey)
                .bizSerial(subBizSerial)
                .facts(Maps.newHashMap())
                .bo(fileTransferBo).build();
    }

    /**
     * 创建合并流参数
     *
     * @param bank
     * @param fgType
     * @return
     */
    private BfFlowParam createMergeFlowParam(String bank, FileGenTypeEnum fgType, BfFlowParam param, Date execDate) {
        String fgTypeName = fgType.name().toLowerCase();
        String ftBsKey = fileTransferConfigs.getGenAndTransferConfig().get(fgTypeName).getTransfer();
        String fgBsKey = fileTransferConfigs.getGenAndTransferConfig().get(fgTypeName).getGen();
        if (Strings.isNullOrEmpty(ftBsKey)) {
            return null;
        }

        String dayStr = DateUtils.dateToString(execDate, "yyyyMMdd");
        String seqNo = sequenceUtil.getSequenceValue();
        String bizSerial = String.format("FT_%s_%s_%s_%s", bank, fgType, dayStr, seqNo);
        String fileName = new StringBuilder().append(bank).append("/").append(fgType.toString()).append("/")
                .append(bizSerial).append(".txt").toString().toLowerCase();
        List<String> fgBizSerials = Lists.newArrayList(param.getBizSerial());
        List<String> subFileNames = Lists.newArrayList(((FileTransferBo) param.getBo()).getFileName());
        FileTransferBo bo = FileTransferBo.builder()
                .bank(bank).fgBsKey(fgBsKey).subFileNames(subFileNames).fileGenType(fgType)
                .fileName(fileName).fgBizSerials(fgBizSerials).contentType("txt").execDate(((FileTransferBo) param.getBo()).getExecDate()).build();
        return BfFlowParam.builder().bsKey(ftBsKey).bizSerial(bizSerial).facts(Maps.newHashMap()).bo(bo).build();
    }


//    private List<String> parseBatchFile(String fileStr) {
//        Scanner in = null;
//
//        try {
//            List<String> list = new ArrayList<>();
//            in = new Scanner(fileStr.trim());
//            while (in.hasNextLine()) {
//                String str = in.nextLine();
//                String[] dataStr = str.split("\\|");
//                JSONObject batchFile = new JSONObject();
//                batchFile.put("payNo", dataStr[0]);
//                batchFile.put("serialNo", dataStr[1]);
//                batchFile.put("loanNo", dataStr[2]);
//                batchFile.put("stageNo", dataStr[3]);
//                batchFile.put("repayDate", dataStr[4]);
//                batchFile.put("repayAmt", dataStr[5]);
//                list.add(JSONObject.toJSONString(batchFile));
//            }
//            return list;
//        } catch (Exception e) {
//            log.warn("批扣文件解析失败:", e);
//            throw new cn.caijiajia.framework.exceptions.CjjServerException(ErrorResponse.FILE_ERR_CODE,
//                    ErrorResponse.FILE_ERR_MSG);
//        } finally {
//            if (in != null) {
//                in.close();
//            }
//        }
//    }

//    private List<String> parseBatchResultFile(String fileStr) {
//        Scanner in = null;
//
//        try {
//            List<String> list = new ArrayList<>();
//            in = new Scanner(fileStr.trim());
//            while (in.hasNextLine()) {
//                String str = in.nextLine();
//                String[] dataStr = str.split("\\|");
//                if (StringUtils.isNotBlank(str) && "00000".equals(dataStr[6])) {
//                    JSONObject batchResultFile = new JSONObject();
//                    batchResultFile.put("loanNo", dataStr[2]);
//                    batchResultFile.put("stageNo", dataStr[3]);
//                    batchResultFile.put("repayDate", dataStr[4]);
//                    batchResultFile.put("repayAmt", new BigDecimal(dataStr[5]).multiply(BigDecimal.valueOf(100)).intValue());
//                    list.add(JSONObject.toJSONString(batchResultFile));
//                }
//            }
//            return list;
//        } catch (Exception e) {
//            log.warn("批扣结果文件解析失败:", e);
//            throw new cn.caijiajia.framework.exceptions.CjjServerException(ErrorResponse.FILE_ERR_CODE,
//                    ErrorResponse.FILE_ERR_MSG);
//        } finally {
//            if (in != null) {
//                in.close();
//            }
//        }
//    }

    private String findFileStr(String resultPath) throws IOException {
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
}
