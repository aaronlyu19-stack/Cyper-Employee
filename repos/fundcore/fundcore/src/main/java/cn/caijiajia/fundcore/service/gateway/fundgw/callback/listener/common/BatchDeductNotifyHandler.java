package cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener.common;

import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.fundcore.annotation.SupportBizEnum;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.infrustracture.mq.constant.MqExchangeConstant;
import cn.caijiajia.fundcore.infrustracture.mq.info.BatchNotifyMsgBo;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCheckHelper;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.CommonOrderQueryService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.FundStandardBatchNotifyService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.FundStandardBatchRepayService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.haiercfc.HaiercfcDeductService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.xwbank.XwbankBatchRepayService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.xyxj.XyxjBatchRepayService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.zafr.ZafrBatchDeductService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.zyxfbank.ZyxfbankRepayService;
import cn.caijiajia.fundcore.service.gateway.fundgw.callback.event.FundGwCallbackEvent;
import cn.caijiajia.fundcore.service.standard.notify.batch.benefit.FundStandardBenefitNotifyHandler;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.aliyun.openservices.shade.org.apache.commons.lang3.StringUtils;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener.FgCallbackByRedisAndFlowHandler.REDIS_KEY;

@Slf4j
@Service
@SupportBizEnum(supportBiz = BizSupportEnum.BATCH_DEDUCT_NOTIFY)
public class BatchDeductNotifyHandler extends DefaultFundgwCallbackHandler<RepayResult> {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private CommonOrderQueryService commonOrderQueryService;

    @Autowired
    private ZyxfbankRepayService zyxfbankRepayService;
    @Autowired
    private FundStandardBatchRepayService fundStandardBatchRepayService;
    @Autowired
    private HaiercfcDeductService haiercfcDeductService;
    @Autowired
    private ZafrBatchDeductService zafrBatchDeductService;
    @Autowired
    private XyxjBatchRepayService xyxjBatchRepayService;
    @Autowired
    private XwbankBatchRepayService xwbankBatchRepayService;
    @Autowired
    private RepayConfigs repayConfigs;
    @Autowired
    private FundStandardBatchNotifyService fundStandardBatchNotifyService;
    @Autowired
    private FundStandardBenefitNotifyHandler fundStandardBenefitNotifyHandler;
    @Autowired
    private FundConfigService fundConfigService;
    @Autowired
    private EventProducer eventProducer;
    @Autowired
    private ClearingCheckHelper clearingCheckHelper;
    @Autowired
    private StagePlanService stagePlanService;

    @Override
    protected String getBizSerial(FundGwCallbackEvent event, RepayResult result) {

        handNotify(event, result);

        return null;
    }

