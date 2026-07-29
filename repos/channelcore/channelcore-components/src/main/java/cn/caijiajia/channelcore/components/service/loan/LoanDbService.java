package cn.caijiajia.channelcore.components.service.loan;

import cn.caijiajia.channelcore.components.domain.loan.LoanSyncBO;
import cn.caijiajia.channelcore.repository.entity.LoanSyncRecord;
import cn.caijiajia.channelcore.repository.settlerule.LoanSyncRecordRepo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * <pre>
 * 账务同步数据库服务
 * 负责账务同步记录的持久化操作
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/12/26
 */
@Slf4j
@Service
public class LoanDbService {

    @Autowired
    private LoanConvertor loanConvertor;

    @Autowired
    private LoanSyncRecordRepo loanSyncRecordRepo;

    /**
     * 保存账务同步记录
     *
     * @param loanSyncBO 账务同步业务对象
     */
    public void saveLoanSyncRecord(LoanSyncBO loanSyncBO) {
        Objects.requireNonNull(loanSyncBO, "loanSyncBO cannot be null");
        LoanSyncRecord loanSyncRecord = loanConvertor.convertLoanSyncRecord(loanSyncBO);
        loanSyncRecord.setMsg(StringUtils.substring(loanSyncRecord.getMsg(), 0, 2000));
        loanSyncRecordRepo.save(loanSyncRecord);
    }

    /**
     * 根据请求流水号和渠道查询账务同步记录
     *
     * @param requestSerial 请求流水号
     * @param channel       渠道
     * @return 账务同步记录，如果不存在则返回 null
     */
    public LoanSyncRecord getByRequestSerialAndChannel(String requestSerial, String channel) {
        if (StringUtils.isAnyBlank(requestSerial, channel)) {
            log.warn("查询账务同步记录参数不完整, requestSerial={}, channel={}", requestSerial, channel);
            return null;
        }
        return loanSyncRecordRepo.getByRequestSerialAndChannel(requestSerial, channel);
    }
}
