package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.fmbank;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

@Slf4j
@Service(value = "fmbankRepayAnalysisService")
public class FmBankRepayAnalysisService implements IAnalysisService {

    private static final String split = "|";

    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        log.info("fmbank 还款对账文件解析-{}数据:{}", type, fileStr);
        try (Scanner scanner = new Scanner(fileStr)) {
            List<JSONObject> list = new ArrayList<>();
            int lineCount = 0;
            String transDate = null;
            while (scanner.hasNextLine()) {
                String curLine = scanner.nextLine();
                if (!Strings.isNullOrEmpty(curLine)) {
                    /**
                     * 第一行是统计信息，过滤掉
                     */
                    if (lineCount == 0) {
                        lineCount++;
                        continue;
                    }

                    List<String> args = Lists.newArrayList(Splitter.on(split).split(curLine));
                    if (StringUtils.isNotEmpty(args.get(24))) {
                        transDate = DateUtils.stringToString(args.get(24), DateStyle.YYYY_MM_DD);
                    } else {
                        transDate = DateUtils.dateToString(DateTime.now().plusDays(1).withTimeAtStartOfDay().toDate(), DateStyle.YYYY_MM_DD.getValue());
                    }

                    TransResultStatus status = TransResultStatus.SUCCESS;
                    String reconType = ReconType.REPAY.toString();
                    String actualLabel = ClearingRepayLabelEnum.BENEFIT.getCode();
                    if (StringUtils.isNotEmpty(args.get(16)) && "2".equals(args.get(16))) {
                        reconType = ReconType.MARGIN.toString();
                        actualLabel = ClearingRepayLabelEnum.COMPENSATORY.getCode();
                    }
                    //部分订单提前结清直接落回购标
                    if (StringUtils.isNotEmpty(args.get(16)) && "2".equals(args.get(16)) && StringUtils.isNotEmpty(args.get(7)) && "4".equals(args.get(7))) {
                        reconType = "BUYBACK";
                        actualLabel = ClearingRepayLabelEnum.BUYBACK.getCode();
                    }
                    RepayReconInfo repayReconInfo = RepayReconInfo.builder()
                            .transStatus(status)
                            .transId(args.get(0))
                            .transDate(transDate)
                            .reconType(reconType)
                            .repayNo(args.get(5))
                            .originData(curLine)
                            .repayMode(args.get(7))
                            .actualLabel(actualLabel)
                            .build();
                    list.add(JSONObject.parseObject(JSONObject.toJSONString(repayReconInfo)));
                }
            }

            return list;
        } catch (Exception e) {
            log.warn("还款对账文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }
}
