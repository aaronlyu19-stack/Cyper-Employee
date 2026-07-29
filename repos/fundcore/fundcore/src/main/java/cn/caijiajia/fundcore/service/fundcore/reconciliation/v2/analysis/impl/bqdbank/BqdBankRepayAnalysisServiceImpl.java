package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.bqdbank;

import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.context.SpringApplicationContextManager;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.ReconTypeEnum;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.fundcore.util.SampleUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * 青岛银行新系统还款对账分析类
 *
 * @author wangyue
 */
@Slf4j
@Service("bqdbankRepayAnalysisService")
public class BqdBankRepayAnalysisServiceImpl implements IAnalysisService {
    @Resource
    private StagePlanService stagePlanService;
    @Resource
    private TransLogMapper transLogMapper;

    /**
     * 资方还款对账文件解析
     * 字段说明：
     * 0    SerialNo            交易流水号       扣款文件流水号
     * 1    PayDate             还款日期         YYYYMMDD
     * 2    DuebillSerialNo     借据编号
     * 3    PayTimes            还款期数
     * 4    PayTransType        还款交易类型      0 正常还款   1 提前还款   2 逾期还款   3 代偿
     * 5    PayAccountNo        还款账号
     * 6    BusinessSum         本金             (20,2)
     * 7    InterestSum         利息             (20,2)
     * 8    InterestSum2        罚息             (20,2)
     * 9    PayBackSum          还款总额          (20,2)
     * 10   TranStatus          交易状态          AA-成功   AB-失败
     */
    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        log.info("BqdBankRepayAnalysisServiceImpl#parseFile入参fileStr=[{}] type=[{}]", fileStr, type);
        List<JSONObject> lists = new ArrayList<>();
        try (Scanner scanner = new Scanner(fileStr)) {
            while (scanner.hasNextLine()) {
                // 读取每条数据
                String originData = scanner.nextLine();
                log.info("BqdBankRepayAnalysisServiceImpl#parseFile#originData=[{}]", originData);
                if (StringUtils.isBlank(originData)) {
                    log.warn("空白行，直接忽略");
                    continue;
                }
                // 拆分字符串
                String[] lineArr = originData.split("\\|");
                TransLogExample transLogExample = new TransLogExample();
                transLogExample.createCriteria().andParentSerialEqualTo(lineArr[2])
                        .andTransTypeEqualTo("PROFIT");
                transLogExample.setOrderByClause(" id desc ");
                List<TransLog> transLogList = transLogMapper.selectByExample(transLogExample);
                if (CollectionUtils.isEmpty(transLogList)) {
                    log.warn("青岛银行新系统还款对账文件中该交易流水号parentSerial=[{}]不存在", lineArr[2]);
                    continue;
                }

                RepayReconInfo repayReconInfo;
                int totalAmt = new BigDecimal(lineArr[9]).multiply(new BigDecimal(100)).intValue();
                TransResultStatus transStatus = "AA".equals(lineArr[10]) ? TransResultStatus.SUCCESS : TransResultStatus.FAILED;
                if(transStatus.equals(TransResultStatus.SUCCESS)){
                    //正常还款
                    if ("0".equals(lineArr[4]) || "2".equals(lineArr[4]) || "3".equals(lineArr[4])) {
                        repayReconInfo = generateRepayReconInfo(lineArr[2], ReconTypeEnum.REPAY.name(), transLogList.get(0).getBeginStage(), lineArr, originData, totalAmt, transStatus);
                        lists.add(JSON.parseObject(JSON.toJSONString(repayReconInfo)));
                    }
                    //提前结清
                    else if ("1".equals(lineArr[4])) {
                        List<Integer> stageNoList = IntStream.range(transLogList.get(0).getBeginStage(), transLogList.get(0).getEndStage() + 1).boxed().collect(Collectors.toList());
                        int fundFirstStageAmount = totalAmt;
                        for (Integer stageNo : stageNoList) {
                            if(stageNo.equals(transLogList.get(0).getBeginStage())){
                                continue;
                            }
                            StagePlan stagePlan = stagePlanService.getStagePlanByLoanReceiptNo(lineArr[2], stageNo);
                            repayReconInfo = generateAheadRepayReconInfo(stageNo, lineArr, originData, null, transStatus,stagePlan);
                            lists.add(JSON.parseObject(JSON.toJSONString(repayReconInfo)));
                            fundFirstStageAmount = fundFirstStageAmount - stagePlan.getPrincipal();
                        }
                        StagePlan stagePlan = stagePlanService.getStagePlanByLoanReceiptNo(lineArr[2], transLogList.get(0).getBeginStage());
                        repayReconInfo = generateAheadRepayReconInfo(transLogList.get(0).getBeginStage(), lineArr, originData, fundFirstStageAmount, transStatus,stagePlan);
                        lists.add(JSON.parseObject(JSON.toJSONString(repayReconInfo)));
                    } else {
                        throw new CjjClientException(ErrorResponse.SYSTEM_ERROR_CODE, "资方还款对账文件中的还款交易类型未知，无法处理");
                    }
                }

                //将资方对账文件结果更新到transLog中
                TransLog transLog = new TransLog();
                transLog.setTransSerial(transLogList.get(0).getTransSerial());
                transLog.setResult(transStatus.name());
                transLog.setAmount(totalAmt);
                transLog.setRespCode(lineArr[10]);
                transLog.setReconState(transStatus.name());
                transLog.setUpdatedAt(new Date());
                transLog.setRespInfo(originData);
                transLogMapper.updateByPrimaryKeySelective(transLog);
            }
        } catch (Exception ex) {
            log.warn("青岛银行新系统还款对账文件解析过程中发生异常", ex);
            throw new CjjClientException(ErrorResponse.SYSTEM_ERROR_CODE, "青岛银行新系统还款对账文件解析过程中发生异常");
        }
        log.info("BqdBankRepayAnalysisServiceImpl#parseFile出参fileStr=[{}] type=[{}] lists=[{}]", fileStr, type, JSON.toJSONString(lists));
        executeSample(lists, fileStr, type, 50);
        return lists;
    }

    /**
     * 将还款对账文件解析成还款对账对象
     */
    private RepayReconInfo generateRepayReconInfo(String loanReceiptNo, String type, Integer stageNo,
                                                  String[] lineArr, String line, Integer totalAmt, TransResultStatus transResultStatus) {
        return RepayReconInfo.builder().transId(loanReceiptNo)
                .reconType(type).stage(String.valueOf(stageNo)).transDate(lineArr[1])
                .totalAmount(new BigDecimal(totalAmt))
                .transStatus(transResultStatus)
                .actualRepaidPrincipal(MoneyUtil.yuan2Fen(lineArr[6]))
                .actualRepaidInterest(MoneyUtil.yuan2Fen(lineArr[7]))
                .actualRepaidPenalty(MoneyUtil.yuan2Fen(lineArr[8]))
                .originData(line).build();
    }

    /**
     * 将还款对账文件解析成还款对账对象
     */
    private RepayReconInfo generateAheadRepayReconInfo(Integer stageNo,
                                                  String[] lineArr, String line, Integer totalAmt, TransResultStatus transResultStatus,StagePlan stagePlan) {
        return RepayReconInfo.builder().transId(lineArr[2])
                .reconType(ReconTypeEnum.REPAY.name())
                .stage(String.valueOf(stageNo)).transDate(lineArr[1])
                .totalAmount(new BigDecimal(totalAmt == null ? stagePlan.getPrincipal() : totalAmt))
                .transStatus(transResultStatus)
                .actualRepaidPrincipal(stagePlan.getPrincipal())
                .actualRepaidInterest(totalAmt == null ? 0 :MoneyUtil.yuan2Fen(lineArr[7]))
                .actualRepaidPenalty(totalAmt == null ? 0 :MoneyUtil.yuan2Fen(lineArr[8]))
                .originData(line).build();
    }

    /**
     * 抽样对比脚本前后的还款对账文件解析后的数据是否一致，稳定后删除这块代码
     */
    private void executeSample(List<JSONObject> originList, String fileStr, String type, Integer printNum) {
        try {
            IAnalysisService service = SpringApplicationContextManager.getGroovyTargetService(IAnalysisService.class, BankEnum.BQDBANK, type);
            if (service == null) {
                log.warn("做还款对账文件解析的抽样对比时没有找到合适的IAnalysisService");
                return;
            }
            List<JSONObject> targetList = service.parseFile(fileStr, type);
            if (originList.size() < printNum || targetList.size() < printNum) {
                log.info("BqdBankRepayAnalysisServiceImpl.executeSample.originList=[{}]", JSON.toJSONString(originList));
                log.info("BqdBankRepayAnalysisServiceImpl.executeSample.targetList=[{}]", JSON.toJSONString(targetList));
                return;
            }

            //固定抽样40条
            int sampleTotal = 40;
            int max = Math.min(originList.size(), targetList.size());
            List<Integer> sampleIndexList = SampleUtils.getRandomId(0, max, sampleTotal);
            for (Integer index : sampleIndexList) {
                log.info("BqdBankRepayAnalysisServiceImpl.executeSample.originList[{}]=[{}]", index, JSON.toJSONString(originList.get(index)));
                log.info("BqdBankRepayAnalysisServiceImpl.executeSample.targetList[{}]=[{}]", index, JSON.toJSONString(targetList.get(index)));
            }
        }catch (Exception ex){
            log.warn("BqdBankRepayAnalysisServiceImpl执行抽样发生异常executeSample", ex);
        }
    }
}
