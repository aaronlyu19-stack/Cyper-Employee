package cn.caijiajia.payment.service.paychannel.baidupay;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.service.common.channel.BaseChannelService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: YantaoSha
 * @Description:
 * @Date: Created in 上午11:08 2018/3/21
 */
@Service
@Slf4j
public class BaiduProxyPayImpl extends BaseChannelService {

    @Override
    public boolean isSupportV2(UserPayForm form) {
        return true;
    }

    @Override
    public ThirdPartyChannel getChannel() {
        return ThirdPartyChannel.BAIDUPROXYPAY;
    }

    @Override
    public ThirdPartyChannel getRealChannel() {
        return ThirdPartyChannel.BAIDUPROXYPAY;
    }
}