    public void handNotify(FundGwCallbackEvent event, RepayResult result) {
        if (clearingCheckHelper.ifStandardBenefitNotifyBanks(event.getBank().name())) {
            // 标准批扣通知入口(最新)
            fundStandardBenefitNotifyHandler.repayNotify(result);
            return ;

        }
        if (repayConfigs.getStandardBatchDeductNotifyBanks().contains(event.getBank().name())) {
            // 标准批扣通知入口
            fundStandardBatchNotifyService.repayNotify(result);
            return ;
        }
        if (event.getBank().name().equals(BankEnum.HAIERCFC.name())) {
            haiercfcDeductService.deductHandle(result);

        } else if (event.getBank().name().equals(BankEnum.ZYXFBANK.name())
                || event.getBank().name().equals(BankEnum.ZYXFBANKV4.name())) {
            //中原分润
            zyxfbankRepayService.repayNotify(result);
        } else if (event.getBank().name().equals(BankEnum.ZYXJBANK.name())) {
            //中原分润5期处理
            fundStandardBatchRepayService.repayNotify(result);
        } else if (event.getBank().name().equals(BankEnum.ZAFR.name())) {
            zafrBatchDeductService.repayNotify(result);
        } else if (event.getBank().name().equals(BankEnum.XYXJ.name())
                || event.getBank().name().equals(BankEnum.NANTU.name())) {
            // 兴业消金
            xyxjBatchRepayService.repayNotify(result);
        } else if (event.getBank().name().equals(BankEnum.XWBANK.name())) {
            // 新网银行
            xwbankBatchRepayService.repayNotify(result);
        } else {
            String loanNo = result.getLoanNo();
            String transSerial = result.getTransSerial();
            String repayResult = Optional.ofNullable(result.getStatus()).map(status -> status.name()).orElse(StatusEnum.PROCESS.name());
            if (StringUtils.isNotBlank(loanNo)) {
                StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(loanNo);
                // 资方信用飞根据放款流水号匹配订单
                if (stageOrder == null && !Strings.isNullOrEmpty(transSerial)) {
                    stageOrder = stageOrderService.getStageOrderByTransSerial(transSerial);
                }
                if (stageOrder != null && StatusEnum.SUCCESS.name().equals(repayResult)) {
                    String uniqueSerial = StringUtils.isBlank(result.getRepayNo()) ? stageOrder.getStageOrderNo() : String.join("_", stageOrder.getStageOrderNo(), result.getRepayNo());
                    String redisKey = String.format(REDIS_KEY, event.getBank().toString(), event.getBizSupport().name(), uniqueSerial);
                    if (redisSerivce.cacheContain(redisKey)) {
                        //打印日志
                        log.info("该批扣信息已经存储在redis中"+redisKey);
                        return ;
                    } else {
                        //打印日志
                        log.info("批扣回调发送事件");
                        //发送批扣消息(非部分扣款)
                        sendRepayResultMqMsg(stageOrder,result,"SUCCESS");
                        transLogService.insertBatchDeductData(stageOrder, result);
                        commonOrderQueryService.syncBankStageOrderBo(stageOrder);
                        redisSerivce.setCache(redisKey, result);
                    }
                } else if (stageOrder != null && StatusEnum.PART_SUCCESS.name().equals(repayResult)) {
                    //部分扣款成功，仅记录trans_log记录
                    transLogService.insertBatchDeductData(stageOrder, result);
                    //发送批扣消息(部分扣款)
                    log.info("部分批扣回调发送事件");
                    sendRepayResultMqMsg(stageOrder,result,"PART_SUCCESS");
                }
            }
        }
        return ;
    }

    private void sendRepayResultMqMsg(StageOrder stageOrder, RepayResult result, String repayStatus) {
        try {
            BatchNotifyMsgBo batchNotifyMsgBo = BatchNotifyMsgBo.builder()
                    .uid(stageOrder.getUid())
                    .businessType(fundConfigService.ifLightAsset(stageOrder.getFund()) ? "lightAsset" : "heavyAsset")
                    .repaySuccessAmount(result.getRepayAmount())
                    .sceneCode(getScenceCode(stageOrder.getStageOrderNo())) //lpk_aft_red，lpk_bef_red
                    .repayStatus(repayStatus)
                    .build();
            log.info("批扣消息发送" + JSONObject.toJSONString(batchNotifyMsgBo));
            eventProducer.send(MqExchangeConstant.EXCHANGE_BATCH_NOTIFY, new Date().getTime(), stageOrder.getUid(), JSONObject.toJSON(batchNotifyMsgBo));
//            bankDockingProducer.sendRepayResultMsg(repayResultMsgBo);
        } catch (Exception e) {
            log.warn("send batchRepay result error", e);
        }
    }

    @Override
    public JSONObject buildBody(RepayResult result) {
        return JSON.parseObject(JSON.toJSONString(result));
    }

    private String getScenceCode(String stageOrderNo) {
        List<StagePlan> list = stagePlanService.listStagePlanByOrderNo(stageOrderNo);
        StagePlan stagePlan = list.stream().filter(e -> "LENDING".equals(e.getFundStatus())).collect(Collectors.toList()).stream().min(Comparator.comparing(StagePlan::getStageNo)).orElse(list.get(0));
        if (DateUtils.compareDate(stagePlan.getRepayDate(), DateUtils.getStartTimeOfDay(new Date())) < 0) {
            return "lpk_aft_red";//逾期
        }
        return "lpk_bef_red";//非逾期
    }

}
