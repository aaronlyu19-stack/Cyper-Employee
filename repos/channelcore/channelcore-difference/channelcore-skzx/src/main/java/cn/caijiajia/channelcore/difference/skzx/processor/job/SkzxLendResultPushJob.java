package cn.caijiajia.channelcore.difference.skzx.processor.job;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.skzx.constants.SkzxConstants;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend.SkzxLendResultNotify;
import cn.caijiajia.channelcore.difference.skzx.service.lend.SkzxAgreementService;
import cn.caijiajia.channelcore.difference.skzx.service.lend.SkzxLendOrderService;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.lend.LendQueryReq;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.lend.ILendQueryService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2023/6/7 10:44
 */
@JobInfo
public class SkzxLendResultPushJob extends JobExecutor {
    protected Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private LendOrderWrapMapper lendOrderWrapMapper;
    @Autowired
    private ILendQueryService lendQueryService;
    @Autowired
    private SkzxAgreementService skzxAgreementService;
    @Autowired
    private SkzxLendOrderService skzxLendOrderService;
    @Resource
    private CommonService commonService;

    @Override
    public JobResult execute(String externalData) {
        SkzxLendResultPushParam skzxLendResultPushParam = JSON.parseObject(externalData, SkzxLendResultPushParam.class);
        if (StringUtils.isNotBlank(skzxLendResultPushParam.getOrderNo())) {
            LendOrder lendOrder = lendOrderWrapMapper.queryByOrderNo(skzxLendResultPushParam.getOrderNo());
            if (Objects.nonNull(lendOrder)) {
                pushLendResult(lendOrder);
            }
        } else {
            Date startTime;
            Date endTime;
            if(StringUtils.isNotBlank(skzxLendResultPushParam.getPushDay())){
                startTime = DateUtil.conver2Date(skzxLendResultPushParam.getPushDay());
                endTime = DateUtil.plusDay(startTime,1);
                queryAndPush(skzxLendResultPushParam,startTime,endTime);
            }else{
                startTime = DateUtil.conver2Date(skzxLendResultPushParam.getStartDay());
                endTime = DateUtil.plusDay(startTime,1);
                Date endDay = DateUtil.conver2Date(skzxLendResultPushParam.getEndDay());
                recursionAndPush(skzxLendResultPushParam,startTime,endTime,endDay);
            }
        }

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    public void queryAndPush(SkzxLendResultPushParam skzxLendResultPushParam,Date startTime,Date endTime){
        List<LendOrder> lendOrderList = lendOrderWrapMapper.queryByChannelAndLoanStatusAndStartAndEndTime(
                SystemConstant.SKZX_ROUTENAME, skzxLendResultPushParam.getStatus(), startTime, endTime);
        logger.info("skzxLendResultPushJob loanStatus：{}，startTime：{}，endTime：{}，size：{}",
                skzxLendResultPushParam.getStatus(),startTime,endTime, lendOrderList.size());
        if(CollectionUtils.isNotEmpty(lendOrderList)){
            lendOrderList.forEach(this::pushLendResult);
        }
    }

    private void recursionAndPush(SkzxLendResultPushParam skzxLendResultPushParam,Date startTime,Date endTime,Date endDay) {
        queryAndPush(skzxLendResultPushParam,startTime,endTime);
        if(endTime.before(endDay)){
            startTime = endTime;
            endTime = DateUtil.plusDay(endTime,1);
            recursionAndPush(skzxLendResultPushParam,startTime,endTime,endDay);
        }
    }

    private void pushLendResult(LendOrder lendOrder) {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, lendOrder.getChannel());
        LendQueryReq lendQueryReq = new LendQueryReq();
        lendQueryReq.setUid(lendOrder.getUid());
        lendQueryReq.setOrderNo(lendOrder.getOrderNo());
        OrdersInfo ordersInfo = lendQueryService.lendQuery(lendQueryReq);

        //直接调用借款结果查询接口返回消息体
        SkzxLendResultNotify skzxLendResultNotify = SkzxLendResultNotify.builder()
                .userId(lendOrder.getCuid())
                .loanApplyNo(lendOrder.getSerial())
                .partnerLoanNo(lendOrder.getSerial())
                .build();
        skzxLendOrderService.converLoanStatus(lendOrder, skzxLendResultNotify);
        skzxLendResultNotify.setAgreementList(skzxAgreementService.buildAgreementList(lendOrder, skzxLendResultNotify.getLoanStatus()));
        skzxLendResultNotify.setPlanInfoList(skzxLendOrderService.buildPlanInfoList(ordersInfo, skzxLendResultNotify.getLoanStatus()));
        skzxLendResultNotify.setLoanInfo(skzxLendOrderService.buildLoanInfo(ordersInfo, lendOrder, skzxLendResultNotify.getLoanStatus()));

        HttpReqContextLocal.getArgs().put(SkzxConstants.BIZ_REQUEST_METHOD, "noticeLoanResult");
        commonService.egressPost(lendOrder.getChannel(), "lendResultNotify", skzxLendResultNotify, null, null);
    }


}
