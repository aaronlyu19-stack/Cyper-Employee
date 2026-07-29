package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 南京银行系统切换新增bank 个性实现
 *
 * @author liuchenglong
 * @date 2024/02/19/18:31
 */
@Slf4j
@Service
public class NanjingbankOperatorDataBaseServiceImpl extends OperatorDataBaseAdapter {

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    public void doAfterLendFail(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        String creditApplyNo = lendTransBo.getLendProcess().getCreditApplyNo();
        CreditInfo creditInfo = creditInfoService.querySuccessCreditInfo(lendTransBo.getCreditInfoCondition());
        if (creditInfo == null || !Objects.equals(creditApplyNo, creditInfo.getRsv1())) {
            return;
        }
        // 放款失败，授信成功，先调用资方授信作废，再修改授信状态为失败
        fundGatewayAdaptor.sendMsg(lendTransBo.getBank(),
                TransCodeEnum.CREDIT_CANCEL_APPLY,
                JSON.toJSONString(lendTransBo),
                CommonResult.class);
//        creditInfoService.updateCreditInfoFail(lendTransBo.getUid(), lendTransBo.getBank(), "放款失败，授信作废", false);
    }


    @Override
    public String getBank() {
        return BankEnum.NANJINGBANK.name();
    }
}
