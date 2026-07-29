package cn.caijiajia.fundcore.service.fundcore.order.impl.cutline;

import cn.caijiajia.bankgateway.common.bo.GetOrderInfoBo;
import cn.caijiajia.bankgateway.common.req.GetLoanReceiptReq;
import cn.caijiajia.bankgateway.common.resp.QueryOrderStatusResp;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.domain.BfFlowInfoExample;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.creditfront.feign.CreditFrontFeignClient;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.cutline.pdfundcore.ApplyLendResp;
import cn.caijiajia.fundcore.bo.fundcorebo.req.GetStageOrderReqEx;
import cn.caijiajia.fundcore.bo.fundcorebo.req.QueryTradeReqEx;
import cn.caijiajia.fundcore.constant.cutline.CutLineConstant;
import cn.caijiajia.fundcore.constant.cutline.CutLineErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.order.IOrderQueryService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.CommonOrderQueryService;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 断直连假小贷资方查询放款结果
 *
 * @author chenyeting
 */
@Service
@Slf4j
@SupportBank(value = BankEnum.FOCUS_PETTY_LOAN)
public class FocusPettyLoanOrderQueryServiceImpl extends CommonOrderQueryService implements IOrderQueryService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private BfFlowInfoMapper bfFlowInfoMapper;

    @Autowired
    private CreditFrontFeignClient creditFrontFeignClient;

    @Override
    public BankStageOrderBo getStageOrder(GetStageOrderReqEx req) {
        return null;
    }

    @Override
    public Map<String, Object> queryTradeStatus(QueryTradeReqEx req) throws Exception {

        BfFlowInfoExample infoExample = new BfFlowInfoExample();
        infoExample.createCriteria().andBizSerialEqualTo(req.getBizSerial());
        List<BfFlowInfo> tasks = bfFlowInfoMapper.selectByExample(infoExample);
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBBizSerial(req.getBizSerial());
        Map<String, Object> result = Maps.newHashMap();

        // 默认状态为unknown
        String resultStatus = TransResultStatus.UNKNOWN.name();
        String auditResultStatus = TransResultStatus.UNKNOWN.name();
        if (CollectionUtils.isEmpty(tasks) && stageOrder == null) {
            result.put("message", CutLineErrorResponse.ERROR_MSG_BY_NOT_FOUND_ORDER);
            result.put("orderStatus", TransResultStatus.NOT_FOUND.name());
            result.put("auditStatus", TransResultStatus.NOT_FOUND.name());
            return result;
        }

        // 数据库中如果终态了
        if (StatusEnum.FAILED.name().equals(stageOrder.getFundStatus())) {
            // 拿到扩展字段中的放款查询结果
            if (StringUtils.isNotBlank(stageOrder.getRespInfo())) {
                JSONObject jsonObject = JSONObject.parseObject(stageOrder.getRespInfo());
                QuotaHandleResult quotaHandleResult = jsonObject.getObject("lendResult", QuotaHandleResult.class);

                if (Objects.isNull(quotaHandleResult)) {
                    bulidOrderResultMap(result, TransResultStatus.UNKNOWN.name(), TransResultStatus.UNKNOWN.name(), quotaHandleResult.getRetMsg());
                    return result;
                }

                ApplyLendResp applyLendResp = quotaHandleResult.getApplyLendResp();
                // 放款申请失败
                if (Objects.isNull(applyLendResp)) {
                    bulidOrderResultMap(result, TransResultStatus.NOT_FOUND.name(), TransResultStatus.FAILED.name(), quotaHandleResult.getRetMsg());
                    return result;
                }

                String orderStatus = applyLendResp.getOrderStatus();
                String auditStatus = applyLendResp.getAuditStatus();
                if (StringUtils.isBlank(orderStatus) || TransResultStatus.NOT_FOUND.name().equals(orderStatus)) {
                    orderStatus = TransResultStatus.FAILED.name();
                }

                if (StringUtils.isBlank(auditStatus)) {
                    auditStatus = TransResultStatus.NOT_FOUND.name();
                }
                // 三审策略结果
                result.put(CutLineConstant.AUDIT_PARAM, applyLendResp.getAuditParam());
                // 构建返回
                bulidOrderResultMap(result, auditStatus, orderStatus, quotaHandleResult.getRetMsg());
            }
        } else {
            // 构建审核中状态
            bulidOrderResultMap(result, auditResultStatus, resultStatus, CutLineErrorResponse.ERROR_MSG_BY_QUERY_LEND_RESP_UNKNOWN);
        }

        return result;
    }

    /**
     * 构建订单结果map
     *
     * @param result                           需要返回的map
     * @param auditStatus                      审核状态
     * @param orderStatus                      订单状态
     * @param errorMsgByQueryLendRespOutsEmpty 放款失败原因
     */
    private void bulidOrderResultMap(Map<String, Object> result, String auditStatus, String orderStatus, String errorMsgByQueryLendRespOutsEmpty) {
        // 审核状态
        result.put("auditStatus", auditStatus);
        // 订单状态
        result.put("orderStatus", orderStatus);
        // 订单状态
        result.put("message", errorMsgByQueryLendRespOutsEmpty);
    }

    @Override
    public BankStageOrderBo getStageOrder(GetLoanReceiptReq loanReceiptReq) {
        return null;
    }

    @Override
    public QueryOrderStatusResp getOrderInfos(GetOrderInfoBo getOrderInfoBo) {
        return null;
    }

    @Override
    public Map<String, Object> queryLendOrder(String orderNo) {
        return null;
    }
}
