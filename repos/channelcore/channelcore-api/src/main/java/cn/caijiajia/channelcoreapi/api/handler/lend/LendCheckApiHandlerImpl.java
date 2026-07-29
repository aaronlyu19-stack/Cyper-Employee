package cn.caijiajia.channelcoreapi.api.handler.lend;

import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.LendCheckReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.LendCheckResp;
import cn.caijiajia.channelcoreapi.constants.LockKey;
import cn.caijiajia.channelcoreapi.convertor.LendMapping;
import cn.caijiajia.channelcoreapi.domain.lend.LendCheckBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendCheckResultBO;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.service.common.LockService;
import cn.caijiajia.channelcoreapi.service.lend.LendCheckService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import cn.caijiajia.channelcoreapi.util.RespUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.channelcoreapi.constants.Method.LEND_CHECK;

/**
 * 借款前置检查
 *
 * @author liuchenglong
 * @date 2025-02-14 16:26
 */
@Service
public class LendCheckApiHandlerImpl implements IApiHandler<LendCheckReq, LendCheckResp> {

    @Autowired
    LendCheckService lendCheckService;
    @Autowired
    private LockService lockService;
    @Autowired
    private UserService userService;

    @Override
    public String method() {
        return LEND_CHECK.getMethod();
    }

    @Override
    public LendCheckResp handle(LendCheckReq lendCheckReq) {
        return lockService.lock(String.format(LockKey.LEND_CHECK_LOCK_KEY, lendCheckReq.getChannel(), lendCheckReq.getChannelLendCheckSerial()), () -> {
            LendCheckBO lendCheckBO = LendMapping.INSTANCE.convertToLendCheckBO(lendCheckReq);
            // 获取内部用户
            final UserMapping userMapping = userService.getUserMapping(lendCheckBO.getChannel(), lendCheckBO.getCuid(), lendCheckBO.getChannelCreditSerial());
            if (userMapping != null) {
                lendCheckBO.setUid(userMapping.getUid());
                lendCheckBO.setCuid(userMapping.getCuid());
            }
            // 借款前置校验
            LendCheckResultBO lendCheckResultBO = lendCheckService.lendFrontCheck(lendCheckBO);
            return RespUtil.createSuccessResp(LendMapping.INSTANCE.convertToLendCheckResp(lendCheckResultBO));
        });
    }

    @Override
    public Class<LendCheckReq> requestClass() {
        return LendCheckReq.class;
    }
}
