package cn.caijiajia.payment.service.paychannel.baofoopayzl;

import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

import cn.caijiajia.payment.common.constant.inner.ValidationChannel;
import cn.caijiajia.payment.service.paychannel.baofoo.service.contractpay.BaofooContractValidationService;

/**
 * BaofooZLContractValidationService
 * 宝付直联协议绑卡校验类
 *
 * @author Chongming Zhou
 */
@Slf4j
@Component
public class BaofooZLContractValidationService extends BaofooContractValidationService {

    @Override
    public ValidationChannel getChannel() {
        return ValidationChannel.BAOFOOPAYZL;
    }

    @Override
    public ValidationChannel getRealChannel() {
        return ValidationChannel.BAOFOOZLCONTRACTPAY;
    }

}
