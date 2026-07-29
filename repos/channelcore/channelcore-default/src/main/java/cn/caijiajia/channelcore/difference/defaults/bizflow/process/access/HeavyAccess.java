package cn.caijiajia.channelcore.difference.defaults.bizflow.process.access;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.common.access.impl.HeavyAccessServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.AccessType;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.consts.ProcessError;
import cn.caijiajia.channelcore.service.defaults.IAccessLogService;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.reflect.TypeToken;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * <pre>
 * 重资产撞库
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Slf4j
@Service("heavyAccess")
public class HeavyAccess extends BaseChannelProcess {

    @Autowired
    private HeavyAccessServiceImpl heavyAccessService;
    @Autowired
    private IAccessLogService accessLogService;
    @Resource
    private ConfigsUtil configsUtil;

    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        AccessInBo accessInBo = bizContext.getAccessInBo();
        PreconditionUtil.checkArgument(accessInBo != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        List<String> accessTypeList = FactsUtils.getFactsObj(processContext.getFacts(), BizFact.ACCESS_TYPE.getCode(), new TypeToken<List<String>>() {
        });
        final boolean accessHeavyOnly = configsUtil.commonInGray(CommonGraySwitch.ACCESS_HEAVY_ONLY, ParameterThreadLocal.getRequestChannel(), accessInBo.getMd5());
        if (!accessHeavyOnly) {
            PreconditionUtil.checkArgument(CollectionUtils.isNotEmpty(accessTypeList) && accessTypeList.contains(AccessType.HEAVY_ACCESS.name()),
                    () -> new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode()));
        }
        

        final boolean access = heavyAccessService.access(accessInBo);
        processContext.addFact(BizFact.ACCESS_RESULT.getCode(), access ? Indicator.Y.name() : Indicator.N.name());
        processContext.addFact(BizFact.END_FLAG.getCode(), Indicator.Y.name());
        return createSuccessProcessResult();
    }

    @Override
    protected ProcessResult exceptionCaught(ProcessContext<BizContext> processContext, BizContext bizContext, Exception e) {
        processContext.addFact(BizFact.ACCESS_RESULT.getCode(), Indicator.N.name());
        processContext.addFact(BizFact.ACCESS_REFUSE_CODE.getCode(), ChannelBusinessErrorEnum.ACCESS_AUDIT.getCode());
        String errorMsg = ProcessError.SYSTEM_ERROR.getErrorMsg();
        if (e instanceof ServiceException) {
            errorMsg = ((ServiceException) e).getErrorMessage();
        }
        AccessInBo accessInBo = bizContext.getAccessInBo();
        List<String> accessTypeList = FactsUtils.getFactsObj(processContext.getFacts(), BizFact.ACCESS_TYPE.getCode(), new TypeToken<List<String>>() {
        });
        JSONObject extInfo = JSON.parseObject(StringUtils.defaultIfBlank(accessInBo.getAccessExtinfo(), "{}"));
        extInfo.put("if_cache", 0);
        extInfo.put("accessStep", accessInBo.getAccessStep().name());
        accessLogService.saveAccessLog(accessTypeList, accessInBo, Boolean.FALSE, extInfo.toJSONString(), errorMsg);
        return super.exceptionCaught(processContext, bizContext, e);
    }

    @Override
    public String getName() {
        return "重资产撞库";
    }
}
