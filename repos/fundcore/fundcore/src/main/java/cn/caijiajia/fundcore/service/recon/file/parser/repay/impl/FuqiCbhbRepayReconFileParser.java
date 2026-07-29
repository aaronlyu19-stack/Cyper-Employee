package cn.caijiajia.fundcore.service.recon.file.parser.repay.impl;

import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.*;
import cn.caijiajia.fundrecon.service.database.IStageOrderAdapterService;
import cn.caijiajia.fundrecon.service.database.IStagePlanAdapterService;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.repay.IRepayReconFileParser;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * 福琪渤海还款对账
 *
 * @Author wangjingyuan
 * @Date 2020/9/15 2:53 下午
 * @Version 1.0
 **/
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.FUQICBHB)
public class FuqiCbhbRepayReconFileParser extends AbstractRepayResultAnalysisService implements IRepayReconFileParser {

    @Autowired
    private IStageOrderAdapterService stageOrderAdapterService;
    @Autowired
    private IStagePlanAdapterService stagePlanAdapterService;

    /**
     * 字符串格式：
     * 1. 合作方代码
     * 2. 借据编号
     * 3. 交易流水号
     * 4. 交易日期
     * 5. 期次
     * 6. 本期总还款金额
     * 7. 归还本金
     * 8. 归还利息
     * 9. 归还罚息
     * 10. 贴息金额
     * 11. 归还本金罚息
     * 12. 归还利息罚息
     * 13. 归还本金罚息复利
     * 14. 归还利息罚息复利
     * 15. 备用
     *
     * @param curLine
     * @param context
     * @return
     */
    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        List<String> format = Lists.newArrayList(Splitter.on("|").split(curLine));

        // 业务号
        String transSerial = format.get(1);
        // 期次
        String stageNo = format.get(4);
        // 还款日期，yyyyMMdd
        String transDt = format.get(3);
        // 实还金额
        BigDecimal totalAmt = new BigDecimal(format.get(5)).multiply(new BigDecimal("100"));
        RepayReconInfo param = RepayReconInfo.builder()
                .transId(transSerial)
                .reconType(context.getReconType())
                .stage(stageNo)
                .transDate(transDt)
                .totalAmount(totalAmt)
                .principal(new BigDecimal(format.get(6)).multiply(BigDecimal.valueOf(100)))
                .transStatus(TransResultStatus.SUCCESS)
                .originData(curLine)
                .build();

        StageOrder stageOrder = stageOrderAdapterService.getStageOrderLoanReceiptNo(transSerial);
        String orderNo = stageOrder.getStageOrderNo();
        // 查询transLog
        List<TransLog> transLogs = null;
        if (CollectionUtils.isEmpty(transLogs)) {
            StagePlan stagePlan = stagePlanAdapterService.getStagePlan(orderNo, Integer.valueOf(param.getStage()));
            // 本金超出本期金额则作为提前结清
            if (param.getPrincipal().intValue() > stagePlan.getPrincipal()) {
                return splitRepayReconInfo(orderNo, param);
            } else {
                return Lists.newArrayList(JSONObject.parseObject(JSONObject.toJSONString(param)));
            }
        } else {
            return splitRepayReconInfo(transLogs.get(0), param);
        }
    }

    /**
     * 是否为文件头或尾
     *
     * @param curLine
     * @return
     */
    @Override
    public boolean isHeadOrTail(String curLine) {
        return false;
    }
}
