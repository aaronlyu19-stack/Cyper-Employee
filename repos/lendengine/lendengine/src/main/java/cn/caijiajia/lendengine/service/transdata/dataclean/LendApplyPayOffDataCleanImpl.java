package cn.caijiajia.lendengine.service.transdata.dataclean;

import cn.caijiajia.lendengine.constant.DataCleanType;
import cn.caijiajia.lendengine.domain.TLendApply;
import cn.caijiajia.lendengine.domain.TLendApplyExample;
import cn.caijiajia.lendengine.mapper.TLendApplyMapper;
import cn.caijiajia.lendengine.service.transdata.dataclean.dto.TLendApplyPayOffDataCleanDto;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * TLendApply表结清数据清理
 *
 * @author 张能华
 * @date 2025/8/11 11:20
 */
@Service
@Slf4j
public class LendApplyPayOffDataCleanImpl implements DataCleanByDpInterface<TLendApplyPayOffDataCleanDto> {

    @Autowired
    private TLendApplyMapper tLendApplyMapper;

    @Override
    public TLendApplyPayOffDataCleanDto convert(Map<String, String> dataMap) {
        return JSONObject.parseObject(JSONObject.toJSONString(dataMap), TLendApplyPayOffDataCleanDto.class);
    }

    @Override
    public void dataProcess(List<TLendApplyPayOffDataCleanDto> dataList) {
        try {
            List<Long> ids = dataList.stream()
                    .map(TLendApplyPayOffDataCleanDto::getId)
                    .filter(Objects::nonNull) // 防止空ID
                    .distinct()
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(ids)) {
                log.info("dataProcess接收到空ID列表，跳过处理");
                return;
            }
            List<TLendApply> tLendApplies = tLendApplyMapper.selectByExample(selectByIdsExample(ids));
            if (CollectionUtils.isEmpty(tLendApplies)) {
                log.info("根据ID未查询到任何TLendApply记录");
                return;
            }
            //获取两年前时间 防止误删除正常业务数据
            LocalDateTime twoYearsAgo = LocalDateTime.now().minusYears(2);

            List<Long> idsToDelete = tLendApplies.stream()
                    .filter(tLendApply -> {
                        Date createdAt = tLendApply.getCreatedAt();
                        if (createdAt == null) return false;
                        LocalDateTime createdAtLdt = createdAt.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
                        return createdAtLdt.isBefore(twoYearsAgo);
                    })
                    .map(TLendApply::getId)
                    .collect(Collectors.toList());

            if (CollectionUtils.isNotEmpty(idsToDelete)) {
                tLendApplyMapper.deleteByExample(selectByIdsExample(idsToDelete));
            } else {
                log.info("无符合条件的TLendApply记录需要删除");
            }
        } catch (Exception e) {
            log.error(this.dataType().name() + "dataProcess执行过程中发生异常", e);
            throw new CjjServerException(400, "数据清理失败");
        }
    }

    private TLendApplyExample selectByIdsExample(List<Long> ids) {
        TLendApplyExample example = new TLendApplyExample();
        TLendApplyExample.Criteria criteria = example.createCriteria();
        criteria.andIdIn(ids);
        return example;
    }

    @Override
    public DataCleanType dataType() {
        return DataCleanType.LEND_APPLY_PAY_OFF_CLEAN;
    }
}
