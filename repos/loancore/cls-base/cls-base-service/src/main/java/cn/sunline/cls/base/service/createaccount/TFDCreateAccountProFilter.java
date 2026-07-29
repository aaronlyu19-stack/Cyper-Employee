package cn.sunline.cls.base.service.createaccount;

import cn.sunline.cls.base.service.api.tfd.proto.CreateAccountReq;
import cn.sunline.cls.base.service.api.tfd.proto.CreateAccountResp;
import cn.sunline.cls.base.service.comm.AccountService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.Account;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author zfl
 * @date 2023/5/29 20:46
 */
public class TFDCreateAccountProFilter extends AbstractProcessFilter<ClsTxnContext<CreateAccountReq, CreateAccountResp>> {

    @Autowired
    AccountService accountService;



    public ExecuteStatus process(ClsTxnContext<CreateAccountReq, CreateAccountResp> context) {
        CreateAccountResp resp = new CreateAccountResp();
        CreateAccountReq reqInfo = context.getReqInfo();
        Account account = accountService.createAccount(reqInfo);
        resp.setAccountNo(account.getAccountNo());
        resp.setUid(account.getUid());
        resp.setRespCode(RespCode.E_200.name());
        resp.setRespDesc("开户成功");
        resp.setChannel(account.getChannel());
        resp.setBusinessType(account.getBusinessType());
        return ExecuteStatus.CONTINUE;
    }


}
