package cn.caijiajia.accountingoperation.service.repayreserve;

import cn.caijiajia.accountingoperation.bo.reserverepay.OfflineReserveProcessQueryBo;
import cn.caijiajia.accountingoperation.common.constants.ReserveStatusEnum;
import cn.caijiajia.accountingoperation.common.msg.SendRepayEmailMsg;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.ChargeUpStatusEnum;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcessExample;
import cn.caijiajia.accountingoperation.domain.OverFlowPayment;
import cn.caijiajia.accountingoperation.domain.OverFlowPaymentExample;
import cn.caijiajia.accountingoperation.mapper.OfflineRepayReserveProcessMapper;
import cn.caijiajia.accountingoperation.mapper.OverFlowPaymentMapper;
import cn.caijiajia.accountingoperation.producer.AccountingOperationProducer;
import cn.caijiajia.accountingoperation.util.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 系统未自动销账的预约信息发送邮件-处理服务
 * </pre>
 *
 * @author xiajiyun
 * @date 2021/7/1
 */
@Service
@Slf4j
public class EmailOfflineReserveRepayHandleService {

    @Autowired
    private OfflineReserveQueryService offlineReserveQueryService;

    @Autowired
    private OverFlowPaymentMapper overFlowPaymentMapper;

    @Autowired
    private AccountingOperationProducer accountingOperationProducer;

    @Autowired
    private OfflineRepayReserveProcessMapper offlineRepayReserveProcessMapper;

    @Autowired
    private Configs configs;


    /**
     * 邮件发送
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void sendEmail() {
        // 与预约信息匹配不成功的流水数量
        int noMatchNum = 0;
        // 因转账金额不足无法销账的流水数量
        int noAmountNum = 0;
        // 要更新发送邮箱状态的id
        List<Long> ids = new ArrayList<>();
        List<String> chargeUpStatusList = Arrays.asList(ChargeUpStatusEnum.CHARGING_UP.name(), ChargeUpStatusEnum.CHARGE_UP_DOING.name());

        // 查询：与预约信息匹配不成功的流水数量
        List<String> strings = ReserveStatusEnum.notSuccess();
        OfflineReserveProcessQueryBo queryBo = OfflineReserveProcessQueryBo.builder()
                .reserveStatusList(strings)
                .emailStatus("")
                .createTimeStart(DateUtil.getYesterdayByFormat())
                .createTimeEnd(DateUtil.getCurrentByFormat())
                .build();
        List<OfflineRepayReserveProcess> offlineRepayReserveProcesses = offlineReserveQueryService.queryNeedHandleDataSendEmail(queryBo);
        if (CollectionUtils.isEmpty(offlineRepayReserveProcesses)) {
            log.info("邮件发送, 查询：与预约信息匹配不成功的流水数量, 未查询到数据");
        } else {
            List<Long> collect = offlineRepayReserveProcesses.stream().map(OfflineRepayReserveProcess::getId).collect(Collectors.toList());
            ids.addAll(collect);
            // 获取uid
            List<String> uidList = offlineRepayReserveProcesses.stream().map(OfflineRepayReserveProcess::getUid).collect(Collectors.toList());
            OverFlowPaymentExample example = new OverFlowPaymentExample();
            example.createCriteria().andRepayUidIn(uidList).andStatusIn(chargeUpStatusList);
            List<OverFlowPayment> overFlowPaymentList = overFlowPaymentMapper.selectByExample(example);
            noMatchNum = CollectionUtils.isEmpty(overFlowPaymentList) ? 0 : overFlowPaymentList.size();
        }

        // 查询：因转账金额不足无法销账的流水数量
        List<OfflineRepayReserveProcess> collect1 = offlineRepayReserveProcesses.stream()
                .filter(o -> ReserveStatusEnum.MATCH.name().equals(o.getReserveStatus())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(collect1)) {
            log.info("邮件发送,查询：因转账金额不足无法销账的流水数量, 未查询到数据");
        } else {
            List<Long> collect = collect1.stream().map(OfflineRepayReserveProcess::getId).collect(Collectors.toList());
            ids.addAll(collect);
            // 获取uid
            List<String> uidList2 = collect1.stream().map(OfflineRepayReserveProcess::getUid).collect(Collectors.toList());
            OverFlowPaymentExample example = new OverFlowPaymentExample();
            example.createCriteria().andRepayUidIn(uidList2).andStatusIn(chargeUpStatusList);
            List<OverFlowPayment> overFlowPaymentList = overFlowPaymentMapper.selectByExample(example);
            noAmountNum = CollectionUtils.isEmpty(overFlowPaymentList) ? 0 : overFlowPaymentList.size();
        }

        // 更新发送邮箱的状态
        updateStatus(ids);

        // 发送邮件
        sendEmail(noMatchNum, noAmountNum);
        log.info("邮件发送成功");
    }

    /**
     * 更新发送邮箱的状态
     *
     * @param ids
     */
    private void updateStatus(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            log.info("没有需要更新发送邮箱的状态");
            return;
        }
        OfflineRepayReserveProcess record = new OfflineRepayReserveProcess();
        record.setEmailStatus(Constants.SUCCESS);
        OfflineRepayReserveProcessExample example = new OfflineRepayReserveProcessExample();
        example.createCriteria().andIdIn(ids.stream().distinct().collect(Collectors.toList()));
        offlineRepayReserveProcessMapper.updateByExampleSelective(record, example);
    }

    /**
     * 发送邮件
     *
     * @param noMatchNum
     * @param noAmountNum
     */
    private void sendEmail(int noMatchNum, int noAmountNum) {
        SendRepayEmailMsg msg = new SendRepayEmailMsg();
        msg.setTrigger(Constants.EMAIL_TRIGGER);
        msg.setUid("0000-0000-0000-0000");
        msg.setEmail(configs.getRepayReserveConfigBo().getEmailAddress());
        msg.setData(DateUtil.convert2Str(new Date(), DateUtil.DATE_FORMAT_WITH_HYPHEN));
        msg.setNoMatchNum(noMatchNum);
        msg.setNoAmountNum(noAmountNum);
        msg.setUrl(configs.getRepayReserveConfigBo().getEmailUrl());
        accountingOperationProducer.sendRepayEmail(msg);

    }

}
