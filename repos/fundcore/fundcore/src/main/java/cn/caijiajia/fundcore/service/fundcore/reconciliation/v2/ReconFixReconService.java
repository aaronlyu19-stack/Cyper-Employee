package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.bo.reconciliation.ReconDiffLogBo;
import cn.caijiajia.fundcore.bo.reconciliation.ReconSummaryBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.ReconDiffEnum;
import cn.caijiajia.fundcore.enums.ReconResultEnum;
import cn.caijiajia.fundcore.enums.ReconTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.mapper.ReconciliationDifLogMapper;
import cn.caijiajia.fundcore.mapper.ReconciliationSummaryMapper;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.UuidUtils;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;


/**
 * 资金方清结算对账差异修复
 *
 * @author wangyue
 */
@Slf4j
@Service("reconFixReconService")
public class ReconFixReconService {

    @Resource
    private ReconciliationSummaryMapper summaryMapper;

    @Resource
    private ReconciliationDifLogMapper difLogMapper;

    @Resource
    private S3FileTransferService s3FileTransferService;
    @Autowired
    private StagePlanService stagePlanService;

    /**
     * 英文冒号，作为分隔符使用
     */
    private static final String SYMBOL_COLON = ":";

    /**
     * 最大间隔天数
     */
    private static final Integer MAX_INTERVAL_DAYS = 7;

    /**
     * 对账差异修复文件 s3路径
     */
    private static final String S3_DIF_FIX_PATH = "Reconciliation_JMX/%s/diff/operationFix";

    /**
     * 文件格式
     */
    private static final String FILE_SUFFIX = "csv";

    /**
     * 文件格式  带.号
     */
    private static final String FILE_SUFFIX_WITH_DOT = ".csv";

    /**
     * 查询对账结果
     *
     * @param summaryDate 对账日期
     * @param bank        资金方
     * @param reconResult 对账结果
     * @return 返回对账结果
     */
    public List<ReconSummaryBo> querySummary(String summaryDate, String bank, String reconResult) {
        List<Date> summaryDateList = validateParams(summaryDate, bank, reconResult);
        ReconciliationSummaryExample example = new ReconciliationSummaryExample();
        ReconciliationSummaryExample.Criteria criteria = example.createCriteria();
        criteria.andSummaryDateBetween(summaryDateList.get(0), summaryDateList.get(1)).andTypeIn(Arrays.asList(ReconTypeEnum.REPAY.name(), ReconTypeEnum.MARGIN.name()));
        if (StringUtils.isNotBlank(bank)) {
            criteria.andBankEqualTo(bank);
        }
        List<ReconciliationSummary> summaryList = summaryMapper.selectByExample(example);
        if (ReconResultEnum.RECON_BALANCE.getCode().equals(reconResult)) {
            summaryList = summaryList.stream()
                    .filter((e) -> e.getAmountHb().equals(e.getAmountBank()) && e.getDifferentCount().equals(0))
                    .collect(Collectors.toList());
        } else if (ReconResultEnum.RECON_NOT_BALANCE.getCode().equals(reconResult)) {
            summaryList = summaryList.stream()
                    .filter((e) -> !e.getAmountHb().equals(e.getAmountBank()) || !e.getDifferentCount().equals(0))
                    .collect(Collectors.toList());
        }

        List<ReconSummaryBo> reconSummaryBoList = new ArrayList<>();
        summaryList.forEach((e) -> {
            //判断对账结果reconResult的值
            ReconResultEnum reconResultEnum = e.getAmountHb().equals(e.getAmountBank()) && e.getDifferentCount().equals(0) ? ReconResultEnum.RECON_BALANCE : ReconResultEnum.RECON_NOT_BALANCE;
            //构造返给前台的查询结果
            ReconSummaryBo bo = ReconSummaryBo.builder()
                    .summaryDate(DateUtils.dateToString(e.getSummaryDate(), DateStyle.YYYY_MM_DD))
                    .fund(e.getBank()).reconType(e.getType()).hbOrderCount(e.getOrderSumCountHb()).hbTotalAmount(e.getAmountHb())
                    .fundOrderCount(e.getOrderSumCountBank()).fundTotalAmount(e.getAmountBank())
                    .diffOrderCount(e.getDifferentCount()).diffAmount(Math.abs(e.getAmountHb() - e.getAmountBank()))
                    .reconResult(reconResultEnum.getCode()).modifyDate(e.getModifiedTime())
                    .summaryOrderDate(DateUtils.dateToString(e.getSummaryOrderDate(), DateStyle.YYYY_MM_DD))
                    .singleOutCountBank(e.getSingleOutCountBank()).singleOutCountHb(e.getSingleOutCountHb())
                    .successCount(e.getSuccessCount()).amountHb(e.getAmountHb()).amountBank(e.getAmountBank()).build();
            reconSummaryBoList.add(bo);
        });
        return reconSummaryBoList;
    }

