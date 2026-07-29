package cn.caijiajia.fundcore.service.pipeline.register;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bankgateway.common.req.ContractReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.contract.ContractUrlResp;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;


/**
 * 放款前协议查询process
 */
@Service
@Slf4j
public class FundStandardOutPrelendContractQueryProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private CreditInfoService creditInfoService;

    @Resource
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {

        try {
            String uid = lendTransBo.getUid();
            LendForm lendForm = lendTransBo.getLendForm();
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());

            ContractReq contractReq = new ContractReq();
            Map<String, String> params = new HashMap<>(16);
            params.put("bankAccountNo", creditInfo.getBankAccountNo());
            params.put("loanTerm", String.valueOf(lendForm.getTotalStage()));
            params.put("loanPrincipal", String.valueOf(lendForm.getAmount()));
            params.put(GwParamKeyConstant.UID, uid);
            params.put(GwParamKeyConstant.CREDIT_NO, creditInfo.getCreditNo());
            contractReq.setParams(params);
            ContractUrlResp contractUrlResp = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.QUERY_CONTRACT_URL,
                    JSON.toJSONString(contractReq), ContractUrlResp.class);
            if (contractUrlResp == null || !StatusEnum.SUCCESS.equals(contractUrlResp.getStatus())) {
                log.warn("{}查询资方借钱预匹配协议失败", lendTransBo.getBank());
                return createPausedProcessResult("放款申请前协议查询失败");
            }
            return createSuccessProcessResult();

        } catch (Exception e) {
            log.warn("{}查询资方借钱预匹配协议异常", lendTransBo.getBank());
            e.printStackTrace();
        }
        return createPausedProcessResult("放款申请前协议查询异常");
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
