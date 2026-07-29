package cn.caijiajia.fundcore.service.pipeline.credit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CreditCommonReq;
import cn.caijiajia.fundcore.bo.common.CreditRealAccountResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.infrustracture.mq.consumer.credit.CreditLimitChangesService;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.credit.AccountLimitQueryService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 调额调价申请
 */
@Slf4j
@Component
public class CreditLimitChangesQueryProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    private CreditLimitChangesService creditLimitChangesService;
    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private CommonConfigs commonConfigs;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private Configs configs;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        log.info("调额调价结果查询Process处理中：{}", JSONObject.toJSONString(lendTransBo));
        //减轻资方系统压力，给他们一点反应时间，先等待两分钟
        if (!bfFlowService.checkCurrentProcessExecuteTime(processContext.getBizSerial(), getName(), processContext.getFacts(), commonConfigs.getAdjustLimitTimeWait())) {
            return createPausedProcessResult("等待一会再查询授信结果");
        }
        CreditCommonReq creditCommonReq = CreditCommonReq.builder()
                .uid(lendTransBo.getLendForm().getUid())
                .bank(lendTransBo.getBank()).applyNo(lendTransBo.getLendProcess().getApplyNo())
                .creditCommonResult(lendTransBo.getCreditCommonResult())
                .dataJson(lendTransBo.getDataJson())
                .assetId(lendTransBo.getAssetId())
                .shareGroup(lendTransBo.getShareGroup())
                .build();
        try {
            StatusEnum statusEnum = creditLimitChangesService.queryCreditLimitAdjust(creditCommonReq);
            //调额查询无论是否成功，均调用账户信息查询接口更新额度资方配置处理
            if(configs.getBankAssetidList().containsKey(CommonConstant.LIMIT_ADJUST_NEED_QUERY_ACCOUNT)
                    && configs.getBankAssetidList().get(CommonConstant.LIMIT_ADJUST_NEED_QUERY_ACCOUNT).contains(lendTransBo.getBank()) ){
                updateCreditLimitByAccountQuery(lendTransBo);
            }
            if (!statusEnum.equals(StatusEnum.PROCESS)) {
                return createSuccessProcessResult();
            }
        } catch (Exception e) {
            log.info("调额调价结果查询异常,等待重新推送申请e,{}", e.getMessage());
        }
        return createPausedProcessResult("调额调价结果重新发起查询");
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }


    private void updateCreditLimitByAccountQuery(LendTransBo lendTransBo){
        CreditRealAccountResult creditRealAccountResult = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.QUERY_REAL_ACCOUNT,
                JSONObject.toJSONString(lendTransBo), CreditRealAccountResult.class);
        log.info("账户信息查询接口返回：{}", JSONObject.toJSONString(creditRealAccountResult));
        if (Objects.nonNull(creditRealAccountResult) && StatusEnum.SUCCESS == creditRealAccountResult.getStatus()){
            CreditInfoWithBLOBs creditInfoWithBLOBs = creditInfoService.queryCreditInfoWithBLOBs(lendTransBo.getCreditInfoCondition());
            if(Objects.nonNull(creditInfoWithBLOBs)){
                CreditInfoWithBLOBs updateCreditInfo = new CreditInfoWithBLOBs();
                updateCreditInfo.setId(creditInfoWithBLOBs.getId());
                updateCreditInfo.setCreditStatus(creditRealAccountResult.getRealAccountStatus());//授信状态
                updateCreditInfo.setCreditLimit(creditRealAccountResult.getCreditLimit().intValue());//授信额度
                updateCreditInfo.setCreditAvailableLimit(creditRealAccountResult.getAvailableLimit().intValue());//可用額度
                updateCreditInfo.setCreditAt(DateUtils.stringToDate(creditRealAccountResult.getLimitEffectiveDate()));//额度生效日期
                updateCreditInfo.setRsv2(creditRealAccountResult.getLimitExpireDate());//到期日
                creditInfoService.updateCreditInfoById(updateCreditInfo);
            }
        }
    }
}
