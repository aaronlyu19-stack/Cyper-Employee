package cn.caijiajia.repayengine.service.repay.impl;

import cn.caijiajia.repayengine.repository.dto.TRepayApply;
import cn.caijiajia.repayengine.repository.dto.TRepayApplyExample;
import cn.caijiajia.repayengine.repository.dto.TRepayApplyStagePlanItem;
import cn.caijiajia.repayengine.repository.dto.TRepayApplyStagePlanItemExample;
import cn.caijiajia.repayengine.repository.mapper.TRepayApplyMapper;
import cn.caijiajia.repayengine.repository.mapper.TRepayApplyStagePlanItemMapper;
import cn.caijiajia.repayengine.repository.master.dto.TRepayApplyStagePlanItemMaster;
import cn.caijiajia.repayengine.repository.master.dto.TRepayApplyStagePlanItemMasterExample;
import cn.caijiajia.repayengine.repository.master.mapper.TRepayApplyStagePlanItemMasterMapper;
import cn.caijiajia.repayengine.service.repay.IRepayDataCopyService;
import cn.caijiajia.repayengine.service.util.RepayStructMapping;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 还款数据复制服务实现
 * @author: wuqingwu
 * @create: 2025/12/12
 */
@Slf4j
@Service
public class RepayDataCopyServiceImpl implements IRepayDataCopyService {

    @Autowired
    private TRepayApplyMapper repayApplyMapper;
    @Autowired
    private TRepayApplyStagePlanItemMasterMapper repayApplyStagePlanItemMasterMapper;
    @Autowired
    private TRepayApplyStagePlanItemMapper repayApplyStagePlanItemMapper;

    /**
     * 处理还款申请数据复制
     * <p>
     * 该方法负责将还款申请数据从主库同步到当前库，包括还款申请基本信息和分期计划明细。
     * 主要处理逻辑：
     * 1. 检查还款申请是否已存在，如存在则跳过
     * 2. 插入还款申请基本信息
     * 3. 检查分期计划明细是否已存在，如不存在则从主库复制
     *
     * @param save 待保存的还款申请对象
     */
    @Override
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void dealRepayApply(TRepayApply save) {
        // 检查还款申请是否已存在
        TRepayApplyExample example = new TRepayApplyExample();
        example.createCriteria().andRepayApplyNoEqualTo(save.getRepayApplyNo());
        List<TRepayApply> repayApplys = repayApplyMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(repayApplys)) {
            // 还款申请已存在，直接返回
            return;
        }
        // 插入还款申请基本信息
        repayApplyMapper.insertSelective(save);

        // 查询当前库的分期计划明细
        TRepayApplyStagePlanItemExample planItemExample = new TRepayApplyStagePlanItemExample();
        planItemExample.createCriteria().andRepayApplyNoEqualTo(save.getRepayApplyNo());
        List<TRepayApplyStagePlanItem> tRepayApplyStagePlanItems = repayApplyStagePlanItemMapper.selectByExample(planItemExample);
        if(CollectionUtils.isEmpty(tRepayApplyStagePlanItems)){
            // 当前库不存在分期计划明细，从主库查询
            TRepayApplyStagePlanItemMasterExample planItemMasterExample = new TRepayApplyStagePlanItemMasterExample();
            planItemMasterExample.createCriteria().andRepayApplyNoEqualTo(save.getRepayApplyNo());
            List<TRepayApplyStagePlanItemMaster> tRepayApplyStagePlanItemMasters = repayApplyStagePlanItemMasterMapper.selectByExample(planItemMasterExample);
            if(CollectionUtils.isNotEmpty(tRepayApplyStagePlanItemMasters)){
                // 将主库的分期计划明细转换并批量插入到当前库
                List<TRepayApplyStagePlanItem> stagePlanItemList = RepayStructMapping.INSTANCE.convertStagePlanItems(tRepayApplyStagePlanItemMasters);
                repayApplyStagePlanItemMapper.insertBatch(stagePlanItemList);
            }
        }
    }

}