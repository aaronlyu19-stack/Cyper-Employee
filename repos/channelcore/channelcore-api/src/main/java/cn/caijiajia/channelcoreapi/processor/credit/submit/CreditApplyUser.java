package cn.caijiajia.channelcoreapi.processor.credit.submit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.constants.CommonGraySwitch;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.credit.UserBaseInfo;
import cn.caijiajia.channelcoreapi.domain.user.UserBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.processor.credit.BaseAsyncCreditApplyProcess;
import cn.caijiajia.channelcoreapi.processor.credit.CreditApplyContext;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import cn.caijiajia.channelcoreapi.service.credit.CreditQueryService;
import cn.caijiajia.channelcoreapi.service.user.MigrateUserService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import cn.caijiajia.channelcoreapi.util.ConfigUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 进件用户注册
 *
 * @author wagntaotao
 * @date 2024/12/25 11:02
 */
@Service
public class CreditApplyUser extends BaseAsyncCreditApplyProcess {

    @Autowired
    private UserService userService;
    @Autowired
    private CreditApplyService creditApplyService;
    @Autowired
    private CreditQueryService creditQueryService;
    @Autowired
    private MigrateUserService migrateUserService;
    @Autowired
    private ConfigUtil configUtil;

    /**
     * 1.检查用户映射是否已存在
     * 2.用户映射不存在调用用户注册接口
     *
     * @param processContext     业务流上下文
     * @param creditApplyContext 进件上下文
     * @return ProcessResult
     */
    @Override
    public ProcessResult process(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext) {
        // 进件业务对象检查
        super.loadCheck(creditApplyContext);
        final CreditApplyBO creditApplyBO = creditApplyContext.getCreditApplyBO();

        // 用户注册
        final UserBO userBO = userRegister(creditApplyBO);

        creditApplyBO.setUid(userBO.getUid());
        // 更新进件记录-uid
        creditApplyService.updateApplyRecord(creditApplyBO);
        // 保存迁移用户
        migrateUserService.saveMigrateUser(creditApplyBO.getChannel(), userBO.getUid());
        return createSuccessProcessResult();
    }

    private UserBO userRegister(CreditApplyBO creditApplyBO) {
        final String channel = creditApplyBO.getChannel();
        final UserBaseInfo userBaseInfo = creditApplyBO.getUserBaseInfo();
        final String mobile = userBaseInfo.getMobile();
        boolean oneIdCardMultiMobile = configUtil.commonInGray(CommonGraySwitch.ALREADY_REAL_NAME_MODIFY_MOBILE, channel, mobile);
        if (oneIdCardMultiMobile) {
            // 一身份证多手机号用户注册
            return userService.oneIdCardMultiMobileUserRegister(creditApplyBO);
        }
        // 中禾信一身份证多手机号用户注册
        boolean zhxOneIdMultiMobile = configUtil.commonInGray(CommonGraySwitch.ZHX_ONE_ID_MULTI_MOBILE, creditApplyBO.getChannel(), creditApplyBO.getUserBaseInfo().getMobile());
        if (zhxOneIdMultiMobile) {
            return userService.zhxUserRegister(creditApplyBO);
        } else{
            return userService.userRegister(creditApplyBO);
        }
    }

    @Override
    protected ProcessResult idempotent(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext) {
        super.loadCheck(creditApplyContext);
        final CreditApplyRecord creditApplyRecord = creditQueryService.findApplyRecord(creditApplyContext.getChannel(), creditApplyContext.getApplySerial());
        if (creditApplyRecord != null && StringUtils.isNotBlank(creditApplyRecord.getUid())) {
            return createSuccessProcessResult();
        }
        return null;
    }

    @Override
    public String getName() {
        return "进件用户注册";
    }

    @Override
    protected boolean retryOnException(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext, Exception exception) {
        if (exception instanceof ApiBizException) {
            ApiBizException apiBizException = (ApiBizException) exception;
            // 手机号注册次数超限不重试 or 一身份证多手机号用户实名认证异常不重试
            if (apiBizException.getErrorCode() == ResponseEnum.USER_MOBILE_REGISTER_TIME_OVER_LIMIT.getCode()
                    || apiBizException.getErrorCode() == ResponseEnum.USER_REAL_NAME_ERROR.getCode()) {
                return false;
            }
        }
        return super.retryOnException(processContext, creditApplyContext, exception);
    }

}
