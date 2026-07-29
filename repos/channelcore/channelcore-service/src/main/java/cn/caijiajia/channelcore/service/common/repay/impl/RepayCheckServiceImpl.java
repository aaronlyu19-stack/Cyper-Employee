package cn.caijiajia.channelcore.service.common.repay.impl;

import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.repayfront.RepayFrontDelegator;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.repay.IRepayCheckService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.productconfig.feignclient.bo.ProductMapping;
import cn.caijiajia.productconfig.feignclient.service.ProductMappingService;
import cn.caijiajia.repayfront.common.req.RepaymentCheckReq;
import cn.caijiajia.repayfront.common.resp.RepaymentCheckResp;
import cn.caijiajia.repayfront.common.vo.RepayOrderVo;
import cn.caijiajia.repayfront.common.vo.StagePlanVo;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 还款校验相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/9
 */
@Service
public class RepayCheckServiceImpl implements IRepayCheckService {

    @Resource
    private IRepayPlanService repayPlanService;
    @Autowired
    private RepayFrontDelegator repayFrontDelegator;
    @Autowired
    private ProductMappingService productMappingService;
    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public void repayCheck(String channel, String orderNo, List<Integer> stages, OrderInfoResp orderInfoResp) {
        final boolean channelCoreSwitch = configsUtil.commonInGray(CommonGraySwitch.REPAY_FRONT_CHECK, channel, orderNo);
        if (!channelCoreSwitch) {
            return;
        }
        if (orderInfoResp == null) {
            orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(orderNo).channel(channel).build());
        }

        RepaymentCheckResp repaymentCheckResp = doRepayCheck(channel, orderNo, stages, orderInfoResp);

        if (repaymentCheckResp == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_FRONT_CALL_ERROR.getCode(), ChannelBusinessErrorEnum.REPAY_FRONT_CALL_ERROR.getMsg());
        }
        if (!repaymentCheckResp.isResult()) {
            String msg = ChannelBusinessErrorEnum.REPAY_FRONT_CHECK_ERROR.getMsg();
            if (CollectionUtils.isNotEmpty(repaymentCheckResp.getRefusedRepayPlanVos())) {
                msg = repaymentCheckResp.getRefusedRepayPlanVos().get(0).getMsg();
            }
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_FRONT_CHECK_ERROR.getCode(), msg);
        }
    }


    /**
     * 执行还款检查
     *
     * @param channel 渠道号，表示不同的还款渠道
     * @param orderNo 订单号，用于标识特定的订单
     * @param stages 需要还款的期数列表
     * @param orderInfoResp 订单信息响应对象，包含订单的详细信息
     * @return 返回还款检查响应对象，包含还款检查的结果
     */
    @Override
    public RepaymentCheckResp doRepayCheck(String channel, String orderNo, List<Integer> stages, OrderInfoResp orderInfoResp) {
        RepayOrderVo repayOrderVo = new RepayOrderVo();
        repayOrderVo.setOrderNo(orderNo);
        repayOrderVo.setUid(orderInfoResp.getUid());
        repayOrderVo.setAssetId(orderInfoResp.getAssetId());
        repayOrderVo.setBank(orderInfoResp.getBank());
        ProductMapping productMapping = productMappingService.mapByProductCd(orderInfoResp.getProductCd());
        if (productMapping != null) {
            repayOrderVo.setProductType(productMapping.getProduct());
        }
        final List<StagePlanVo> stagePlanVos = orderInfoResp.getPlans().stream()
                .filter(plan -> stages.contains(plan.getStageNo()))
                .map(plan -> {
                    StagePlanVo stagePlanVo = new StagePlanVo();
                    stagePlanVo.setPlanNo(plan.getStagePlanNo());
                    stagePlanVo.setStageNo(plan.getStageNo());
                    stagePlanVo.setLeftAmount(plan.getLeftAmount());
                    stagePlanVo.setRepayAmount(plan.getLeftAmount());
                    return stagePlanVo;
                }).collect(Collectors.toList());
        repayOrderVo.setStagePlanVos(stagePlanVos);
        RepaymentCheckReq repaymentCheckReq = new RepaymentCheckReq();
        repaymentCheckReq.setRepayOrderVoList(Lists.newArrayList(repayOrderVo));
        return repayFrontDelegator.repayCheck(repaymentCheckReq);
    }
}
