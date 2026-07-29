package cn.caijiajia.fundcore.service.fundcore.repay.message.xishbank;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.AbstractRepaySuccessService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 锡商还款成功处理
 *
 * @Author 胡彪
 * @Date 2019-08-20 15:47
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(value = BankEnum.XISHBANK, supportBanks = {BankEnum.QINNOBANK, BankEnum.DYCCB})
public class XishbankRepaySuccessService extends AbstractRepaySuccessService {

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private Configs configs;
    @Autowired
    private RepayConfigs repayConfigs;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public void doAfterStagePlanPayOff(RepaySuccessInfo repaySuccessInfo) {

        List<StagePlan> stagePlans = stagePlanService.getStagePlans(repaySuccessInfo.getOrderNo(), repaySuccessInfo.getStageList());
        if (CollectionUtils.isEmpty(stagePlans)) {
            return;
        }
        StagePlan stagePlan = stagePlans.get(0);


        //宽限期
        Integer integer = Optional.ofNullable(configs.getFundcoreRepayGracePeriod().get(repaySuccessInfo.getBank().name())).orElse(0);
        Date now = new Date();
        Boolean isOverDue = false; //是否逾期还款

        if (now.after(DateUtils.addDay(stagePlan.getRepayDate(), integer + 1))) {
            //秦农的D+3日凌晨切换还款通道后，所有的还款都认为是逾期还款
            isOverDue = true;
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

        createRepayBizFlowTask(repaySuccessInfo, stagePlans,isOverDue);
    }


    protected void createRepayBizFlowTask(RepaySuccessInfo repayInfo, List<StagePlan> stagePlanList,boolean isOverDue) {
        String bank = repayInfo.getBank().name();

        String bizSerial = UUID.randomUUID().toString();

        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayInfo.getOrderNo());

        List<RepayReq.StagePlanBo> stagePlans = stagePlanList.stream().map(plan -> RepayReq.StagePlanBo.builder()
                .stageOrderNo(repayInfo.getOrderNo())
                .totalStage(stageOrder.getTotalStage())
                .stage(plan.getStageNo())
                .principal(plan.getPrincipal())
                .interest(plan.getInterest())
                .build()).collect(Collectors.toList());

        JSONObject dataJson = new JSONObject();
        dataJson.put("repaySuccessInfo", JSON.toJSONString(repayInfo));

        RepayTransBo bo = RepayTransBo.builder()
                .bank(bank).assetId(stageOrder.getAssetId())
                .bizSerial(bizSerial)
                .repayReq(RepayReq.builder().orderNo(repayInfo.getOrderNo())
                        .uid(stageOrder.getUid())
                        .stagePlans(stagePlans)
                        .bizSerial(bizSerial)
                        .build())
                .dataJson(dataJson)
                .loanNo(stageOrder.getLoanReceiptNo())
                .isMargin(false)
                .isOverDue(isOverDue)
                .uid(stageOrder.getUid())
                .orderNo(stageOrder.getStageOrderNo())
                .repayDate(repayInfo.getRepayTime())
                .stageNoList(repayInfo.getStageList())
                .openId(stageOrder.getCmsqNo())
                .build();
        bo.setBizSupport(BizSupportEnum.REPAY);
        log.info("创建同步还款业务流{}", JSONObject.toJSONString(bo));

        String bsKey = repayConfigs.getRepayBizkey().get(bank);
        bizFlowFactory.createBizFlow(bsKey, bizSerial, new HashMap<>(), bo);
    }


}
