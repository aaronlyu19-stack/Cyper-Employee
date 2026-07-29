package cn.caijiajia.channelcore.openapi.service;

import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.*;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.common.FileService;
import cn.caijiajia.channelcore.service.common.delegator.ApplyCenterDelegator;
import cn.caijiajia.channelcore.service.common.delegator.FeatureQueryService;
import cn.caijiajia.channelcore.service.consts.ImageTypeEnum;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.utils.Base64Utils;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.imagedata.common.resp.ImgInfoResp;
import cn.caijiajia.personas.common.req.UserApplyInfoSaveReq;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.util.IOUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.xiaoleilu.hutool.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.*;


/**
 * &#064;Author:  Xia Yu dee
 */
@Service
@Slf4j
public class CommonChannelService {

    /**
     * 渠道通用服务
     * @param lendSubmitRequest lendSubmitRequest
     */
    private static final String MAGIC_QUERY_DEFAULT = "D#999";
    private static final String R_PERSONAS_R_IDCARD_END_DATE_V3 = "r_personas_r_idcard_end_date_v3";

    @Autowired
    private FileService fileService;
    @Autowired
    private FeatureQueryService featureQueryService;

    @Autowired
    private ImageDataService imageDataService;

    @Autowired
    private ApplyCenterDelegator applyCenterDelegator;

