package cn.caijiajia.channelcore.openapi.service.dxm;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmImageInfoRequest;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmImageInfoResponse;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author wuxiaoxing
 * @date 2023/7/28 15:21
 */
@Service
public class DxmCallBackService {
    @Autowired
    private ConfigNotifyService configNotifyService;

    @Autowired
    private ConfigsUtil configsUtil;

    public DxmImageInfoResponse getImageInfo(DxmImageInfoRequest imageInfoRequest) {
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(SystemConstant.DXM_ROUTENAME);
        String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();
        String fileDownloadNotify = channelConfig.getCreditConfig().getFileDownloadNotify();
        return configNotifyService.egressPostForm(SystemConstant.DXM_ROUTENAME, egressAlias,
                "getImageInfo", fileDownloadNotify, JSON.toJSONString(imageInfoRequest), Maps.newHashMap(),
                DxmImageInfoResponse.class, true);
    }

    public void notifyNoConvert(Object notify, String functionCode, String url,String egressAlias) {
        configNotifyService.egressPostForm(SystemConstant.DXM_ROUTENAME, egressAlias, functionCode, url,
                JSON.toJSONString(notify), Maps.newHashMap(), null, false);
    }

    public void notify(Object notify, String functionCode, String url,String egressAlias) {
        configNotifyService.egressPostForm(SystemConstant.DXM_ROUTENAME, egressAlias, functionCode, url,
                JSON.toJSONString(notify), Maps.newHashMap(), null, true);
    }

}
