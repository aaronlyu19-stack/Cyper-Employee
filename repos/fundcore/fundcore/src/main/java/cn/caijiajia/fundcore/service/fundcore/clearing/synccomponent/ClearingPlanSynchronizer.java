package cn.caijiajia.fundcore.service.fundcore.clearing.synccomponent;

import cn.caijiajia.fundcore.bo.job.ClearingSyncComponentBo;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCheckHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.synccomponent.handler.ClearingPlanSyncHandlerFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author MJC
 * @create 2022/3/11
 * @desc 二清 还款计划成分同步器
 **/
@Slf4j
@Service
public class ClearingPlanSynchronizer {

    @Autowired
    private ClearingCheckHelper clearingCheckHelper;
    @Autowired
    private ClearingPlanSyncHandlerFactory clearingPlanSyncHandlerFactory;

    /**
     * 1. 解析文件获取对应应还成分数据
     * 2. 对数据进行处理
     * 2.1 校验数据
     * 2.2 数据变更
     *
     * @param clearingSyncComponentBo
     */
    public void syncPlan(ClearingSyncComponentBo clearingSyncComponentBo) {
        // 根据配置 可支持的二清资方 做二清还款计划保存
        if (!clearingCheckHelper.supportBank(clearingSyncComponentBo.getBank())) {
            return;
        }
        clearingPlanSyncHandlerFactory.getBuilder(clearingSyncComponentBo.getFileType()).handle(clearingSyncComponentBo);
    }

}
