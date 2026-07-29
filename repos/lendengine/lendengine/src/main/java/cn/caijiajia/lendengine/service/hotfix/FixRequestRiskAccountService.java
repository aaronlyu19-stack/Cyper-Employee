package cn.caijiajia.lendengine.service.hotfix;

import cn.caijiajia.lendengine.base.LELogger;
import cn.caijiajia.lendengine.bo.PayBo;
import cn.caijiajia.lendengine.domain.TLendRecord;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyEntranceBuilder;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendrecord.ILendRecordService;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Name: cn.caijiajia.lendengine.service.hotfix<br>
 * Date: 2020-04-20<br>
 * Time: 16:32<br>
 *
 * @author zhangzhiwei
 */
@Service
@Slf4j
public class FixRequestRiskAccountService {

    @Resource
    private ILendRecordService tLendRecordService;

    @Resource
    private CreditAccountFeignClient creditAccountFeignClient;

    @Resource
    private ILendApplyService lendApplyService;

    public void execute(String date) {
        if (StringUtils.isEmpty(date)) {
            LELogger.getInstance().logInfo(" date is null");
            return;
        }
        if (date.contains(",")) {
            String[] orderNoArr = date.split(",");
            for (String orderNo : orderNoArr) {
                requestRiskByOrderNo(orderNo);
            }
        } else if (date.contains("~")) {
            String[] dates = date.split("~");
            String begin = dates[0];
            String end = dates[1];
            List<TLendRecord> lentRecords = tLendRecordService.getRecordsForConfirmLimit(begin, end, LendApplyStatus.lent.toString());
            List<TLendRecord> failRecords = tLendRecordService.getRecordsForConfirmLimit(begin, end, LendApplyStatus.lendFailed.toString());

            confirmOrCancelLimit(lentRecords, LendApplyStatus.lent.toString());
            confirmOrCancelLimit(failRecords, LendApplyStatus.lendFailed.toString());
        }
    }

    /**
     * 根据状态不同调用不同接口
     *
     * @param records
     * @param applyStatus
     */
    private void confirmOrCancelLimit(List<TLendRecord> records, String applyStatus) {
        if (CollectionUtils.isNotEmpty(records)) {
            records.stream().filter(lendRecord -> StringUtils.isNotEmpty(lendRecord.getLendSnapshot()))
                    .forEach(record -> {
                        try {
                            PayBo payBo = JSONObject.parseObject(record.getLendSnapshot(), PayBo.class);
                            if (payBo.isIgnoreLimit() && LendApplyStatus.lent.toString().equals(applyStatus)) {
                                creditAccountFeignClient.confirmDeductAvailableLimit(record.getBizSerial());
                                sleepAndWait();
                            } else if (payBo.isIgnoreLimit() && LendApplyStatus.lendFailed.toString().equals(applyStatus)) {
                                creditAccountFeignClient.cancelDeductAvailableLimit(record.getBizSerial());
                                sleepAndWait();
                            }
                        } catch (Exception e) {
                            log.warn("cancel or confirm limit exception {},{}", applyStatus, record.getOrderNo(), e);
                        }
                    });
        }
    }

    /**
     * 根据orderNo去调用risk
     *
     * @param orderNo
     */
    private void requestRiskByOrderNo(String orderNo) {
        LendRecord lendRecord = tLendRecordService.getByOrderNo(orderNo);

        if (null != lendRecord) {
            accountLimitCancel(lendRecord);
        }
    }

    private void accountLimitCancel(LendRecord lendRecord) {
        String payBoJsonStr = lendRecord.getLendSnapshot();
        if (StringUtils.isBlank(payBoJsonStr)) {
            LELogger.getInstance().logWarn("必要参数不存在，忽略处理 orderNo is {}", lendRecord.getOrderNo());
            return;
        }

        PayBo payBo = JSONObject.parseObject(payBoJsonStr, PayBo.class);
        if (LendApplyEntranceBuilder.useBizFlow(payBoJsonStr)) {
            payBo.setIgnoreLimit(true);
            return;
        }
        LendApply lendApply = lendApplyService.getByOrderNo(lendRecord.getOrderNo(), false);
        if (!payBo.isIgnoreLimit()) {
            return;
        }
        if (LendApplyStatus.lent.equals(lendApply.getApplyStatus())) {
            creditAccountFeignClient.confirmDeductAvailableLimit(lendApply.getBizSerial());
        } else if (LendApplyStatus.lendFailed.equals(lendApply.getApplyStatus())) {
            creditAccountFeignClient.cancelDeductAvailableLimit(lendApply.getBizSerial());
        }
    }

    private void sleepAndWait() {
        try {
            TimeUnit.MILLISECONDS.sleep(100);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}
