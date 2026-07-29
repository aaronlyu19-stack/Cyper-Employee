package cn.caijiajia.channelcore.openapi.handle.msxj;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.RepayOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.PlanStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.openapi.entity.msxj.MsxjOrderListQueryRequest;
import cn.caijiajia.channelcore.openapi.entity.msxj.MsxjOrderListQueryResponse;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import com.alibaba.fastjson.JSONArray;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * 借据列表信息查询
 *
 * @author wuxiaoxing
 * @date 2024/5/14 13:49
 */
@RestFulHandler(name = "msxjOrderListQuery", describe = "【接口】借据列表信息查询")
public class MsxjOrderListQueryHandler extends AbsRestFulHandlerService<MsxjOrderListQueryRequest, MsxjOrderListQueryResponse> {

    @Resource
    private ILendBasicService lendBasicService;
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private IRepayPlanService repayPlanService;
    @Resource
    private RepayOrderWrapMapper repayOrderWrapMapper;

    /**
     * 校验
     *
     * @param msxjOrderListQueryRequest 请求
     * @throws BizException 异常
     */
    @Override
    public void verifyParameter(MsxjOrderListQueryRequest msxjOrderListQueryRequest) throws BizException {

    }

    /**
     * 处理_msxj订单列表查询请求。
     * 根据请求获取用户申请信息，并根据请求类型查询相应的订单状态。
     * 对查询到的订单信息进行处理，包括计算还款日期、逾期天数、当前期数等，并返回处理后的信息列表。
     *
     * @param msxjOrderListQueryRequest 查询请求，包含唯一标识、类型、订单号信息等。
     * @return 返回处理后的订单信息列表。
     * @throws ServiceException 如果用户申请信息不存在或查询过程中发生错误。
     */
    @Override
    public MsxjOrderListQueryResponse handle(MsxjOrderListQueryRequest msxjOrderListQueryRequest) throws ServiceException {
        // 根据请求的唯一标识和渠道名称查询用户申请信息
        UserApply userApply = userApplyWrapMapper.getUserApplyPassByCuidNoStatus(msxjOrderListQueryRequest.getUniqueId(), SystemConstant.MSXJ_ROUTENAME);
        // 如果用户申请信息不存在，抛出服务异常
        if (Objects.isNull(userApply)) {
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getCode(), ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getMsg());
        }
        // 根据请求的类型初始化订单状态列表
        List<String> lendOrderStatus = Lists.newArrayList();
        if ("UNCLEAR".equals(msxjOrderListQueryRequest.getType())) {
            lendOrderStatus.add(LendOrderStatusEnum.EXCEED.name());
            lendOrderStatus.add(LendOrderStatusEnum.LEND_SUCCESS.name());
        } else if ("CLEAR".equals(msxjOrderListQueryRequest.getType())) {
            lendOrderStatus.add(LendOrderStatusEnum.PAY_OFF.name());
        } else {
            lendOrderStatus.add(LendOrderStatusEnum.EXCEED.name());
            lendOrderStatus.add(LendOrderStatusEnum.LEND_SUCCESS.name());
            lendOrderStatus.add(LendOrderStatusEnum.PAY_OFF.name());
        }
        // 根据请求的订单号信息查询相应的订单页信息
        List<String> serials = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(msxjOrderListQueryRequest.getLonaNoInfoList())) {
            for (MsxjOrderListQueryRequest.LonaNoInfo lonaNoInfo : msxjOrderListQueryRequest.getLonaNoInfoList()) {
                serials.add(lonaNoInfo.getLoanNo());
            }
        }
        PageInfo<LendOrder> lendOrderPageInfo = lendBasicService.queryPageListByCuidAndChannel(serials,
                msxjOrderListQueryRequest.getUniqueId(), SystemConstant.MSXJ_ROUTENAME,
                lendOrderStatus, msxjOrderListQueryRequest.getPageNumber() + 1, msxjOrderListQueryRequest.getPageSize());

        // 处理订单信息，生成响应的贷款信息列表
        List<MsxjOrderListQueryResponse.LoanInfo> loanInfoList = Lists.newArrayList();
        for (LendOrder lendOrder : lendOrderPageInfo.getList()) {
            // 根据订单信息查询还款计划
            RepayPlanReq repayPlanReq = RepayPlanReq.builder()
                    .orderNo(lendOrder.getOrderNo())
                    .build();
            OrderInfoResp orderInfoResp = repayPlanService.getRepayPlanV2(repayPlanReq);
            // 根据订单信息查询还款订单
            RepayOrder repayOrder = repayOrderWrapMapper.queryByCuidAndChannelAndOrderNo(lendOrder.getCuid(), lendOrder.getChannel(), lendOrder.getChannel());
            MsxjOrderListQueryResponse.LoanInfo loanInfo = MsxjOrderListQueryResponse.LoanInfo.builder().build();
            loanInfo.setLoanNo(lendOrder.getSerial());
            loanInfo.setApplyNo(userApply.getSerial());
            loanInfo.setTotalCapital(BigDecimal.valueOf(NumberUtil.fen2YuanDouble(lendOrder.getAmount().intValue())));
            loanInfo.setLoanTerm(lendOrder.getStage());
            List<Date> unpayOffRepayDateList = Lists.newArrayList();
            List<OrderPlanResp> unPayOffStageList = Lists.newArrayList();

            Date lastRepayDate = null;

            for (OrderPlanResp plan : orderInfoResp.getPlans()) {
                if (!PlanStatusEnum.PAY_OFF.name().equals(plan.getLendStatus())) {
                    unpayOffRepayDateList.add(plan.getRepaymentDate());
                    unPayOffStageList.add(plan);
                }
                if (plan.getStageNo() == orderInfoResp.getTotalStage()) {
                    lastRepayDate = plan.getRepaymentDate();
                }
            }

            Date minRepayDate = unpayOffRepayDateList.stream().min(Comparator.comparing(Function.identity())).orElse(null);
            loanInfo.setRepayDate(Objects.nonNull(minRepayDate) ?
                    DateUtil.convert2Str(minRepayDate, DateUtil.STANDARD_DATE_FORMAT) :
                    (Objects.nonNull(lastRepayDate) ? DateUtil.convert2Str(lastRepayDate, DateUtil.STANDARD_DATE_FORMAT) : null)
            );
            loanInfo.setOverDueDays(orderInfoResp.getExceedDay());
            int totalAmount = 0;
            if(CollectionUtils.isNotEmpty(unPayOffStageList)){

                //逾期和到期
                totalAmount = unPayOffStageList.stream()
                        .filter(orderPlanResp -> orderPlanResp.getRepaymentDate().before(new Date()))
                        .mapToInt(OrderPlanResp::getLeftAmount).sum();
                //金额为0取最近到期分期
                if(totalAmount <= 0 && Objects.nonNull(minRepayDate)){
                    OrderPlanResp currPlan = unPayOffStageList.stream().filter(orderPlanResp -> DateUtil.isSameDay(orderPlanResp.getRepaymentDate(), minRepayDate)).findFirst().orElse(null);
                    if(Objects.nonNull(currPlan)){
                        totalAmount = currPlan.getLeftAmount();
                    }
                }
            }
            loanInfo.setTotalAmount(BigDecimal.valueOf(NumberUtil.fen2YuanDouble(totalAmount)));

            Integer currTerm = CollectionUtils.isNotEmpty(unPayOffStageList)?
                    unPayOffStageList.stream()
                    .mapToInt(OrderPlanResp::getStageNo)
                    .min().orElse(orderInfoResp.getTotalStage()):
                    orderInfoResp.getTotalStage();
            loanInfo.setCurrTerm(String.valueOf(currTerm));
            loanInfo.setPartnerLoanNo(lendOrder.getSerial());
            loanInfo.setRepayPermission(Objects.isNull(minRepayDate) ? "N" : (new Date().after(minRepayDate) ? "Y" : "N"));
            loanInfo.setOrganizationName("还呗");
            loanInfo.setBankCardNo(lendOrder.getBankCardNo());
            loanInfo.setBankNoSuffix(StringUtils.right(lendOrder.getBankCardNo(), 4));
            loanInfo.setBankName(lendOrder.getBankName());
            loanInfo.setLoanTime(DateUtil.convert2Str(lendOrder.getLentTime(), DateUtil.STANDARD_DATE_TIME_FORMAT));
            if (Objects.nonNull(repayOrder) && LendOrderStatusEnum.PROCESSING.name().equals(repayOrder.getStatus())) {
                List<Integer> stageList = JSONArray.parseArray(repayOrder.getStages(), Integer.class);
                Integer totalLeftAmount = orderInfoResp.getPlans().stream()
                        .filter(planResp -> stageList.contains(planResp.getStageNo()))
                        .mapToInt(OrderPlanResp::getLeftAmount).sum();
                loanInfo.setRepayProcess("Y");
                loanInfo.setRepayProcessAmt(NumberUtil.fen2Yuan(totalLeftAmount));
                loanInfo.setRepayNo(repayOrder.getSerial());
            } else {
                loanInfo.setRepayProcess("N");
                loanInfo.setRepayProcessAmt(NumberUtil.fen2Yuan(0));
            }
            loanInfo.setBrandName("还呗");
            loanInfo.setAssetBank(orderInfoResp.getBank());

            loanInfoList.add(loanInfo);
        }

        MsxjOrderListQueryResponse msxjOrderListQueryResponse = new MsxjOrderListQueryResponse();
        msxjOrderListQueryResponse.setLoanInfoList(loanInfoList);
        return msxjOrderListQueryResponse;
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