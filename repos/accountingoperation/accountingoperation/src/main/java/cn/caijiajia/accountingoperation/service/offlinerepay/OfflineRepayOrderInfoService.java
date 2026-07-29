package cn.caijiajia.accountingoperation.service.offlinerepay;

import cn.caijiajia.accountingoperation.bo.offlinerepay.OfflineRepayOrderInfoBo;
import cn.caijiajia.accountingoperation.bo.offlinerepay.OfflineRepayOrderInfoExtentBo;
import cn.caijiajia.accountingoperation.domain.OfflineRepayOrderInfo;
import cn.caijiajia.accountingoperation.domain.OfflineRepayOrderInfoExample;
import cn.caijiajia.accountingoperation.mapper.OfflineRepayOrderInfoMapper;
import cn.caijiajia.accountingoperation.util.DateUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * date 2019/9/12
 * time 下午6:32
 *
 * @author lilongsheng
 */
@Slf4j
@Service
public class OfflineRepayOrderInfoService {
    @Autowired
    private OfflineRepayOrderInfoMapper offlineRepayOrderInfoMapper;

    public void insertBatch(List<OfflineRepayOrderInfoBo> offlineRepayOrderInfoBos) {
        offlineRepayOrderInfoMapper.insertBatch(offlineRepayOrderInfoBos);

    }

    public List<OfflineRepayOrderInfoBo> selectByWorkOrderNo(String workOrderNo) {
        List<OfflineRepayOrderInfoBo> offlineRepayOrderInfoBos = Lists.newArrayList();
        OfflineRepayOrderInfoExample example = new OfflineRepayOrderInfoExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        List<OfflineRepayOrderInfo> offlineRepayOrderInfos = offlineRepayOrderInfoMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(offlineRepayOrderInfos)) {
            return Collections.emptyList();
        }
        offlineRepayOrderInfos.forEach(v -> {
            OfflineRepayOrderInfoBo bo = new OfflineRepayOrderInfoBo();
            BeanUtils.copyProperties(v, bo);
            offlineRepayOrderInfoBos.add(bo);
        });
        return offlineRepayOrderInfoBos;
    }

    public Map<String,List<OfflineRepayOrderInfoBo>> selectByWorkOrderNoGroupByOrder(String workOrderNo){
        OfflineRepayOrderInfoExample example = new OfflineRepayOrderInfoExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        List<OfflineRepayOrderInfo> offlineRepayOrderInfos = offlineRepayOrderInfoMapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isEmpty(offlineRepayOrderInfos)) {
            return Maps.newHashMap();
        }
        List<OfflineRepayOrderInfoBo> orderInfoBos = offlineRepayOrderInfos.stream().map(v -> {
            OfflineRepayOrderInfoBo bo = new OfflineRepayOrderInfoBo();
            BeanUtils.copyProperties(v, bo);
            if (StringUtils.isNotBlank(v.getExtend())) {
                bo.setExtentBo(JSON.parseObject(v.getExtend(), OfflineRepayOrderInfoExtentBo.class));
            }
            return bo;
        }).collect(Collectors.toList());
        return orderInfoBos.stream().collect(Collectors.groupingBy(it -> it.getOrderNo()));
    }

    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void updateExtend(List<OfflineRepayOrderInfoBo> orderInfoBos){
        for(OfflineRepayOrderInfoBo item : orderInfoBos){
            if(item.getExtentBo() != null) {
                OfflineRepayOrderInfo record = new OfflineRepayOrderInfo();
                record.setId(item.getId());
                record.setExtend(JSON.toJSONString(item.getExtentBo()));
                offlineRepayOrderInfoMapper.updateByPrimaryKeySelective(record);
            }
        }

    }

    public List<OfflineRepayOrderInfo> selectByWorkOrderNos(List<String> workOrderNos){
        OfflineRepayOrderInfoExample example = new OfflineRepayOrderInfoExample();
        example.createCriteria().andWorkOrderNoIn(workOrderNos);
        return offlineRepayOrderInfoMapper.selectByExampleWithBLOBs(example);
    }

    public List<OfflineRepayOrderInfo> selectByUid(String uid, int day){
        OfflineRepayOrderInfoExample example = new OfflineRepayOrderInfoExample();
        example.createCriteria().andUidEqualTo(uid).andCreatedAtBetween(DateUtil.currentDateAddDay(DateUtil.getStartTimeOfDay(new Date()).toDate(), day), DateUtil.getStartTimeOfDay(new Date()).toDate());
        return offlineRepayOrderInfoMapper.selectByExampleWithBLOBs(example);
    }

    /**
     * 查询指定时间内还款订单信息
     * @param uid
     * @param orderList
     * @param day
     * @return
     */
    public Map<String, List<OfflineRepayOrderInfo>> queryOfflineOrderInfo(String uid, List<String> orderList, int day){
        List<OfflineRepayOrderInfo> offlineRepayOrderInfos = selectByUid(uid, day);
        Map<String, List<OfflineRepayOrderInfo>> offlineRepayOrderMap = new HashMap<>();
        for (String orderNo : orderList) {
            List<OfflineRepayOrderInfo> orderInfos = offlineRepayOrderInfos.stream().filter(it -> orderNo.equals(it.getOrderNo())).collect(Collectors.toList());
            offlineRepayOrderMap.put(orderNo, orderInfos);
        }
        return offlineRepayOrderMap;
    }
}
