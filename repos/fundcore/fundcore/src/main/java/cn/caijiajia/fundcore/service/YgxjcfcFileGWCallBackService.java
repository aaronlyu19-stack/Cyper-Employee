package cn.caijiajia.fundcore.service;

import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.filegw.common.req.FileGwNotifyReq;
import cn.caijiajia.filegw.common.resp.RespCode;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.ClearingRepayReconAgentAdapter;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TradeTypeEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

/**
 * Created by huangshimin on 2021-05-11.
 */
@Slf4j
@Service
public class YgxjcfcFileGWCallBackService extends FoundConfigGwCallBackService {

    private static final List<String> D_MARGIN_FILE = Lists.newArrayList("d.ygxjcfc.margin.file", "d.ygxjcfc.repay.recon.retry");

    private static final String SPLIT = "|+|";

    @Autowired
    private CommonService commonService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ClearingRepayReconAgentAdapter clearingRepayReconAgentAdapter;

    @Override

    protected String getBank() {
        return BankEnum.YGXJCFC.name();
    }

    @Override
    public RespCode service(FileGwNotifyReq fileGwNotifyReq) {
        String resultPath = fileGwNotifyReq.getResultPath();

        String interfaceId = fileGwNotifyReq.getInterfaceId();


        try {
            DbKeyThreadlocalStore.setBankThreadLocal(getBank());
            String fileStr = commonService.findFileStr(resultPath);
            if (D_MARGIN_FILE.contains(interfaceId)) {
                parseMarginResultFile(fileStr);
            }

        } catch (IOException e) {
            log.warn("阳光解析文件失败", e);
            return RespCode.EXCEPT;
        }

        return RespCode.SUCCESS;
    }

    private void parseMarginResultFile(String fileStr) {
        try (Scanner sc = new Scanner(fileStr)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                List<String> stringList = Splitter.on(SPLIT).splitToList(line);
                // 失败直接跳过
                if (!"S".equals(stringList.get(21))) {
                    continue;
                }

                String transSerial = stringList.get(1);
                Integer stageNo = Integer.valueOf(stringList.get(4));
                Integer marginAmt = MoneyUtil.yuan2Fen(new BigDecimal(stringList.get(15)));
                Date marginDate = DateUtils.stringToDate(stringList.get(6), DateStyle.YYYYMMDD);
                StageOrder order = stageOrderService.getStageOrderByTransSerial(transSerial);
                if (order == null) {
                    log.warn("阳光代偿文件未找到相关订单:{}", line);
                    continue;
                }
                updateMarginPlan(order, stageNo, marginAmt, marginDate);

                // 更新二清代偿信息
                updateClearingCompensate(order,stringList);
            }
        }
    }

    private void updateMarginPlan(StageOrder order, Integer stageNo, Integer marginAmt, Date marginDate) {
        StagePlan stagePlan = stagePlanService.getStagePlan(order.getStageOrderNo(), stageNo);
        if (stagePlan == null) {
            log.warn("阳光代偿文件未找到相关订单:{}", order.getStageOrderNo());
            return;
        }
        StagePlan marginPlan = new StagePlan();
        marginPlan.setId(stagePlan.getId());
        marginPlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
        marginPlan.setFundRepaidTime(marginDate);
        marginPlan.setActualAmount(marginAmt);
        marginPlan.setIsMargin(true);
        marginPlan.setReconState(ReconResultStatus.SUCCESS.toString());
        stagePlanService.updateStagePlanSelective(marginPlan);
        if (stageNo.equals(order.getTotalStage()) && StagePlanStatusEnum.LENDING.name().equals(order.getFundStatus())) {
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
            updateOrder.setFundRepayTime(marginDate);
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
        }
        JSONObject data = new JSONObject();
        data.put("loanNo", order.getLoanReceiptNo());
        data.put("stageNo", stageNo);
        data.put("marginAmt", marginAmt);
        data.put("marginDate", marginDate);

        commonService.insertRepayTcCode(data, TradeTypeEnum.COMPENSATE, stagePlan);

    }

    private void updateClearingCompensate(StageOrder order, List<String> stringList) {
        RepayReconInfo repayReconInfo = RepayReconInfo.builder()
                .transId(order.getLoanReceiptNo())
                .transStatus(TransResultStatus.SUCCESS)
                .reconType(ReconType.REPAY.toString())
                .stage(stringList.get(4))
                .transDate(stringList.get(6))
                .actualRepaidPrincipal(MoneyUtil.yuan2Fen(stringList.get(16)))
                .actualRepaidInterest(MoneyUtil.yuan2Fen(stringList.get(17)))
                .actualRepaidPenalty(MoneyUtil.yuan2Fen(stringList.get(18)))
                .actualLabel(ClearingRepayLabelEnum.COMPENSATORY.getCode())
                .build();
        clearingRepayReconAgentAdapter.handle(JSONObject.parseObject(JSON.toJSONString(repayReconInfo)));
    }
}
