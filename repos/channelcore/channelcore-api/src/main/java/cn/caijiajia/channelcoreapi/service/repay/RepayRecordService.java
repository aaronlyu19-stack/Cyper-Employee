package cn.caijiajia.channelcoreapi.service.repay;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum;
import cn.caijiajia.channelcoreapi.domain.repay.RepayRecordBO;
import cn.caijiajia.channelcoreapi.repository.RepayRecordRepository;
import cn.caijiajia.channelcoreapi.repository.po.LoanRepayDetailFile;
import cn.caijiajia.channelcoreapi.repository.po.RepayRecord;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <pre>
 * 还款记录相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/8/19
 */
@Slf4j
@Service
public class RepayRecordService {

    @Autowired
    private RepayRecordRepository repayRecordRepository;
    @Autowired
    private RepaySubmitService repaySubmitService;

    /**
     * 批量查询还款记录并按还款流水号分组
     *
     * @param channel                渠道
     * @param repayDetailFileMap     还款明细文件Map，key为还款流水号
     * @return 按还款流水号分组的还款记录Map
     */
    public Map<String, List<RepayRecord>> getRepayRecordMap(String channel, Map<String, List<LoanRepayDetailFile>> repayDetailFileMap) {
        // 参数校验
        if (StringUtils.isBlank(channel)) {
            log.warn("渠道为空，跳过还款记录查询");
            return Collections.emptyMap();
        }

        if (MapUtils.isEmpty(repayDetailFileMap)) {
            log.debug("还款明细文件为空，无需查询还款记录");
            return Collections.emptyMap();
        }

        // 提取所有还款流水号
        List<String> repaySerialList = new ArrayList<>(repayDetailFileMap.keySet());

        // 批量查询还款记录
        List<RepayRecord> repayRecords = repayRecordRepository.queryListByRepaySerialAndChannel(channel, repaySerialList);

        if (CollectionUtils.isEmpty(repayRecords)) {
            log.warn("未查询到还款记录, channel={}, repaySerialCount={}", channel, repaySerialList.size());
            return Collections.emptyMap();
        }

        // 按还款流水号分组
        Map<String, List<RepayRecord>> groupedByRepaySerial = repayRecords.stream()
                .collect(Collectors.groupingBy(RepayRecord::getChannelRepaySerial));

        log.info("批量查询还款记录完成, channel={}, 总记录数={}, 分组数={}", channel, repayRecords.size(), groupedByRepaySerial.size());
        return groupedByRepaySerial;
    }

    /**
     * 分片查询短信处理中的订单
     *
     * @param channel       渠道
     * @param limit         条数
     * @param shardingTotal 总分片数
     * @param shardingItem  当前分片
     * @param startDiff     开始时间间隔-默认24
     * @param endDiff       结束时间间隔-默认6
     * @param unit          时间单位（TemporalUnit）-默认小时
     * @return 订单列表
     */
    public List<RepayRecord> querySmsProcessingRecord(String channel, Integer limit, Integer shardingTotal, Integer shardingItem, Integer startDiff, Integer endDiff, TemporalUnit unit) {
        // 数据修复开始时间
        final TemporalUnit temporalUnit = Optional.ofNullable(unit).orElse(ChronoUnit.HOURS);
        final LocalDateTime startTime = LocalDateTime.now().minus(Optional.ofNullable(startDiff).orElse(24), temporalUnit);
        final LocalDateTime endTime = LocalDateTime.now().minus(Optional.ofNullable(endDiff).orElse(6), temporalUnit);
        return repayRecordRepository.queryRepayRecordList(channel, limit, shardingTotal, shardingItem, startTime, endTime, RepayStatusEnum.PRE_PROCESSING);
    }

    /**
     * 更新还款状态
     *
     * @param channel         渠道
     * @param repaySerial     还款流水号
     * @param repayStatusEnum 还款状态
     * @param code            响应码
     */
    public void repayStatusUpdate(String channel, String repaySerial, RepayStatusEnum repayStatusEnum, ResponseEnum code) {
        RepayRecordBO repayRecordBO = new RepayRecordBO()
                .setChannel(channel)
                .setRepaySerial(repaySerial)
                .setRepayStatus(repayStatusEnum)
                .setCode(code)
                .setMessage(code.getMsg());
        repaySubmitService.repayUpdate(repayRecordBO);
    }

    /**
     * 根据渠道还款流水号、渠道查询还款记录
     *
     * @param channel            渠道
     * @param channelRepaySerail 渠道还款流水号
     * @return 还款记录
     */
    public RepayRecordBO queryByChannelRepaySerial(String channel, String channelRepaySerail) {
        return repaySubmitService.queryByChannelRepaySerial(channel, channelRepaySerail);
    }
}
