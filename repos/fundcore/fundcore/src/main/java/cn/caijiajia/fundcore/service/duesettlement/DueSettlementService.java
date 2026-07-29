package cn.caijiajia.fundcore.service.duesettlement;

import cn.caijiajia.fundcore.bo.duesettlement.DueSettlementBo;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.mapper.DueSettlementMapper;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengxiaojie
 */
@Slf4j
@Service
public class DueSettlementService {

    @Autowired
    private DueSettlementMapper dueSettlementMapper;

    @Autowired
    private StagePlanService stagePlanService;

    /**
     * 共3大块数据
     * 一、所有用户未还款，满足代偿回购的分期
     * 二、用户切扣日后还款
     * 1、切扣日是0，有时间 比如宁银，切扣日0，时间21:35, 则直接判断hb_repaid_time >= 应还款日 + 21:35
     * 2、切扣日大于0，无时间 D+1日的 0点 则直接判断 hb_repaid_time >= 应还款日 + 切扣日 + 1。如应还款日6月18，配置D+1，则判断 hb_repaid_time >= 6月19 + 1 + 1
     * 3、切扣日大于0，时间 大于0 D+1日 22:00 ，则判断 hb_repaid_time >= 应还款日 + 切扣日 + 时间 如应还款日6月18，配置D+1，时间22:00，则判断 hb_repaid_time >= 6月19 + 22:00
     * 三、如果对资状态pay_off，说明拉取数据的时候，已经发生代偿。则判断fund_repaid_time = 当前日期 - 1
     *
     * @param dueSettlementBo
     * @return
     */
    List<StagePlan> getDueSettlementPlan(DueSettlementBo dueSettlementBo) {
        List<StagePlan> finalList = new ArrayList<>();
        List<StagePlan> stagePlanNoList = new ArrayList<>();
        // 所有用户未还款，满足切扣时间的分期
        List<StagePlan> dueSettlementStageNoList = getHbStatusLendingStagePlan(dueSettlementBo);
        log.info("获取用户未还款，满足切扣时间的分期是{}", JSON.toJSONString(dueSettlementStageNoList));
        stagePlanNoList.addAll(dueSettlementStageNoList);

        // 用户切扣时间后的还款分期，里面分3个场景
        List<StagePlan> dueSettleHbPayOffStageNo = getHbPayOffAfterCutRepay(dueSettlementBo);
        log.info("获取用户切扣时间后的还款分期是{}", JSON.toJSONString(dueSettleHbPayOffStageNo));
        stagePlanNoList.addAll(dueSettleHbPayOffStageNo);

        // 对资已结清，判断代偿日
//        List<StagePlan> dueSettleFundPayOffStageNo = getFundPayOffWhenCurrentDay(dueSettlementBo);
//        log.info("获取代偿日对资已结清还款分期是{}", JSON.toJSONString(dueSettleFundPayOffStageNo));
//        stagePlanNoList.addAll(dueSettleFundPayOffStageNo);

        stagePlanNoList.forEach(stageNoPlan -> {
            StagePlan stagePlan = stagePlanService.getStagePlan(stageNoPlan.getStageOrderNo(), stageNoPlan.getStageNo());
            if (stagePlan != null) {
                finalList.add(stagePlan);
            }
        });

        return finalList.stream().filter(stagePlan -> {
            // 如果对资还款时间是10天前，则跳出
            if (stagePlan.getFundRepaidTime() != null && DateUtils.betweenDays(stagePlan.getFundRepaidTime(), DateUtils.addDay(new Date(), -10)) < 0) {
                log.info("分期计划实结时间10天外，不触发计算", stagePlan);
                return false;
            }
            return true;
        }).collect(Collectors.toList());


    }

    /**
     * 获取用户满足代偿、回购条件未还分期
     *
     * @param dueSettlementBo
     * @return
     */
    private List<StagePlan> getHbStatusLendingStagePlan(DueSettlementBo dueSettlementBo) {
        // 所有用户未还款，满足切扣时间的分期
        List<StagePlan> dueSettlementStageNoList = dueSettlementMapper.getDueSettleStageNo(dueSettlementBo);

        return !CollectionUtils.isEmpty(dueSettlementStageNoList) ? dueSettlementStageNoList : new ArrayList<>();
    }

    /**
     * 获取用户切扣后或信息流推送截止后，还款的分期计划列表
     */
    private List<StagePlan> getHbPayOffAfterCutRepay(DueSettlementBo dueSettlementBo) {
        List<StagePlan> dueSettleHbPayOffStageNo = dueSettlementMapper.getDueSettleHbPayOffStageNo(dueSettlementBo);

        return !CollectionUtils.isEmpty(dueSettleHbPayOffStageNo) ? dueSettleHbPayOffStageNo : new ArrayList<>();
    }

    /**
     * 获取当天被代偿、回购的分期
     *
     * @param dueSettlementBo
     * @return
     */
    private List<StagePlan> getFundPayOffWhenCurrentDay(DueSettlementBo dueSettlementBo) {
        List<StagePlan> dueSettleHbPayOffStageNo = dueSettlementMapper.getDueSettleFundPayOffStageNo(dueSettlementBo);

        return !CollectionUtils.isEmpty(dueSettleHbPayOffStageNo) ? dueSettleHbPayOffStageNo : new ArrayList<>();
    }
}
