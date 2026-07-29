package cn.caijiajia.fundcore.service.recon.file.parser.compensatory.impl;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.service.recon.file.parser.repay.impl.AbstractRepayResultAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;


/**
 * 兴业代偿代偿文件解析
 *
 * @author zengxiaojie
 */
@Slf4j
@Service(value = "xyxjCompensatoryAnalysisService")
public class XyxjCompensatoryAnalysisService extends AbstractRepayResultAnalysisService implements IAnalysisService {

    private static final String split = "^?";


    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        try (Scanner scanner = new Scanner(fileStr)) {
            List<JSONObject> list = new ArrayList<>();
            while (scanner.hasNextLine()) {
                String str = scanner.nextLine();
                if (!Strings.isNullOrEmpty(str)) {
                    List<String> context = Lists.newArrayList(Splitter.on(split).split(str));
                    //代偿日期
                    String transDt = DateUtils.stringToString(context.get(6), DateStyle.YYYY_MM_DD);
                    RepayReconInfo marginReconInfo = RepayReconInfo.builder()
                            .transStatus(TransResultStatus.SUCCESS)
                            .transId(context.get(1))
                            .stage(context.get(8))
                            .reconType(ReconType.MARGIN.toString())
                            .totalAmount(new BigDecimal(context.get(7)).multiply(new BigDecimal(100)))
                            .actualRepaidPrincipal(new BigDecimal(context.get(9)).multiply(new BigDecimal(100)).intValue())
                            .actualRepaidInterest(new BigDecimal(context.get(10)).multiply(new BigDecimal(100)).intValue())
                            .actualRepaidPenalty(new BigDecimal(context.get(12)).multiply(new BigDecimal(100)).intValue())
                            .transDate(transDt)
                            .originData(str)
                            .build();

                    // 只存在期供代偿
                    list.add(JSONObject.parseObject(JSONObject.toJSONString(marginReconInfo)));
                }
            }
            return list;
        } catch (Exception e) {
            log.warn("xyxj代偿对账文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }

}
