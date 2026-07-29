package cn.caijiajia.fundcore.service.recon.file.parser.compensatory.impl;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.service.recon.file.parser.repay.impl.AbstractRepayResultAnalysisService;
import cn.caijiajia.fundcore.util.CzbankFileUtil;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;


/**
 * 稠州代偿文件解析
 *
 * @author liuchenglong
 * @date 2022/01/17/5:53 下午
 */
@Slf4j
@Service(value = "czbankCompensatoryAnalysisService")
public class CzbankCompensatoryAnalysisService extends AbstractRepayResultAnalysisService implements IAnalysisService {

    /**
     * 1.支付记账日期	2.银行交易柜员号	3.银行流水号	4.支付流水号	5.合作方请求流水号	 6.网贷平台记账日期 7.网贷平台交易流水号	8.代扣币种	9.逾期天数
     * 10.代偿本金	11.代偿利息	12.代偿罚息	13.代偿复利	14.代偿总金额	15.期数	16.交易类型	17.交易状态	18.交易备注	19.订单返回码	 20.合同号	21.预留字段	22.借据号
     * 以上各字段对应长度
     */
    private static final List<Integer> LENGTHS = Lists.newArrayList(8, 32, 36, 36, 36, 8, 36, 3, 12, 12, 12, 12, 12, 12, 8, 2, 1, 64, 10, 32, 168, 32);
    private static final String SUCCESS = "S";


    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        try (Scanner scanner = new Scanner(fileStr)) {
            List<JSONObject> list = new ArrayList<>();
            while (scanner.hasNextLine()) {
                String str = scanner.nextLine();
                if (!Strings.isNullOrEmpty(str)) {
                    List<String> context = CzbankFileUtil.substring(LENGTHS, str);
                    String status = context.get(16);
                    // 交易状态(代偿状态)： S-成功 F-失败  E-支付失败 P-处理中
                    if (!Objects.equals(status, SUCCESS)) {
                        continue;
                    }
                    //代偿日期
                    String transDt = DateUtils.stringToString(context.get(0), DateStyle.YYYY_MM_DD);
                    RepayReconInfo marginReconInfo = RepayReconInfo.builder()
                            .transStatus(TransResultStatus.SUCCESS)
                            .transId(context.get(21))
                            .stage(String.valueOf(context.get(14)))
                            .reconType(ReconType.MARGIN.toString())
                            .totalAmount(new BigDecimal(context.get(13)))
                            .actualRepaidPrincipal(Integer.valueOf(context.get(9)))
                            .actualRepaidInterest(Integer.valueOf(context.get(10)))
                            .actualRepaidPenalty(Integer.valueOf(context.get(11)))
                            .transDate(transDt)
                            .originData(str)
                            .build();

                    // 只存在期供代偿
                    list.add(JSONObject.parseObject(JSONObject.toJSONString(marginReconInfo)));
                }
            }
            return list;
        } catch (Exception e) {
            log.warn("锡商new代偿对账文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }

}
