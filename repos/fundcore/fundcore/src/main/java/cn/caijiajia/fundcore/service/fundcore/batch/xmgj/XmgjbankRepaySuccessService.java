package cn.caijiajia.fundcore.service.fundcore.batch.xmgj;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.AbstractRepaySuccessService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@SupportBank(value = BankEnum.XMGJBANK)
public class XmgjbankRepaySuccessService extends AbstractRepaySuccessService {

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
    @Autowired
    private TransLogMapper transLogMapper;

    private static final String INCOME_NOTIFY_TEMPLATE = "%s.REPAY.INCOME.NOTIFY";
    private static final String GRAY_INCOME_NOTIFY_TEMPLATE = "%s.GRAY.INCOME.NOTIFY";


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

        if (now.after(DateUtils.addDay(stagePlan.getRepayDate(), integer + 1))) {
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

        createRepayBizFlowTask(repaySuccessInfo, stagePlans);
    }


    protected void createRepayBizFlowTask(RepaySuccessInfo repayInfo, List<StagePlan> stagePlanList) {
        String bank = repayInfo.getBank().name();

        String bizSerial = UUID.randomUUID().toString();

        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayInfo.getOrderNo());

        List<RepayReq.StagePlanBo> stagePlans = stagePlanList.stream().map(plan -> RepayReq.StagePlanBo.builder()
                .stageOrderNo(repayInfo.getOrderNo())
                .totalStage(stageOrder.getTotalStage())
                .stage(plan.getStageNo())
                .build()).collect(Collectors.toList());

        createTransLog(stageOrder,stagePlanList,bizSerial, TransType.REPAY.toString());

        TransLogExample example = new TransLogExample();
        example.createCriteria().andStageOrderNoEqualTo(repayInfo.getOrderNo())
                .andEndStageLessThanOrEqualTo(repayInfo.getStageList().get(0))
                .andTransTypeEqualTo(TransType.INCOME.toString());
        List<TransLog> transLogs = transLogMapper.selectByExample(example);
        transLogs.sort(Comparator.comparing(TransLog::getBeginStage).reversed());
        TransLog log = transLogs.stream().filter(transLog -> transLog.getBeginStage() <= repayInfo.getStageList().get(0)).findAny().orElse(null);
        if (log == null){
            XmgjbankRepaySuccessService.log.warn("入账income记录不存在");
            return;
        }
        RepayTransBo bo = RepayTransBo.builder()
                .bank(bank).assetId(stageOrder.getAssetId())
                .bizSerial(bizSerial)
                .deductChannel(log.getDeductChannel())
                .repayReq(RepayReq.builder().orderNo(repayInfo.getOrderNo())
                        .uid(stageOrder.getUid())
                        .cardNo(log.getCardNo())
                        .stagePlans(stagePlans)
                        .bizSerial(bizSerial)
                        .build())
                .dataJson(new JSONObject())
                .isMargin(Boolean.FALSE)
                .loanNo(stageOrder.getLoanReceiptNo())
                .uid(stageOrder.getUid())
                .orderNo(stageOrder.getStageOrderNo())
                .repayDate(repayInfo.getRepayTime())
                .stageNoList(repayInfo.getStageList())
                .build();
        bo.setBizSupport(BizSupportEnum.REPAY);
        XmgjbankRepaySuccessService.log.info("创建同步还款业务流{}", JSONObject.toJSONString(bo));

//        String bsKey = repayConfigs.getRepayBizkey().get(bank);
        String bsKey = repayConfigs.getRepayBizkey().get(String.format(GRAY_INCOME_NOTIFY_TEMPLATE, bank));
        if (StringUtils.isBlank(bsKey)) {
            bsKey = repayConfigs.getRepayBizkey().get(String.format(INCOME_NOTIFY_TEMPLATE, bank));
        }
        bizFlowFactory.createBizFlow(bsKey, bizSerial, new HashMap<>(), bo);
    }


}
