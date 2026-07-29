package cn.caijiajia.lendengine.service.impl.refuild;

import cn.caijiajia.lendengine.common.bo.RebuildOrderBo;
import cn.caijiajia.lendengine.common.req.QueryRebuildOrderReq;
import cn.caijiajia.lendengine.common.resp.QueryRebuildOrderResp;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.rebuild.RebuildOrderQueryService;
import groovy.util.logging.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author handian
 * @Date 2021/11/16 18:07
 * @Description:
 */
@Service
@Slf4j
public class RebuildOrderOrderQueryServiceImpl implements RebuildOrderQueryService {


    @Autowired
    private ILendApplyService lendApplyService;

    @Override
    public QueryRebuildOrderResp rebuildOrderQuery(QueryRebuildOrderReq req) {
        List<LendApply> lendApplies = lendApplyService.queryRebuildOrdersByUid(req.getUid());
        List<RebuildOrderBo> rebuildOrderBos = new ArrayList<>(lendApplies.size());
        //一个parentBizserial多个对象的记录
        lendApplies = lendApplies.stream()
                .collect(Collectors.groupingBy(LendApply::getParentBizSerial))
                .entrySet().stream()
                .filter(entry -> entry.getValue().size() > 1)
                .map(Map.Entry::getValue)
                .flatMap(List::stream)
                .sorted(Comparator.comparing(LendApply::getCreatedAt))
                .collect(Collectors.toList());
        for (LendApply lendApply : lendApplies) {
            //第一次创建的订单
            LendApply firstLendApply = lendApplies.stream()
                    .filter(apply -> apply.getParentBizSerial().equals(lendApply.getParentBizSerial()))
                    .findFirst()
                    .orElse(lendApply);
            RebuildOrderBo orderBo = RebuildOrderBo.builder()
                    .orderNo(lendApply.getOrderNo())
                    .firstOrderNo(firstLendApply.getOrderNo())
                    .createdAt(lendApply.getCreatedAt())
                    .applyTime(lendApply.getApplyTime())
                    .build();
            rebuildOrderBos.add(orderBo);
        }
        return QueryRebuildOrderResp.builder().rebuildOrderBos(rebuildOrderBos).build();
    }

}
