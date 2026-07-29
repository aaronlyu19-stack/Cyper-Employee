package cn.caijiajia.channelcore.difference.defaults.bizflow.process.access;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.AccessType;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import com.google.gson.reflect.TypeToken;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * <pre>
 * 检查撞库白名单
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Slf4j
@Service("checkAccessWhiteList")
public class CheckAccessWhiteList extends BaseChannelProcess {

    @Resource
    private ConfigsUtil configsUtil;

    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        AccessInBo accessInBo = bizContext.getAccessInBo();
        PreconditionUtil.checkArgument(accessInBo != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        List<String> accessTypeList = FactsUtils.getFactsObj(processContext.getFacts(), BizFact.ACCESS_TYPE.getCode(), new TypeToken<List<String>>() {
        });
        if (CollectionUtils.isNotEmpty(accessTypeList) && accessTypeList.contains(AccessType.LOCAL_WHITELIST.name())) {
            final String md5 = accessInBo.getMd5();
            boolean result = configsUtil.getMobileWhiteList().containsKey(md5);
            if (result) {
                log.info("confplus白名单校验->手机号md5:{} 结果:{}", md5, result);
                processContext.addFact(BizFact.END_FLAG.getCode(), Indicator.Y.name());
                processContext.addFact(BizFact.ACCESS_RESULT.getCode(), Indicator.Y.name());
            }
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "检查撞库白名单";
    }
}
