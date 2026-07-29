package cn.caijiajia.fundcore.service.pipeline.promote;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.PromoteTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.PromoteLimitLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.PromoteLimitLogService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.TOKEN;

/**
 * Created by huangshimin on 2020-05-14.
 */
@Slf4j
@Component
public class PromoteQueryProcess extends AutoNameProcess<LendTransBo> {

    private static final List<StatusEnum> resultStatus = Lists.newArrayList(StatusEnum.FAIL,StatusEnum.SUCCESS);

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private Configs configs;
    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private PromoteLimitLogService promoteLimitLogService;
    @Autowired
    private CommonService commonService;
    @Autowired
    private CreditInfoService creditInfoService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {

        String bank = lendTransBo.getBank();
        LendForm lendForm = lendTransBo.getLendForm();
        String applyNo = lendTransBo.getLendProcess().getApplyNo();
        PromoteTransBo promoteTransBo = lendTransBo.getPromoteTransBo();
        String uid = promoteTransBo.getUid();

        // 判断是否存在提额记录
        PromoteLimitLog promoteLimitLog = promoteLimitLogService.queryPromoteLimitLog(applyNo);
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
        if (promoteLimitLog == null || creditInfo == null) {
            // 没有就直接失败
            CreditApplyResult creditApplyResult = CreditApplyResult.builder()
                    .uid(lendForm.getUid())
                    .bank(bank)
                    .status(StatusEnum.FAIL)
                    .retMsg("无提额或授信记录")
                    .build();
            // 将授信结果存储到上下文中
            lendTransBo.getLendProcess().setCreditResult(creditApplyResult);
            log.warn("用户{}在资方{}下不存在提额或授信信息", uid, bank);
            context.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, StatusEnum.FAIL);
            return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
        }

        JSONObject dataJson = buildReqParam(lendTransBo);

        // 有token的资方
        if (configs.getGetBankTokenInfo().containsKey(bank)) {
            String accessToken = commonService.getAccessToken(bank);
            if (StringUtils.isNotBlank(accessToken)) {
                dataJson.put(TOKEN, accessToken);
            } else {
                return createPausedProcessResult("Token not obtained");
            }
        }

        // 通过网关调用资方的提额查询接口
        CreditApplyResult result = sendFundgwMsg(bank, dataJson);

        if (StatusEnum.NOT_EXIST == result.getStatus()) {
            boolean isOverTimeLimit = bfFlowService.checkCurrentProcessExecuteTime(lendForm.getBizSerial(), getName(), context.getFacts(), null);
            // 如果不存在，直接失败。
            if (isOverTimeLimit) {
                result.setStatus(StatusEnum.FAIL);
            }
        }

        if (resultStatus.contains(result.getStatus())) {

            if (result.getCreditDate() == null) {
                result.setCreditDate(lendTransBo.getLendProcess().getLendApplyTime());
            }

            if (StringUtils.isBlank(result.getApplyNo())) {
                result.setApplyNo(lendTransBo.getLendProcess().getApplyNo());
            }
            result.setUid(uid);
            result.setBank(bank);

            lendTransBo.getLendProcess().setCreditResult(result);

            context.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, result.getStatus());
            return createSuccessProcessResult();
        }

        // 没有明确返回状态，或者返回null，都是重新查询
        return createPausedProcessResult("提额结果未明,待重试");
    }

    /**
     * 发送请求到fundgw
     *
     * @param bank
     * @param dataJson
     * @return
     */
    private CreditApplyResult sendFundgwMsg(String bank, JSONObject dataJson) {
        return fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.PROMOTE_QUERY, JSONObject.toJSONString(dataJson), CreditApplyResult.class);
    }

    /**
     * 构建请求参数
     *
     * @param lendTransBo
     * @return
     */
    private JSONObject buildReqParam(LendTransBo lendTransBo) {
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.APPLY_NO, lendTransBo.getLendProcess().getApplyNo());
        dataJson.put(GwParamKeyConstant.APPLY_DATE, DateUtils.dateToString(lendTransBo.getLendProcess().getLendApplyTime(), DateStyle.YYYY_MM_DD.getValue()));

        return dataJson;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}