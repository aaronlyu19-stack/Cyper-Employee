package cn.caijiajia.fundcore.service.fundcore.repay.message.xianbank;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.AbstractRepaySuccessService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Created by huangshimin on 2020-08-29.
 */
@Slf4j
@Service
@SupportBank(BankEnum.XIANBANK)
public class XianBankRepaySuccessMqService extends AbstractRepaySuccessService {


    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private Configs configs;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private RepayConfigs repayConfigs;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private StagePlanMapper stagePlanMapper;

    /**
     * 推送还款成功消息，一期一期接受。
     * 除去代偿的，
     *
     * @param repaySuccessInfo
     */
    @Override
    public void doAfterStagePlanPayOff(RepaySuccessInfo repaySuccessInfo) {
        log.info("西安收到还款成功消息:{}", JSONObject.toJSONString(repaySuccessInfo));
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(repaySuccessInfo.getOrderNo(), repaySuccessInfo.getStageList());
        stagePlans.sort(Comparator.comparingInt(StagePlan::getStageNo));
        StagePlan stagePlan = stagePlans.get(0);

        //宽限期
        Integer integer = Optional.ofNullable(configs.getFundcoreRepayGracePeriod().get(repaySuccessInfo.getBank().name())).orElse(0);
        Date now = new Date();
        // 应还款日
        Date repayDate = stagePlan.getRepayDate();
        // 宽限期最后一天
        Date lastRepayDate = new DateTime(repayDate).plusDays(integer).toDate();

        // 切换扣款时间配置
        Integer switchChannelTime = (Integer) configs.getBankProperties().get(repaySuccessInfo.getBank().name()).get("switchChannelTime");

        // 当前时间是宽限期的最后一天，并且当时时间在20点之后，切换为数禾扣款
        boolean flag = DateUtils.compareDate(new Date(), lastRepayDate) == 0 && new DateTime().getHourOfDay() >= switchChannelTime;

        if (now.after(DateUtils.addDay(stagePlan.getRepayDate(), integer)) || flag) {
            //代偿的无需通知资方
            return;
        } else if (now.before(stagePlan.getRepayDate())) {
            if (!stagePlan.getTotalStage().equals(stagePlan.getStageNo())) {
                //资方不支持提前还款，暂时不发起信息流
                return;
            }
            //提前结清
            StagePlanExample stagePlanExample = new StagePlanExample();
            stagePlanExample.createCriteria().andStageOrderNoEqualTo(repaySuccessInfo.getOrderNo()).andRepayDateGreaterThan(now)
                    .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
            stagePlanExample.setOrderByClause("stage_no");
            stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        }

        if (CollectionUtils.isNotEmpty(stagePlans)) {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(repaySuccessInfo.getOrderNo());
            createRepayTransLog(stagePlans, order, repaySuccessInfo);
        }
    }

    //创建transLog
    private void createRepayTransLog(List<StagePlan> stagePlans, StageOrder order,RepaySuccessInfo repaySuccessInfo) {
        List<Integer> integerList = Lists.transform(stagePlans, StagePlan::getStageNo);

        String bizSerial = UUID.randomUUID().toString();
        TransLog repayLog = new TransLog();
        repayLog.setTransSerial(UUID.randomUUID().toString());
        repayLog.setBizSerial(bizSerial);
        repayLog.setUid(order.getUid());
        repayLog.setStageOrderNo(order.getStageOrderNo());
        repayLog.setBeginStage(Collections.min(integerList));
        repayLog.setEndStage(Collections.max(integerList));
        repayLog.setTransType(TranType.REPAY.toString());
        repayLog.setSubTransType(order.getFund() + "_DEDUCT");
        repayLog.setResult(TransResultStatus.UNKNOWN.toString());
        repayLog.setBank(order.getFund());
        repayLog.setAssetId(order.getAssetId());
        this.transLogService.insertSelective(repayLog);
        createBizFlow(bizSerial, order, stagePlans, integerList, repaySuccessInfo);
    }

    private void createBizFlow(String bizSerial, StageOrder order, List<StagePlan> stagePlanList, List<Integer> integerList,RepaySuccessInfo repaySuccessInfo) {
        String bsKey = repayConfigs.getRepayBizkey().get(order.getFund());

        List<RepayReq.StagePlanBo> stagePlans = new ArrayList<>();
        for (StagePlan plan : stagePlanList) {
            RepayReq.StagePlanBo stagePlanBo = RepayReq.StagePlanBo.builder()
                    .stageOrderNo(order.getStageOrderNo())
                    .totalStage(order.getTotalStage())
                    .stage(plan.getStageNo())
                    .build();
            stagePlans.add(stagePlanBo);
        }

        Integer repayTotal = stagePlanList.stream().mapToInt(StagePlan::getTotalAmount).sum();
        String cardNo;
        if (repaySuccessInfo.getExt() != null && repaySuccessInfo.getExt().get("cardNo") != null) {
            cardNo = repaySuccessInfo.getExt().get("cardNo");
        } else {
            cardNo = order.getLendCardNo();
        }
        // 还款上下文
        RepayTransBo bo = RepayTransBo.builder().assetId(order.getAssetId())
                .bizSerial(bizSerial).bank(order.getFund()).bizSupport(BizSupportEnum.REPAY)
                .repayReq(RepayReq.builder().orderNo(order.getStageOrderNo()).uid(order.getUid()).bizSerial(bizSerial).repayTotal(repayTotal).cardNo(cardNo).stagePlans(stagePlans).build())
                .dataJson(new JSONObject())
                .stageNoList(integerList)
                .loanNo(order.getLoanReceiptNo())
                .uid(order.getUid())
                .orderNo(order.getStageOrderNo())
                .settle(StagePlanStatusEnum.PAY_OFF.name().equals(order.getHbStatus()))
                .build();

        bizFlowFactory.createBizFlow(bsKey, bizSerial, Maps.newHashMap(), bo);
    }
}
