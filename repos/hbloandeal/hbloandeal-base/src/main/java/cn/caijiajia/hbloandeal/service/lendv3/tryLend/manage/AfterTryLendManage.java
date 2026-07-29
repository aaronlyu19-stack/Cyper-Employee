package cn.caijiajia.hbloandeal.service.lendv3.tryLend.manage;


import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.EnterLendPageBo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.constants.AccountType;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2NextStep;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import cn.caijiajia.hbloandeal.producer.LendPageProducer;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * 借款第一步后的管理
 *
 * @author: gyk
 **/
@Slf4j
@Service
public class AfterTryLendManage {

    @Autowired
    private LendPageProducer lendPageProducer;

    @Autowired
    private Configs configs;

    /**
     * 开始执行
     * @param req
     */
    public TryLendV2Resp processExecution(TryLendV2Req req, TryLendV2Resp resp){
        //借款2.0 ，借款3.0 支持的场景下，成功进入借款页面后
        try{
            if (null != resp  && null != resp.getLendInfo()
                    && (TryLendV2NextStep.NEXT_STEP_LEND_LOGIC.equals(resp.getNextStep()) || TryLendV2NextStep.NEXT_STEP_LEND_LOGIC_MPAAS.equals(resp.getNextStep()))){
                if(0 == configs.getLendVipGray()){
                    return resp;
                }
                //仅重资产
                if (AccountType.ACCOUNT_TYPE_HEAVY.equals(req.getAccountType())){
                    //发通用消息 （目前的场景是 VIP系统接受消息）
                    EnterLendPageBo enterLendPageBo = new EnterLendPageBo();
                    enterLendPageBo.setUid(req.getUid());
                    enterLendPageBo.setLoanLifeToken(req.getLoanLifeToken());
                    enterLendPageBo.setLoanChannel(resp.getLendInfo().getBank());
                    enterLendPageBo.setLoanVersion("v2");
                    enterLendPageBo.setScene("LOAN");
                    enterLendPageBo.setCommonParams(ParameterThreadLocal.getAllParamsMap());
                    lendPageProducer.sendEnterLendPage(enterLendPageBo);
                }

            }
        }catch (Exception e){
            log.info("借款第一步-结果处理-发送消息失败:{}", JSON.toJSONString(resp));
        }
        return resp;
    }
}
