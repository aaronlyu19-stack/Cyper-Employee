package cn.caijiajia.channelcore.openapi.convert.msxj;

import cn.caijiajia.accountbalance.common.constant.AccountStatusEnum;
import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.config.vo.ConfigRespVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitResponse;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.openapi.constant.msxj.MsxjAccountStatus;
import cn.caijiajia.channelcore.openapi.constant.msxj.MsxjFreezeStatus;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.riskaccountengine.common.resp.BlockCodeQueryResp;
import cn.caijiajia.riskaccountengine.feignclient.BlockCodeFeignClient;
import com.alibaba.fastjson.JSONPath;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * 用户进件结果查询
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
public class MsxjCreditLimitConvertServiceImpl implements IConvertService {

    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Autowired
    private BlockCodeFeignClient blockCodeFeignClient;

    @Override
    public String scene() {
        return RouteKey.CREDIT_LIMIT;
    }

    /**
     * 将给定的对象转换为请求对象。
     * 此方法重写了父类方法，以实现特定的转换逻辑。
     *
     * @param req         入参对象，该方法中未使用，保留以符合接口约定。
     * @param requestBody 一个包含请求数据的对象，将被直接转换为请求。
     * @return 返回RestFulRequestBody对象，即转换后的请求对象。
     */
    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        return resp;
    }

    /**
     * 根据配置响应对象和请求对象，转换为DTO V2版本的对象。
     * 主要用于处理信用额度响应的转换，包括计算和设置各种费用率、待还金额等相关信息。
     *
     * @param configRespVo 配置响应对象，包含信用额度响应信息。
     * @param resp         原始响应对象，需要根据配置响应信息进行转换和填充。
     * @param request      请求对象，用于辅助响应转换（本方法中未直接使用，但保留以备后续扩展）。
     * @return 转换后的DTO对象。
     */
    @Override
    public Object convertToDtoV2(ConfigRespVo configRespVo, Object resp, Request request) {
        CreditLimitResponse creditLimitResponse = (CreditLimitResponse) configRespVo.getResp();

        // 从费用率信息列表中提取最小的年费率
        Float annualFeeRate = creditLimitResponse.getFeeRateInfoList().stream()
                .map(CreditLimitResponse.FeeRateResp::getAnnualFeeRate)
                .min(Comparator.comparing(Function.identity())).orElse(null);
        // 如果找到了年费率，则将其设置到响应对象的指定路径
        if (Objects.nonNull(annualFeeRate)) {
            //授信利率
            JSONPath.set(resp, "$.data.creditIntRate", BigDecimal.valueOf(annualFeeRate).setScale(4, RoundingMode.HALF_UP));
        }

        List<LendOrder> lendOrderList = lendBasicService.queryLendSuccessOrdersByCuidAndChannel(creditLimitResponse.getUserId(), SystemConstant.MSXJ_ROUTENAME);

        //是否存在欠款 1无欠款0有欠款(1已结清0未结清)
        JSONPath.set(resp, "$.data.isSettle", 1);
        //催收逾期天数 历史最大逾期天数
        JSONPath.set(resp, "$.data.cpd", 0);
        //逾期天数 当前逾期天数
        JSONPath.set(resp, "$.data.dpd", 0);
        int currentExceedDay = 0;

        /**
         * 待还金额
         * 有已出账金额未还，则传已出账未还的金额；
         * 若无已出账金额，但未结清，则传下一期需要还的金额；
         * （用户未结清的情况下，该金额不能为0，否则前端无法展示还款入口）
         */
        JSONPath.set(resp, "$.data.unpaidAmt", BigDecimal.valueOf(0));
        if (CollectionUtils.isNotEmpty(lendOrderList)) {
            List<OrderInfoResp> orderInfoResps = lendOrderList.stream().map(lendOrder -> {
                RepayPlanReq repayPlanReq = RepayPlanReq.builder()
                        .orderNo(lendOrder.getOrderNo())
                        .build();
                return repayPlanService.getRepayPlanV2(repayPlanReq);
            }).collect(Collectors.toList());

            List<Integer> exceedDayList = Lists.newArrayList();
            orderInfoResps.forEach(orderInfoResp -> {
                orderInfoResp.getPlans().forEach(orderPlanResp -> {
                    int exceedDay;
                    if (StagePlanStatus.PAY_OFF.name().equals(orderPlanResp.getLendStatus())) {
                        exceedDay = DateUtil.getDiffDays(orderPlanResp.getRepaymentDate(), orderPlanResp.getRepaidAt());
                    } else {
                        exceedDay = DateUtil.getDiffDays(orderPlanResp.getRepaymentDate(), new Date());
                    }
                    if (exceedDay > 0) {
                        exceedDayList.add(exceedDay);
                    }
                });
            });

            JSONPath.set(resp, "$.data.cpd", CollectionUtils.isNotEmpty(exceedDayList) ? exceedDayList.stream().mapToInt(Integer::valueOf).max().orElse(0) : 0);

            List<OrderInfoResp> unPayOffList = orderInfoResps.stream()
                    .filter(orderInfoResp -> !StageOrderStatus.PAY_OFF.name().equals(orderInfoResp.getLendStatus()))
                    .collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(unPayOffList)) {
                JSONPath.set(resp, "$.data.isSettle", 0);
                currentExceedDay = unPayOffList.stream().mapToInt(OrderInfoResp::getExceedDay).max().orElse(0);
                JSONPath.set(resp, "$.data.dpd", currentExceedDay);

                // 未结清分期
                List<OrderPlanResp> unPayOffStageList = Lists.newArrayList();
                for (OrderInfoResp orderInfoResp : unPayOffList) {
                    List<OrderPlanResp> orderPlanResps = orderInfoResp.getPlans().stream()
                            .filter(orderPlanResp -> !StagePlanStatus.PAY_OFF.name().equals(orderInfoResp.getLendStatus()))
                            .collect(Collectors.toList());
                    unPayOffStageList.addAll(orderPlanResps);
                }

                Date minRepayDay = unPayOffStageList.stream().map(OrderPlanResp::getRepaymentDate).min(Comparator.comparing(Function.identity())).orElse(null);
                /**
                 * 还款日
                 * 如果客户有统一还款日传输统一还款日，如果无统一还款日每次传输客户最近还款日。格式：yyyy-MM-dd;
                 * 最开始需要还款，但未还款的那个还款时间；如用户未发生借款，无还款日，则可不传
                 */
                JSONPath.set(resp, "$.data.payDate", DateUtil.convert2Str(minRepayDay, DateUtil.STANDARD_DATE_FORMAT));

                //待还金额
                int unpaidAmt = 0;
                //到期和逾期分期
                unpaidAmt = unPayOffStageList.stream()
                        .filter(orderPlanResp -> orderPlanResp.getRepaymentDate().before(new Date()))
                        .mapToInt(OrderPlanResp::getLeftAmount).sum();

                //最近未到期金额
                if (unpaidAmt <= 0) {
                    unpaidAmt = unPayOffStageList.stream()
                            .filter(orderPlanResp -> DateUtil.isSameDay(orderPlanResp.getRepaymentDate(), minRepayDay))
                            .mapToInt(OrderPlanResp::getLeftAmount).sum();
                }
                JSONPath.set(resp, "$.data.unpaidAmt", BigDecimal.valueOf(NumberUtil.fen2YuanDouble(unpaidAmt)));
            }
        }

        //是否可取现 1可以取现0关闭取现
        JSONPath.set(resp, "$.data.cashAble", 1);
        if (!AccountStatusEnum.ACTIVE.name().equals(creditLimitResponse.getAccountStatus())
                || (Objects.nonNull(creditLimitResponse.getAccoExpireDate())) && creditLimitResponse.getAccoExpireDate().before(new Date())) {
            JSONPath.set(resp, "$.data.cashAble", 0);
        }

        List<BlockCodeQueryResp> blockCodeQueryResps = blockCodeFeignClient.listBlockCodes(creditLimitResponse.getUid(), null, null);

        if (CollectionUtils.isNotEmpty(blockCodeQueryResps)) {
            //是否可取现 1可以取现0关闭取现
            JSONPath.set(resp, "$.data.cashAble", 0);

            //冻结状态 002:临时冻结，001:永久冻结
            JSONPath.set(resp, "$.data.freezeStatus", MsxjFreezeStatus.TEMPORARY.getCode());
            List<BlockCodeQueryResp> collect = blockCodeQueryResps.stream().filter(blockCodeQueryResp -> Objects.isNull(blockCodeQueryResp.getExpireDate())).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(collect)) {
                JSONPath.set(resp, "$.data.freezeStatus", MsxjFreezeStatus.PERMANENT.getCode());
            }
        }

        // 账户状态 001 正常;002 逾期;005 客户关户;006 过期
        JSONPath.set(resp, "$.data.accountStatus", MsxjAccountStatus.NORMAL.getCode());
        if (!AccountStatusEnum.ACTIVE.name().equals(creditLimitResponse.getAccountStatus()) ||
                (Objects.isNull(creditLimitResponse.getAccoExpireDate()) && creditLimitResponse.getAccoExpireDate().before(new Date()))) {
            JSONPath.set(resp, "$.data.accountStatus", MsxjAccountStatus.EXPIRE.getCode());
        } else {
            if (currentExceedDay > 0) {
                JSONPath.set(resp, "$.data.accountStatus", MsxjAccountStatus.OVERDUE.getCode());
            }
        }

        // 用户注销
        if (Indicator.Y.name().equals(creditLimitResponse.getClosed())) {
            JSONPath.set(resp, "$.data.accountStatus", MsxjAccountStatus.CLOSE.getCode());
            JSONPath.set(resp, "$.data.cashAble", 0);
        }

        if (CollectionUtils.isNotEmpty(creditLimitResponse.getSupportPeriods())) {
            //支持期数 示例：3|6|9|12（按顺序返回）
            JSONPath.set(resp, "$.data.supportTerm", StringUtils.join(creditLimitResponse.getSupportPeriods().stream().sorted().collect(Collectors.toList()), "|"));
        }

        return resp;
    }

    @Override
    public String channel() {
        return SystemConstant.MSXJ_ROUTENAME;
    }
}
