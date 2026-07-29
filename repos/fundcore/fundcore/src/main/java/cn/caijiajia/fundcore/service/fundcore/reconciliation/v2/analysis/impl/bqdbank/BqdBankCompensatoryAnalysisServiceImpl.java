package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.bqdbank;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.MarginReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.context.SpringApplicationContextManager;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.fundcore.util.SampleUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * 青岛银行新系统代偿对账分析类
 * @author wangyue
 */
@Slf4j
@Service(value = "bqdbankCompensatoryAnalysisService")
public class BqdBankCompensatoryAnalysisServiceImpl implements IAnalysisService {

    /**
     * 竖线|分隔符
     */
    private static final String SEPARATOR_SYMBOL = "\\|";

    /**
     * 代偿对账成功
     * O-表示成功，非O表示失败   大写字母O
     */
    private static final String COMPENSATORY_RECON_SUCCESS = "O";

    /**
     * 对资方的代偿对账文件进行解析，资方字段说明如下：
     *
     * 0    TRADATE             交易日期    YYYYMMDD
     * 1    ACCTNO              贷款账户
     * 2    PARTNERPUTOUTNO     合作方放款流水
     * 3    DcBUSINESSSUM       代偿金额    (15,2)
     * 4    DcBANLANCE          本金代偿金额
     * 5    DcINT               利息代偿金额
     * 6    DcFINT              罚息代偿金额
     * 7    DEBITTYPE           扣款代码
     * 8    DEBITSTATUS         扣款状态
     * 9    BIZDATE             时间
     * 10   CORELOANTYPE        线上贷款类型
     */
    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        log.info("BqdBankCompensatoryAnalysisServiceImpl#parseFile入参fileStr=[{}] type=[{}]", fileStr, type);
        try (Scanner scanner = new Scanner(fileStr)) {
            List<JSONObject> list = new ArrayList<>();
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                log.info("BqdBankCompensatoryAnalysisServiceImpl#parseFile#line=[{}]", line);
                if (StringUtils.isNotBlank(line)) {
                    String[] context = line.split(SEPARATOR_SYMBOL);

                    //银行代偿失败的不处理
                    if (!COMPENSATORY_RECON_SUCCESS.equals(context[8])) {
                        log.info("bizSerial=[{}]对应的订单，资方返回扣款状态DEBITSTATUS=[{}]，不做处理，continue", context[2], context[8]);
                        continue;
                    }

                    MarginReconInfo marginReconInfo = MarginReconInfo.builder().transStatus(TransResultStatus.SUCCESS)
                            .transId(context[2])
                            .reconType(ReconType.MARGIN.toString())
                            .transAmt(new BigDecimal(MoneyUtil.yuan2Fen(new BigDecimal(context[3]))))
                            .actualRepaidPrincipal(MoneyUtil.yuan2Fen(context[4]))
                            .actualRepaidInterest(MoneyUtil.yuan2Fen(context[5]))
                            .actualRepaidPenalty(MoneyUtil.yuan2Fen(context[6]))
                            .transDate(context[0])
                            .originData(line)
                            .build();

                    list.add(JSON.parseObject(JSON.toJSONString(marginReconInfo)));
                }
            }
            log.info("BqdBankCompensatoryAnalysisServiceImpl#parseFile出参list=[{}]", JSON.toJSONString(list));
            executeSample(list, fileStr, type, 50);
            return list;
        } catch (Exception e) {
            log.warn("对账文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }

    /**
     * 抽样对比脚本前后的代偿对账文件解析后的数据是否一致，稳定后删除这块代码
     */
    private void executeSample(List<JSONObject> originList, String fileStr, String type, Integer printNum) {
        try {
            IAnalysisService service = SpringApplicationContextManager.getGroovyTargetService(IAnalysisService.class, BankEnum.BQDBANK, type);
            if (service == null) {
                log.warn("做代偿对账文件解析的抽样对比时没有找到合适的IAnalysisService");
                return;
            }
            List<JSONObject> targetList = service.parseFile(fileStr, type);
            if (originList.size() < printNum || targetList.size() < printNum) {
                log.info("BqdBankCompensatoryAnalysisServiceImpl.executeSample.originList=[{}]", JSON.toJSONString(originList));
                log.info("BqdBankCompensatoryAnalysisServiceImpl.executeSample.targetList=[{}]", JSON.toJSONString(targetList));
                return;
            }

            //固定抽样40条
            int sampleTotal = 40;
            int max = Math.min(originList.size(), targetList.size());
            List<Integer> sampleIndexList = SampleUtils.getRandomId(0, max, sampleTotal);
            for (Integer index : sampleIndexList) {
                log.info("BqdBankCompensatoryAnalysisServiceImpl.executeSample.originList[{}]=[{}]", index, JSON.toJSONString(originList.get(index)));
                log.info("BqdBankCompensatoryAnalysisServiceImpl.executeSample.targetList[{}]=[{}]", index, JSON.toJSONString(targetList.get(index)));
            }
        }catch (Exception ex){
            log.warn("BqdBankCompensatoryAnalysisServiceImpl执行抽样发生异常executeSample", ex);
        }
    }
}