    public void checkLendSubmitEnhanceInfo(LendSubmitRequest lendSubmitRequest) {
        UserBaseInfoReq userBaseInfoBO = lendSubmitRequest.getUserBaseInfoBO();
        LBSInfoReq lbsInfoBO = lendSubmitRequest.getLbsInfoBO();
        ContactInfoReq contactInfoBO = lendSubmitRequest.getContactInfoBO();
        PreconditionUtil.checkArgument(userBaseInfoBO != null, () -> new ParamCheckException("个人信息非空"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(userBaseInfoBO.getWorkType()), () -> new ParamCheckException("职业非空"));
        PreconditionUtil.checkArgument(userBaseInfoBO.getMarriageEnum() != null, () -> new ParamCheckException("婚姻非空"));
        PreconditionUtil.checkArgument(userBaseInfoBO.getEducationEnum() != null, () -> new ParamCheckException("教育非空"));

        PreconditionUtil.checkArgument(lbsInfoBO != null, () -> new ParamCheckException("地址信息非空"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(lbsInfoBO.getDetailAddress()), () -> new ParamCheckException("详细地址非空"));


        PreconditionUtil.checkArgument(contactInfoBO != null, () -> new ParamCheckException("通讯录信息非空"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(contactInfoBO.getCloseMobile()), () -> new ParamCheckException("亲密联系人电话非空"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(contactInfoBO.getCloseName()), () -> new ParamCheckException("亲密联系人姓名非空"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(contactInfoBO.getCommonMobile()), () -> new ParamCheckException("一般联系人电话非空"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(contactInfoBO.getCommonName()), () -> new ParamCheckException("一般联系人姓名非空"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(contactInfoBO.getContactRelFst()), () -> new ParamCheckException( "第一联系人关系非空"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(contactInfoBO.getContactRelSec()), () -> new ParamCheckException("第二联系人关系非空"));
    }

    /**
     * 渠道通用服务
     * @param creditApplyRequest creditApplyRequest
     */
    public void checkApplySubmitEnhanceInfo(CreditApplyRequest creditApplyRequest) {
        UserBaseInfoReq userBaseInfoBO = creditApplyRequest.getUserBaseInfoBO();
        LBSInfoReq lbsInfoBO = creditApplyRequest.getLbsInfoBO();
        ContactInfoReq contactInfoBO = creditApplyRequest.getContactInfoBO();
        PreconditionUtil.checkArgument(userBaseInfoBO != null, () -> new ParamCheckException("个人信息非空"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(userBaseInfoBO.getWorkType()), () -> new ParamCheckException("职业非空"));
        PreconditionUtil.checkArgument(userBaseInfoBO.getMarriageEnum() != null, () -> new ParamCheckException("婚姻非空"));
        PreconditionUtil.checkArgument(userBaseInfoBO.getEducationEnum() != null, () -> new ParamCheckException("教育非空"));

        PreconditionUtil.checkArgument(lbsInfoBO != null, () -> new ParamCheckException("地址信息非空"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(lbsInfoBO.getDetailAddress()), () -> new ParamCheckException("详细地址非空"));


        PreconditionUtil.checkArgument(contactInfoBO != null, () -> new ParamCheckException("通讯录信息非空"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(contactInfoBO.getCloseMobile()), () -> new ParamCheckException("亲密联系人电话非空"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(contactInfoBO.getCloseName()), () -> new ParamCheckException("亲密联系人姓名非空"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(contactInfoBO.getCommonMobile()), () -> new ParamCheckException("一般联系人电话非空"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(contactInfoBO.getCommonName()), () -> new ParamCheckException("一般联系人姓名非空"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(contactInfoBO.getContactRelFst()), () -> new ParamCheckException( "第一联系人关系非空"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(contactInfoBO.getContactRelSec()), () -> new ParamCheckException("第二联系人关系非空"));
    }

    /**
     * 是否需要更新身份证有效期
     *
     * @param uid uid
     *  @param channel channel
     * @return true:需要更新，false:不需要更新
     */
    public Boolean needUpdateIdCardEndDate(String uid,String channel) {
        String idCardEndDate = getValueByFeatureKey(uid, channel);
        boolean needUpdate = true;

        List<String> longTermList = Lists.newArrayList(DateUtil.LONG_TERM_DESC, DateUtil.LONG_TERM_VALUE, DateUtil.LONG_TERM_FORMAT_VALUE);

        // 身份证有效期为空或魔方默认值则更新
        if (StringUtils.isNotBlank(idCardEndDate) && !MAGIC_QUERY_DEFAULT.equals(idCardEndDate)) {
            // 长期有效不更新
            if (longTermList.contains(idCardEndDate)) {
                needUpdate = false;
            } else {
                // 过期则更新
                Date date = DateUtil.fromStr(idCardEndDate, DateUtil.NYR);
                needUpdate = date.before(new Date());
            }
        }

        return needUpdate;
    }

    /**
     * 获取魔方输入项 身份证截止日期
     */
    private String getValueByFeatureKey(String uid,String channel) {
        return featureQueryService.featureQuery(uid,channel,R_PERSONAS_R_IDCARD_END_DATE_V3);
    }

    /**
     * 新逻辑-图片上传到imgData服务
     * @param identificationInfoBO identificationInfoBO
     * @param uid uid
     * @param channel channel
     *
     */
    public void newImgDataBeforeCreditSubmit(IdentificationInfoReq identificationInfoBO, String uid, String channel) {

        // 处理身份证正反面照片
        Map<String, String> idCardImages = Maps.newHashMap();
        // 身份证正面
        if(Objects.nonNull(identificationInfoBO) &&
                Objects.nonNull(identificationInfoBO.getIdCardFront()) &&
                StringUtils.isNotBlank(identificationInfoBO.getIdCardFront().getFilePath())){
            ImageInfoReq idCardFront = this.conventPhoto(identificationInfoBO.getIdCardFront().getFilePath());
            idCardImages.put(ImageTypeEnum.IDCARD_FRONT.name(), idCardFront.getImgBase64());
        }

        // 身份证反面
        if(Objects.nonNull(identificationInfoBO) &&
                Objects.nonNull(identificationInfoBO.getIdCardBack()) &&
                StringUtils.isNotBlank(identificationInfoBO.getIdCardBack().getFilePath())) {
            ImageInfoReq idCardBack = this.conventPhoto(identificationInfoBO.getIdCardBack().getFilePath());
            idCardImages.put(ImageTypeEnum.IDCARD_BACK.name(), idCardBack.getImgBase64());
        }

        // 上传影像件服务
        final List<ImgInfoResp> imgInfoResps = imageDataService.saveBatchImg(uid, channel, Maps.newHashMap(), idCardImages);
        log.info("{} {} 转换用户图片 = {}", channel, "BeforeLendSubmitService", JSON.toJSONString(imgInfoResps));

    }


    /**
     * 更新实名信息
     *
     * @param uid uid
     * @param identificationInfoBo identificationInfoBo
     * @param channel channel
     */
    public void updateUserApplyInfo(String uid, IdentificationInfoReq identificationInfoBo, String channel) {
        if (identificationInfoBo != null) {
            List<String> validDate = (StringUtils.isNotBlank(identificationInfoBo.getValidDate()) && identificationInfoBo.getValidDate().contains("-"))
                    ? Arrays.asList(identificationInfoBo.getValidDate().split("-")) : Lists.newArrayList();
            // 构建并发送更新用户申请信息请求
            UserApplyInfoSaveReq userApplyInfoSaveReq = UserApplyInfoSaveReq.builder()
                    .uid(uid)
                    .identificationNo(identificationInfoBo.getIdentificationNo())
                    .name(identificationInfoBo.getName())
                    .nation(identificationInfoBo.getNation())
                    .sex(identificationInfoBo.getSex())
                    .build();
            if (validDate.size() >= 2) {
                userApplyInfoSaveReq.setCardValidDateBegin(validDate.get(0));
                userApplyInfoSaveReq.setCardValidDateEnd(validDate.get(1));
                userApplyInfoSaveReq.setCardValidDate(validDate.get(0) + "-" + validDate.get(1));
            }
            applyCenterDelegator.saveUserApplyInfo(userApplyInfoSaveReq, channel);
        }
    }


    private ImageInfoReq conventPhoto(String imgId) {
        InputStream is = null;
        ImageInfoReq imageInfoReq;
        try {
            // 下载文件
            is = fileService.downThirdFile(imgId);
            String imgBase64 = Base64Utils.inputStream2Base64(is);
            imageInfoReq = new ImageInfoReq();
            imageInfoReq.setImgBase64(imgBase64);
        } catch (Exception e) {
            log.error(StrUtil.format("HELLO无法下载 url:{}", imgId), e);
            throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
        } finally {
            IOUtils.close(is);
        }
        return imageInfoReq;
    }
}
