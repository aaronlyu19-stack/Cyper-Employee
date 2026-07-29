package cn.caijiajia.fundcore.service.pipeline.customerinfo;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.CustomerInfoBo;
import cn.caijiajia.fundcore.bo.common.CustomerInfoResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.customerinfo.CustomerInfoMaintainService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
public class CustomerInfoMaintainProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    private CustomerInfoMaintainService customerInfoMaintainService;
    @Autowired
    private ObtainDataFlowService obtainDataFlowService;
    @Autowired
    private BfFlowService bfFlowService;
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        // 用户ID
        String uid = lendForm.getUid();
        // 订单号
        String orderNo = lendForm.getStageOrderNo();
        // 支持的银行卡
        String bankSupport = lendForm.getBank();
        try {
            Map<String, Object> params = Maps.newHashMap();
            params.put("uid", lendForm.getUid());
            // 如果不用可以不用配置，默认返回一个new JSONObject()
            JSONObject dataJson = obtainDataFlowService.obtainData(lendForm.getBank(), ObtainTypeEnum.CUSTOMER_INFO_MAINTAIN, params);
            if(dataJson==null){
                return createPausedProcessResult("未获取到客户相关信息");
            }
            String applyNo = null;
            if(lendTransBo.getLendProcess()!=null && lendTransBo.getLendProcess().getCreditApplyNo() !=null){
                applyNo = lendTransBo.getLendProcess().getCreditApplyNo();
            }
            CustomerInfoBo customerInfoBo = CustomerInfoBo.builder()
                    .uid(uid)
                    .bank(bankSupport)
                    .lendForm(lendForm)
                    .dataJson(dataJson)
                    .applyNo(applyNo)
                    .build();

            CustomerInfoResult result = customerInfoMaintainService.customerMaintain(customerInfoBo);
            if (result == null) {
                return createPausedProcessResult("未获取到客户返回空");
            }
            // 超出时间仍为不存在则确认失败
            if (result.getStatus() == StatusEnum.NOT_EXIST) {
                result.setRetCode(result.getRetCode());
                // 优先使用reason作为错误描述
                result.setRetMsg(Strings.isNullOrEmpty(result.getReason()) ? result.getRetMsg() : result.getReason());
                boolean isOverTimeLimit = bfFlowService.checkCurrentProcessExecuteTime(lendForm.getBizSerial(), getName(), processContext.getFacts(), null);
                if (isOverTimeLimit) {
                    result.setStatus(StatusEnum.FAIL);
                }
            }
            // 设置输入项，成功进入成功路径，失败进入失败路径
            processContext.addFact(DecisionInputConstant.FACT_CUSTOMERINFO_MAINTAIN_STATUS,result.getStatus());
            if (result.getStatus() == StatusEnum.FAIL) {
                QuotaHandleResult quotaHandleResult = QuotaHandleResult.builder()
                        .status(StatusEnum.FAIL).orderNo(orderNo)
                        .retCode(result.getRetCode())
                        .retMsg(result.getRetMsg())
                        .build();
                lendTransBo.getLendProcess().setLendResult(quotaHandleResult);
                // 将返回的客户信息存到上下文中
                lendTransBo.getLendProcess().setCustomerInfoResult(result);
                return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
            }else if(result.getStatus() == StatusEnum.SUCCESS){
                // 将返回的客户信息存到上下文中
                lendTransBo.getLendProcess().setCustomerInfoResult(result);
                lendTransBo.getLendProcess().setIdCard(dataJson.getString("idNo"));
                lendTransBo.getLendProcess().setCustName(dataJson.getString("name"));
                return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
            }else{
                return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
            }
        } catch (CjjClientException ex) {
            log.warn(String.format("用户%s的放款订单%s客户维护异常", uid, orderNo), ex);
            processContext.addFact(DecisionInputConstant.FACT_CUSTOMERINFO_MAINTAIN_STATUS, StatusEnum.PROCESS);
        } catch (Exception e){
            log.warn(String.format("用户%s的放款订单%s客户维护异常", uid, orderNo), e);
            processContext.addFact(DecisionInputConstant.FACT_CUSTOMERINFO_MAINTAIN_STATUS, StatusEnum.PROCESS);
        }
        processContext.addFact(DecisionInputConstant.FACT_CUSTOMERINFO_MAINTAIN_STATUS, StatusEnum.PROCESS);
        return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
    }


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
