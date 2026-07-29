package cn.caijiajia.payment.service.cbs;

import cn.caijiajia.payment.bo.cbs.CbsSyncJobParams;
import cn.caijiajia.payment.vo.cbs.CbsChannelQueryRequest;
import cn.caijiajia.payment.vo.cbs.CbsSyncResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * CBS同步服务
 * 处理联行号数据同步的核心业务逻辑
 *
 * @author CBS System
 * @date 2026-02-03
 */
@Slf4j
@Service
public class CbsSyncService {

    @Autowired
    private CbsBankDataChannel cbsBankDataChannel;

    @Autowired
    private CbsDataService cbsDataService;

    /**
     * 执行同步
     *
     * @param params Job参数
     * @return 同步的数据条数
     */
    public int executeSync(CbsSyncJobParams params) {
        log.info("CBS同步开始，渠道={}, pageSize={}", params.getChannelType(), params.getPageSize());

        String channelType = params.getChannelType();

        // 初始lastId为0，表示从头开始查询
        Long lastId = 0L;
        int totalCount = 0;
        int loopCount = 0;

        // 循环分页查询
        while (loopCount < params.getMaxLoop()) {
            loopCount++;

            log.info("CBS同步第{}次查询，lastId={}, limit={}", loopCount, lastId, params.getPageSize());

            // 调用外部接口查询数据
            CbsChannelQueryRequest queryRequest = CbsChannelQueryRequest.build(
                channelType, lastId, params.getPageSize());
            CbsSyncResponse response = cbsBankDataChannel.queryData(queryRequest);

            if (response == null || !response.isResult()) {
                String errorMsg = response == null ? "返回为空" :
                    String.format("message=%s", response.getMessage());
                log.error("CBS同步查询失败: {}", errorMsg);
                throw new RuntimeException("CBS同步查询失败: " + errorMsg);
            }

            List<CbsSyncResponse.CbsSyncDataItem> dataList = response.getData();

            // 如果返回数据为空，说明已经查询完毕
            if (CollectionUtils.isEmpty(dataList)) {
                log.info("CBS同步查询完毕，无更多数据");
                break;
            }

            log.info("CBS同步查询到{}条数据", dataList.size());

            // 批量保存数据
            int saveCount = cbsDataService.batchSaveOrUpdate(dataList, channelType);
            totalCount += saveCount;

            // 更新lastId为当前批次最大的id
            Long maxId = dataList.stream()
                .map(CbsSyncResponse.CbsSyncDataItem::getId)
                .max(Long::compareTo)
                .orElse(lastId);

            lastId = maxId;

            log.info("CBS同步第{}次完成，保存{}条，新lastId={}", loopCount, saveCount, lastId);

            // 如果返回数据少于pageSize，说明已经是最后一批
            if (dataList.size() < params.getPageSize()) {
                log.info("CBS同步已到最后一批数据");
                break;
            }
        }

        if (loopCount >= params.getMaxLoop()) {
            log.warn("CBS同步达到最大循环次数{}，可能还有未同步数据", params.getMaxLoop());
        }

        log.info("CBS同步完成，共同步{}条数据", totalCount);
        return totalCount;
    }
}
