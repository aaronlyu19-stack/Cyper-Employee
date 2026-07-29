package cn.caijiajia.fundcore.service.pipeline.seed;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Created by wangzhiwei on 2019/8/26.
 */
@Slf4j
@Service
public class CommonRecordService {

    @Resource
    private StagePlanService stagePlanService;

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;


    public StageOrder getStageOrder(String stageOrderNo) {
        return stageOrderService.getStageOrderWithBLOBsByOrderNo(stageOrderNo);
    }

    @Transactional
    public void updateRepayStatus(RepayReq repayReq, String errMsg, TransResultStatus status) {
        TransLog updateLog = new TransLog();
        updateLog.setMessage(StringUtils.isNotBlank(errMsg) && errMsg.length() > 45 ?
                errMsg.substring(0, 45) : errMsg);
        updateLog.setResult(status.toString());
        transLogService.updateTransLogByBizSerial(updateLog, repayReq.getBizSerial());
        StagePlanExample stagePlanExample;
        Map<String, List<RepayReq.StagePlanBo>> map = classifyStageOrder(repayReq);//拆分订单
        for (Map.Entry<String, List<RepayReq.StagePlanBo>> entry : map.entrySet()) {
            stagePlanExample = new StagePlanExample();
            stagePlanExample.createCriteria()
                    .andStageOrderNoEqualTo(entry.getKey())
                    .andStageNoIn(Lists.transform(entry.getValue(), input -> input.getStage()))
                    .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
            StagePlan stagePlan = new StagePlan();
            stagePlan.setUpdatedAt(new Date());
            stagePlanService.updateByExampleSelective(stagePlan, stagePlanExample);
        }
    }

    public Map<String, List<RepayReq.StagePlanBo>> classifyStageOrder(RepayReq repayReq) {
        Map<String, List<RepayReq.StagePlanBo>> map = Maps.newHashMap();
        List<RepayReq.StagePlanBo> stagePlanBos = repayReq.getStagePlans();
        classifyStagePlanByOrderNo(map, stagePlanBos);
        return map;
    }


    private void classifyStagePlanByOrderNo(Map<String, List<RepayReq.StagePlanBo>> map, List<RepayReq.StagePlanBo> stagePlanBos) {
        for (RepayReq.StagePlanBo stagePlanBo : stagePlanBos) {
            if (map.containsKey(stagePlanBo.getStageOrderNo())) {
                List<RepayReq.StagePlanBo> plans = map.get(stagePlanBo.getStageOrderNo());
                plans.add(stagePlanBo);
                map.put(stagePlanBo.getStageOrderNo(), plans);
            } else {
                List<RepayReq.StagePlanBo> plans = Lists.newArrayList();
                plans.add(stagePlanBo);
                map.put(stagePlanBo.getStageOrderNo(), plans);
            }
        }
    }

}
