package cn.caijiajia.fundcore.service.standard.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CreditRealAccountResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 放款前账户信息查询
 */
@Slf4j
@Service
public class FundStandardLendQueryAccountProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private CreditInfoService creditInfoService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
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
                updateCreditInfo.setRsv2(creditRealAccountResult.getLimitExpireDate());//到期日
                creditInfoService.updateCreditInfoById(updateCreditInfo);
            }
        }

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
