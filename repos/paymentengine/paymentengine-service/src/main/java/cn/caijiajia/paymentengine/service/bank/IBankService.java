package cn.caijiajia.paymentengine.service.bank;

import cn.caijiajia.paymentengine.common.request.BankInfoQueryReq;
import cn.caijiajia.paymentengine.domain.bo.bank.BankInfoBo;

import java.util.List;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2022/5/9 16:52
 **/
public interface IBankService {

    public List<BankInfoBo> queryBankInfo(BankInfoQueryReq bankInfoQueryReq);
}
