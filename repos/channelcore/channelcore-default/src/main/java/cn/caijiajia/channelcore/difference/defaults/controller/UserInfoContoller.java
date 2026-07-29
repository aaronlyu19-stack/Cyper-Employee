package cn.caijiajia.channelcore.difference.defaults.controller;

import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.dal.mybatis.model.proce.UserProductInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.UserInfoResponse;
import cn.caijiajia.channelcore.module.remoting.rpc.BaseController;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;

/*
 * 用于apiweb协议读取用户信息
 *
 *  */
@Controller
public class UserInfoContoller extends BaseController {
    @Resource
    private IUserService userService;
    @Resource
    private ICardBasicService cardBasicService;

    @RequestMapping(value = "/user/info", method = RequestMethod.GET)
    @ResponseBody
    public UserInfoResponse getApiWebUserInfoRespByThirdOrderNo(String cuid, String channel) {
        UserInfo userInfo = userService.queryByCuidAndChannel(cuid, channel);
        if (userInfo == null) {
            //throw new CjjClientException(CommonErrorEnum.USER_INFO_NOT_EXIST.getCode(), CommonErrorEnum.USER_INFO_NOT_EXIST.getDescribe());
            logger.warn("协议获取用户信息失败，cuid：{},channel：{}", cuid, channel);
            return null;
        }
        BindCard bindCard = cardBasicService.queryByCuidAndChannelAndCardNo(cuid, userInfo.getChannel(), userInfo.getDefaultRepayCard());
        UserInfoResponse userInfoResponse=new UserInfoResponse();
        userInfoResponse.setCertificateNo(bindCard == null ? null : bindCard.getIdNo());
        userInfoResponse.setRepayBank(bindCard == null ? null : bindCard.getBankName());
        userInfoResponse.setBankAccount(userInfo.getDefaultRepayCard());
        userInfoResponse.setName(userInfo.getName());
        userInfoResponse.setMobile(userInfo.getMobile());
        userInfoResponse.setUid(userInfo.getUid());
        userInfoResponse.setChannel(userInfo.getChannel());
        return userInfoResponse;

    }

    @RequestMapping(value = "/user/productInfo/{uid}", method = RequestMethod.GET)
    @ResponseBody
    public UserProductInfoResp getUserProductInfo(@PathVariable String uid) {
        return userService.getUserProductInfo(uid);
    }
}
