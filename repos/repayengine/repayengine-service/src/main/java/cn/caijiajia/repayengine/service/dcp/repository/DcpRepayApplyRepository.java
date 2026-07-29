package cn.caijiajia.repayengine.service.dcp.repository;

import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.repository.dto.TRepayApply;
import cn.caijiajia.repayengine.repository.dto.TRepayApplyPayItem;
import cn.caijiajia.repayengine.repository.mapper.TRepayApplyMapper;
import cn.caijiajia.repayengine.repository.mapper.TRepayApplyPayItemMapper;
import cn.caijiajia.repayengine.repository.mapper.TRepayApplyStagePlanItemMapper;
import cn.caijiajia.repayengine.util.ConvertUtils;
import cn.caijiajia.repayengine.util.DateUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.MapUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2020/10/20
 */
@Repository
public class DcpRepayApplyRepository {

    @Autowired
    private TRepayApplyMapper tRepayApplyMapper;

    @Autowired
    private TRepayApplyStagePlanItemMapper tRepayApplyStagePlanItemMapper;

    @Autowired
    private TRepayApplyPayItemMapper tRepayApplyPayItemMapper;

    @Autowired
    private ModelMapper modelMapper;

    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void saveRepayApply(RepayApplyReq req, RepayApplyBo bo) {
        TRepayApply record = modelMapper.map(bo, TRepayApply.class);
        record.setCreateAt(DateUtil.toDate(bo.getRepayApplyDate()));
        record.setCreateBy(CommonConst.REPAY_ENGINE);
        record.setUpdateBy(CommonConst.REPAY_ENGINE);
        record.setRepayLockSerial(bo.getRepayApplyNo());
        record.setRepayType(bo.getRepayCategory().name());
        record.setStatusDesc(bo.getRepayStatus().getCaption());
        record.setExtField(safetyExtField(bo.getExtInfoMap()));
        tRepayApplyMapper.insertSelective(record);

        List<TRepayApplyPayItem> payItems = ConvertUtils.convert(req.getPayToolList(), source -> {
            TRepayApplyPayItem target = modelMapper.map(source, TRepayApplyPayItem.class);
            target.setCreateBy(CommonConst.REPAY_ENGINE);
            target.setUpdateBy(CommonConst.REPAY_ENGINE);
            target.setRepayApplyNo(record.getRepayApplyNo());
            target.setExtInfo(MapUtils.isEmpty(source.getExtInfoMap())?null:JSON.toJSONString(source.getExtInfoMap()));
            return target;
        });
        tRepayApplyPayItemMapper.insertBatch(payItems);
    }

    private String safetyExtField(Map<String, String> repayContext) {
        if (MapUtils.isEmpty(repayContext)) {
            return "{}";
        }
        return JSON.toJSONString(repayContext);
    }
}
