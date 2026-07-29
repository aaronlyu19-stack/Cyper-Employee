package cn.caijiajia.fundcore.service.fundcore.batch.zjrcbank;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.mapper.RepayDetailLogMapper;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.LimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.common.BankTokenService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import com.google.common.collect.Maps;
import groovy.util.logging.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.assertj.core.util.Lists;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * 紫金贷后数据通知Service
 */
@Slf4j
@Service
public class ZjrcbankCompensatoryNotifyService extends LimitQueryService {

    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private StageOrderService stageOrderService;
    @Resource
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private CommonConfigs commonConfigs;
    @Autowired
    private BankTokenService bankTokenService;
    @Autowired
    private RepayDetailLogMapper repayDetailLogMapper;

    @Override
    public Integer getCount(Date date) {
        return stagePlanMapper.countByExample(createStagePlanExample(date));
    }

    public void execute(Date date) {
        execute0(date);
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        StagePlanExample stagePlanExample = createStagePlanExample(date);
        stagePlanExample.setOrderByClause("id limit " + begin + "," + limit);
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        stagePlans.forEach(this::compensatoryNotify);
    }

    private void compensatoryNotify(StagePlan stagePlan) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
        String bsKey = commonConfigs.getSyncBizFlowKeyConfig().get(BizFlowFactsConstants.COMPENSATORY_NOTIFY);
        String bizSerial = UUID.randomUUID().toString();

        //直接取stage_plan表的数据
        List<RepayReq.StagePlanBo> stagePlanBos = buildStagePlans(stagePlan.getPrincipal(),stagePlan.getInterest(),stagePlan.getFee(),stageOrder,stagePlan.getStageNo());

        RepayReq req = RepayReq.builder()
                .uid(stageOrder.getUid())
                .orderNo(stageOrder.getStageOrderNo())
                .stagePlans(stagePlanBos)
                .bank(stageOrder.getFund())
                .bizSerial(bizSerial)
                .build();
        // 还款上下文
        RepayTransBo bo = RepayTransBo.builder()
                .bizSerial(bizSerial)
                .bank(stageOrder.getFund()).assetId(stageOrder.getAssetId())
                .orderNo(stagePlan.getStageOrderNo())
                .uid(stageOrder.getUid())
                .repayReq(req)
                .repayDate(stagePlan.getHbRepaidTime())
                .stageNoList(Lists.newArrayList(stagePlan.getStageNo()))
                .loanNo(stageOrder.getLoanReceiptNo())
                .amount(stagePlan.getTotalAmount())
                .bizSupport(BizSupportEnum.COMPENSATORY_NOTIFY)
                .build();

        bizFlowFactory.createBizFlow(bsKey, bizSerial, Maps.newHashMap(), bo);

    }

    @Override
    public Integer limit() {
        return 500;
    }

    private StagePlanExample createStagePlanExample(Date date) {
        Date endDate = new DateTime(date).plusDays(1).withTimeAtStartOfDay().toDate();
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andHbRepaidTimeGreaterThanOrEqualTo(date)
                .andHbRepaidTimeLessThan(endDate)
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andIsMarginEqualTo(true)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stagePlanExample;
    }

    private RepayDetailLogExample convertRepayDetailLogExample(StagePlan stagePlan){
        RepayDetailLogExample repayDetailLogExample = new RepayDetailLogExample();
        repayDetailLogExample.createCriteria()
                .andFundEqualTo(stagePlan.getFund())
                .andStageOrderNoEqualTo(stagePlan.getStageOrderNo())
                .andStageNoEqualTo(stagePlan.getStageNo());
        return repayDetailLogExample;
    }

    private List<RepayReq.StagePlanBo> buildStagePlans(Integer principle, Integer interest, Integer fee,
                                                       StageOrder stageOrder, Integer stageNo) {
        List<RepayReq.StagePlanBo> stagePlans = com.google.common.collect.Lists.newArrayList();
        stagePlans.add(RepayReq.StagePlanBo.builder()
                .stageOrderNo(stageOrder.getStageOrderNo())
                .stage(stageNo) //期次数
                .totalStage(stageOrder.getTotalStage()) //总期数
                .principal(principle) //本金
                .interest(interest)
                .totalAmount(principle + interest) //应还总金额
                .fee(fee)//罚息
                .build());
        return stagePlans;
    }
}
