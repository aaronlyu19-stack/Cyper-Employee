package cn.caijiajia.channelcore.difference.defaults.handle.userinfo;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.userinfo.UserInfoChangeRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.delegator.ApplyCenterDelegator;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.consts.ImageTypeEnum;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import cn.caijiajia.imagedata.common.req.CheckPhotoValidReq;
import cn.caijiajia.imagedata.common.resp.ImgInfoResp;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.personas.common.req.UserApplyInfoSaveReq;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestFulHandler(name = "userInfoChange", describe = "【接口】用户信息变更")
public class UserInfoChangeHandlerService extends AbsRestFulHandlerService<UserInfoChangeRequest, DefaultResponseBody> {

    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private ImageDataService imageDataService;
    @Resource
    private IUserService userService;
    @Autowired
    private ICardBasicService cardBasicService;
    @Autowired
    private ApplyCenterDelegator applyCenterDelegator;
    /**
     * 通用校验
     * @param userInfoChangeRequest
     * @throws BizException
     */
    @Override
    public void verifyParameter(UserInfoChangeRequest userInfoChangeRequest) throws BizException {

    }

    /**
     * 处理用户信息变更请求。
     *
     * @param userInfoChangeRequest 包含用户信息变更数据的请求对象。
     * @return 返回一个表示操作成功的响应体。
     * @throws ServiceException 如果用户不存在或保存过程中发生错误，则抛出服务异常。
     */
    @Override
    public DefaultResponseBody handle(UserInfoChangeRequest userInfoChangeRequest) throws ServiceException {
        UserApply ua = null;
        // 根据申请号或用户ID查询用户申请信息
        if(StringUtils.isNotBlank(userInfoChangeRequest.getApplyNo())){
            ua = userApplyWrapMapper.getUserApplyBySerial(userInfoChangeRequest.getApplyNo(), HttpReqContextLocal.getChannel());
        }else if(StringUtils.isNotBlank(userInfoChangeRequest.getUserId())){
            List<UserApply> userApplyByCuid = userApplyWrapMapper.getUserApplyByCuid(userInfoChangeRequest.getUserId(), HttpReqContextLocal.getChannel());
            if(CollectionUtils.isNotEmpty(userApplyByCuid)){
                ua = userApplyByCuid.get(0);
            }
        }
        // 如果未找到用户申请信息，则抛出用户不存在异常
        if (Objects.isNull(ua)) {
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getCode(), ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getMsg());
        }

        // 保存身份证正反面照片
        saveBatchImg(userInfoChangeRequest.getIdentFrontBase64(),userInfoChangeRequest.getIdentBackBase64(),ua.getUid(),ua.getChannel());
        // 构建用户申请信息保存请求
        UserApplyInfoSaveReq userApplyInfoSaveReq = UserApplyInfoSaveReq.builder()
                .uid(ua.getUid())
                .identificationNo(userInfoChangeRequest.getIdentificationNo())
                .name(userInfoChangeRequest.getName())
                .cardValidDateBegin(userInfoChangeRequest.getCardValidDateBegin())
                .cardValidDateEnd(userInfoChangeRequest.getCardValidDateEnd())
                .nation(userInfoChangeRequest.getNation())
                .sex(userInfoChangeRequest.getSex())
                .issueGroup(userInfoChangeRequest.getIssueGroup())
                .identAddress(userInfoChangeRequest.getIdentAddress())
                .build();
        // 如果有效日期非空，则合并为一个字符串
        if (StringUtils.isNotBlank(userInfoChangeRequest.getCardValidDateBegin())
                && StringUtils.isNotBlank(userInfoChangeRequest.getCardValidDateEnd())) {
            userApplyInfoSaveReq.setCardValidDate(userInfoChangeRequest.getCardValidDateBegin() + "-" + userInfoChangeRequest.getCardValidDateEnd());
        }
        // 调用远程服务保存用户申请信息
        applyCenterDelegator.saveUserApplyInfo(userApplyInfoSaveReq,ua.getChannel());

        if(StringUtils.isNotBlank(userInfoChangeRequest.getName())){
            UserInfo userInfo = userService.queryByCuidAndChannel(ua.getCuid(), ua.getChannel());
            if (userInfo == null) {
                throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(), ChannelBusinessErrorEnum.USER_NOT_EXIST.getMsg());
            }
            // 更新 user表 姓名
            if(!userInfoChangeRequest.getName().equals(userInfo.getName())){
                userService.upateNameById(userInfo.getId(),userInfoChangeRequest.getName());
            }

            // 更新卡表 姓名
            List<BindCard> userCards = cardBasicService.getUserCards(ua.getCuid(), ua.getChannel(), CardTypeEnum.DEBIT.name());
            if(CollectionUtils.isNotEmpty(userCards)){
                for (BindCard userCard : userCards) {
                    if(!userInfoChangeRequest.getName().equals(userCard.getName())){
                        cardBasicService.updateNameById(userCard.getId(),userInfoChangeRequest.getName());
                    }
                }
            }
        }




        // 返回成功响应
        return DefaultResponseBody.success();
    }

    private void saveBatchImg(String front,String back,String uid,String channel){
        if(StringUtils.isBlank(front) || StringUtils.isBlank(back)){
            return;
        }

        Map<String, String> idCardImages = Maps.newHashMap();

        // 身份证正面
        CheckPhotoValidReq checkPhotoValidReq = new CheckPhotoValidReq();
        checkPhotoValidReq.setBase64(front);
        // 对图片进行合法性校验
        Boolean checkPhotoValid = imageDataService.checkPhotoValid(checkPhotoValidReq);
        // 如果图片校验失败，抛出业务异常
        if (!checkPhotoValid) {
            throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "image check error");
        }
        idCardImages.put(ImageTypeEnum.IDCARD_FRONT.name(), front);

        // 身份证反面
        checkPhotoValidReq.setBase64(front);
        // 对图片进行合法性校验
        checkPhotoValid = imageDataService.checkPhotoValid(checkPhotoValidReq);
        // 如果图片校验失败，抛出业务异常
        if (!checkPhotoValid) {
            throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "image check error");
        }
        idCardImages.put(ImageTypeEnum.IDCARD_BACK.name(), back);

        // 上传影像件服务
        final List<ImgInfoResp> imgInfoResps = imageDataService.saveBatchImg(uid, channel, Maps.newHashMap(), idCardImages);
        String respString = JSON.toJSONString(imgInfoResps);
        logger.info("{} {} 转换用户图片 = {}", channel,"userInfoChange", respString);
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }
}
