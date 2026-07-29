package cn.caijiajia.lendengine.service.transdata.dataclean;

import cn.caijiajia.lendengine.common.bo.LendPurpose;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.DataCleanType;
import cn.caijiajia.lendengine.domain.TLendApply;
import cn.caijiajia.lendengine.domain.TLendApplyExample;
import cn.caijiajia.lendengine.mapper.TLendApplyMapper;
import cn.caijiajia.lendengine.service.transdata.dataclean.dto.LendPurposeDataCleanDto;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 借款用途数据清洗
 *
 * @author 张能华
 * @date 2025/8/11 11:33
 */
@Service
@Slf4j
public class LendPurposeDataCleanImpl implements DataCleanByDpInterface<LendPurposeDataCleanDto> {

    @Autowired
    private TLendApplyMapper tLendApplyMapper;

    @Autowired
    private Configs configs;

    @Override
    public LendPurposeDataCleanDto convert(Map<String, String> dataMap) {
        return JSONObject.parseObject(JSONObject.toJSONString(dataMap), LendPurposeDataCleanDto.class);
    }

    /**
     * 借款用途数据清洗
     *
     * @param dataList 数据
     */
    @Override
    public void dataProcess(List<LendPurposeDataCleanDto> dataList) {
        if (dataList == null || dataList.isEmpty()) {
            log.info("LendPurposeDataCleanImpl data is null");
            return;
        }
        List<Long> ids = dataList.stream()
                .map(LendPurposeDataCleanDto::getId)
                .filter(Objects::nonNull) // 防止空ID
                .distinct()
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(ids)) {
            log.info("LendPurposeDataCleanImpl接收到空ID列表，跳过处理");
            return;
        }
        List<TLendApply> tLendApplies = tLendApplyMapper.selectByExample(selectByIdsExample(ids));
        if (CollectionUtils.isEmpty(tLendApplies)) {
            log.info("LendPurposeDataCleanImpl 根据ID未查询到任何TLendApply记录");
            return;
        }
        //借款用途标准配置
        Map<String, String> longTLendApplyMap = configs.getCashLoanProposes().stream()
                .collect(Collectors.toMap(LendPurpose::getKey, LendPurpose::getLabel));
        //获取不是标准借款用途的数据
        Map<Long, TLendApply> map = tLendApplies.stream()
                .filter(v -> longTLendApplyMap.get(v.getLendPurpose()) == null) //校验  不是标准借款用途才更新
                .collect(Collectors.toMap(TLendApply::getId, v -> v));

        for (LendPurposeDataCleanDto data : dataList) {
            //判断是否有id和借款用途 借款用途值需要在范围内 1-9
            if (data.getId() != null && data.getLendPurpose() != null
                    && map.get(data.getId()) != null) {
                //通过主键刷新借款用途
                TLendApply lendApply = new TLendApply();
                lendApply.setId(data.getId());
                lendApply.setLendPurpose(data.getLendPurpose());
                lendApply.setUpdatedAt(map.get(data.getId()).getUpdatedAt());
                tLendApplyMapper.updateByPrimaryKeySelective(lendApply);
            }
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
        return DataCleanType.LEND_PURPOSE;
    }

}
