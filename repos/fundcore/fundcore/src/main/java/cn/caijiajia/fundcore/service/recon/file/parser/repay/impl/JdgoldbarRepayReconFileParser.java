package cn.caijiajia.fundcore.service.recon.file.parser.repay.impl;

import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.RepayStatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.AbstractClearingRepayReconHandler;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.CommonOrderQueryService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.bo.RepayReconInfo;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.repay.IRepayReconFileParser;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * 京东金条还款对账解析
 *
 * @author liuchenglong
 * @date 2022/02/10/2:36 下午
 */
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.JDGOLDBAR)
public class JdgoldbarRepayReconFileParser extends AbstractClearingRepayReconHandler implements IRepayReconFileParser {

    /**
     * 分隔符
     */
    private static final String SPLIT = "|";

    private static final String SUCCESS = "1";

    private static final String REPAY_ON_JDGOLDBAR = "2";
    private static final String REPAY_ON_JDGOLDBAR_DEDUCT = "3";

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private CommonOrderQueryService commonOrderQueryService;

    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        List<String> args = Lists.newArrayList(Splitter.on(SPLIT).split(curLine));
        List<JSONObject> lists = Lists.newArrayList();

        // 1、成功 2、失败
        String repayStatus = args.get(15);
        if (!Objects.equals(SUCCESS, repayStatus)) {
            return lists;
        }

        // 借据号
        String loanReceiptNo = args.get(0);

        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(loanReceiptNo);
        if (Objects.isNull(stageOrder)) {
            return lists;
        }

        // 还款类型:
        // 1、平台侧发起还款
        // 2、京东侧还款
        // 3、自动还款
        String repayType = args.get(5);

        BigDecimal totalAmount = new BigDecimal(args.get(9)).movePointRight(2);
        String stage = args.get(7);

        // 京东侧还，京东批扣--自动还款，参考批扣处理，先插入trans_log，在创建异步业务流，走同步还款计划，同步核心的流程
        if (Objects.equals(repayType, REPAY_ON_JDGOLDBAR) || Objects.equals(repayType, REPAY_ON_JDGOLDBAR_DEDUCT)) {
            insertTransLog(stageOrder, totalAmount, Integer.valueOf(stage));
            commonOrderQueryService.syncBankStageOrderBo(stageOrder);
        }

        // 还款方式 1:正常还款 2:提前还当期 3:提前结清 4:逾期还款 5:部分还款
//        String repayMethod = args.get(6);

        RepayReconInfo repayReconInfo = RepayReconInfo.builder()
                .transId(loanReceiptNo)
                .stage(stage)
                .transDate(DateUtils.stringToString(args.get(10), DateStyle.YYYY_MM_DD))
                .totalAmount(totalAmount)
                .transStatus(TransResultStatus.SUCCESS)
                .originData(curLine)
                .reconType(context.getReconType())
                // 实还本金
                .actualRepaidPrincipal(getValue(args.get(11)))
                // 实还利息
                .actualRepaidInterest(getValue(args.get(12)))
                // 实还罚息
                .actualRepaidPenalty(getValue(args.get(13)))
                .actualRepaidFee(getValue(args.get(14)))
                .build();

        lists.add(JSON.parseObject(JSON.toJSONString(repayReconInfo)));
        return lists;
    }

    private void insertTransLog(StageOrder stageOrder, BigDecimal totalAmount, Integer stage) {
        TransLog transLog = new TransLog();
        transLog.setUid(stageOrder.getUid());
        transLog.setTransType(TransType.BATCH_DEDUCT.name());
        transLog.setSubTransType(TransType.BATCH_DEDUCT.name());
        transLog.setResult(RepayStatusEnum.SUCCESS.name());
        transLog.setMerchDate(new Date());
        transLog.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
        transLog.setDeductChannel(DbKeyThreadlocalStore.getBankThreadLocal());
        transLog.setStageOrderNo(stageOrder.getStageOrderNo());
        transLog.setAmount(totalAmount.intValue());
        transLog.setBizSerial(UUID.randomUUID().toString());
        transLog.setTransSerial(UUID.randomUUID().toString());
        transLog.setBeginStage(stage);
        transLog.setEndStage(stage);
        transLogService.insertTransLog(transLog);
    }

    private Integer getValue(String amount) {
        return new BigDecimal(amount).multiply(new BigDecimal(100)).intValue();
    }

}
