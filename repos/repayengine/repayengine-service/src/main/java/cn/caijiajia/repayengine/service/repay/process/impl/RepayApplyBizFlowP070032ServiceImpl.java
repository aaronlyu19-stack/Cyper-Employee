package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.constant.RedisConstant;
import cn.caijiajia.repayengine.common.enums.*;
import cn.caijiajia.repayengine.common.msg.DeductProcessMonitorMsg;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.deduct.DeductService;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.producer.RepayEngineProducer;
import cn.caijiajia.repayengine.service.redis.RedisService;
import cn.caijiajia.repayengine.util.REUtils;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.alibaba.fastjson.JSON;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @desc：指定资方需要执行合并扣款单
 * @date：2019-08-02 15:35
 * @author：lujie
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP070032ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static Set<String> deductSendMsgStatusList = new HashSet<>();

    static {
        deductSendMsgStatusList.add(DeductStatus.DEDUCT_FAILED.name());
        deductSendMsgStatusList.add(DeductStatus.DEDUCT_SUCCESS.name());
    }


    @Autowired
    private DeductService deductService;
    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private RepayEngineProducer repayEngineProducer;

    @Autowired
    private RedisService redisService;

    @Autowired
    private RepayFlowTraceProxy repayFlowTraceProxy;

    @Autowired
    private Configs configs;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070032;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        String currentDeductBillNo = repayContext.getBo().getCurrentDeductBillNo();
        //获取当前流程需要扣款入账的 DeductBill 信息currentDeductBill [0]
        BaseDeductBill currentDeductBill = deductBillService.getDeductBillByDeductBillNo(currentDeductBillNo);
        //如果是蚁盾策略返回payment兜底补扣
        if (currentDeductBill.fetchExtInfo().getPaymentDeductForFailed() != null && currentDeductBill.fetchExtInfo().getPaymentDeductForFailed()) {
            createDeductBillForPaymentBK(currentDeductBill);

            //添加还款视图埋点
            repayFlowTraceProxy.deductBottomBill(FlowTraceBo.builder().uid(repayContext.getUid()).repayLifeToken(repayContext.getBizSerial()).build());

            return createSuccessProcessResult();
        }
        if (configFunctions.deductByPayment(currentDeductBill.getAssetBank())) {
            mergeDeductBill4Payment(currentDeductBill);
            return createSuccessProcessResult();
        }
        return createSuccessProcessResult();
    }

    private void createDeductBillForPaymentBK(BaseDeductBill currentDeductBill) {
        if (!DeductStatus.DEDUCT_FAILED.equals(currentDeductBill.getDeductStatus())) {
            return;
        }
        //只兜底银行卡还款的订单
        if (!PayType.DEBIT_CARD.name().equals(currentDeductBill.getPayType().name())) {
            return;
        }
        //不进行兜底扣款失败原因集合
        List<String> notDeductFailReasonList = configs.getNotDeductFailReasonList();
        //上次扣款失败原因包含集合中任一项都不进行兜底补扣
        if (StringUtils.isNotBlank(currentDeductBill.getDeductBillExtInfo().getMessage()) && notDeductFailReasonList.stream().anyMatch(item -> currentDeductBill.getDeductBillExtInfo().getMessage().contains(item))) {
            return;
        }
        DeductBill mergeDeductedBill = modelMapper.map(currentDeductBill, DeductBill.class);
        mergeDeductedBill.setDeductBillType(DeductBillType.NORMAL);
        mergeDeductedBill.setDeductStatus(DeductStatus.PRE_DEDUCT);
        mergeDeductedBill.setPayChannel(PayChannel.PAYMENT);
        mergeDeductedBill.setRealDeductAmount(0);
        mergeDeductedBill.setDeductDesc("兜底补扣生成订单");
        mergeDeductedBill.setDeductBillNo(IDUtils.genUUID());
        mergeDeductedBill.setIncomeSerialNo(mergeDeductedBill.getDeductBillNo());
        DeductBillExtInfo deductBillExtInfo = DeductBillExtInfo.deepClone(currentDeductBill.fetchExtInfo());
        deductBillExtInfo.setBizCode(StringUtils.isNotBlank(deductBillExtInfo.getDdkBizCode()) ? deductBillExtInfo.getDdkBizCode() : REUtils.calcBkBizCode(fundConfig.getCompensator(currentDeductBill.getAssetBank().name(),deductBillExtInfo.getAssetId())));
        deductBillExtInfo.setMultiShare(Boolean.FALSE);
        deductBillExtInfo.setShareAmount(null);
        deductBillExtInfo.setShuheAmount(null);
        deductBillExtInfo.setStandardCode(null);
        deductBillExtInfo.setMessage(null);
        deductBillExtInfo.setPaymentDeductForFailed(Boolean.FALSE);
        deductBillExtInfo.setNeedFundCheckDeduct(Boolean.FALSE);
        deductBillExtInfo.setRepayChannel(PayChannel.PAYMENT.name());
        deductBillExtInfo.setPaymentDeductFlag(Boolean.TRUE);
        deductBillExtInfo.setOriginDeductBillNo(currentDeductBill.getDeductBillNo());
        deductBillExtInfo.setSplitProfitsType(null);
        mergeDeductedBill.setExtInfo(deductBillExtInfo);
        mergeDeductedBill.setPayInstrumentNo(currentDeductBill.getPayToolItem().getPayInstrumentNo());

        deductBillService.saveNew(mergeDeductedBill, CommonConst.REPAY_ENGINE);
    }


    /**
     * 合并订单
     */
    private DeductBill mergeDeductBill4Payment(BaseDeductBill currentDeductBill) {
        if (!checkDeductMergeCondition(currentDeductBill)) {
            return null;
        }
        DeductBill mergeDeductedBill = new DeductBill();
        List<DeductBill> deductBillList = deductBillService.getByRepaymentBillNo(currentDeductBill.getRepaymentBillNo());
        List<DeductBill> mergedFromDeductBillList = deductBillList.stream()
                .filter(item -> DeductBillType.NORMAL.equals(item.getDeductBillType()))
                .filter(item -> PayChannel.PAYMENT.equals(item.getPayChannel()))
                .filter(item -> DeductStatus.ABORTED.equals(item.getDeductStatus()))
                .collect(Collectors.toList());
        Integer mergedFromDeductAmount = mergedFromDeductBillList.stream().mapToInt(DeductBill::getDeductAmount).sum();
        modelMapper.map(currentDeductBill, mergeDeductedBill);
        mergeDeductedBill.setDeductAmount(IntegerUtil.add(currentDeductBill.getDeductAmount(), mergedFromDeductAmount));
        mergeDeductedBill.setDeductBillType(DeductBillType.NORMAL);
        mergeDeductedBill.setRealDeductAmount(0);
        mergeDeductedBill.setDeductStatus(DeductStatus.PRE_DEDUCT);
        mergeDeductedBill.setDeductBillNo(null);
        mergeDeductedBill.setIncomeSerialNo(null);
        mergeDeductedBill.setDeductDesc("合并生成订单");
        mergeDeductedBill.setPayChannel(PayChannel.PAYMENT);
        String incomeSerial = UUID.randomUUID().toString();
        mergeDeductedBill.setDeductBillNo(incomeSerial);
        mergeDeductedBill.setIncomeSerialNo(incomeSerial);
        mergeDeductedBill.setExtInfo(DeductBillExtInfo.deepClone(currentDeductBill.fetchExtInfo()));
        mergeDeductedBill.setPayInstrumentNo(currentDeductBill.getPayToolItem().getPayInstrumentNo());
        deductBillService.saveNew(mergeDeductedBill, CommonConst.REPAY_ENGINE);
        return mergeDeductedBill;
    }


    private boolean checkDeductMergeCondition(BaseDeductBill currentDeductBill) {
        if (!DeductBillType.PRINCIPAL_INTEREST.equals(currentDeductBill.getDeductBillType())) {
            return false;
        }
        if (!PayChannel.DOCKING.equals(currentDeductBill.getPayChannel())) {
            return false;
        }
        if (!DeductStatus.DEDUCT_FAILED.equals(currentDeductBill.getDeductStatus())) {
            return false;
        }
        return true;
    }


    @Override
    public void postMonitor(RepayApplyContext repayContext) {
        try {
            String currentDeductBillNo = repayContext.getBo().getCurrentDeductBillNo();
            // 发送扣款结果消息
            if (repayEngineProducer.canSenderMsg(repayContext.getBo().getRepayWay().name())) {
                BaseDeductBill deductBill = deductBillService.getDeductBillByDeductBillNo(currentDeductBillNo);
                if (!deductSendMsgStatusList.contains(deductBill.getDeductStatus().name())) {
                    return;
                }

                String deductStartTimekey = RedisConstant.REPAYENGNE_REPAY_DEDUCTBILL_START_TIME + "_" + deductBill.getDeductBillNo();
                String deductStartTimeStr = redisService.getDeductBillOperationTime(deductStartTimekey);
                Date deductStartTime = deductBill.getCreateAt();
                if (StringUtils.isNotBlank(deductStartTimeStr)) {
                    deductStartTime = DateUtil.convert2Date(deductStartTimeStr, DateUtil.ALL);
                }

                String deductEndTimekey = RedisConstant.REPAYENGNE_REPAY_DEDUCTBILL_END_TIME + "_" + deductBill.getDeductBillNo();
                String deductEndTime = DateUtil.convert2Str(deductBill.getUpdateAt(), DateUtil.ALL);
                redisService.setDeductBillOperationTime(deductEndTimekey, deductEndTime, configs.getDeductOperationSaveTime().longValue());
            }
        } catch (Exception e) {
            log.warn("还款监控消息发送异常,repayApplyNo=" + repayContext.getBo().getRepayApplyNo(), e);
        }
    }

}
