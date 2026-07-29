package cn.caijiajia.repayengine.service.repay.repositoryproxy;

import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentStagePlanItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.repository.dto.TRepayApply;
import cn.caijiajia.repayengine.repository.dto.TRepayApplyPayItem;
import cn.caijiajia.repayengine.repository.dto.TRepayApplyStagePlanItem;
import cn.caijiajia.repayengine.repository.mapper.TRepayApplyMapper;
import cn.caijiajia.repayengine.repository.mapper.TRepayApplyPayItemMapper;
import cn.caijiajia.repayengine.repository.mapper.TRepayApplyStagePlanItemMapper;
import cn.caijiajia.repayengine.util.ConvertUtils;
import cn.caijiajia.repayengine.util.DateUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * 还款数据仓储代理，封装还款申请及其计划、支付明细的持久化操作。
 *
 * @author liMingLiang
 * @date 2020/12/7
 */
@Slf4j
@Repository
public class RepayRepositoryProxy {

    @Autowired
    private TRepayApplyMapper tRepayApplyMapper;

    @Autowired
    private TRepayApplyStagePlanItemMapper tRepayApplyStagePlanItemMapper;

    @Autowired
    private TRepayApplyPayItemMapper tRepayApplyPayItemMapper;

    /**
     * savePlanInfo  是否保存订单分期表信息
     * @param repayContext
     * @param savePlanInfo
     */
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void saveRepayApply(RepayApplyContext repayContext,Boolean savePlanInfo) {
        TRepayApply record = new TRepayApply();
        BeanUtils.copyProperties(repayContext.getBo(), record);
        record.setCreateAt(DateUtil.toDate(repayContext.getBo().getRepayApplyDate()));
        record.setCreateBy(CommonConst.REPAY_ENGINE);
        record.setUpdateBy(CommonConst.REPAY_ENGINE);
        record.setBizSerial(repayContext.getBizSerial());
        record.setRepayApplyNo(repayContext.getBo().getRepayApplyNo());
        record.setRepayLockSerial(repayContext.getBo().getRepayApplyNo());
        record.setRepayType(repayContext.getBo().getRepayCategory().name());
        record.setRepayWay(repayContext.getBo().getRepayWay().name());
        record.setRepayStatus(repayContext.getBo().getRepayStatus().name());
        record.setStatusDesc(repayContext.getBo().getRepayStatus().getCaption());
        record.setExtField(safetyExtField(repayContext.getBo().getExtInfoMap()));
        tRepayApplyMapper.insertSelective(record);

        if(savePlanInfo){
            List<StagePlanItem> stagePlanItemList = repayContext.getBo().getStagePlanItemList();
            if (CollectionUtils.isNotEmpty(stagePlanItemList)) {
                List<TRepayApplyStagePlanItem> stagePlanItems = ConvertUtils.convert(stagePlanItemList, source -> {
                    TRepayApplyStagePlanItem target = new TRepayApplyStagePlanItem();
                    BeanUtils.copyProperties(source, target);
                    target.setCreateBy(CommonConst.REPAY_ENGINE);
                    target.setUpdateBy(CommonConst.REPAY_ENGINE);
                    target.setRepayApplyNo(record.getRepayApplyNo());
                    target.setUid(record.getUid());
                    return target;
                });
                tRepayApplyStagePlanItemMapper.insertBatch(stagePlanItems);
            }
        }
        List<PayToolItem> payItemList = repayContext.getBo().getPayToolItemList();
        if (payItemList != null && payItemList.size() > 0) {
            List<TRepayApplyPayItem> payItems = ConvertUtils.convert(payItemList, source -> {
                TRepayApplyPayItem target = new TRepayApplyPayItem();
                BeanUtils.copyProperties(source, target);
                target.setPayAmount(source.getPayableAmount());
                target.setPayType(source.getPayType().name());
                target.setCreateBy(CommonConst.REPAY_ENGINE);
                target.setUpdateBy(CommonConst.REPAY_ENGINE);
                target.setRepayApplyNo(record.getRepayApplyNo());
                target.setExtInfo(MapUtils.isEmpty(source.getExtInfoMap())?null:JSON.toJSONString(source.getExtInfoMap()));
                return target;
            });
            tRepayApplyPayItemMapper.insertBatch(payItems);
        }
    }

    private String safetyExtField(Map<String, String> repayContext) {
        if (MapUtils.isEmpty(repayContext)) {
            return "{}";
        }
        return JSON.toJSONString(repayContext);
    }

    public void saveRepayApplyStagePlanItem(List<RepaymentStagePlanItem> stagePlanItemList, String repayApplyNo, String uid) {
        if (CollectionUtils.isNotEmpty(stagePlanItemList)) {
            List<TRepayApplyStagePlanItem> stagePlanItems = ConvertUtils.convert(stagePlanItemList, source -> {
                TRepayApplyStagePlanItem target = new TRepayApplyStagePlanItem();
                BeanUtils.copyProperties(source, target);
                target.setCreateBy(CommonConst.REPAY_ENGINE);
                target.setUpdateBy(CommonConst.REPAY_ENGINE);
                target.setRepayApplyNo(repayApplyNo);
                target.setUid(uid);
                return target;
            });
            tRepayApplyStagePlanItemMapper.insertBatch(stagePlanItems);
        }
    }

}
