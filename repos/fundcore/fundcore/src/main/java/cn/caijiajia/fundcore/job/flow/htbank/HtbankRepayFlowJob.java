package cn.caijiajia.fundcore.job.flow.htbank;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.config.job.HtbankJobActive;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.mapper.StageOrderMapper;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BankBizDecisionService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: 华通银行还款
 * @Author: zhanghua
 * @CreateDate: 2019/11/15 2:46 下午
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019/11/15 2:46 下午
 * @UpdateRemark:
 * @Version: 1.0
 */
@HtbankJobActive
@JobInfo(jobName = "htbankRepayFlowJob")
@Slf4j
public class HtbankRepayFlowJob extends FundcoreJobExecutor {

    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private StageOrderMapper stageOrderMapper;
    @Autowired
    private RepayConfigs repayConfigs;
    @Autowired
    private BankBizDecisionService bankBizDecisionService;
    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Override
    public void executeInternal(String externalData) {
        
        try {
            Date date;
            if (StringUtils.isNotBlank(externalData)) {
                date = DateUtils.stringToDate(externalData, DateStyle.YYYY_MM_DD);
            } else {
                date = DateTime.now().withTimeAtStartOfDay().toDate();
            }
            // 判断是否有限制日期
            StagePlanExample stagePlanExample = new StagePlanExample();
            stagePlanExample.createCriteria()
                    .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name())
                    .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name())
                    .andRepayDateEqualTo(date)
                    .andHbRepaidTimeLessThan(date)
                    .andHbPreStatusEqualTo(RepayCheckEnum.REPAY_ADVANCE.toString());
            List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
            stagePlans.stream().forEach(stagePlan -> {
                String bizSerial = UUID.randomUUID().toString();
                RepaySuccessInfo repaySuccessInfo = new RepaySuccessInfo();
                repaySuccessInfo.setBank(BankEnum.HTBANK);
                repaySuccessInfo.setOrderNo(stagePlan.getStageOrderNo());
                repaySuccessInfo.setStageList(Lists.newArrayList(stagePlan.getStageNo()));
                repaySuccessInfo.setRepayTime(new Date());
                createRepayBizFlowTask(repaySuccessInfo, stagePlan, bizSerial, null, false);
            });
        } catch (
                Exception e) {
            log.warn("华通还款Job异常", e);
            throw new CjjServerException(ErrorResponse.JOB_EXECUTE_EXCEPTION_CODE, ErrorResponse.JOB_EXECUTE_EXCEPTION_MSG);
        }

    }

    /**
     * 创建代偿还款流程
     *
     * @param repayInfo
     * @param stagePlan
     * @param bizSerial
     * @param amount
     * @param isSettleAdvance
     */
    protected void createRepayBizFlowTask(RepaySuccessInfo repayInfo, StagePlan stagePlan,
                                          String bizSerial, Integer amount, Boolean isSettleAdvance) {
        log.info("开始创建华通还款业务流{}", JSON.toJSONString(repayInfo));
        String bank = repayInfo.getBank().name();
        String bsKey = getRepayBsKey(stagePlan.getFund(),stagePlan.getAssetId());
        StageOrder stageOrder = stageOrderMapper.selectByOrderNo(repayInfo.getOrderNo());
        if (StagePlanStatusEnum.PAY_OFF.name().equals(stageOrder.getHbStatus())) {
            log.info("订单已结清，不推送");
            return;
        }

        Map<String, Object> facts = bankBizDecisionService.getBankBizDecision(bank);
        List<RepayReq.StagePlanBo> stagePlans = new ArrayList<>();

        RepayReq.StagePlanBo stagePlanBo = RepayReq.StagePlanBo.builder()
                .stageOrderNo(repayInfo.getOrderNo())
                .totalStage(stageOrder.getTotalStage())
                .stage(stagePlan.getStageNo())
                .build();
        stagePlans.add(stagePlanBo);

        // 还款上下文
        RepayTransBo bo = RepayTransBo.builder()
                .bizSerial(bizSerial).bank(bank).assetId(stageOrder.getAssetId())
                .repayReq(RepayReq.builder().orderNo(repayInfo.getOrderNo()).uid(stageOrder.getUid()).stagePlans(stagePlans).bizSerial(bizSerial).build())
                .dataJson(new JSONObject())
                .stageNoList(stagePlans.stream().map(RepayReq.StagePlanBo::getStage).collect(Collectors.toList()))
                .loanNo(stageOrder.getLoanReceiptNo())
                .uid(stageOrder.getUid())
                .orderNo(stageOrder.getStageOrderNo())
                .settle(isSettleAdvance)
                .repayDate(repayInfo.getRepayTime())
                .amount(amount)
                .build();
        log.info("创建华通还款业务流{}", JSONObject.toJSONString(bo));
        bizFlowFactory.createBizFlow(bsKey, bizSerial, facts, bo);
    }

    /**
     * 智能获取线下还款业务流
     *
     * @param bank
     * @param assetId
     * @return
     */
    private String getRepayBsKey(String bank, String assetId) {
        if (Strings.isNullOrEmpty(assetId)) {
            String offlineBsKey = repayConfigs.getRepayBizkey().get(bank + ".OFFLINE");
            return Strings.isNullOrEmpty(offlineBsKey) ? repayConfigs.getRepayBizkey().get(bank) : offlineBsKey;
        }

        String bsKey = getRepayBsKey(bank + "." + assetId, null);
        if (Strings.isNullOrEmpty(bsKey)) {
            return getRepayBsKey(bank, null);
        }
        return bsKey;
    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.HTBANK.name());
        return externalData;
    }
}
