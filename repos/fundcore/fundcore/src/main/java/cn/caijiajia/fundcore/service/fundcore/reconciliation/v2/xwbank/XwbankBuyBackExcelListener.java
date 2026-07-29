package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.xwbank;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.constant.*;
import cn.caijiajia.bankgateway.common.msg.CompensateIncomeMsg;
import cn.caijiajia.bankgateway.common.req.AccountTradeReq;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.bo.reconciliation.XwyhExcelPropertyIndexModel;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BuybackTagEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.ClearingRepayReconAgentAdapter;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loanutil.enums.IncomeTradeType;
import cn.caijiajia.loanutil.enums.TradeTypeEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.ContractConstant.HUNDRED;
import static cn.caijiajia.fundcore.constant.ReconciliationConstant.PARTITION;
import static cn.caijiajia.fundcore.constant.ReconciliationConstant.TYPE_COMPENSATORY;

/**
 * 新网银行回购Excel处理listener
 */
@Slf4j
public class XwbankBuyBackExcelListener extends AnalysisEventListener {


    private XwbankBuyBackFileParseService xwbankBuyBackFileParseService;

    @Autowired
    private S3Service s3Service;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bankgatewayBucket;



    public XwbankBuyBackExcelListener(XwbankBuyBackFileParseService xwbankBuyBackFileParseService,S3Service s3Service, String bankgatewayBucket) {
        this.xwbankBuyBackFileParseService = xwbankBuyBackFileParseService;
        this.s3Service = s3Service;
        this.bankgatewayBucket = bankgatewayBucket;

    }

    @Override
    public void invoke(Object object, AnalysisContext analysisContext) {
        log.info("新网银行回购对账，对账行内容:{}", JSON.toJSONString(object));
        XwyhExcelPropertyIndexModel model = (XwyhExcelPropertyIndexModel) object;
        writeDataToTmpFile(model, (Date) analysisContext.getCustom());
    }

    private void writeDataToTmpFile(XwyhExcelPropertyIndexModel xwyhExcelPropertyIndexModel, Date orderDate) {
        String dateStr = DateUtils.dateToString(orderDate, DateStyle.YYYYMMDD);
        try (Writer writer = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(XwbankCompensatoryService.TMP_DIR + dateStr + "/" + dateStr, true), StandardCharsets.UTF_8))) {
            writer.write(appendProprety(xwyhExcelPropertyIndexModel));
            writer.write(System.getProperty("line.separator"));
            writer.flush();
        } catch (Exception e) {
            log.warn("新网银行代偿文件写入到临时文件异常", e);
        }
    }

    private String appendProprety(XwyhExcelPropertyIndexModel xwyhExcelPropertyIndexModel) {
        return xwyhExcelPropertyIndexModel.getSeqNo() + PARTITION +
                xwyhExcelPropertyIndexModel.getUserName() + PARTITION +
                xwyhExcelPropertyIndexModel.getUserIdNo() + PARTITION +
                xwyhExcelPropertyIndexModel.getUserGroup() + PARTITION +
                xwyhExcelPropertyIndexModel.getParOrderNo() + PARTITION +
                xwyhExcelPropertyIndexModel.getLoanNo() + PARTITION +
                xwyhExcelPropertyIndexModel.getMerchantId() + PARTITION +
                xwyhExcelPropertyIndexModel.getLoanAmount() + PARTITION +
                xwyhExcelPropertyIndexModel.getLoanDate() + PARTITION +
                xwyhExcelPropertyIndexModel.getTermUnit() + PARTITION +
                xwyhExcelPropertyIndexModel.getCurrentTerm() + PARTITION +
                xwyhExcelPropertyIndexModel.getCompSum() + PARTITION +
                xwyhExcelPropertyIndexModel.getCompPrincipal() + PARTITION +
                xwyhExcelPropertyIndexModel.getCompInterest() + PARTITION +
                xwyhExcelPropertyIndexModel.getCompPenaltyInterest() + PARTITION +
                xwyhExcelPropertyIndexModel.getCompPenaltyFee() + PARTITION +
                xwyhExcelPropertyIndexModel.getCompServiceFee() + PARTITION +
                xwyhExcelPropertyIndexModel.getCompDate() + PARTITION +
                xwyhExcelPropertyIndexModel.getCompMode() + PARTITION +
                xwyhExcelPropertyIndexModel.getComment();
    }



    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {
        Date date = (Date) analysisContext.getCustom();
        String dateStr = DateUtils.dateToString(date, DateStyle.YYYYMMDD);
        uploadFileToS3(dateStr);
    }

    private void uploadFileToS3(String dateStr) {
        String tmpFile = XwbankCompensatoryService.TMP_DIR + dateStr + "/" + dateStr;
        File file = new File(tmpFile);
        s3Service.uploadFile(bankgatewayBucket, String.format(ReconciliationConstant.RECONCILIATION_PATH, "XWBANK") + File.separator + TYPE_COMPENSATORY, file);
    }



}
