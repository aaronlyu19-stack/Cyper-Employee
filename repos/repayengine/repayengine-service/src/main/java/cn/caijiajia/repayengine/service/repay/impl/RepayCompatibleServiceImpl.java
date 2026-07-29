package cn.caijiajia.repayengine.service.repay.impl;

import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.resp.RepayApplyResp;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp.RepayApplySubmitRespBuilder;
import cn.caijiajia.repayengine.service.repay.IRepayCompatibleService;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayApplySubmitInput;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayApplySubmitOutput;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 对象转换服务类，为了处理不同接口之间对象的兼容而新建的服务类
 */
@Service("repayCompatibleService")
public class RepayCompatibleServiceImpl implements IRepayCompatibleService {

    @Autowired
    private ModelMapper modelMapper;


    /**
     * 兼容需要的对象转换，为了解决业务处理流程中的对象不发生变化
     * RepayApplySubmitReq->RepayApplySubmitInput
     *
     * @param req
     * @return
     */
    @Override
    public RepayApplySubmitInput buildRepayApplyInputFromReq(RepayApplySubmitReq req) {
        if (!CollectionUtils.isEmpty(req.getStagePlanItemList())) {
            req.getStagePlanItemList().forEach(stagePlanItem -> {
                stagePlanItem.setStageOrderNo(ObjectUtils.defaultIfNull(stagePlanItem.getStageOrderNo(), stagePlanItem.getOrderNo()));
            });
        }
        return modelMapper.map(req, RepayApplySubmitInput.class);
    }


    /**
     * 兼容需要的对象转换，为了解决业务处理流程中的对象不发生变化
     * RepayApplySubmitInput->RepayApplyReq
     *
     * @param req
     * @return
     */
    @Override
    public RepayApplyReq buildRepayApplyReqFromReq(RepayApplySubmitReq req) {
        RepayApplyReq repayApplyReq = modelMapper.map(req, RepayApplyReq.class);

        repayApplyReq.setRepayCategory(RepayType.isByAmount(req.getRepayType()) ? RepayCategory.BILL : RepayCategory.STAGE);
        List<RepayApplyReq.PayTool> payToolList = req.getPayItemList().stream().map(this::buildPayTool).collect(Collectors.toList());
        repayApplyReq.setPayToolList(payToolList);
        if (CollectionUtils.isNotEmpty(req.getStagePlanItemList())) {
            List<RepayApplyReq.StageRepayApply> stageRepayApplyList = req.getStagePlanItemList().stream().map(this::buildStageRepayApply).collect(Collectors.toList());
            repayApplyReq.setStageRepayApplyList(stageRepayApplyList);
        }
        return repayApplyReq;
    }

    private RepayApplyReq.PayTool buildPayTool(RepayApplySubmitReq.PayItem payItem) {
        return RepayApplyReq.PayTool.builder()
                .payType(payItem.getPayType())
                .payInstrumentNo(payItem.getPayInstrumentNo())
                .payAmount(payItem.getPayAmount())
                .extInfoMap(payItem.getExtInfoMap())
                .weChatParams(payItem.getWeChatParams() == null?null:RepayApplyReq.PayTool.WeChatPayParams.builder()
                        .bizCode(payItem.getWeChatParams().getBizCode())
                        .body(payItem.getWeChatParams().getBody())
                        .clientIp(payItem.getWeChatParams().getClientIp())
                        .openid(payItem.getWeChatParams().getOpenid())
                        .packed(payItem.getWeChatParams().isPacked())
                        .subject(payItem.getWeChatParams().getSubject())
                        .tradeType(payItem.getWeChatParams().getTradeType())
                        .build())
                .build();
    }

    private RepayApplyReq.StageRepayApply buildStageRepayApply(RepayApplySubmitReq.StagePlanItem stagePlanItem) {
        return RepayApplyReq.StageRepayApply.builder()
                .stageNo(stagePlanItem.getStageNo())
                .stageOrderNo(stagePlanItem.getStageOrderNo())
                .stagePlanNo(stagePlanItem.getStagePlanNo())
                .amount(stagePlanItem.getAmount())
                .build();
    }


    /**
     * 兼容需要的对象转换，为了解决业务处理流程中的对象不发生变化
     * RepayApplyResp->RepayApplySubmitResp
     *
     * @param resp
     * @return
     */
    @Override
    public RepayApplySubmitResp buildResponseFromRepayApplyResp(RepayApplyResp resp) {
        RepayApplySubmitResp repayApplySubmitResp = RepayApplySubmitResp.builder().build();
        BeanUtils.copyProperties(resp, repayApplySubmitResp);
        repayApplySubmitResp.setExtend(buildExtend(resp));
        return repayApplySubmitResp;
    }
    private Map<String, Object> buildExtend(RepayApplyResp repayApplyResp) {
        if (MapUtils.isNotEmpty(repayApplyResp.getWeChatParams())) {
            Map<String, Object> extendMap = Maps.newHashMap();
            extendMap.put("weChatParams", repayApplyResp.getWeChatParams());
            return extendMap;
        }
        if (MapUtils.isNotEmpty(repayApplyResp.getThirdPayParams())) {
            Map<String, Object> extendMap = Maps.newHashMap();
            extendMap.put(CommonConst.THIRD_PAY_PARAMS, repayApplyResp.getThirdPayParams());
            return extendMap;
        }
        return null;
    }

    /**
     * 兼容需要的对象转换，为了解决业务处理流程中的对象不发生变化
     * RepayApplySubmitOutput->RepayApplySubmitResp
     *
     * @param output
     * @return
     */
    @Override
    public RepayApplySubmitResp buildRepayApplySubmitRespFromOut(RepayApplySubmitOutput output) {
        return RepayApplySubmitResp.builder()
                .bizSeries(output.getBizSerial())
                .status(output.getStatus())
                .repayApplyNo(output.getRepayApplyNo())
                .desc(output.getDesc())
                .developMsg(output.getDevelopMsg())
                .extend(output.getExtend())
                .code(output.getCode())
                .verifyRequired(output.getVerifyRequired())
                .verifyMobile(output.getVerifyMobile())
                .build();
    }
}
