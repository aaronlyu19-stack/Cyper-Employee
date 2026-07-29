package cn.caijiajia.fundcore.service.fundcore.clearing;

import cn.caijiajia.fundcore.bo.clearing.ClearingLogDto;
import cn.caijiajia.fundcore.domain.ClearingLog;
import cn.caijiajia.fundcore.domain.ClearingLogExample;
import cn.caijiajia.fundcore.mapper.ClearingLogMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author MJC
 * @create 2021/8/30
 * @desc 二清日志表
 **/
@Service
public class ClearingLogService {

    @Autowired
    private ClearingLogMapper clearingLogMapper;

    /**
     * 批量保存日志
     *
     * @param clearingLogDtoList
     * @return
     */
    public int batchSaveLog(List<ClearingLogDto> clearingLogDtoList) {
        List<ClearingLog> clearingLogList = clearingLogDtoList.stream().map(toLog()).collect(Collectors.toList());
        return clearingLogMapper.batchInsert(clearingLogList);
    }

    public List<ClearingLogDto> listClearingLog(String stageOrderNo) {
        ClearingLogExample example = new ClearingLogExample();
        example.createCriteria().andStageOrderNoEqualTo(stageOrderNo);
        List<ClearingLog> clearingLogList = clearingLogMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(clearingLogList)) {
            return new ArrayList<>(0);
        }
        return clearingLogList.stream().map(toDto()).collect(Collectors.toList());
    }

    private Function<ClearingLog, ClearingLogDto> toDto() {
        return clearingLog -> {
            ClearingLogDto dto = new ClearingLogDto();
            BeanUtils.copyProperties(clearingLog, dto);
            dto.setLendDate(clearingLog.getRsv1());
            return dto;
        };
    }

    private Function<ClearingLogDto, ClearingLog> toLog() {
        return dto -> {
            ClearingLog log = new ClearingLog();
            BeanUtils.copyProperties(dto, log);
            log.setRsv1(dto.getLendDate());
            return log;
        };
    }

    public int updateLog(ClearingLogDto clearingLogDto) {
        ClearingLog log = new ClearingLog();
        BeanUtils.copyProperties(clearingLogDto, log);
        return clearingLogMapper.updateByPrimaryKeySelective(log);
    }
}
