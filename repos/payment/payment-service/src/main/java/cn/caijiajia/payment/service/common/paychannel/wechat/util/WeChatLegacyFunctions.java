package cn.caijiajia.payment.service.common.paychannel.wechat.util;

import cn.caijiajia.payment.domain.bo.common.TransDetailBo;
import cn.caijiajia.payment.util.PayPropertyValidator;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2019/11/12
 */
@Component
public class WeChatLegacyFunctions {

    @Autowired
    private PayPropertyValidator validator;

    private WeChatLegacyFunctions() {
    }

    public void checkTransDetail(String transDetails) {
        if (StringUtils.isBlank(transDetails)) {
            return;
        }
        List<TransDetailBo> transDetailBoList = JSON.parseArray(transDetails, TransDetailBo.class);
        if (CollectionUtils.isEmpty(transDetailBoList)) {
            return;
        }
        transDetailBoList.forEach(validator::validateWarn);
    }
}
