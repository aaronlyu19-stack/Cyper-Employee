package cn.caijiajia.fundcore.service.fundcore.batch;

import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class BatchHandleTaskService extends AbstractLimitQueryService {

    @Autowired
    protected StagePlanService stagePlanService;

    @Autowired
    protected StageOrderService stageOrderService;

    @Autowired
    protected Configs configs;

    public void handleTaskByDate(Date date) {
        execute0(date);
    }


    public void handleTaskByOrderNo(String orderNo) {

    }


}
