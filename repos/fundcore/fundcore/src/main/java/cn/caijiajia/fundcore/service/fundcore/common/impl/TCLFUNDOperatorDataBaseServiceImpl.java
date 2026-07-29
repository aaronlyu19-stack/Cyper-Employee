package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;


/**
 * tclfundoperator数据库服务实施
 *
 * @author huchen
 * @date 2025/03/05
 */
@Slf4j
@Service
public class TCLFUNDOperatorDataBaseServiceImpl extends OperatorDataBaseAdapter {

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private RedisSerivce redisService;

    private static final String COUNT_KEY = "tclfund_count_%s";

    @Override
    public void doAfterLendFail(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        String creditApplyNo = lendTransBo.getLendProcess().getCreditApplyNo();
        CreditInfo creditInfo = creditInfoService.querySuccessCreditInfo(lendTransBo.getCreditInfoCondition());
        if (creditInfo == null || !Objects.equals(creditApplyNo, creditInfo.getRsv1())) {
            return;
        }
        redisService.incr(String.format(COUNT_KEY, creditApplyNo));
        // 放款失败，授信成功，先调用资方授信作废，再修改授信状态为失败
        CommonResult commonResult = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(),
                TransCodeEnum.CREDIT_CANCEL_APPLY,
                JSON.toJSONString(lendTransBo),
                CommonResult.class);
        String count = redisService.get(String.format(COUNT_KEY, creditApplyNo));
        int countInt = Optional.ofNullable(count).map(Integer::parseInt).orElse(0);
        if ((commonResult == null || !StatusEnum.SUCCESS.equals(commonResult.getStatus()))
                && countInt <= 1) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "TCL小贷-授信回撤失败，待重试！");
        }
        if (commonResult != null && StatusEnum.SUCCESS.equals(commonResult.getStatus())) {
            creditInfoService.updateCreditInfoFailForce(lendTransBo.getUid());
        }
        redisService.delete(new String[]{String.format(COUNT_KEY, creditApplyNo)});
    }

    @Override
    public String getBank() {
        return BankEnum.TCLFUND.name();
    }
}
