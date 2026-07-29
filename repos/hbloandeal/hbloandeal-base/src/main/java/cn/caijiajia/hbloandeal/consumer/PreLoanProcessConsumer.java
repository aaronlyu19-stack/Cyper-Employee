package cn.caijiajia.hbloandeal.consumer;

import cn.caijiajia.hbloandeal.domain.LendOperationRecord;
import cn.caijiajia.hbloandeal.service.lendv4.PreLendOperationRecordService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

/**
 * 预借款放款流程消费
 *
 * @author: 郭永康
 * @date 2024-04-15 15:48
 **/
@Slf4j
@Service
public class PreLoanProcessConsumer {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private PreLendOperationRecordService preLendOperationRecordService;

    private static final String LOCK_KEY = "PRE_LOAN_CONSUMER";

    /**
     *  处理预借款操作流程消息
     *
     *  <p>
     *  消费lendengine.exchange.preLoanProcess
     *  </p>
     * @param message 消息体
     */
    public void dealProcessResult(@Payload JSONObject message) {
        if (null == message) {
            log.debug("dealProcessResult消息体为空");
            return;
        }

        LendOperationRecord lendOperationRecord = new LendOperationRecord();
        modelMapper.map(message,lendOperationRecord);
        String loanLifeToken = lendOperationRecord.getLoanLifeToken();

        String lockKey = loanLifeToken + LOCK_KEY;
        try {
            distributedLock.lock(lockKey);
            if (StringUtil.isNullOrEmpty(loanLifeToken)) {
                return;
            }
            preLendOperationRecordService.updatePreLoanOperationMessage(loanLifeToken, lendOperationRecord);
        } catch (Exception e) {
            if (!(e instanceof CjjClientException)) {
                log.error("dealProcessResult error:" + JSONObject.toJSONString(message), e);
            }
            throw e;
        } finally {
            distributedLock.unlock(lockKey);
        }
    }
}
