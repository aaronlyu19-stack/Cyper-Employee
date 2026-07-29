package cn.caijiajia.fundcore.service.fundcore.repay.message.shtrust;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.constant.RepayTypeEnum;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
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
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 上海信托还款成功处理
 *
 * @Author 胡彪
 * @Date 2019-08-20 15:47
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(value = BankEnum.SHTRUST)
public class ShtrustRepaySuccessService extends AbstractRepaySuccessService {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private Configs configs;
    @Autowired
    private RepayConfigs repayConfigs;
    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Override
    public void doAfterStagePlanPayOff(RepaySuccessInfo repaySuccessInfo) {
        List<String> loanEnd = configs.getLoanEndByAssetId().get(repaySuccessInfo.getBank().name());
        if (CollectionUtils.isNotEmpty(loanEnd)) {
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repaySuccessInfo.getOrderNo());
            if (stageOrder != null && loanEnd.contains(stageOrder.getAssetId())) {
                log.info("当前订单{}已结束放款,无需执行还款业务流", repaySuccessInfo.getOrderNo());
                return;
            }
        }

        List<StagePlan> stagePlans = stagePlanService.getStagePlans(repaySuccessInfo.getOrderNo(), repaySuccessInfo.getStageList());
        if (CollectionUtils.isEmpty(stagePlans)) {
            return;
        }
        StagePlan stagePlan = stagePlans.get(0);


        //线上还款
        if (StagePlanStatusEnum.PAY_OFF.name().equalsIgnoreCase(stagePlan.getFundStatus())) {
            return;
        }

        Date now = new Date();
        if (now.before(stagePlan.getRepayDate())) {
            //资方不支持提前还款，暂时不发起信息流
            if (!stagePlan.getTotalStage().equals(stagePlan.getStageNo())) {
                return;
            }

            StagePlanExample stagePlanExample = new StagePlanExample();
            stagePlanExample.createCriteria().andStageOrderNoEqualTo(repaySuccessInfo.getOrderNo()).andRepayDateGreaterThan(now)
                    .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
            stagePlanExample.setOrderByClause("stage_no");
            stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        }

        createRepayBizFlowTask(repaySuccessInfo, stagePlans);
    }


    public void createRepayBizFlowTask(RepaySuccessInfo repayInfo, List<StagePlan> stagePlanList) {
        String bank = repayInfo.getBank().name();

        String bizSerial = UUID.randomUUID().toString();

        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayInfo.getOrderNo());

        List<RepayReq.StagePlanBo> stagePlans = stagePlanList.stream().map(plan -> RepayReq.StagePlanBo.builder()
                .stageOrderNo(repayInfo.getOrderNo())
                .totalStage(stageOrder.getTotalStage())
                .stage(plan.getStageNo())
                .build()).collect(Collectors.toList());

        RepayTransBo bo = RepayTransBo.builder()
                .bank(bank)
                .assetId(stageOrder.getAssetId())
                .bizSerial(bizSerial)
                .repayReq(RepayReq.builder().orderNo(repayInfo.getOrderNo())
                        .uid(stageOrder.getUid())
                        .stagePlans(stagePlans)
                        .bizSerial(bizSerial)
                        .repayTypeEnum(RepayTypeEnum.OFFLINE)
                        .build())
                .dataJson(new JSONObject())
                .loanNo(stageOrder.getLoanReceiptNo())
                .uid(stageOrder.getUid())
                .orderNo(stageOrder.getStageOrderNo())
                .repayDate(repayInfo.getRepayTime())
                .build();
        bo.setBizSupport(BizSupportEnum.REPAY);
        log.info("创建同步还款业务流{}", JSONObject.toJSONString(bo));

        String bsKey = repayConfigs.getRepayBizkey().get(bank);
        bizFlowFactory.createBizFlow(bsKey, bizSerial, new HashMap<>(), bo);
    }





}
