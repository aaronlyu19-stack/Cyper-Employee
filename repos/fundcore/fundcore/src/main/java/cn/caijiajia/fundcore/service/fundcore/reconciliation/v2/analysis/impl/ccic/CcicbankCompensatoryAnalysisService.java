package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.ccic;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.stageplan.ReconStagePlanBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.util.MoneyUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/***
 * 大地保险理赔对账文件解析
 */
@Slf4j
@Service(value = "ccicbankCompensatoryAnalysisService")
public class CcicbankCompensatoryAnalysisService implements IAnalysisService {

    /***
     * 大地保险还款对账文件解析
     * @param fileStr
     * @param type
     * @return
     */
    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        try (Scanner scanner = new Scanner(fileStr)) {
            List<JSONObject> list = new ArrayList<>();
            while (scanner.hasNextLine()) {
                String str = scanner.nextLine();
                if (!Strings.isNullOrEmpty(str)) {
                    String[] context = str.split("\\|");
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("transId", context[0]);
                    ReconStagePlanBo planBo = new ReconStagePlanBo();
                    List<cn.caijiajia.loanutil.bo.BankStagePlanBo.BalanceItem> componentsList = new ArrayList<>();
                    componentsList.add(cn.caijiajia.loanutil.bo.BankStagePlanBo.BalanceItem.builder().amount(MoneyUtil.yuan2Fen(new BigDecimal(context[5]).add(new BigDecimal(context[17])))).type("PRINCIPAL").build());
                    componentsList.add(cn.caijiajia.loanutil.bo.BankStagePlanBo.BalanceItem.builder().amount(MoneyUtil.yuan2Fen(new BigDecimal(context[6]).add(new BigDecimal(context[18])))).type("FEE").build());
                    componentsList.add(cn.caijiajia.loanutil.bo.BankStagePlanBo.BalanceItem.builder().amount(MoneyUtil.yuan2Fen(new BigDecimal(context[9]).add(new BigDecimal(context[21])))).type("WARRANTY_FEE").build());
                    componentsList.add(cn.caijiajia.loanutil.bo.BankStagePlanBo.BalanceItem.builder().amount(MoneyUtil.yuan2Fen(new BigDecimal(context[7]).add(new BigDecimal(context[19])))).type("INTEREST").build());
                    componentsList.add(cn.caijiajia.loanutil.bo.BankStagePlanBo.BalanceItem.builder().amount(MoneyUtil.yuan2Fen(new BigDecimal(context[8]).add(new BigDecimal(context[20])))).type("COMPOUND_INTEREST").build());
                    componentsList.add(cn.caijiajia.loanutil.bo.BankStagePlanBo.BalanceItem.builder().amount(MoneyUtil.yuan2Fen(new BigDecimal(context[10]))).type("LATE_FEE").build());
                    List<cn.caijiajia.loanutil.bo.BankStagePlanBo.BalanceItem> realComponentsList = new ArrayList<>();
                    realComponentsList.add(cn.caijiajia.loanutil.bo.BankStagePlanBo.BalanceItem.builder().amount(MoneyUtil.yuan2Fen(new BigDecimal(context[17]).add(new BigDecimal(context[11])))).type("PRINCIPAL").build());
                    realComponentsList.add(cn.caijiajia.loanutil.bo.BankStagePlanBo.BalanceItem.builder().amount(MoneyUtil.yuan2Fen(new BigDecimal(context[18]).add(new BigDecimal(context[12])))).type("FEE").build());
                    realComponentsList.add(cn.caijiajia.loanutil.bo.BankStagePlanBo.BalanceItem.builder().amount(MoneyUtil.yuan2Fen(new BigDecimal(context[21]).add(new BigDecimal(context[15])))).type("WARRANTY_FEE").build());
                    realComponentsList.add(cn.caijiajia.loanutil.bo.BankStagePlanBo.BalanceItem.builder().amount(MoneyUtil.yuan2Fen(new BigDecimal(context[19]).add(new BigDecimal(context[13])))).type("INTEREST").build());
                    realComponentsList.add(cn.caijiajia.loanutil.bo.BankStagePlanBo.BalanceItem.builder().amount(MoneyUtil.yuan2Fen(new BigDecimal(context[20]).add(new BigDecimal(context[14])))).type("COMPOUND_INTEREST").build());
                    realComponentsList.add(cn.caijiajia.loanutil.bo.BankStagePlanBo.BalanceItem.builder().amount(MoneyUtil.yuan2Fen(new BigDecimal(context[16]))).type("LATE_FEE").build());
                    planBo.setComponents(componentsList);
                    planBo.setRealComponents(realComponentsList);
                    planBo.setPrincipal(MoneyUtil.yuan2Fen(new BigDecimal(context[5]).add(new BigDecimal(context[17]))));
                    jsonObject.put("stagePlan", JSON.toJSONString(planBo));
                    list.add(jsonObject);
                }
            }
            return list;
        } catch (Exception e) {
            log.warn("理赔对账文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }
}
