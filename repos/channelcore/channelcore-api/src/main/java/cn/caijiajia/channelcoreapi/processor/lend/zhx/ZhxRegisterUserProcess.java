package cn.caijiajia.channelcoreapi.processor.lend.zhx;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.constants.CommonGraySwitch;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.domain.user.UserBO;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import cn.caijiajia.channelcoreapi.util.ConfigUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 用户注册
 *
 * @author wagntaotao
 * @date 2024/12/25 11:02
 */
@Service
public class ZhxRegisterUserProcess extends BaseZhxLendApplyProcess {

    @Autowired
    private UserService userService;
    @Autowired
    private ConfigUtil configUtil;

    /**
     * 1.检查用户映射是否已存在
     * 2.用户映射不存在调用用户注册接口
     *
     * @param processContext     业务流上下文
     * @param zhxLendApplyContext 进件上下文
     * @return ProcessResult
     */
    @Override
    public ProcessResult process(ProcessContext<ZhxLendApplyContext> processContext, ZhxLendApplyContext zhxLendApplyContext) {
        // 进件业务对象检查
        super.loadCheck(zhxLendApplyContext);
        // 用户注册
        final CreditApplyBO creditApplyBO = zhxLendApplyContext.getCreditApplyBO();
        LendSubmitBO lendSubmitBO = zhxLendApplyContext.getLendSubmitBO();
        UserBO userBO;
        boolean zhxOneIdMultiMobile = configUtil.commonInGray(CommonGraySwitch.ZHX_ONE_ID_MULTI_MOBILE, creditApplyBO.getChannel(), creditApplyBO.getUserBaseInfo().getMobile());
        if (zhxOneIdMultiMobile) {
            userBO = userService.zhxUserRegister(creditApplyBO);
        } else{
            userBO = userService.userRegister(creditApplyBO);
        }
        creditApplyBO.setUid(userBO.getUid());
        lendSubmitBO.setUid(userBO.getUid());
        // 更新进件记录-uid
        updateApplyRecord(creditApplyBO);
        updateLendRecord(zhxLendApplyContext.getChannel(), lendSubmitBO.getLendSerial(), lendSubmitBO);
        return handleProcess(zhxLendApplyContext);
    }

    @Override
    protected ProcessResult idempotent(ProcessContext<ZhxLendApplyContext> processContext, ZhxLendApplyContext zhxLendApplyContext) {
        super.loadCheck(zhxLendApplyContext);
        final CreditApplyRecord creditApplyRecord = findApplyRecord(zhxLendApplyContext.getChannel(), zhxLendApplyContext.getApplySerial());
        if (creditApplyRecord != null && StringUtils.isNotBlank(creditApplyRecord.getUid())) {
            return createSuccessProcessResult();
        }
        return null;
    }


    @Override
    public String getName() {
        return "用户注册";
    }
}
