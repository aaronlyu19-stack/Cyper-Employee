package cn.caijiajia.lendengine.service.job;

import cn.caijiajia.lendengine.domain.TLendApply;
import cn.caijiajia.lendengine.domain.TLendApplyExample;
import cn.caijiajia.lendengine.domain.TLendRecord;
import cn.caijiajia.lendengine.domain.TLendRecordExample;
import cn.caijiajia.lendengine.lendapply.repository.LendApplyProxyRepository;
import cn.caijiajia.lendengine.mapper.TLendApplyMapper;
import cn.caijiajia.lendengine.mapper.TLendRecordMapper;
import cn.caijiajia.lendengine.safetyrpc.client.CreditAccountClient;
import cn.caijiajia.lendengine.service.impl.lendapply.LendApplyServiceImpl;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.lendengine.service.lendrecord.LendStatus;
import cn.caijiajia.lendengine.service.loan.LoanCoreService;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Objects;

/**
 * 借款订单取消job
 *
 * @author: 黄昊
 * @date: 2025/7/14 7:28 PM
 */
@JobInfo(jobName = "lendOrderCancelJob")
@Slf4j
public class LendOrderCancelJob extends JobExecutor {

    @Autowired
    private TLendApplyMapper tLendApplyMapper;

    @Autowired
    private TLendRecordMapper lendRecordMapper;

    @Autowired
    private LoanCoreService loanCoreService;

    @Autowired
    private CreditAccountClient creditAccountClient;

    @Autowired
    protected LendApplyProxyRepository lendApplyProxyRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private LendApplyServiceImpl lendApplyService;

    @Override
    public JobResult execute(String data) {
        log.info("lendOrderCancelJob execute:{}", data);

        if (StringUtils.isBlank(data)) {
            return JobResult.success();
        }
        // 查询订单信息
        TLendApply tLendApply = getOrderByOrderNo(data);
        if (Objects.isNull(tLendApply)) {
            log.info("tLendApply is null");
            return JobResult.success();
        }

        // 核心订单取消
        loanCoreService.simpleCancelOrderV2(tLendApply.getBizSerial(), false, tLendApply.getLendAmount(), null);

        // 额度释放
        creditAccountClient.deductAvailableLimitCancel(tLendApply.getBizSerial(), tLendApply.getUid());

        // 表数据修改为失败
        LendApply lendApply = new LendApply();
        modelMapper.map(tLendApply, lendApply);
        LendRecord lendRecord = getLendRecord(lendApply.getOrderNo());
        lendApply.setApplyStatus(LendApplyStatus.lendFailed);
        if (Objects.nonNull(lendRecord)) {
            lendRecord.setLendStatus(LendStatus.lendFailed);
        }
        lendApplyProxyRepository.makeFailure(lendApply, lendRecord, "lendOrderCancelJob置为失败");

        return JobResult.success();
    }

    /**
     * 根据订单号获取
     *
     * @param orderNo 订单号
     * @return 订单信息
     */
    private LendRecord getLendRecord(String orderNo) {
        TLendRecordExample example = new TLendRecordExample();
        example.createCriteria().andOrderNoEqualTo(orderNo);
        List<TLendRecord> lendRecords = lendRecordMapper.selectByExample(example);
        if(CollectionUtils.isEmpty(lendRecords)){
            return null;
        }
        return modelMapper.map(lendRecords.get(0), LendRecord.class);
    }

    /**
     * 查询订单信息
     *
     * @param orderNo 订单号
     * @return 订单信息
     */
    private TLendApply getOrderByOrderNo(String orderNo) {
        TLendApplyExample example = new TLendApplyExample();
        example.createCriteria().andOrderNoEqualTo(orderNo);
        List<TLendApply> tLendApplyList = tLendApplyMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tLendApplyList)) {
            return null;
        }
        return tLendApplyList.get(0);

    }
}
