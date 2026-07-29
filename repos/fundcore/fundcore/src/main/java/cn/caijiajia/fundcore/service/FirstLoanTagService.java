package cn.caijiajia.fundcore.service;

import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.FirstLoanTagEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class FirstLoanTagService{

    @Autowired
    private StageService stageService;

    @Autowired
    private DistributedLock distributedLock;

    public boolean pasteFirstLoanTag(String bank,String uid,String stageOrderNo) {

        String lock = String.join(":", "firstLoanTag", bank, uid);

        distributedLock.lock(lock);
        try {
            List<StageOrder> stageOrders = this.stageService.querySuccessOrderByUid(uid);
            if (CollectionUtils.isEmpty(stageOrders)) {
                log.warn("未查询到该用户下放款成功的订单,{}",uid);
                return false;
            }
            if (stageOrders.size() > 1) {
                this.stageService.updateFirstLoanTagByStageOrderNo(stageOrderNo, FirstLoanTagEnum.NOT_FIRST_LOAN.getCode());
                return true;
            }
            if (stageOrders.get(0).getStageOrderNo().equals(stageOrderNo)) {
                this.stageService.updateFirstLoanTagByStageOrderNo(stageOrderNo, FirstLoanTagEnum.FIRST_LOAN.getCode());
                return true;
            }
            if (StringUtils.isNotBlank(stageOrders.get(0).getFirstLoanTag())) {
                log.warn("查询到该用户下只有一笔订单，但单号不符，打复借标志");
                this.stageService.updateFirstLoanTagByStageOrderNo(stageOrderNo, FirstLoanTagEnum.NOT_FIRST_LOAN.getCode());
                return true;
            }
            return false;
        } catch (Exception e) {
            log.warn("放款订单打首复借标志异常，{},{},{}",bank,stageOrderNo,uid,e);
            return false;
        }finally {
            distributedLock.unlock(lock);
        }
    }
}
