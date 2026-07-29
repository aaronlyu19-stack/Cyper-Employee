package cn.caijiajia.customercenter.migration.job;

import cn.caijiajia.customercenter.migration.job.datarepair.CardFromAppNameFixService;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * card表fromappname字段不一致修复
 *
 * @author 黄昊
 * @date 2024/11/1 4:27 PM
 */
@JobInfo
@Slf4j
public class CardFromAppNameFixJob extends JobExecutor {

    @Resource
    private CardFromAppNameFixService cardFromAppNameFixService;

    @Override
    public JobResult execute(String externalData) {
        JSONObject object = JSON.parseObject(externalData);
        Integer dataNumber = object.getInteger("dataNumber");
        Long maxId = object.getLong("maxId");
        String idStr = object.getString("ids");
        List<String> ids = StringUtils.isNotBlank(idStr) ? Arrays.asList(idStr.split(",")) : Collections.emptyList();
        List<Long> idList = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(ids)) {
            idList = ids.stream().map(Long::parseLong).collect(Collectors.toList());
        }
        if (Objects.isNull(dataNumber)) {
            dataNumber = 5000;
        }
        cardFromAppNameFixService.cardFromAppNameFix(dataNumber, maxId,idList);
        return JobResult.success();
    }
}
