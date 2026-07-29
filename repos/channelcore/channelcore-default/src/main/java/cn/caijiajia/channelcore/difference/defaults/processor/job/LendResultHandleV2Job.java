package cn.caijiajia.channelcore.difference.defaults.processor.job;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.ResultHandleJobParams;
import cn.caijiajia.channelcore.enums.LendOrderExtStatusEnum;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2022/11/7 17:06
 */
@Slf4j
@JobInfo
public class LendResultHandleV2Job extends JobExecutor {

    @Resource
    private ILendBasicService lendBasicService;

    @Autowired
    private BizFlowExeService bizFlowExeService;

    @Autowired
    private Configs configs;

    /**
     * 执行借出结果处理V2作业。
     * 这个方法负责解析外部传入的数据，并根据解析出的参数处理借出结果。
     *
     * @param externalData 外部传入的数据，期望是一个JSON字符串，包含处理作业所需的参数。
     * @return JobResult 作业执行的结果，包含一个状态码和一条消息。
     */
    @Override
    public JobResult execute(String externalData) {
        log.info("LendResultHandleV2Job params " + externalData);
        // 解析传入的JSON字符串为ResultHandleJobParams对象
        ResultHandleJobParams params = JSON.parseObject(externalData, ResultHandleJobParams.class);

        // 初始化渠道列表
        List<String> channelList = configs.getParamsConfigReform().getResultHandleV2();
        if (CollectionUtils.isEmpty(channelList)) {
            // 返回作业执行成功的结果
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        // 遍历渠道列表，为每个渠道处理借出结果
        for (String channel : channelList) {
            params.setChannel(channel);
            getAndDealLendResult(params);
        }
        // 返回作业执行成功的结果
        return new JobResult(JobCodeMessages.SUCCESS_CODE
                , JobCodeMessages.SUCCESS_MESSAGE);
    }


    /**
     * 处理并获取借贷结果的函数。
     *
     * @param params 包含处理所需各种参数的对象，如订单号、开始时间、结束时间等。
     *               其中，订单号（orderNos）为可选参数，如果提供，则根据订单号查询并处理相应的借贷订单；
     *               如果未提供订单号，则会根据提供的开始时间和结束时间查询并处理相应时间段内的所有借贷订单。
     */
    public void getAndDealLendResult(ResultHandleJobParams params) {
        // 当订单号列表非空时，根据订单号查询对应的借贷订单扩展信息
        if (CollectionUtils.isNotEmpty(params.getOrderNos())) {
            List<LendOrderExt> lendOrderExtList = lendBasicService.queryLendOrderExtsByOrderNos(params.getOrderNos());
            // 当查询到的借贷订单扩展信息非空时，逐个处理这些订单
            if (CollectionUtils.isNotEmpty(lendOrderExtList)) {
                for (LendOrderExt lendOrderExt : lendOrderExtList) {
                    dealResult(lendOrderExt);
                }
            }
        } else {
            // 当订单号列表为空时，根据提供的开始时间和结束时间查询并处理所有借贷订单
            queryAndDeal(params, 0L, params.getStartTime(), params.getEndTime());
        }
    }

    /**
     * 处理贷款订单的执行结果。
     * 该方法尝试根据贷款订单的信息回调业务流程执行服务，以更新相关业务状态。
     *
     * @param lendOrderExt 贷款订单扩展信息对象，包含订单的详细信息及内部序列号等。
     *                     内部序列号用于标识订单，在回调业务流程时作为标识传递。
     */
    private void dealResult(LendOrderExt lendOrderExt) {
        bizFlowExeService.dealLendByBizFlow(lendOrderExt);
    }

    /**
     * 查询并处理贷款订单扩展信息。
     *
     * @param params    查询参数，包含渠道、状态、限制数量等信息。
     * @param startId   起始订单ID，用于分页查询。
     * @param startTime 查询开始时间。
     * @param endTime   查询结束时间。
     *                  对查询到的贷款订单扩展信息逐条进行处理，并递归调用自身以处理更多订单，直到没有更多订单可处理。
     */
    private void queryAndDeal(ResultHandleJobParams params, Long startId, Date startTime, Date endTime) {
        // 根据参数查询贷款订单扩展信息
        List<LendOrderExt> lendOrderExtList = lendBasicService.queryLendOrderExts(params.getChannel(),
                LendOrderExtStatusEnum.valueOf(params.getStatus()).name(), startTime, endTime, startId, params.getLimits());
        if (CollectionUtils.isNotEmpty(lendOrderExtList)) {
            // 遍历查询结果，并对每个订单进行处理
            for (LendOrderExt lendOrderExt : lendOrderExtList) {
                dealResult(lendOrderExt);
            }
            // 递归调用，使用最新获取的订单ID作为起始ID继续查询
            queryAndDeal(params, lendOrderExtList.get(lendOrderExtList.size() - 1).getId(), startTime, endTime);
        }
    }

}
