package cn.caijiajia.lendengine.service.job;

import cn.caijiajia.lendengine.common.bo.OrderInfoBo;
import cn.caijiajia.lendengine.common.constant.PreLoanConstant;
import cn.caijiajia.lendengine.common.preloan.LendOperationRecordBo;
import cn.caijiajia.lendengine.common.preloan.PreLendStatusCheckBo;
import cn.caijiajia.lendengine.common.preloan.PreLoanStatus;
import cn.caijiajia.lendengine.common.req.QueryOrderInfoReq;
import cn.caijiajia.lendengine.common.resp.QueryOrderInfoResp;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.domain.PendingLendRequest;
import cn.caijiajia.lendengine.domain.PendingLendRequestExample;
import cn.caijiajia.lendengine.ldmapper.PendingLendRequestMapper;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.service.lendview.ILendViewService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 校验预借款订单状态
 *
 * @author: 郭永康
 * @date 2024-04-23 15:48
 */
@JobInfo(jobName = "checkPreLoanStatusJob")
@Slf4j
public class CheckPreLoanStatusJob extends JobExecutor {

    @Autowired
    private Configs configs;

    @Resource
    private PendingLendRequestMapper pendingLendRequestMapper;

    @Autowired
    private LendengineProducer lendengineProducer;

    @Autowired
    private ILendViewService lendViewService;


    @Override
    public JobResult execute(String s) {
        try {
            log.info("开始执行checkPreLoanStatusJob");
            dealCheckAndUpdate();
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.error("execute checkPreLoanStatusJob fail", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
    }

    /**
     * 开始处理
     * 捞取的数据中包含三类: 1 有订单号的 2 无订单号无资方 3 无订单号有资方
     */
    private void dealCheckAndUpdate() {
        PreLendStatusCheckBo config = configs.getPreLendStatusCheckConfig();

        //针对有订单号的，结合LE的订单表，置为成功或者失败
        dealExistOrderNo(config);

        //针对无订单号的，捞取一个月前的数据，置为失败
        dealNullOrderNo(config);
    }

    /**
     * 处理无订单号的预借款处理中状态
     *
     * @param config 配置
     */
    private void dealNullOrderNo(PreLendStatusCheckBo config) {
        Integer noOrderNoEndCount = config.getNoOrderNoEndCount();
        Integer noOrderNoStartCount = config.getNoOrderNoStartCount();
        //结束时间
        Date expireEndDate = DateUtils.addDays(new Date(), -noOrderNoEndCount);
        //开始时间
        Date expireStartDate = DateUtils.addHours(expireEndDate, -noOrderNoStartCount);
        //一次捞取的数量
        String orderByClause = "created_at asc limit " + config.getLimit();
        //开始捞取
        PendingLendRequestExample example = new PendingLendRequestExample();
        example.createCriteria()
                .andStatusEqualTo("PROCESSING")
                .andUserStatusEqualTo("ACCEPTED")
                .andLendTypeEqualTo(LendTypeCode.PRELOAN.name())
                .andCreatedAtBetween(expireStartDate, expireEndDate);
        example.setOrderByClause(orderByClause);
        List<PendingLendRequest> pendingLendRequestList = pendingLendRequestMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(pendingLendRequestList)) {
            return;
        }
        for (PendingLendRequest request : pendingLendRequestList) {
            if (StringUtils.isEmpty(request.getOrderNo())) {
                //修改状态
                updateStatus(request.getLendToken(), PreLoanStatus.LEND_FAILED.name());
            }
        }
    }


    /**
     * 处理有订单号的预借款处理中状态
     *
     * @param config 配置
     */
    private void dealExistOrderNo(PreLendStatusCheckBo config) {
        //捞取一天前的数据
        Date startDate = DateUtils.addDays(new Date(), -config.getPreLoanExpireDay());
        //一次捞取的数量
        String orderByClause = "created_at asc limit " + config.getLimit();
        //开始捞取数据
        PendingLendRequestExample example = new PendingLendRequestExample();
        example.createCriteria()
                .andStatusEqualTo("PROCESSING")
                .andUserStatusEqualTo("ACCEPTED")
                .andLendTypeEqualTo(LendTypeCode.PRELOAN.name())
                .andCreatedAtGreaterThan(startDate);
        example.setOrderByClause(orderByClause);
        List<PendingLendRequest> pendingLendRequestList = pendingLendRequestMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(pendingLendRequestList)) {
            return;
        }
        for (PendingLendRequest request : pendingLendRequestList) {
            QueryOrderInfoResp orderInfoResp = lendViewService.queryOrderInfo(QueryOrderInfoReq.builder().uid(request.getUid()).build());
            if (null == orderInfoResp) {
                continue;
            }
            if (CollectionUtils.isEmpty(orderInfoResp.getOrderInfoBos())) {
                continue;
            }
            List<OrderInfoBo> orderInfoBos = orderInfoResp.getOrderInfoBos().stream()
                    .filter(x -> LendTypeCode.isPreLoan(x.getLendType()) && x.getParentBizSerial().equals(request.getLendToken()))
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(orderInfoBos)) {
                continue;
            }
            String status;
            String lendStatus = orderInfoBos.get(0).getLendStatus();
            if ("lending".equals(lendStatus)) {
                continue;
            }
            if ("lent".equals(lendStatus)) {
                status = PreLoanStatus.LEND_SUCCESS.name();
            } else {
                status = PreLoanStatus.LEND_FAILED.name();
            }
            //修改状态
            updateStatus(request.getLendToken(), status);
        }
    }

    /**
     * 修改预借款状态
     *
     * @param lendToken 借款生命周期
     * @param status    预借款状态
     */
    private void updateStatus(String lendToken, String status) {
        PendingLendRequestExample updateExample = new PendingLendRequestExample();
        updateExample.createCriteria()
                .andLendTokenEqualTo(lendToken);
        PendingLendRequest pendingLendRequest = new PendingLendRequest();
        pendingLendRequest.setStatus(status);
        pendingLendRequestMapper.updateByExampleSelective(pendingLendRequest, updateExample);
        log.info("修改的数据:lendToken-{},status-{}", lendToken, status);
        // 向前置系统发送失败消息，包括错误码和错误信息
        if (PreLoanStatus.LEND_SUCCESS.name().equals(status)) {
            lendengineProducer.sendPreLoanProcessMsg(LendOperationRecordBo.builder()
                    .loanLifeToken(lendToken)
                    .reasonCode(PreLoanConstant.PRE_LOAN_LEND_SUCCESS_CODE)
                    .reasonDesc(PreLoanConstant.PRE_LOAN_LEND_SUCCESS_MESSAGE)
                    .build());
        } else if (PreLoanStatus.LEND_FAILED.name().equals(status)) {
            lendengineProducer.sendPreLoanProcessMsg(LendOperationRecordBo.builder()
                    .loanLifeToken(lendToken)
                    .reasonCode(PreLoanConstant.PRE_LOAN_LEND_FAIL_CODE)
                    .reasonDesc(PreLoanConstant.PRE_LOAN_LEND_FAIL_MESSAGE)
                    .build());
        }
    }
}
