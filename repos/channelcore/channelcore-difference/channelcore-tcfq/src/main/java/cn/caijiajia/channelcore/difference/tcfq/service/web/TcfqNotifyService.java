package cn.caijiajia.channelcore.difference.tcfq.service.web;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.tcfq.constants.TcfqCommonConstant;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import com.google.common.collect.Maps;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/**
 * <pre>
 * 甜橙分期回调接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/12/7
 */
@Service
public class TcfqNotifyService {

    @Resource
    private CommonService commonService;

    public <T> T notify(String functionCode, Request request, Class<T> cls, String activeCode) {
        Map<String, String> header = Maps.newHashMap();
        header.put("businessType", "01");
        header.put("Content-Type", "application/json;charset=UTF-8");
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(TcfqCommonConstant.ACTIVITY_CODE, activeCode);
        return commonService.egressPost(SystemConstant.TCFQ_ROUTENAME, functionCode, request, header, cls);
    }
}
