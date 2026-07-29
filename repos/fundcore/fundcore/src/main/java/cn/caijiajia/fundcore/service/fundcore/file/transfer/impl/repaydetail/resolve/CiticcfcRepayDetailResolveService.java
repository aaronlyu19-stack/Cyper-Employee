package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repaydetail.resolve;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.configuration.FileTransferConfigs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

/**
 * @Author huangshimin
 * @Date 2019-08-28 19:15
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(BankEnum.CITICCFC)
public class CiticcfcRepayDetailResolveService implements IRepayDetailResolveService {

    private static final String D_BATCH_RESULT_FILE = "d.citiccfc.batchresultfile";

    @Autowired
    protected FileTransferConfigs fileTransferConfigs;
    @Autowired
    private TransLogMapper transLogMapper;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private CommonService commonService;

    /**
     * @param execDt
     * @return
     */
    @Override
    public List<String> getStagePlans(Date execDt) {
        try {
            List<String> stagePlans = Lists.newArrayList();
            String dateStr = fileTransferConfigs.getCiticcfcAfreshDate().get(D_BATCH_RESULT_FILE);
            String nowDate = StringUtils.isNotBlank(dateStr) ? dateStr : DateUtils.dateToString(DateTime.now().minusDays(1).toDate(), "yyyyMMdd");
            String path = "citiccfc/repay/" + nowDate + "/LM_ATPY_DETAL_" + nowDate + "_RTN.txt";

            String fileStr = commonService.findFileStr(path);
            stagePlans.addAll(parseBatchResultFile(fileStr));

            TransLogExample transLogExample = new TransLogExample();
            transLogExample.createCriteria().andMerchDateEqualTo(new DateTime(execDt).withTimeAtStartOfDay().toDate())
                    .andResultEqualTo(StatusEnum.SUCCESS.name())
                    .andTransTypeEqualTo(TransType.REPAY.name());
            List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
            if (CollectionUtils.isNotEmpty(transLogs)) {
                transLogs.forEach(log -> {
                    StageOrder order = stageOrderService.getStageOrderByStageOrderNo(log.getStageOrderNo());
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("loanNo", order.getLoanReceiptNo());
                    jsonObject.put("stageNo", log.getBeginStage());
                    stagePlans.add(JSONObject.toJSONString(jsonObject));
                });
            }
            return stagePlans;
        } catch (IOException e) {
            log.warn("批扣结果文件解析失败:", e);
            throw new CjjServerException(ErrorResponse.FILE_ERR_CODE,
                    ErrorResponse.FILE_ERR_MSG);
        }
    }

    private List<String> parseBatchResultFile(String fileStr) {
        try (Scanner in = new Scanner(fileStr.trim())) {
            List<String> list = new ArrayList<>();
            while (in.hasNextLine()) {
                String str = in.nextLine();
                String[] dataStr = str.split("\\|");
                if (StringUtils.isNotBlank(str) && "00000".equals(dataStr[6])) {
                    JSONObject batchResultFile = new JSONObject();
                    batchResultFile.put("loanNo", dataStr[2]);
                    batchResultFile.put("stageNo", dataStr[3]);
                    batchResultFile.put("repayDate", dataStr[4]);
                    batchResultFile.put("repayAmt", new BigDecimal(dataStr[5]).multiply(BigDecimal.valueOf(100)).intValue());
                    list.add(JSONObject.toJSONString(batchResultFile));
                }
            }
            return list;
        } catch (Exception e) {
            log.warn("批扣结果文件解析失败:", e);
            throw new CjjServerException(ErrorResponse.FILE_ERR_CODE,
                    ErrorResponse.FILE_ERR_MSG);
        }
    }
}
