package cn.sunline.cls.base.service.createaccount;

import cn.sunline.cls.base.facility.query.AccountInquirer;
import cn.sunline.cls.base.service.api.tfd.proto.CreateAccountReq;
import cn.sunline.cls.base.service.api.tfd.proto.CreateAccountResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.Account;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author zfl
 * @date 2023/5/29 17:15
 */
public class TFDCreateAccountIdeFilter extends AbstractProcessFilter<ClsTxnContext<CreateAccountReq, CreateAccountResp>> {
    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private AccountInquirer accountInquirer;

    @Override
    public ExecuteStatus process(ClsTxnContext<CreateAccountReq, CreateAccountResp> context) {
        // 响应
        CreateAccountResp resp = context.getRespInfo();
        CreateAccountReq req = context.getReqInfo();
        String uid = req.getUid();
        String businessType = req.getBusinessType();
        String channel = req.getChannel();
        Account account = accountInquirer.findContrByUid(uid, businessType,channel );
        if (account != null) {
            String accountNo = account.getAccountNo();
            logger.warn("幂等处理, uid={},businessType={},channel={},accountNo={}",uid,businessType,channel,accountNo);

            resp.setUid(account.getUid());
            resp.setAccountNo(account.getAccountNo());
            resp.setRespCode(RespCode.S_000.name());
            resp.setRespDesc(RespCode.S_000.getDesc() + "[幂等交易]");
            context.setRespInfo(resp);
            return ExecuteStatus.STOP;
        }
        return ExecuteStatus.CONTINUE;
    }
}

