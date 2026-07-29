package cn.caijiajia.fundcore.service.pipeline.account;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.account.PerAccountReq;
import cn.caijiajia.fundcore.bo.account.PreAccountResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.obtaindata.ObtainDateExpressionBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.domain.Bank2Account;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.Bank2AcctService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.ObtaionNullDataException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_BANK_2_STATUS;

@Slf4j
public class PreAccountProcess  extends AutoNameProcess<LendTransBo>{

    @Autowired
    private Bank2AcctService bank2AcctService;
    @Autowired
    private Configs configs;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        log.info("预先开户的，请求参数：{}", lendTransBo);
        JSONObject data;
        try {
            data = obtainDataFlowService.obtainDate(lendTransBo.getBank(), ObtainTypeEnum.PREACCT, lendTransBo);
            List <ObtainDateExpressionBo> obtainDateExpressionBos = configs.getObtainDataBySelfConfig().get(lendTransBo.getBank() + "/" + ObtainTypeEnum.PREACCT);
            for (ObtainDateExpressionBo obtainDateExpressionBo : obtainDateExpressionBos) {
                if("validationLog".equals(obtainDateExpressionBo.getOutputKey()) &&!data.containsKey("validationLog")||data.get("validationLog")==null){
                    processContext.addFact(FACT_BANK_2_STATUS,StatusEnum.FAIL.toString());
                    fail(lendTransBo,"该用户未绑卡");
                    return next();
                }
            }
        } catch (ObtaionNullDataException e) {
            processContext.addFact(FACT_BANK_2_STATUS,StatusEnum.FAIL.toString());
            log.warn("预先开户组装数据异常 uid={}",lendTransBo.getLendForm().getUid(),e);
            fail(lendTransBo,e.getExpress()+"存在空对象");
            return next();
        }catch (Exception e){
            log.warn("预先开户组装数据异常 uid={}",lendTransBo.getLendForm().getUid(),e);
            return pause();
        }
        PreAccountResult preAccountResult = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.PRE_ACCOUNT, JSONObject.toJSONString(PerAccountReq.builder().uid(lendTransBo.getLendForm().getUid()).data(data).build()), PreAccountResult.class);
        if(preAccountResult==null){
            log.warn("预先开户通讯异常 biz_serial={} msg={}",lendTransBo.getLendForm().getBizSerial());
            return pause();
        }
        Bank2Account bank2Account = bank2AcctService.insertBank2AccountOrUpdate(lendTransBo.getLendForm(), preAccountResult);
        if(bank2Account.getStatus().equals(StatusEnum.FAIL.toString())){
            fail(lendTransBo,bank2Account.getMessage());
        }
        processContext.addFact(FACT_BANK_2_STATUS,bank2Account.getStatus());
        return next();
    }

    public void fail(LendTransBo lendTransBo,String message){
        LendProcessParam lendProcess = lendTransBo.getLendProcess();
        if(lendProcess==null){
            lendProcess=new LendProcessParam();
        }
        lendProcess.setLendResult(QuotaHandleResult.builder().status(StatusEnum.FAIL).retMsg(message).build());
        lendTransBo.setLendProcess(lendProcess);
    }
}
