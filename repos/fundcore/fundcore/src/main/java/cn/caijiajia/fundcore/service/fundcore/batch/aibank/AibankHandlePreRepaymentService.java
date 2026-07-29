package cn.caijiajia.fundcore.service.fundcore.batch.aibank;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.CommonSyncRepayService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.aibank.AibankRepaySuccessMqService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @Description 百信通过通用job同步提前还款订单给资方
 * @Author zhuangyusong
 * @Date 2020/6/16 5:09 下午
 **/

@Slf4j
@Component
@SupportBank(BankEnum.AIBANK)
public class AibankHandlePreRepaymentService extends CommonSyncRepayService {

    @Autowired
    private AibankRepaySuccessMqService aibankRepaySuccessMqService;

    @Autowired
    protected StagePlanMapper stagePlanMapper;

    @Override
    public Integer getCount(Date date) {
        log.info("百信开始推送提前还款信息流,Date:{}",DateUtils.dateToString(date, DateStyle.YYYY_MM_DD));
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andRepayDateEqualTo(date)
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        int count = stagePlanMapper.countByExample(stagePlanExample);
        if (count > 0){
            log.info("百信银行推送提前还款信息流{}需要处理{}条记录",DateUtils.dateToString(date, DateStyle.YYYY_MM_DD),count);
            return count;
        }
        log.info("没有符合条件的数据需要推送给资方");
        return count;
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andRepayDateEqualTo(date)
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        stagePlanExample.setOrderByClause("id asc limit " + begin + "," + limit);
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        if (CollectionUtils.isNotEmpty(stagePlans)){
            stagePlans.forEach(stagePlan -> {
                String stageOrderNo = stagePlan.getStageOrderNo();
                ArrayList<Integer> stageNos = Lists.newArrayList(stagePlan.getStageNo());
                if (!aibankRepaySuccessMqService.isCrtRepayTransLog(stageOrderNo, stageNos))  {
                    log.info("开始执行推送{},期数{}",stagePlan.getStageOrderNo(),stageNos.get(0));
                    handleTaskByStageOrder(stagePlan);
                }else{
                    log.info("已经创建还款流水不再推送{},期数{}",stagePlan.getStageOrderNo(),stageNos.get(0));
                }
            });
        }
    }

    /**
     *  在还款日推送提前还款订单的信息流给资方
     * @param stagePlan 还款日为当前日期的提前还款的分期计划
     */
    private void handleTaskByStageOrder (StagePlan stagePlan) {
            // 落transLog
            aibankRepaySuccessMqService.crtRepayTransLog(Objects.requireNonNull(buildRepaySuccessInfo(stagePlan)),TransType.REPAY);
            // 创建业务流
            aibankRepaySuccessMqService.crtRepayBizFlowTask(Objects.requireNonNull(buildRepaySuccessInfo(stagePlan)));
    }

    /**
     * 构建还款成功请求参数
     * @param stagePlan 提前还款的分期计划
     * @return
     */
    private RepaySuccessInfo buildRepaySuccessInfo(StagePlan stagePlan){
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
        if (null != stageOrder){
            RepaySuccessInfo repaySuccessInfo = new RepaySuccessInfo();
            repaySuccessInfo.setOrderNo(stagePlan.getStageOrderNo());
            repaySuccessInfo.setStageList(Lists.newArrayList(stagePlan.getStageNo()));
            repaySuccessInfo.setBank(BankEnum.AIBANK);
            repaySuccessInfo.setUid(stageOrder.getUid());
            repaySuccessInfo.setRepayTime(stagePlan.getHbRepaidTime());
            log.info("百信银行推送提前还款信息流请求参数:{}", JSONObject.toJSONString(repaySuccessInfo));
            return repaySuccessInfo;
        }
        return null;
    }


}
