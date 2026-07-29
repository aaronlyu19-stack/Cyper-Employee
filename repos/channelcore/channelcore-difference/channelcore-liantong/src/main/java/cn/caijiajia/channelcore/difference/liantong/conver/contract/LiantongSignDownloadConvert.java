package cn.caijiajia.channelcore.difference.liantong.conver.contract;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.liantong.constants.LiantongSystemConstant;
import cn.caijiajia.channelcore.difference.liantong.conver.LiantongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.LiantongOutDTO;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.contract.LiantongSignDownloadRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.SignDownloadRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.SceneCodeEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;
import io.micrometer.core.instrument.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

@HttpHandlerConvertor(routeName = LiantongSystemConstant.RouteName_Code,routeKey =  "signDownload")

public class LiantongSignDownloadConvert extends LiantongGroovyHttpConvertor {
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;

    @Autowired
    private LendOrderWrapMapper lendOrderWrapMapper;

    @Autowired
    private Configs configs;

    @Override
    public Request convertorToRequest(Object obj) {
        LiantongSignDownloadRequest liantongSignDownloadRequest = JSONObject.parseObject(obj.toString(), LiantongSignDownloadRequest.class);
        ValidateUtil.validate(liantongSignDownloadRequest);

        if(StringUtils.isEmpty(liantongSignDownloadRequest.getCreditNo())
                && StringUtils.isEmpty(liantongSignDownloadRequest.getLoanNo())){
            throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(),"授信流水号、借款订单号不能都为空");
        }

        String uid;
        String orderNo=liantongSignDownloadRequest.getLoanNo();
        //进件
        if(StringUtils.isNotEmpty(liantongSignDownloadRequest.getCreditNo())){
            UserApply userApply=userApplyWrapMapper.getUserApplyBySerial(liantongSignDownloadRequest.getCreditNo(),LiantongSystemConstant.RouteName_Code);
            uid=userApply==null?"":userApply.getUid();
        }else {
            //借款  绑卡
            LendOrder lendOrder=lendOrderWrapMapper.queryByOrderNoAndChannel(orderNo,LiantongSystemConstant.RouteName_Code);
            uid=lendOrder==null?"":lendOrder.getUid();
        }

        if(StringUtils.isEmpty(uid)){
            throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(),"用户不存在");
        }

        //签章协议环节 sceneCode
        String sceneCode=configs.getChannelcoreContractSceneMap().get(liantongSignDownloadRequest.getContractNo());
        if(StringUtils.isEmpty(sceneCode)){
            throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(),"协议号对应环节不能为空");
        }

        if((SceneCodeEnum.BINDCARD_STEP.name().equals(sceneCode) || SceneCodeEnum.LOAN_STEP.name().equals(sceneCode))
                && StringUtils.isEmpty(orderNo)) {
            throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(),"[绑卡、借款环节协议]借款订单号不能为空");
        }
        return SignDownloadRequest.builder()
                .uid(uid)
                .contractNo(liantongSignDownloadRequest.getContractNo())
                .sceneCode(sceneCode)
                .orderNo(orderNo)
                .build();
    }

    @Override
    public Response convertToDto(Object o) {
        return LiantongOutDTO.success(JSONObject.toJSONString(o));
    }
}
