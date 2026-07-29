package cn.caijiajia.channelcoreapi.processor.bindcard;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.config.BindCardConfig;
import cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum;
import cn.caijiajia.channelcoreapi.constants.BizFactConstant;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.card.BindCardScene;
import cn.caijiajia.channelcoreapi.domain.card.BindCardBO;
import cn.caijiajia.channelcoreapi.repository.po.BindCardRecord;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.service.card.QueryCardService;
import cn.caijiajia.channelcoreapi.service.user.UserLabelService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 绑卡流程入口
 *
 * @author 黄士民
 * @date 2025/1/22 16:34
 */
@Slf4j
@Component
public class BindCardPrepare extends BaseBindCardProcess {

    @Autowired
    private UserLabelService userLabelService;
    @Autowired
    private QueryCardService queryCardService;

    @Override
    public ProcessResult process(ProcessContext<BindCardContext> processContext, BindCardContext bindCardContext) {
        BindCardBO bindCardBO = bindCardContext.getBindCardBO();
        processContext.getFacts().put(BizFactConstant.BIND_CARD_SCENE.getCode(), bindCardBO.getBindScene());

        // 这边是查询上一次绑卡记录，避免自己被校验了
        BindCardRecord bindCardRecord = queryCardService.queryLastBindCardRecord(bindCardBO.getChannel(), bindCardBO.getCuid(), bindCardBO.getBankCardNo(), bindCardBO.getBindScene());
        // 再-初始化绑卡记录数据
        bindCardService.initBindCardRecord(bindCardBO);

        setUidAndCuidIfNecessary(bindCardBO);

        // 设置业务类型
        ApiBusinessTypeEnum businessType = userLabelService.getUserLabel(bindCardBO.getUid(), bindCardBO.getChannel());
        bindCardBO.setBusinessType(businessType);
        bindCardService.updateBindCardRecord(bindCardBO);

        // 获取绑卡业务配置
        BindCardConfig bindCardConfig = channelConfigService.getBindCardConfig(bindCardContext.getChannel());
        ValidateUtil.checkArgument(bindCardConfig != null, ResponseEnum.SYS_ERROR, "绑卡配置不存在");
        bindCardContext.setBindCardConfig(bindCardConfig);

        // 获取上一次绑卡申请记录，拿资产中心的验证码发送间隔字段，判断发送间隔是否超过限制
        bindCardService.checkVcodeInterval(bindCardBO, bindCardRecord, bindCardContext.getBindCardConfig());

        return createSuccessProcessResult();
    }


    private void setUidAndCuidIfNecessary(BindCardBO bindCardBO) {
        if (Objects.equals(bindCardBO.getBindScene(), BindCardScene.PRE_LEND)) {
            return;
        }
        // 设置用户id
        final UserMapping userMapping = userService.getUserMappingOrThrow(bindCardBO.getChannel(), bindCardBO.getCuid(), bindCardBO.getChannelCreditSerial());
        bindCardBO.setUid(userMapping.getUid());
        if (StringUtils.isBlank(bindCardBO.getCuid())) {
            bindCardBO.setCuid(userMapping.getCuid());
        }
    }

    @Override
    public String getName() {
        return "绑卡流程入口";
    }
}
