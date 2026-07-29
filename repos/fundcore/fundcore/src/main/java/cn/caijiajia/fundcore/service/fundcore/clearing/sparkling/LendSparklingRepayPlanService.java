package cn.caijiajia.fundcore.service.fundcore.clearing.sparkling;

import cn.caijiajia.fundcore.bo.clearing.ClearingLogDto;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.clearing.SparklingRepayPlanDto;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.clearing.ClearType;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.google.common.base.Joiner;
import com.google.common.collect.Maps;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author MJC
 * @create 2021/8/30
 * @desc sparkling 放款结算
 **/
@Service
public class LendSparklingRepayPlanService extends AbstractSparklingRepayPlan implements ISparklingRepayPlanService {

    @Override
    public ClearType getType() {
        return ClearType.LEND;
    }

    @Override
    public void saveRepayPlan(SparklingRepayPlanDto dto) {
        StageOrder stageOrder = getStageOrder(dto.getStageOrderNo());
        if (stageOrder == null) {
            throw new RuntimeException("不存在订单！");
        }
        List<RepayPlanItemBo> repayPlanItemBoList = listRepayPlan(dto.getStageOrderNo(), stageOrder.getFund());
        int totalStage = dto.getAmountItemBos().size();

        Map<Integer, RepayPlanItemBo> repayPlanItemBoMap = Maps.newHashMap();
        if (!CollectionUtils.isEmpty(repayPlanItemBoList)) {
            repayPlanItemBoMap = repayPlanItemBoList.stream().collect(Collectors.toMap(RepayPlanItemBo::getStageNo, Function.identity()));
        }
        Map<Integer, RepayPlanItemBo> finalRepayPlanItemBoMap = repayPlanItemBoMap;
        List<ClearingLogDto> saveDtoList = dto.getAmountItemBos().stream().map(bo -> {
            ClearingLogDto logDto = new ClearingLogDto();
            logDto.setFund(stageOrder.getFund());
            logDto.setAssetId(stageOrder.getAssetId());
            logDto.setStageOrderNo(dto.getStageOrderNo());
            logDto.setClearType(getType().name());
            logDto.setVersion(0);
            logDto.setOrderId(stageOrder.getId().longValue());
            logDto.setStageNo(bo.getStageNo());
            logDto.setTotalStage(totalStage);
            logDto.setDuePrincipal(bo.getPrincipal());
            logDto.setDueInterest(bo.getInterest());
            logDto.setDueCharge(bo.getCharge());
            RepayPlanItemBo repayPlanItemBo = finalRepayPlanItemBoMap.get(bo.getStageNo());
            if (repayPlanItemBo != null) {
                logDto.setRepayPlanId(repayPlanItemBo.getRepayPlanId());
                logDto.setOrigDuePrincipal(repayPlanItemBo.getOrigDuePrincipal());
                logDto.setOrigDueInterest(repayPlanItemBo.getOrigDueInterest());
            }
            logDto.setLendDate(DateUtils.dateToString(stageOrder.getBizDate(), DateStyle.YYYY_MM_DD));
            return logDto;
        }).collect(Collectors.toList());

        saveOrUpdate(saveDtoList, stageOrder);

    }

    public void saveOrUpdateByRepayPlan(StageOrder stageOrder, List<RepayPlanItemBo> repayPlanItemBoList) {
        List<ClearingLogDto> clearingLogDtos = clearingLogService.listClearingLog(stageOrder.getStageOrderNo());
        if (!CollectionUtils.isEmpty(clearingLogDtos)) {
            Optional<ClearingLogDto> logDto = clearingLogDtos.stream().filter(dto -> Optional.ofNullable(dto.getOrigDuePrincipal()).orElse(0) > 0).findFirst();
            if (logDto.isPresent()) {
                return;
            }
        }
        List<ClearingLogDto> clearingLogDtoList = repayPlanItemBoList.stream().map(bo -> {
            ClearingLogDto logDto = new ClearingLogDto();
            logDto.setFund(stageOrder.getFund());
            logDto.setAssetId(stageOrder.getAssetId());
            logDto.setStageOrderNo(bo.getStageOrderNo());
            logDto.setClearType(getType().name());
            logDto.setVersion(0);
            logDto.setOrderId(stageOrder.getId().longValue());
            logDto.setStageNo(bo.getStageNo());
            logDto.setTotalStage(stageOrder.getTotalStage());
            logDto.setRepayPlanId(bo.getRepayPlanId());
            logDto.setOrigDuePrincipal(bo.getOrigDuePrincipal());
            logDto.setOrigDueInterest(bo.getOrigDueInterest());
            logDto.setLendDate(DateUtils.dateToString(stageOrder.getBizDate(), DateStyle.YYYY_MM_DD));
            return logDto;
        }).collect(Collectors.toList());

        saveOrUpdate(clearingLogDtoList, stageOrder);
    }

    private void saveOrUpdate(List<ClearingLogDto> clearingLogDtoList, StageOrder stageOrder) {
        List<ClearingLogDto> clearingLogDtos = clearingLogService.listClearingLog(stageOrder.getStageOrderNo());
        if (CollectionUtils.isEmpty(clearingLogDtos)) {
            clearingLogService.batchSaveLog(clearingLogDtoList);
            return;
        }
        Map<String, ClearingLogDto> clearingLogDtoMap = clearingLogDtos.stream().collect(Collectors.toMap(clearingLogDto -> joinerKey(clearingLogDto), Function.identity()));
        for (ClearingLogDto clearingLogDto : clearingLogDtoList) {
            ClearingLogDto current = clearingLogDtoMap.get(joinerKey(clearingLogDto));
            clearingLogDto.setId(current.getId());
            clearingLogService.updateLog(clearingLogDto);
        }
    }

    private String joinerKey(ClearingLogDto clearingLogDto) {
        return Joiner.on("_").join(clearingLogDto.getStageOrderNo(), clearingLogDto.getStageNo(), clearingLogDto.getFund());
    }
}
