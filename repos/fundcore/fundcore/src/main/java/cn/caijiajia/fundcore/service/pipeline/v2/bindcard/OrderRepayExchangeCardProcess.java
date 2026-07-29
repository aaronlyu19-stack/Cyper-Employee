package cn.caijiajia.fundcore.service.pipeline.v2.bindcard;

import cn.caijiajia.bankgateway.common.bo.TryBindCardReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.TryBindCardResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.service.fundcore.bindcard.CommonBindCardService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 绑卡提交
 *
 * @Author wangjingyuan
 * @Date 2019-10-26
 * @Version 1.0
 */
@Slf4j
@Component
public class OrderRepayExchangeCardProcess extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private CommonBindCardService commonBindCardService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ValidationLogService validationLogService;
    @Autowired
    private TransLogMapper transLogMapper;
    @Autowired
    private TransLogService transLogService;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> context, RepayTransBo repayTransBo) {
        StageOrder order = stageOrderService.getStageOrderWithBLOBsByOrderNo(repayTransBo.getOrderNo());
        JSONObject respInfo = JSONObject.parseObject(order.getRespInfo());
        //无需换卡
        String cardNo = repayTransBo.getRepayReq().getCardNo();
        ValidationLog validationLog = validationLogService.queryValidationLog(order.getUid(), cardNo);
        log.info("{}当前用户的默认卡是:{},还款卡是:{},还款卡{}绑卡,{}换卡", repayTransBo.getOrderNo(), respInfo.getString("repayCardNo"), cardNo
                , validationLog != null && "SUCCESS".equals(validationLog.getStatus()) ? "已" : "没有", cardNo.equalsIgnoreCase(respInfo.getString("repayCardNo")) ? "不需要" : "需要");

        TransLogExample transLogExample = new TransLogExample();
        TransLogExample.Criteria criteria = transLogExample.createCriteria().andStageOrderNoEqualTo(repayTransBo.getOrderNo()).andTransTypeEqualTo(TransType.REPAY.name())
                .andCardNoNotEqualTo(order.getLendCardNo()).andCreatedAtLessThan(DateTime.parse("2021-06-04").withTimeAtStartOfDay().toDate());
        if (transLogService.getCommonSwitch()) {
            criteria.andBankEqualTo(order.getFund());
        }
        transLogExample.setOrderByClause("id desc");
        List<TransLog> transLogList = transLogMapper.selectByExample(transLogExample);
        if (cardNo.equalsIgnoreCase(respInfo.getString("repayCardNo")) && CollectionUtils.isEmpty(transLogList)) {
            return next();
        }
        Map<String, Object> extParam = new HashMap<>();
        extParam.put("loanBizNo", respInfo.getString("loanBizNo"));
        extParam.put("orgBizNo", order.getTransSerial());
        //1:换卡
        extParam.put("operationType", "1");
        TryBindCardReq req = TryBindCardReq.builder().bank(repayTransBo.getBank()).uid(repayTransBo.getUid()).cardNo(cardNo).extParam(extParam).build();
        TryBindCardResult tryBindCardResult = commonBindCardService.getTryBindCardResult(req);
        if (tryBindCardResult != null) {
            if (StatusEnum.SUCCESS.equals(tryBindCardResult.getStatus()) || tryBindCardResult.getRetCode().equals("E600001")) {
                respInfo.put("repayCardNo", cardNo);
                StageOrder newOrder = new StageOrder();
                newOrder.setRespInfo(respInfo.toJSONString());
                stageOrderService.uploadStageOrderByStageOrderNo(newOrder, repayTransBo.getOrderNo());
                return next();
            }
            if (StatusEnum.FAIL.equals(tryBindCardResult.getStatus())) {
                repayTransBo.setRepayResult(RepayResult.builder().status(StatusEnum.FAIL).retMsg(tryBindCardResult.getRetMsg() != null ? tryBindCardResult.getRetMsg() : "还款换卡失败").build());
                context.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
                return next();
            }
        }
        return pause();
    }
}
