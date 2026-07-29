package cn.caijiajia.repayfront.service.impl;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayfront.common.constant.BizFlowBizKeyConstant;
import cn.caijiajia.repayfront.common.constant.BizFlowFactKeys;
import cn.caijiajia.repayfront.common.constant.Constants;
import cn.caijiajia.repayfront.common.req.RepayToolCheckV2Req;
import cn.caijiajia.repayfront.common.resp.repaytool.RepayToolCheckV2Resp;
import cn.caijiajia.repayfront.common.vo.RepayToolV2Vo;
import cn.caijiajia.repayfront.configuration.ConfigsFunction;
import cn.caijiajia.repayfront.constants.ErrorRspCode;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.domain.bo.RepayToolContext;
import cn.caijiajia.repayfront.domain.dto.RepayToolCheckStageOrderInfo;
import cn.caijiajia.repayfront.service.IRepayBizFlowService;
import cn.caijiajia.repayfront.util.RepayExceptionUtils;
import cn.caijiajia.tradecommon.tradeutil.ConvertUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class RepayBizFlowServiceImpl implements IRepayBizFlowService {

    @Autowired
    private ConfigsFunction configFunctions;
    @Autowired
    private BizSystemTriggerService bizSystemTriggerService;
    @Autowired
    private ModelMapper modelMapper;

    @Override
    public RepayOrderBo repayGrayBizFlowHandler(RepayOrderBo repayOrderBo, String... bizKey) {

        Map<String, Object> facts = Maps.newHashMap();
        String orderLabelName = "";
        // 优先级：结清、多期、单期按照优先级三选一
        if (repayOrderBo.isClearRepay()) {
            orderLabelName = BizFlowFactKeys.CLEAR_REPAY;
        } else if (repayOrderBo.isMultiRepay()) {
            orderLabelName = BizFlowFactKeys.MULTI_REPAY;
        } else if (repayOrderBo.isSingleRepay()) {
            orderLabelName = BizFlowFactKeys.SINGLE_REPAY;
        }
        facts.put(BizFlowFactKeys.ORDER_LABEL_NAME, orderLabelName);

        // 开始流程

        //新流程
        String bizKeyItem = bizKey == null || bizKey.length == 0 ? configFunctions.getBizFlowBizkey(BizFlowBizKeyConstant.REPAY_FRONT_GRAY) : configFunctions.getBizFlowBizkey(BizFlowBizKeyConstant.REPAYFRONT_CHECK_V2);
        SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                .bizKey(bizKeyItem)
                .bizSerial(UUID.randomUUID().toString())
                .facts(facts)
                .build();
        BizflowResp bizflowResp = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> {
            return repayOrderBo;
        }).getBizflowResp();


        return ((RepayOrderBo) bizflowResp.getRequestParam());
    }

    @Override
    public RepayToolCheckV2Resp repayToolCheckV2(RepayToolCheckV2Req repayToolCheckv2Req) {
        //参数必要性检查
        if (RepayCategory.BILL.equals(repayToolCheckv2Req.getRepayCategory()) && CollectionUtils.isEmpty(repayToolCheckv2Req.getBillNoList())) {
            throw RepayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCode.REQ_CHECK_TYPE_RANGE_ILLEGAL, ErrorRspCode.REQ_CHECK_TYPE_RANGE_ILLEGAL.getMsg());
        }
        if (!RepayCategory.BILL.equals(repayToolCheckv2Req.getRepayCategory()) && CollectionUtils.isEmpty(repayToolCheckv2Req.getStageOrderInfoList())) {
            throw RepayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCode.REQ_CHECK_TYPE_RANGE_ILLEGAL, ErrorRspCode.REQ_CHECK_TYPE_RANGE_ILLEGAL.getMsg());
        }

        RepayToolContext repayToolContext = modelMapper.map(repayToolCheckv2Req, RepayToolContext.class);
        repayToolContext.setStageOrderInfoList(ConvertUtils.convertByMapper(repayToolCheckv2Req.getStageOrderInfoList(), RepayToolCheckStageOrderInfo.class, modelMapper));
        repayToolContext.setBillNoList(ConvertUtils.convertByMapper(repayToolCheckv2Req.getBillNoList(), String.class, modelMapper));

        try {
            SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                    .bizKey(configFunctions.getBizFlowBizkey(BizFlowBizKeyConstant.REPAY_TOOL_CHECK))
                    .bizSerial(UUID.randomUUID().toString())
                    .facts(Maps.newHashMap())
                    .build();
            BizflowResp bizflowResp = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> {
                return repayToolContext;
            }).getBizflowResp();
            if (!BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())) {
                log.warn("还款工具检查流程执行失败:" + bizflowResp.getMessage());
                return RepayToolCheckV2Resp.builder().recommendSetFold(Boolean.FALSE)
                        .otherSetFold(Boolean.TRUE).repayToolVoList(clcDefaultPayType()).build();
            }
            List<RepayToolV2Vo> repayToolV2List = ConvertUtils.convertByMapper(repayToolContext.getStrategyRespBoList(), RepayToolV2Vo.class, modelMapper);
            return RepayToolCheckV2Resp.builder()
                    .recommendSetFold(repayToolContext.getRecommendSetFold())
                    .otherSetFold(repayToolContext.getOtherSetFold())
                    .repayToolVoList(repayToolV2List)
                    .build();
        } catch (Exception e){
            log.warn("还款工具检查流程执行异常:" + e.getMessage());
            return RepayToolCheckV2Resp.builder().recommendSetFold(Boolean.FALSE)
                    .otherSetFold(Boolean.TRUE).repayToolVoList(clcDefaultPayType()).build();
        }

    }

    private List<RepayToolV2Vo> clcDefaultPayType() {
        return Lists.newArrayList(RepayToolV2Vo.builder()
                .payType(PayType.DEBIT_CARD.name())
                .payTypeName(PayType.DEBIT_CARD.getCaption())
                .groupFlag(Constants.RECOMMEND_SET)
                .defaultChosen(true)
                .cardNum(1)
                .grayShow(false)
                .supportShow(true)
                .payTypeSeqNo(1)
                .cover(false)
                .build());
    }
}