    /**
     * 检查方法querySummary的入参是否合法，并返回起止时间
     *
     * @param summaryDate 对账日期
     * @param fund        资金方
     * @param reconResult 对账结果
     */
    private List<Date> validateParams(String summaryDate, String fund, String reconResult) {
        List<Date> summaryDateList = new ArrayList<>();
        if (StringUtils.isBlank(summaryDate) || !StringUtils.contains(summaryDate, SYMBOL_COLON)) {
            throw new CjjClientException(ErrorResponse.REQ_PARAM_ERROR_CODE, ErrorResponse.REQ_PARAM_ERROR_MSG);
        }
        try {
            String[] summaryDates = summaryDate.split(SYMBOL_COLON);
            Date summaryDateStart = DateUtils.stringToDate(summaryDates[0], DateStyle.YYYY_MM_DD);
            Date summaryDateEnd = DateUtils.stringToDate(summaryDates[1], DateStyle.YYYY_MM_DD);
            if (summaryDateStart == null || summaryDateEnd == null || DateUtils.getIntervalDays(summaryDateStart, summaryDateEnd) >= MAX_INTERVAL_DAYS) {
                log.warn("日期转换失败或起止日期超过7天");
                throw new Exception("日期转换失败或起止日期超过7天");
            }
            summaryDateList.add(summaryDateStart);
            summaryDateList.add(summaryDateEnd);
        } catch (Exception ex) {
            log.warn("对账日期非法", ex);
            throw new CjjClientException(ErrorResponse.REQ_PARAM_ERROR_CODE, ex.getMessage());
        }
        return summaryDateList;
    }

    /**
     * 查询差异明细
     *
     * @param reconDate 对账日期
     * @param bank      资金方
     * @param reconType 对账类型
     * @return 返回差异明细
     */
    public PageInfo<ReconDiffLogBo> queryDiffDetail(String reconDate, String bank, String reconType, Integer pageNum, Integer pageSize) {
        Date newReconDate = DateUtils.stringToDate(reconDate);
        if (StringUtils.isBlank(reconDate) || newReconDate == null || StringUtils.isBlank(reconType)) {
            log.warn("请求参数非法");
            throw new CjjClientException(ErrorResponse.REQ_PARAM_ERROR_CODE, ErrorResponse.REQ_PARAM_ERROR_MSG);
        }
        ReconciliationDifLogExample example = new ReconciliationDifLogExample();
        example.createCriteria().andReconDateEqualTo(newReconDate).andChannelEqualTo(bank).andTradeTypeEqualTo(reconType)
                .andTypeIn(Arrays.asList(ReconDiffEnum.AMOUNT_DIF.getCode(), ReconDiffEnum.STATUS_DIF.getCode()));

        PageHelper.startPage(pageNum, pageSize);
        List<ReconciliationDifLog> difLogList = difLogMapper.selectByExample(example);
        PageInfo pageInfo = new PageInfo<>(difLogList);
        checkStageNoExist(difLogList);
        List<ReconDiffLogBo> reconDiffLogBoList = reconciliationDifLogConverter(difLogList);
        pageInfo.setList(reconDiffLogBoList);
        return pageInfo;
    }

