package cn.caijiajia.channelcore.difference.defaults.bizflow.process.access;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.defaults.IAccessLogService;
import cn.caijiajia.channelcore.service.defaults.IAccessRecordPushService;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.reflect.TypeToken;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <pre>
 * 保存撞库记录
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/31
 */
@Slf4j
@Service("saveAccessLog")
public class SaveAccessLog extends BaseChannelProcess {

    @Autowired
    private IAccessLogService accessLogService;

    @Autowired
    private IAccessRecordPushService accessRecordPushService;

    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        AccessInBo accessInBo = bizContext.getAccessInBo();
        List<String> accessTypeList = FactsUtils.getFactsObj(processContext.getFacts(), BizFact.ACCESS_TYPE.getCode(), new TypeToken<List<String>>() {
        });
        String accessResult = FactsUtils.getFactsString(processContext.getFacts(), BizFact.ACCESS_RESULT.getCode(), Indicator.N.name());

        JSONObject extInfo = JSON.parseObject(StringUtils.defaultIfBlank(accessInBo.getAccessExtinfo(), "{}"));
        extInfo.put("if_cache", 0);
        extInfo.put("accessStep", accessInBo.getAccessStep().name());
        accessLogService.saveAccessLog(accessTypeList, accessInBo,
                Indicator.Y.name().equals(accessResult), extInfo.toJSONString(), null);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "保存撞库记录";
    }
}
