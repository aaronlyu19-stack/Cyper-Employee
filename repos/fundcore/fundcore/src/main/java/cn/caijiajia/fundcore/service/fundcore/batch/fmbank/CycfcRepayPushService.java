package cn.caijiajia.fundcore.service.fundcore.batch.fmbank;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.RepayDetailLogExample;
import cn.caijiajia.fundcore.domain.RepayDetailLogWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.RepayPlanMode;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.mapper.RepayDetailLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BankBizDecisionService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

import static cn.caijiajia.bankgateway.common.constant.RepayTypeEnum.OFFLINE;

@Slf4j
@Service
public class CycfcRepayPushService {
    @Autowired
    private StageOrderService stageOrderService;
    @Resource
    private BizFlowFactory bizFlowFactory;
    @Resource
    private BankBizDecisionService bankBizDecisionService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private RepayDetailLogMapper repayDetailLogMapper;

    private final static String REAPY_PUSH_BS_KEY = "fundcore_repay_repair_process";

    public void execute(String params) {
        if (StringUtils.isNotEmpty(params)) {
            List<String> serials = new ArrayList<>();
            if (params.contains(",")) {
                String[] reqParams = params.split(",");
                for (String reqParam : reqParams) {
                    serials.add(reqParam);
                }
            } else {
                serials.add(params);
            }
            RepayDetailLogExample repayDetailLogExample = new RepayDetailLogExample();
            repayDetailLogExample.createCriteria().andIncomeSerialIn(serials)
                    .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
            List<RepayDetailLogWithBLOBs> repayDetailLogList = repayDetailLogMapper.selectByExampleWithBLOBs(repayDetailLogExample);
            repayDetailLogList.forEach(this::repayPush);
        }

    }

    private void repayPush(RepayDetailLogWithBLOBs repayDetailLog) {
        if (repayDetailLog != null) {
            String bizSerial = UUID.randomUUID().toString();
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayDetailLog.getStageOrderNo());
            if (stageOrder != null) {
                RepayReq repayReq = RepayReq.builder()
                        .uid(stageOrder.getUid())
                        .orderNo(stageOrder.getStageOrderNo())
                        .stagePlans(buildStagePlans(repayDetailLog, stageOrder))
                        .bank(stageOrder.getFund())
                        .repayTotal(repayDetailLog.getRealRepayAmount())
                        .ext(null)
                        .cardNo(stageOrder.getLendCardNo())
                        .repayTypeEnum(OFFLINE)
                        .bizSerial(bizSerial)
                        .build();
                // 还款上下文
                RepayTransBo bo = RepayTransBo.builder().bizSupport(BizSupportEnum.REPAY)
                        .bizSerial(bizSerial)
                        //是否提前结清
                        .settle(false)
                        .isMargin(false)
                        .bank(stageOrder.getFund())
                        .assetId(stageOrder.getAssetId())
                        .repayReq(repayReq)
                        .deductChannel(DbKeyThreadlocalStore.getBankThreadLocal())
                        .orderNo(stageOrder.getStageOrderNo())
                        .uid(stageOrder.getUid())
                        .stageNoList(Lists.newArrayList(repayDetailLog.getStageNo()))
                        .online(false)
                        .repayDate(new Date())
                        .dataJson(new JSONObject())
                        .build();
                insertTransLog(bizSerial, stageOrder, repayDetailLog);
                log.info("{}线下还款补推创建业务流,RepayTransBo:{}", stageOrder.getFund(), JSONObject.toJSONString(bo));
                Map<String, Object> facts = bankBizDecisionService.getBankBizDecision(stageOrder.getFund());
                bizFlowFactory.createBizFlow(REAPY_PUSH_BS_KEY, bizSerial, facts, bo);
            }
        }
    }

    public void insertTransLog(String bizSerial, StageOrder order, RepayDetailLogWithBLOBs repayDetailLog) {
        TransLog transLog = new TransLog();
        transLog.setCardNo(order.getLendCardNo());
        transLog.setTransSerial(UUID.randomUUID().toString());
        transLog.setBizSerial(bizSerial);
        transLog.setTransType(TransType.INCOME.toString());
        transLog.setStageOrderNo(order.getStageOrderNo());
        transLog.setBeginStage(repayDetailLog.getStageNo());
        transLog.setEndStage(repayDetailLog.getStageNo());
        transLog.setResult(TransResultStatus.UNKNOWN.name());
        transLog.setUid(order.getUid());
        transLog.setAmount(repayDetailLog.getRealRepayAmount());
        transLog.setBank(order.getFund());
        transLog.setDeductChannel(order.getFund());
        transLog.setRespInfo(JSON.toJSONString(repayDetailLog));
        transLog.setAssetId(order.getAssetId());
        transLog.setSubTransType(OFFLINE.name());
        transLog.setCreatedAt(new Date());
        if (Objects.nonNull(transLog)) {
            transLogService.insertSelective(transLog);
        }
    }

    private List<RepayReq.StagePlanBo> buildStagePlans(RepayDetailLogWithBLOBs repayDetailLog, StageOrder stageOrder) {
        List<RepayReq.StagePlanBo> stagePlans = Lists.newArrayList();
        stagePlans.add(RepayReq.StagePlanBo.builder()
                .stageOrderNo(repayDetailLog.getStageOrderNo())
                .stage(repayDetailLog.getStageNo()) // 期次数
                .totalStage(stageOrder.getTotalStage()) //总期数
                .principal(repayDetailLog.getPrinciple()) //本金
                .fee(repayDetailLog.getInterest()) // 利息
                .lateFee(0) // 滞纳金
                .interest(repayDetailLog.getFee()) // 罚息
                .merchantFee(0) // 服务费
                .prePaymentFee(0) // 还款提前结清手续费
                .totalAmount(repayDetailLog.getRealRepayAmount()) // 实还总金额
                .stagePlanMode(RepayPlanMode.PART_REPAY.name())
                .interestFree(0) // 利息减免
                .defaultInterestFree(0) // 罚息减免
                .penaltyFree(0) // 违约金减免
                // 入账没有服务费概念，核心取得也是保费减免
                .serviceChargeFree(0) // 服务费减免
                .build());
        return stagePlans;
    }
}
