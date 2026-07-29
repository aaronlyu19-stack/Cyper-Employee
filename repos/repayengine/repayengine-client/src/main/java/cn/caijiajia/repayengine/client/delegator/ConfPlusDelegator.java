package cn.caijiajia.repayengine.client.delegator;

import cn.caijiajia.framework.global.Env;
import cn.caijiajia.framework.logcontrol.HttpLogControlConfig;
import cn.caijiajia.framework.logcontrol.HttpLogItem;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2021/2/9 16:39
 **/

// @FeignClient(value = Constant.SERVICE_NAME)
// @RequestMapping(Constant.ROOT_URL)
public interface ConfPlusDelegator {
    @HttpLogControlConfig(justIncludes = {HttpLogItem.requestApi})
    @RequestMapping(value = "/enableconfs/{application}", method = RequestMethod.GET)
    String getEnabledAppConfigs(@PathVariable(value = "application") String application,
                                @RequestParam(value = "clusterName", required = false) String clusterName,
                                @RequestParam(value = "env", required = false) Env env,
                                @RequestParam(value = "subEnv", required = false) String subEnv,
                                @RequestParam(value = "modiefyAt", required = false) Long modifyAt);
}
