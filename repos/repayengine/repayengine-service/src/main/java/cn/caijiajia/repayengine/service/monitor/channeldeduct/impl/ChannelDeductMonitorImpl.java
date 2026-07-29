package cn.caijiajia.repayengine.service.monitor.channeldeduct.impl;

import cn.caijiajia.repayengine.client.feign.StandingBookClient;
import cn.caijiajia.repayengine.service.middleware.validator.RepayPropertyValidator;
import cn.caijiajia.repayengine.service.monitor.channeldeduct.IChannelDeductMonitor;
import cn.caijiajia.repayengine.service.monitor.channeldeduct.dto.DeductResultNoticeInput;
import cn.caijiajia.standingbook.common.req.DeductEventReq;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author liMingLiang
 * @date 2020/7/17
 */
@Service
public class ChannelDeductMonitorImpl implements IChannelDeductMonitor {

    @Autowired
    private StandingBookClient standingBookClient;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private RepayPropertyValidator validator;

    @Override
    public void deductResultNotice(DeductResultNoticeInput input) {
        validator.validate(input);
        DeductEventReq req = modelMapper.map(input, DeductEventReq.class);
        req.setProducts(input.getProductList());
        standingBookClient.deductResultNotice(req);
    }
}
