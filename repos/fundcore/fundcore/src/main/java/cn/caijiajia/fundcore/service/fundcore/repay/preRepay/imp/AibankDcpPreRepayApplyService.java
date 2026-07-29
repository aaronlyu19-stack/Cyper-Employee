package cn.caijiajia.fundcore.service.fundcore.repay.preRepay.imp;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.PreRepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.repay.preRepay.IPreRepayApplyCustomService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author machi
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.AIBANK, supportBanks = {BankEnum.AIBANKDCP})
public class AibankDcpPreRepayApplyService implements IPreRepayApplyCustomService {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    public PreRepayResult preRepayApply(RepayTransBo repayTransBo) {

        try {
            fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.PRE_REPAY_APPLY,
                    JSON.toJSONString(repayTransBo), PreRepayResult.class);
        }catch (Exception ignored){
            //异常不用处理
        }

        return PreRepayResult.builder()
                .status(StatusEnum.SUCCESS)
                .build();
    }
}
