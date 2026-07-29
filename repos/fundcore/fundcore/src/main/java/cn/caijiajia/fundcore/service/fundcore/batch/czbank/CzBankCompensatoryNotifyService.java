package cn.caijiajia.fundcore.service.fundcore.batch.czbank;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.LimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import com.google.common.collect.Maps;
import groovy.util.logging.Slf4j;
import org.assertj.core.util.Lists;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 稠州银行贷后数据通知Service
 */
@Slf4j
@Service
public class CzBankCompensatoryNotifyService extends LimitQueryService {


    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private StageOrderService stageOrderService;
    @Resource
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private Configs configs;


    @Override
    public Integer getCount(Date date) {
        return stagePlanMapper.countByExample(createStagePlanExample(date));
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        StagePlanExample stagePlanExample = createStagePlanExample(date);
        //增加hb_repaid_time 条件查询字段作为排序字段,避免根据id排序导致索引失效,进行全表扫描
        stagePlanExample.setOrderByClause("hb_repaid_time,id limit " + begin + "," + limit);
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        stagePlans.forEach(this::compensatoryNotify);
    }

    @Override
    public Integer limit() {
        return 500;
    }

    public void execute(Date date) {
        execute0(date);
    }

    private void compensatoryNotify(StagePlan stagePlan) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
        Map<String, Object> bankMap = configs.getBankProperties().get(stageOrder.getFund());
        String bsKey = bankMap.get("notifyBskey").toString();
        String bizSerial = UUID.randomUUID().toString();

        // 还款上下文
        RepayTransBo bo = RepayTransBo.builder()
                .bizSerial(bizSerial)
                .bank(stageOrder.getFund())
                .assetId(stageOrder.getAssetId())
                .orderNo(stagePlan.getStageOrderNo())
                .uid(stageOrder.getUid())
                .repayDate(stagePlan.getHbRepaidTime())
                .stageNoList(Lists.newArrayList(stagePlan.getStageNo()))
                .loanNo(stageOrder.getLoanReceiptNo())
                .amount(stagePlan.getTotalAmount())
                .bizSupport(BizSupportEnum.COMPENSATORY_NOTIFY)
                .build();
        bizFlowFactory.createBizFlow(bsKey, bizSerial, Maps.newHashMap(), bo);

    }

    private StagePlanExample createStagePlanExample(Date date) {
        Date endDate = new DateTime(date).plusDays(1).withTimeAtStartOfDay().toDate();
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andHbRepaidTimeBetween(date, endDate)
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andIsMarginEqualTo(true)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stagePlanExample;
    }

}
