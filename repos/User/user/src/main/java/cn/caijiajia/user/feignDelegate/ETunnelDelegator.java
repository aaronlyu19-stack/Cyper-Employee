package cn.caijiajia.user.feignDelegate;

import cn.caijiajia.framework.global.GlobalErrorResponseConstants;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Component
public class ETunnelDelegator {

    @Autowired
    private ETunnelFeignClient eTunnelFeignClient;

    /**
     * 判断手机是否是虚拟号
     * @param mobile
     * @return
     */
    public boolean isVirtualMobile(String mobile){
        String idType = "PHN";
        String cols = "IF_MOB_IN_FAK_LST";
        String tagIds = "";
        String tagIdentifiers = "";
        List<Map<String,String>> userTags = eTunnelFeignClient.getUserTags(mobile, idType, cols, tagIds, tagIdentifiers);
        if (!CollectionUtils.isEmpty(userTags)){
            Map<String, String> map = userTags.get(0);
            String tagValue = map.get(cols);
            boolean isVirtualMobile = Objects.equals(tagValue, "1");
            log.info("判断虚拟手机号：{} , 标签[{}]值为：{} , mobile : {}", isVirtualMobile, cols, tagValue, mobile);
            return isVirtualMobile;
        }
        log.error("无法判断是否为虚拟手机号：{}", mobile);
        throw new CjjClientException(GlobalErrorResponseConstants.INTERNAL_CALL_ERROR_CODE,
                GlobalErrorResponseConstants.INTERNAL_CALL_ERROR_MESSAGE);
    }
}
