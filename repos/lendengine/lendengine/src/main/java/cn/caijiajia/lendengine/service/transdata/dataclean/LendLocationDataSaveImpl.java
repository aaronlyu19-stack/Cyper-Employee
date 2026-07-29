package cn.caijiajia.lendengine.service.transdata.dataclean;

import cn.caijiajia.lendengine.constant.DataCleanType;
import cn.caijiajia.lendengine.domain.TExtension;
import cn.caijiajia.lendengine.domain.TExtensionExample;
import cn.caijiajia.lendengine.mapper.TExtensionMapper;
import cn.caijiajia.lendengine.service.transdata.dataclean.dto.LendLocationDataSaveDto;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 借款所在地数据清洗
 *
 * @author 张能华
 * @date 2025/8/11 11:33
 */
@Service
@Slf4j
public class LendLocationDataSaveImpl implements DataCleanByDpInterface<LendLocationDataSaveDto> {

    @Autowired
    private TExtensionMapper tExtensionMapper;

    @Override
    public LendLocationDataSaveDto convert(Map<String, String> dataMap) {
        return JSONObject.parseObject(JSONObject.toJSONString(dataMap), LendLocationDataSaveDto.class);
    }


    /**
     * 借款所在地数据清洗
     * hbloandeal.lend_confirm_record.location -> t_extension.content.lendLocationLabel
     *
     * @param dataList 数据列表
     */
    @Override
    public void dataProcess(List<LendLocationDataSaveDto> dataList) {
        if (CollectionUtils.isEmpty(dataList)) {
            return;
        }
        log.info("LendLocationDataSaveImpl start");
        try {
            //将list转换成map 查询时使用map查询 防止循环list 提升性能
            Map<Long, LendLocationDataSaveDto> map = dataList.stream().collect(Collectors.toMap(LendLocationDataSaveDto::getId, v -> v));
            List<Long> ids = dataList.stream()
                    .map(LendLocationDataSaveDto::getId)
                    .distinct() // 去重避免重复查询
                    .collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(ids)) {
                //查询扩展表信息
                List<TExtension> tExtensions = this.selectByIds(ids);
                for (TExtension tExtension : tExtensions) {
                    LendLocationDataSaveDto dto = map.get(tExtension.getId());
                    if (dto == null) {
                        continue; // 防御性检查
                    }
                    //保存借款所在地
                    JSONObject jsonObject = StringUtils.isEmpty(tExtension.getContent()) ? new JSONObject()
                            : JSONObject.parseObject(tExtension.getContent());
                    jsonObject.put("lendLocationLabel", dto.getLendLocation());//添加借款所在地
                    tExtension.setContent(jsonObject.toJSONString());
                    tExtension.setUpdateAt(tExtension.getUpdateAt());
                    tExtensionMapper.updateByPrimaryKeyWithBLOBs(tExtension);
                }
            }
        } catch (Exception e) {
            log.error(this.dataType().name() + "dataProcess执行过程中发生异常", e);
            throw new CjjServerException(400, "数据清理失败");
        }
    }

    private List<TExtension> selectByIds(List<Long> ids) {
        TExtensionExample example = new TExtensionExample();
        TExtensionExample.Criteria criteria = example.createCriteria();
        criteria.andIdIn(ids);
        return tExtensionMapper.selectByExampleWithBLOBs(example);
    }

    @Override
    public DataCleanType dataType() {
        return DataCleanType.LEND_LOCATION;
    }
}
