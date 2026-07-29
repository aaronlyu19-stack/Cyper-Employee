package cn.caijiajia.channelcore.openapi.handle.htjr;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.defaults.handle.repay.RepaySubmitHandlerService;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.RepayConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.openapi.entity.htjr.HtjrRepayInfo;
import cn.caijiajia.channelcore.openapi.entity.htjr.HtjrRepaySubmitRequest;
import cn.caijiajia.channelcore.openapi.entity.htjr.HtjrRepaySubmitResponse;
import cn.caijiajia.channelcore.openapi.entity.htjr.HtjrRepayTerm;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 用户还款请求
 *
 * @author wuxiaoxing
 * @date 2024/5/14 13:49
 */
@RestFulHandler(name = "htjrRepaySubmit", describe = "【接口】用户还款请求")
public class HtjrRepaySubmitHandler extends AbsRestFulHandlerService<HtjrRepaySubmitRequest, HtjrRepaySubmitResponse> {
    @Resource
    private BindCardWrapMapper bindCardWrapMapper;
    @Resource
    private RepaySubmitHandlerService repaySubmitHandlerService;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private IRepayPlanService repayPlanService;
    @Resource
    private ILendBasicService lendBasicService;

    /**
     * 校验还款提交请求的合法性。
     * <p>
     * 该方法旨在对HtjrRepaySubmitRequest请求进行详细的参数校验，确保提交的还款信息准确无误，
     * 避免因参数错误或不完整导致的业务异常。在实现时，应针对请求中的每个必要参数进行检查，
     * 如参数的合法性、存在性等。如果发现参数存在问题，应抛出BizException异常，以提示调用方进行处理。
     *
     * @param htjrRepaySubmitRequest 还款提交请求对象，包含所有的还款相关参数。
     * @throws BizException 如果校验失败，抛出此业务异常，提示调用方校验失败的原因。
     */
    @Override
    public void verifyParameter(HtjrRepaySubmitRequest htjrRepaySubmitRequest) throws BizException {

    }

    /**
     * 处理还款提交请求。
     *
     * @param htjrRepaySubmitRequest 还款提交请求，包含用户信息和还款详情。
     * @return HtjrRepaySubmitResponse 还款提交响应，包含处理结果和订单信息。
     * @throws ServiceException 如果处理过程中发生异常，则抛出服务异常。
     */
    @Override
    public HtjrRepaySubmitResponse handle(HtjrRepaySubmitRequest htjrRepaySubmitRequest) throws ServiceException {
        // 获取渠道配置信息，包含还款配置
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(SystemConstant.HTJR_ROUTENAME);
        RepayConfig repayConfig = channelConfig.getRepayConfig();
        if ("PRE".equals(htjrRepaySubmitRequest.getRepayType()) && 0 != repayConfig.getCanPrepay()) {
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_TYPE_NOT_SUPPORT.getCode(), ChannelBusinessErrorEnum.REPAY_TYPE_NOT_SUPPORT.getMsg());
        }

        // 根据用户ID、渠道和银行卡ID查询绑定的银行卡信息。
        BindCard bindCard = bindCardWrapMapper.getCardBySerial(SystemConstant.HTJR_ROUTENAME, htjrRepaySubmitRequest.getUserId(), htjrRepaySubmitRequest.getBankCardId());
        if(Objects.isNull(bindCard) || !CardSignStatusEnum.Y.name().equals(bindCard.getSignStatus())){
            throw new ServiceException(ChannelBusinessErrorEnum.CARD_NOT_BIND.getCode(), ChannelBusinessErrorEnum.CARD_NOT_BIND.getMsg());
        }
        HtjrRepaySubmitResponse htjrRepaySubmitResponse = new HtjrRepaySubmitResponse();

        List<RepaySubmitRequest> repaySubmitRequestList = Lists.newArrayList();

        // 遍历还款列表，对每个还款项进行处理。
        for (HtjrRepayInfo htjrRepayInfo : htjrRepaySubmitRequest.getRepayList()) {
            String periodNos;
            if ("PRE".equals(htjrRepaySubmitRequest.getRepayType())) {
                periodNos = "all";
            } else {
                LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(htjrRepayInfo.getOutOrderNo(), SystemConstant.HTJR_ROUTENAME);
                OrderInfoResp orderInfoResp = repayPlanService.getRepayPlanV2(RepayPlanReq.builder().orderNo(lendOrder.getOrderNo()).build());
                List<Integer> stageList = htjrRepayInfo.getRepayTerms().stream().map(HtjrRepayTerm::getTerm).collect(Collectors.toList());

                for (OrderPlanResp plan : orderInfoResp.getPlans()) {
                    if (stageList.contains(plan.getStageNo()) && plan.getRepaymentDate().after(new Date()) && BooleanUtils.isNotTrue(repayConfig.getEarlyRepay())) {
                        throw new ServiceException(ChannelBusinessErrorEnum.REPAY_TYPE_NOT_SUPPORT.getCode(), ChannelBusinessErrorEnum.REPAY_TYPE_NOT_SUPPORT.getMsg());
                    }
                }
                periodNos = StringUtils.join(stageList, ",");
            }

            // 构建还款提交请求，填充用户信息、还款详情和银行卡信息。
            RepaySubmitRequest repaySubmitRequest = RepaySubmitRequest.builder()
                    .userId(htjrRepaySubmitRequest.getUserId())
                    .thirdOrderNo(htjrRepayInfo.getOutOrderNo())
                    .repaymentId(htjrRepaySubmitRequest.getTransNo())
                    .repayFrom(RepayWay.MANUAL_REPAY)
                    .periodNos(periodNos)
                    .cardNo(bindCard.getBankCardNo())
                    .mobile(bindCard.getMobile())
                    .certificateNo(bindCard.getIdNo())
                    .userName(bindCard.getName())
                    .extInfo(JSON.toJSONString(htjrRepaySubmitRequest))
                    .build();

            repaySubmitRequestList.add(repaySubmitRequest);
        }

        for (int i = 0; i < repaySubmitRequestList.size(); i++) {
            try {
                // 执行还款提交处理。
                repaySubmitHandlerService.handle(repaySubmitRequestList.get(i));
            } catch (Exception e) {
                // 如果是首次处理失败，则重新抛出异常；否则，继续处理下一个还款项。
                if (0 == i) {
                    throw e;
                }
            }
        }

        // 构建还款提交响应，设置处理结果和订单信息。
        htjrRepaySubmitResponse.setResult(RespChannelCoreCode.STATUS_P.getCode());
        htjrRepaySubmitResponse.setReasonMsg("成功");
        htjrRepaySubmitResponse.setOutOrderNo(htjrRepaySubmitRequest.getTransNo());

        return htjrRepaySubmitResponse;
    }

    /**
     * 请求转换
     *
     * @param request 请求
     * @return 装换后对象
     */
    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    /**
     * 响应转换
     *
     * @param o 响应
     * @return 装换后对象
     */
    @Override
    public Response convertToDto(Object o) {
        return null;
    }
}
