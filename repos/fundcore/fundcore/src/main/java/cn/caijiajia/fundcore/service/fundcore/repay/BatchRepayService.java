package cn.caijiajia.fundcore.service.fundcore.repay;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.common.RepayInfoPushBo;
import cn.caijiajia.fundcore.bo.common.RepayPushInfoResult;
import cn.caijiajia.fundcore.bo.condition.StagePlanCondition;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.converter.ConverterService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateUtils;
import com.google.common.collect.FluentIterable;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.enums.ObtainTypeEnum.*;
import static cn.caijiajia.fundcore.enums.TransCodeEnum.REPAY_TRIAL;
import static cn.caijiajia.fundcore.service.fundcore.infopush.CommonPushGwService.*;

@Slf4j
@Service
public class BatchRepayService {
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private ConverterService converterService;
    @Autowired
    private Configs configs;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private StageOrderService stageOrderService;

    //批量还款大job
    public void run(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, "yyyyMMdd");
        } else {
            date = new DateTime().withTimeAtStartOfDay().toDate();
        }
        List <StageOrder> earlyRepayOrders = getEarlyRepayOrders(date);
        List <RepayBo> earlyCollect = earlyRepayOrders.stream().map(stageOrder -> {
            RepayBo repayBo = new RepayBo();
            repayBo.bizSerial = DbKeyThreadlocalStore.getBankThreadLocal() + "_" + stageOrder.getStageOrderNo();
            repayBo.repayInfoPushBo = converterService.getConversionService().convert(stageOrder, RepayInfoPushBo.class);
            return repayBo;
        }).collect(Collectors.toList());
        ImmutableList <StagePlan> normalRepayPlans = getNormalRepayPlans(date, earlyRepayOrders);
        List <RepayBo> normalCollect = normalRepayPlans.stream().map(stagePlan -> {
            RepayBo repayBo = new RepayBo();
            repayBo.bizSerial = DbKeyThreadlocalStore.getBankThreadLocal() + "_" + stagePlan.getStagePlanNo();
            RepayInfoPushBo convert = converterService.getConversionService().convert(stagePlan, RepayInfoPushBo.class);
            repayBo.repayInfoPushBo=convert;
            return repayBo;
        }).collect(Collectors.toList());
        earlyCollect.addAll(normalCollect);
        earlyCollect.forEach(this::addInfo);
        process(earlyCollect);
    }


    private void addInfo(RepayBo repayBo){
        RepayInfoPushBo convert = repayBo.repayInfoPushBo;
        convert.attch(BANK,DbKeyThreadlocalStore.getBankThreadLocal());
        convert.attch(PUSH_OBTAIN_TYPE_ENUM,REPAY);
        convert.attch(PUSH_TRANS_CODE_ENUM,REPAY);
        convert.attch(QUERY_OBTAIN_TYPE_ENUM,REPAY_QUERY);
        convert.attch(QUERY_TRANS_CODE_ENUM,REPAY_QUERY);
        convert.attch(PRE_OBTAIN_TYPE_ENUM,REPAY_TRAIL);
        convert.attch(PRE_TRANS_CODE_ENUM,REPAY_TRIAL);
        convert.attch(RESULTCLASS,RepayPushInfoResult.class.getName());
        convert.attch("bizSupportEnum",BizSupportEnum.REPAY);
        convert.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
    }


    private List <StageOrder> getEarlyRepayOrders(Date date) {
        Date startDate = new DateTime(date).toDate();
        List <StageOrder> stageOrderList = stageOrderService.getOrdersByHbAndFundStatus(StageOrderStatus.PAY_OFF.toString(), StageOrderStatus.LENDING.toString());

        List <StageOrder> earlyRepayOrders = Lists.newArrayList();
        for (StageOrder stageOrder : stageOrderList) {
            StagePlanCondition condition = StagePlanCondition.builder()
                    .stageOrderNo(stageOrder.getStageOrderNo())
                    .stageNoList(Arrays.asList(stageOrder.getTotalStage()))
                    .repayDateGreater(startDate)
                    .hbRepaidTimeLessThan(date)
                    .build();

            if (stagePlanService.countByCondition(condition) > 0) {
                earlyRepayOrders.add(stageOrder);
            }
        }
        return earlyRepayOrders;
    }

    private void process(List<RepayBo> repayBos){
        Map <String, String> batchRepayBsKey = configs.getBatchRepayBsKey();
        String bizKey = batchRepayBsKey.getOrDefault(DbKeyThreadlocalStore.getBankThreadLocal(), batchRepayBsKey.get("DEFAULT"));
        repayBos.forEach(repayBo -> {
            try {
                bizFlowFactory.createBizFlow(bizKey,repayBo.bizSerial, Maps.newHashMap(),repayBo.repayInfoPushBo);
            } catch (Exception e) {
                log.warn("批量还款bizFlow异常",e);
            }
        });
    }

    private class RepayBo{
        private String bizSerial;
        private RepayInfoPushBo repayInfoPushBo;
    }

    private ImmutableList <StagePlan> getNormalRepayPlans(Date date, List <StageOrder> getOrderNos) {
        List <String> collect = getOrderNos.stream().map(StageOrder::getStageOrderNo).collect(Collectors.toList());
        Date startDate = new DateTime(date).minusDays(compensateDays()).toDate();
        List <StagePlan> boscStagePlans = stagePlanService.listByBetweenRepayDateAndLessHbRepaidTime(StagePlanStatusEnum.LENDING.name(),StagePlanStatusEnum.PAY_OFF.name(),date,startDate,date);


        return FluentIterable.from(boscStagePlans).filter(input -> !collect.contains(input.getStageOrderNo())).toList();
    }

    public Integer compensateDays() {
        //获取代偿天数
        return configs.getRepayCompensateDays().getOrDefault(DbKeyThreadlocalStore.getBankThreadLocal(), 3);
    }

}
