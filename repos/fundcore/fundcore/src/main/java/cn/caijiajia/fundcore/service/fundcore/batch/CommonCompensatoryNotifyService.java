package cn.caijiajia.fundcore.service.fundcore.batch;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.domain.RepayDetailLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.job.offlineRepay.dto.CompensatoryNotifyDto;
import cn.caijiajia.fundcore.mapper.RepayDetailLogMapper;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.BankTokenService;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.util.Lists;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 贷后数据通知通用类
 * @author wwy
 * @since 2025/11/18
 */
@Slf4j
@Service
public class CommonCompensatoryNotifyService implements CompensatoryNotifyService {

    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private StageOrderService stageOrderService;
    @Resource
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private CommonConfigs commonConfigs;
    @Autowired
    private RepayDetailLogService repayDetailLogService;
    @Autowired
    private RepayPlanService repayPlanService;

    @Override
    public void execute(Date date) {
        //获取代偿数据
        Map<String, List<StagePlan>> stagePlanMap = getStagePlanMap(date);
        for (Map.Entry<String, List<StagePlan>> stagePlanListEntry : stagePlanMap.entrySet()) {
            try {
                compensatoryNotify(stagePlanListEntry.getValue(), stagePlanListEntry.getKey());
            }catch (Exception e){
                log.warn("CommonCompensatoryNotifyServiceError ", e);
            }
        }
    }

    /**
     * 创建业务流
     * @param stagePlans
     * @param stageOrderNo
     */
    private void compensatoryNotify(List<StagePlan> stagePlans, String stageOrderNo) {
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(stageOrderNo);
        List<Integer> stageNoList = stagePlans.stream().map(StagePlan::getStageNo).collect(Collectors.toList());
        List<RepayDetailLog> repayLogs =
                repayDetailLogService.queryRepayDetails(stageOrderNo, stageNoList);
        List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlanByOrderNo(stageOrderNo, stageNoList);
        String bsKey = commonConfigs.getSyncBizFlowKeyConfig().get(BizFlowFactsConstants.COMPENSATORY_NOTIFY);
        String bizSerial = UUID.randomUUID().toString();
        RepayReq req = RepayReq.builder()
                .uid(stageOrder.getUid())
                .orderNo(stageOrder.getStageOrderNo())
                .bank(stageOrder.getFund())
                .bizSerial(bizSerial)
                .build();
        JSONObject dataJson = new JSONObject();
        dataJson.put("stageOrder", stageOrder);
        dataJson.put("repayDetailLogs", repayLogs);
        dataJson.put("repayPlans", repayPlanItemBos);
        // 还款上下文
        RepayTransBo bo = RepayTransBo.builder()
                .bizSerial(bizSerial)
                .bank(stageOrder.getFund()).assetId(stageOrder.getAssetId())
                .orderNo(stageOrderNo)
                .uid(stageOrder.getUid())
                .repayReq(req)
                .repayDate(stagePlans.get(0).getHbRepaidTime())
                .stageNoList(stagePlans.stream().map(StagePlan::getStageNo).collect(Collectors.toList()))
                .loanNo(stageOrder.getLoanReceiptNo())
                .amount(stagePlans.stream().mapToInt(StagePlan::getTotalAmount).sum())
                .bizSupport(BizSupportEnum.COMPENSATORY_NOTIFY)
                .stagePlans(stagePlans)
                .dataJson(dataJson)
                .build();
        bizFlowFactory.createBizFlow(bsKey, bizSerial, Maps.newHashMap(), bo);
    }

    /**
     * 取数
     * @param date
     * @return
     */
    private Map<String, List<StagePlan>> getStagePlanMap(Date date){
        Date endDate = new DateTime(date).plusDays(1).withTimeAtStartOfDay().toDate();
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andHbRepaidTimeGreaterThanOrEqualTo(date)
                .andHbRepaidTimeLessThan(endDate)
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andIsMarginEqualTo(true)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        return stagePlans.stream().collect(Collectors.groupingBy(StagePlan::getStageOrderNo));
    }
}
