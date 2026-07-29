package cn.caijiajia.channelcoreapi.service.file;

import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.channelcoreapi.domain.fix.GuaranteeLimitRecoverData;
import cn.caijiajia.channelcoreapi.repository.mapper.ApiTradeBatchFileMapper;
import cn.caijiajia.channelcoreapi.repository.mapper.LoanRepayDetailFileMapper;
import cn.caijiajia.channelcoreapi.repository.po.LoanRepayDetailFile;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchFile;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 对账文件相关查询服务
 * </pre>
 *
 * @author wangtaotao
 */
@Slf4j
@Service
public class ReconFileQueryService {

    @Autowired
    private ApiTradeBatchFileMapper apiTradeBatchFileMapper;
    @Autowired
    private LoanRepayDetailFileMapper loanRepayDetailFileMapper;

    /**
     * 查询需要额度恢复的还款数据
     *
     * @param guaranteeLimitRecoverData 恢复数据参数
     * @return 按还款流水号分组的待恢复还款数据
     */
    public Map<String, List<LoanRepayDetailFile>> queryNeedLimitRecoverData(GuaranteeLimitRecoverData guaranteeLimitRecoverData) {
        // 获取批次号
        String batchNo = getBatchNo(guaranteeLimitRecoverData);
        if (StringUtils.isBlank(batchNo)) {
            return Collections.emptyMap();
        }

        // 查询待恢复额度的还款明细数据
        List<LoanRepayDetailFile> repayDetailFiles = loanRepayDetailFileMapper.queryNeedLimitRecoverData(
                guaranteeLimitRecoverData.getShardingTotal(),
                guaranteeLimitRecoverData.getShardingItem(),
                guaranteeLimitRecoverData.getLimit(),
                batchNo);

        if (CollectionUtils.isEmpty(repayDetailFiles)) {
            log.info("未查询到需要恢复额度的还款明细数据, batchNo={}", batchNo);
            return Collections.emptyMap();
        }

        // 按还款流水号分组
        Map<String, List<LoanRepayDetailFile>> groupedByRepaySerial = repayDetailFiles.stream()
                .collect(Collectors.groupingBy(LoanRepayDetailFile::getRepaySerialNo));

        log.info("查询到需要恢复额度的还款明细数据, 总记录数={}, 分组数={}", repayDetailFiles.size(), groupedByRepaySerial.size());
        return groupedByRepaySerial;
    }

    /**
     * 获取批次号
     * 如果未指定批次号，则查询当日最近一次成功的批处理文件批次号
     *
     * @param guaranteeLimitRecoverData 恢复数据参数
     * @return 批次号，未找到则返回null
     */
    private String getBatchNo(GuaranteeLimitRecoverData guaranteeLimitRecoverData) {
        String batchNo = guaranteeLimitRecoverData.getBatchNo();
        if (StringUtils.isNotBlank(batchNo)) {
            return batchNo;
        }

        // 查询当日最近一次成功的批处理文件
        String channel = guaranteeLimitRecoverData.getChannel();
        TradeBatchFileType fileType = guaranteeLimitRecoverData.getTradeBatchFileType();
        TradeBatchFile tradeBatchFile = apiTradeBatchFileMapper.queryTodayLastSuccessInBatchFile(channel, fileType);

        if (tradeBatchFile == null) {
            log.warn("未找到当日最近一次输入类型成功批处理文件, channel={}, fileType={}", channel, fileType);
            return null;
        }

        batchNo = tradeBatchFile.getBatchNo();
        log.info("查询到当日最近一次输入类型成功批处理文件, batchNo={}", batchNo);
        return batchNo;
    }
}
