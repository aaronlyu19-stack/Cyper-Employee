package cn.caijiajia.accountingoperation.service.accountadjust;

import cn.caijiajia.accountingoperation.common.bo.WorkOrderAccountTradeBo;
import cn.caijiajia.accountingoperation.common.dto.WorkOrderAccountTradeDto;
import cn.caijiajia.accountingoperation.domain.TWorkOrderAccountTrade;
import cn.caijiajia.accountingoperation.domain.TWorkOrderAccountTradeExample;
import cn.caijiajia.accountingoperation.mapper.TWorkOrderAccountTradeMapper;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * date 2019/6/12
 * time 下午4:01
 *
 * @author lilongsheng
 */
@Repository
public class WorkOrderAccountTradeRepository {

    @Autowired
    private TWorkOrderAccountTradeMapper tWorkOrderAccountTradeMapper;

    public List<WorkOrderAccountTradeDto> queryRecord(WorkOrderAccountTradeBo workOrderAccountTradeBo) {
        TWorkOrderAccountTradeExample example = new TWorkOrderAccountTradeExample();
        TWorkOrderAccountTradeExample.Criteria criteria = example.createCriteria();

        if (CollectionUtils.isNotEmpty(workOrderAccountTradeBo.getStagePlanNos())) {
            criteria.andStageOrderNoIn(workOrderAccountTradeBo.getStagePlanNos());
        }
        if (StringUtils.isNotBlank(workOrderAccountTradeBo.getDirection())) {
            criteria.andDirectionEqualTo(workOrderAccountTradeBo.getDirection());
        }
        if (CollectionUtils.isNotEmpty(workOrderAccountTradeBo.getTcCodes())) {
            criteria.andTcCodeIn(workOrderAccountTradeBo.getTcCodes());
        }
        if (!Objects.isNull(workOrderAccountTradeBo.getWorkOrderTypeEnum())) {
            criteria.andWorkOrderTypeEqualTo(workOrderAccountTradeBo.getWorkOrderTypeEnum().name());
        }
        if (StringUtils.isNotBlank(workOrderAccountTradeBo.getTradeType())) {
            criteria.andTradeTypeEqualTo(workOrderAccountTradeBo.getTradeType());
        }
        if (StringUtils.isNotBlank(workOrderAccountTradeBo.getUid())) {
            criteria.andUidEqualTo(workOrderAccountTradeBo.getUid());
        }
        List<TWorkOrderAccountTrade> tWorkOrderAccountTrades = tWorkOrderAccountTradeMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(tWorkOrderAccountTrades)) {
            return transToWorkOrderAccountTradeDto(tWorkOrderAccountTrades);
        }
        return null;
    }

    private List<WorkOrderAccountTradeDto> transToWorkOrderAccountTradeDto(List<TWorkOrderAccountTrade> tWorkOrderAccountTrades) {
        return tWorkOrderAccountTrades.stream().map(v -> {
            WorkOrderAccountTradeDto dto = new WorkOrderAccountTradeDto();
            BeanUtils.copyProperties(v, dto);
            return dto;
        }).collect(Collectors.toList());
    }

    public void insertReocrd(String s) {

    }
}