    private void checkStageNoExist(List<ReconciliationDifLog> difLogList){
        try {
            for(ReconciliationDifLog difLog : difLogList){
                String bankOriginalData = difLog.getBankOriginalData();
                if(StringUtils.isBlank(bankOriginalData)){
                    throw new CjjClientException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "暂不支持该资金方");
                }
                JSONObject bankOriginalDataJson = JSONObject.parseObject(bankOriginalData);
                String stage = bankOriginalDataJson.getString("stage");
                if(StringUtils.isBlank(stage)){
                    throw new CjjClientException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "暂不支持该资金方");
                }
            }
        } catch (Exception ex) {
            log.warn("差异明细表的BankOriginalData没有stage字段", ex);
            throw ex;
        }
    }

    /**
     * 下载指定的差异明细
     *
     * @param diffLogIds 差异明细id
     * @return 返回差异明细
     */
    public List<ReconDiffLogBo> downloadDiffDetail(List<Integer> diffLogIds) {
        ReconciliationDifLogExample example = new ReconciliationDifLogExample();
        example.createCriteria().andIdIn(diffLogIds);
        List<ReconciliationDifLog> difLogs = difLogMapper.selectByExample(example);
        return reconciliationDifLogConverter(difLogs);
    }

    private List<ReconDiffLogBo> reconciliationDifLogConverter(List<ReconciliationDifLog> difLogs) {
        List<ReconDiffLogBo> diffLogBos = new ArrayList<>();
        difLogs.forEach((e) -> {
            try {
                log.info("bankOriginalData=[{}]", e.getBankOriginalData());
                JSONObject bankOriginalDataJson = JSONObject.parseObject(e.getBankOriginalData());
                Integer stageNo = bankOriginalDataJson.getInteger("stage");
                Integer transAmount = bankOriginalDataJson.getInteger("transAmt");
                String transStatus = bankOriginalDataJson.getString("transStatus");
                String orderDate = bankOriginalDataJson.getString("transDate");
                log.info("hbStageOrderNo=[{}],stageNo=[{}]", e.getHbStageOrderNo(), stageNo);
                StagePlan stagePlan = stagePlanService.getStagePlanByStage(e.getHbStageOrderNo(), stageNo);

                ReconDiffLogBo diffLogBo = ReconDiffLogBo.builder().id(e.getId())
                        .loanReceiptNo(stagePlan.getLoanReceiptNo()).stageOrderNo(e.getHbStageOrderNo()).stageNo(stageNo)
                        .fundRepaidTime(DateUtils.dateToString(stagePlan.getFundRepaidTime(), DateStyle.YYYY_MM_DD))
                        .actualAmount(stagePlan.getActualAmount()).fundStatus(stagePlan.getFundStatus()).isMargin(stagePlan.getIsMargin())
                        .fundPreStatus(stagePlan.getFundPreStatus()).orderDate(DateUtils.stringToString(orderDate, DateStyle.YYYY_MM_DD)).transAmount(transAmount).transStatus(transStatus)
                        .createAt(DateUtils.dateToString(e.getModifiedTime(), DateStyle.YYYY_MM_DD_HH_MM_SS))
                        .tradeType(e.getTradeType()).build();
                diffLogBos.add(diffLogBo);
            } catch (Exception ex) {
                log.warn("查询差异流水id=[{}]对应的hbStageOrderNo=[{}]还款计划失败", e.getId(), e.getHbStageOrderNo(), ex);
            }
        });
        return diffLogBos;
    }

    /**
     * 根据上传的文件更新还款计划，同时根据diffLogIds检查文件中的id是否匹配一致
     *
     * @param fileName   文件名
     * @return 返回更新还款计划的结果
     */
    public CommonResult updateStagePlan(String fileName) {
        log.info("方法updateStagePlan入参 updateStagePlan=[{}]", fileName);
        CommonResult commonResult = new CommonResult();
        commonResult.setStatus(StatusEnum.FAIL);

        try {
            List<String> content = s3FileTransferService.downloadList(fileName, "UTF-8");
            //将文件list转成对象，然后根据订单号+期次更新
            List<StagePlan> stagePlanList = fileContent2StagePlanList(content);
            stagePlanList.forEach((e) -> {
                e.setStageOrderNo(null);
                e.setStageNo(null);
                stagePlanService.updatePlanByOrderNoAndStageNo(e, e.getStageOrderNo(), e.getStageNo());
            });
        } catch (Exception ex) {
            log.warn("根据上传文件修改还款计划失败", ex);
            commonResult.setRetMsg(ErrorResponse.UPDATE_STAGE_PLAN_FAIL);
            return commonResult;
        }
        commonResult.setStatus(StatusEnum.SUCCESS);
        return commonResult;
    }

    private List<StagePlan> fileContent2StagePlanList(List<String> content) {
        List<StagePlan> stagePlanList = new ArrayList<>();
        content.stream().skip(1).forEach((line) -> {
            log.info("待转换的行内容 line=[{}]", line);
            String[] lineArr = StringUtils.deleteWhitespace(line).split(",");
            StagePlan stagePlan = new StagePlan();
            stagePlan.setStageOrderNo(lineArr[1]);
            stagePlan.setStageNo(Integer.parseInt(lineArr[2]));
            // 可以修改的字段是：对资结算日，还呗金额，对资状态，代偿标记，回购标记
            stagePlan.setFundRepaidTime(DateUtils.stringToDate(lineArr[3], DateStyle.YYYY_MM_DD));
            stagePlan.setActualAmount(Integer.parseInt(lineArr[4]));
            stagePlan.setFundStatus(lineArr[5]);
            if(StringUtils.isNotBlank(lineArr[6])){
                stagePlan.setIsMargin("1".equals(lineArr[6]) || "true".equalsIgnoreCase(lineArr[6]));
            }
            if(StringUtils.isNotBlank(lineArr[7])){
                stagePlan.setFundPreStatus(lineArr[7]);
            }
            stagePlanList.add(stagePlan);
        });
        return stagePlanList;
    }

    /**
     * 检查上传的csv文件的内容格式，并且在数据库是否存在
     * 11个字段，逗号分隔
     * 页面选中的差异明细diffLogIds必须与文件内的一致
     *
     * @param fileName   文件名
     * @param diffLogIds 差异文件流水ID
     * @return 返回检查结果是否正确
     */
    public CommonResult checkFileFormat(String fileName, List<Integer> diffLogIds, String fileContent) {
        log.info("方法checkFileFormat入参 fileName=[{}] diffLogIds=[{}]", fileName, diffLogIds);
        CommonResult commonResult = new CommonResult();
        commonResult.setStatus(StatusEnum.FAIL);
        commonResult.setRetMsg("文件内容格式存在问题");
        try {
            List<String> lines = Arrays.asList(StringUtils.split(fileContent, IOUtils.LINE_SEPARATOR));
            List<Integer> diffLogIdsOfFile = new ArrayList<>();
            if (fileContentValidate(diffLogIds, lines, diffLogIdsOfFile)) {
                return commonResult;
            }

            //判断差异流水id是否真实存在
            ReconciliationDifLogExample example = new ReconciliationDifLogExample();
            example.createCriteria().andIdIn(diffLogIds);
            List<ReconciliationDifLog> difLogs = difLogMapper.selectByExample(example);
            if (difLogs == null || difLogs.size() != diffLogIds.size()) {
                commonResult.setRetMsg("文件中的差异流水id不存在");
                return commonResult;
            }

            String realFileName = new StringBuilder().append(String.format(S3_DIF_FIX_PATH, DateUtils.dateToString(new Date(), DateStyle.YYYYMMDD))).append("/")
                    .append(fileName).append(UuidUtils.getUuid()).append(FILE_SUFFIX_WITH_DOT).toString();
            boolean uploadResult = s3FileTransferService.uploadStrings(realFileName, FILE_SUFFIX, fileContent);
            log.info("realFileName=[{}] uploadResult=[{}]", realFileName, uploadResult);
            if (uploadResult) {
                commonResult.setStatus(StatusEnum.SUCCESS);
                commonResult.setRetMsg(realFileName);
                //需要将差异明细推给bpm
                commonResult.setResult(reconciliationDifLogConverter(difLogs));
            } else {
                commonResult.setRetMsg("文件上传S3失败");
            }
        } catch (Exception ex) {
            log.warn("文件格式不正确，校验不通过", ex);
        }
        return commonResult;
    }

    private boolean fileContentValidate(List<Integer> diffLogIds, List<String> lines, List<Integer> diffLogIdsOfFile) {
        CommonResult commonResult = new CommonResult();
        commonResult.setStatus(StatusEnum.FAIL);
        commonResult.setRetMsg("文件内容格式存在问题");
        for (int index = 1; index < lines.size(); index++) {
            log.info("检查行line=[{}]的格式", lines.get(index));
            String[] fields = lines.get(index).split(",");
            if (fields.length != 11) {
                return true;
            }
            for(int k=0; k<fields.length; k++){
                if(k == 7){
                    continue;
                }
                if(StringUtils.isNotBlank(fields[6]) && !StringUtils.equalsAny(fields[6], "1", "0")){
                    return true;
                }
                if (StringUtils.isBlank(fields[0])) {
                    return true;
                }
            }
            //检查期次是否为数字
            Integer.parseInt(fields[2]);
            //检查对资结算日格式是否正确
            DateUtils.stringToDate(fields[3], DateStyle.YYYY_MM_DD);
            //检查还呗金额是否为数字
            Integer.parseInt(fields[4]);
            diffLogIdsOfFile.add(Integer.parseInt(fields[0]));
        }

        log.info("检查提交的差异流水ID和上传文件中的是否一致：diffLogIds=[{}] diffLogIdsOfFile=[{}]", diffLogIds, diffLogIdsOfFile);
        if (!CollectionUtils.isEqualCollection(diffLogIds, diffLogIdsOfFile)) {
            commonResult.setRetMsg("提交的差异流水ID和上传文件中的不一致");
            return true;
        }
        return false;
    }

    /**
     * 统计差异明细的数量
     * @param reconType
     * @param reconDate
     * @return
     */
    public CommonResult countDiffLog(String reconType, String reconDate) {
        ReconciliationDifLogExample example = new ReconciliationDifLogExample();
        example.createCriteria().andTradeTypeEqualTo(reconType).andReconDateEqualTo(DateUtils.stringToDate(reconDate)).andTypeIn(Arrays.asList(ReconDiffEnum.AMOUNT_DIF.name(), ReconDiffEnum.STATUS_DIF.name()));
        int count = difLogMapper.countByExample(example);
        CommonResult result = new CommonResult();
        result.setStatus(StatusEnum.SUCCESS);
        result.setResult(count);
        return result;
    }

}
