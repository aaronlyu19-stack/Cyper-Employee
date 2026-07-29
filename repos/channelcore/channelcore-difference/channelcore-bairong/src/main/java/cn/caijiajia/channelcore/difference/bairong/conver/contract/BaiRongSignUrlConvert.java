package cn.caijiajia.channelcore.difference.bairong.conver.contract;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant;
import cn.caijiajia.channelcore.difference.bairong.conver.BairongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.BairongOutDTO;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.contract.BaiRongSignRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.SignUrlRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;
import io.micrometer.core.instrument.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

@HttpHandlerConvertor(routeName = BairongSystemConstant.RouteName_Code,routeKey =  "signUrl")

public class BaiRongSignUrlConvert extends BairongGroovyHttpConvertor {
    @Autowired
    private LendOrderWrapMapper lendOrderWrapMapper;

    @Override
    public Request convertorToRequest(Object obj) {
        BaiRongSignRequest baiRongSignRequest = JSONObject.parseObject(obj.toString(), BaiRongSignRequest.class);
        ValidateUtil.validate(baiRongSignRequest);

        LendOrder lendOrder=lendOrderWrapMapper.queryBySerialAndChannel(baiRongSignRequest.getApplyId(),BairongSystemConstant.RouteName_Code);
        if(lendOrder==null || StringUtils.isEmpty(lendOrder.getUid())){
            throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(),"借款订单不存在");
        }
        return SignUrlRequest.builder()
                .inOrderNo(lendOrder.getOrderNo())
                .build();
    }

    @Override
    public Response convertToDto(Object o) {
        return BairongOutDTO.success(JSONObject.toJSONString(o));
    }
}
