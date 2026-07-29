package cn.caijiajia.channelcore.difference.eleme.processor.rabbitmq;

import cn.caijiajia.accountbalance.common.util.MD5Util;
import cn.caijiajia.channelcore.dal.mybatis.dao.UserInfoMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.eleme.constants.ElemeSystemConstant;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.UploadTdActionData;
import cn.caijiajia.channelcore.entity.mqdto.UserUidCreateRabbitMqRequest;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.track.action.TrackActionUploadService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 饿了么用户注册消息
 */
@Slf4j
@RabbitMqHandler(routeName = ElemeSystemConstant.ROUTENAME_CODE, routeKey = "channelcore.queue.h5api.userUidCreate", describe = "【消息】饿了么用户注册消息")
public class ElemeUserUidCreateRabbitMqHandler extends AbsRabbitmqHandlerService<UserUidCreateRabbitMqRequest, RabbitMqProcessResponse> {
    @Resource
    private UserInfoWrapMapper userInfoWrapMapper;
    @Resource
    private TrackActionUploadService trackActionUpload;
    @Resource
    private UserInfoMapper userInfoMapper;


    @Override
    public void verifyParameter(UserUidCreateRabbitMqRequest request) throws BizException {

    }

    @Override
    public RabbitMqProcessResponse handle(UserUidCreateRabbitMqRequest request) throws ServiceException {
        logger.info("饿了么接收用户注册消息:{}", JSONObject.toJSON(request));
        String channel = HttpReqContextLocal.getChannel();

        //注册用户
        UserInfo userInfo = userInfoWrapMapper.queryByCuidAndChannel(request.getCid(), channel);
        if (null == userInfo) {
            UserInfo user = new UserInfo();
            user.setCuid(request.getCid());
            user.setUid(request.getUid());
            user.setChannel(channel);
            user.setName((String) HttpReqContextLocal.getArgs().get("userName"));
            user.setMobile(request.getMobile());
            user.setMd5(MD5Util.getMD5Value(request.getMobile()));
            Date cur = new Date();
            user.setCreatedAt(cur);
            user.setUpdatedAt(cur);
            userInfoMapper.insert(user);
            //插入注册用户，发送注册信息
            trackActionUpload.uploadAction(user.getUid(), request.getMobile(), UploadTdActionData.Type.FIRST_LOGIN_COUNTS);
        }

        return convertToDto(null);
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public RabbitMqProcessResponse convertToDto(Object value) {
        return RabbitMqProcessResponse.builder().build();
    }


}
