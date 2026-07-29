package cn.caijiajia.channelcore.openapi.convert.nwd;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyFile;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.file.FileTransferReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.FileTypeEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdResCode;
import cn.caijiajia.channelcore.openapi.entity.nwd.NwdBizResponse;
import cn.caijiajia.channelcore.service.common.FileService;
import cn.caijiajia.channelcore.service.common.file.IFileTransferService;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.imagedata.common.req.CheckPhotoValidReq;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;


/**
 * <pre>
 * 你我贷用户进件
 * </pre>
 */
@Slf4j
@Service("nwdCreditConvertServiceImpl")
public class NwdCreditApplyConvertServiceImpl extends NwdBaseConvertService<NwdBizResponse> implements IConvertService {

    @Resource
    private FileService fileService;
    @Resource
    private IFileTransferService fileTransferService;
    @Autowired
    private ImageDataService imageDataService;

    @Override
    public String scene() {
        return RouteKey.CREDIT_APPLY;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        CreditApplyRequest creditApplyRequest = (CreditApplyRequest) requestBody;
        // 身份证正面
        final String idCardFrontBase64 = JSONPath.read(req.toString(), "$.data.userInfo.idcardFront", String.class);
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(idCardFrontBase64), () -> new ParamCheckException("idcardFront不能为空"));
        final String idCardBackBase64 = JSONPath.read(req.toString(), "$.data.userInfo.idcardBack", String.class);
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(idCardBackBase64), () -> new ParamCheckException("idcardBack不能为空"));
        // 活体照片
        final String facePhotoBase64 = JSONPath.read(req.toString(), "$.data.userInfo.bioPhoto", String.class);
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(facePhotoBase64), () -> new ParamCheckException("bioPhoto不能为空"));
        // 先上传影像件到oss桶
        FileTransferReq idCardFront = FileTransferReq.builder()
                .type(FileTypeEnum.idCardFront)
                .content(idCardFrontBase64)
                .build();
        FileTransferReq idCardBack = FileTransferReq.builder()
                .type(FileTypeEnum.idCardBack)
                .content(idCardBackBase64)
                .build();
        FileTransferReq facePhoto = FileTransferReq.builder()
                .type(FileTypeEnum.facePhoto)
                .content(facePhotoBase64)
                .build();
        List<FileTransferReq> fileTransferReqs = Lists.newArrayList(idCardFront, idCardBack, facePhoto);
        this.saveFile(creditApplyRequest.getCuid(), creditApplyRequest.getApplyNo(), fileTransferReqs);

        final JSONObject originRequest = JSON.parseObject(req.toString());
        JSONPath.remove(originRequest, "$.data.userInfo.idcardFront");
        JSONPath.remove(originRequest, "$.data.userInfo.idcardBack");
        JSONPath.remove(originRequest, "$.data.userInfo.bioPhoto");
        Map<String, Object> extendData = new HashMap<>();
        extendData.put("originRequest", originRequest);
        creditApplyRequest.setExtendData(extendData);
        final String requestJson = JSON.toJSONString(creditApplyRequest);
        log.info("接收 NWD 渠道的 creditApply 报文:{}", requestJson);
        return creditApplyRequest;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        if (RespChannelCoreCode.STATUS_S.getCode().equals(responseBody.getResult())) {
            return super.success(NwdBizResponse.builder()
                    .bizCode(NwdResCode.CREDIT_PROCESSING.getCode())
                    .desc(NwdResCode.CREDIT_PROCESSING.getMsg())
                    .build());
        }
        // 拒绝
        return super.success(NwdBizResponse.builder()
                .bizCode(NwdResCode.CREDIT_REJECT.getCode())
                .desc(StringUtils.defaultIfBlank(responseBody.getReasonMsg(), NwdResCode.CREDIT_REJECT.getMsg()))
                .build());
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        if (throwable instanceof ParamCheckException) {
            ParamCheckException ex = (ParamCheckException) throwable;
            return super.error(NwdResCode.PARAM_ERROR, ex.getErrorMessage());
        }
        if (throwable instanceof ServiceException) {
            ServiceException ex = (ServiceException) throwable;
            final String errorCode = ex.getErrorCode();
            if (ChannelBusinessErrorEnum.UNKONW_PHOTO.getCode().equals(errorCode)) {
                return super.success(NwdBizResponse.builder()
                        .bizCode(NwdResCode.CREDIT_IMG_DATA_ERROR.getCode())
                        .desc(NwdResCode.CREDIT_IMG_DATA_ERROR.getMsg())
                        .build());
            }
            return super.success(NwdBizResponse.builder()
                    .bizCode(NwdResCode.CREDIT_REJECT.getCode())
                    .desc(NwdResCode.CREDIT_REJECT.getMsg())
                    .build());
        }
        if (throwable instanceof BizException) {
            BizException ex = (BizException) throwable;
            return super.success(NwdBizResponse.builder()
                    .bizCode(NwdResCode.CREDIT_REJECT.getCode())
                    .desc(StringUtils.defaultIfBlank(ex.getErrorMessage(), NwdResCode.CREDIT_REJECT.getMsg()))
                    .build());
        }
        return null;
    }

    @Override
    public String channel() {
        return SystemConstant.NWD_ROUTENAME;
    }

    /**
     * 上传文件桶
     *
     * @param cuid
     * @param creditApplyNo
     * @param fileTransferReqs
     */
    private void saveFile(String cuid, String creditApplyNo, List<FileTransferReq> fileTransferReqs) {
        if (CollectionUtils.isNotEmpty(fileTransferReqs)) {
            for (FileTransferReq transferReq : fileTransferReqs) {
                try {
                    // base64校验
                    CheckPhotoValidReq checkPhotoValidReq = new CheckPhotoValidReq();
                    checkPhotoValidReq.setBase64(transferReq.getContent());
                    final Boolean checkPhotoValid = imageDataService.checkPhotoValid(checkPhotoValidReq);
                    if (!checkPhotoValid) {
                        throw new BizException(ChannelBusinessErrorEnum.UNKONW_PHOTO.getCode(), "image check error");
                    }
                    byte[] img = Base64.decodeBase64(transferReq.getContent());
                    ByteArrayInputStream byteArray = new ByteArrayInputStream(img);
                    //上传文件
                    ImageInfoReq imageInfoReq = fileService.uploadTransferFile(byteArray, channel(), UUID.randomUUID().toString(), "/transfer");
                    imageInfoReq.setTag(transferReq.getType().name());
                    //保存文件记录
                    UserApplyFile userApplyFile = new UserApplyFile();
                    userApplyFile.setSerial(creditApplyNo);
                    userApplyFile.setCuid(cuid);
                    userApplyFile.setChannel(channel());
                    userApplyFile.setType(transferReq.getType().name());
                    userApplyFile.setAddress(imageInfoReq.getFilePath() + "/" + imageInfoReq.getFileName());
                    userApplyFile.setExtInfo(JSON.toJSONString(imageInfoReq));
                    fileTransferService.saveFile(userApplyFile);
                } catch (Exception e) {
                    log.error("上传传输文件错误，cuid：{},fileType：{}", cuid, transferReq.getType(), e);
                    throw new BizException(ChannelBusinessErrorEnum.UNKONW_PHOTO.getCode(), "image save error");
                }
            }
        }
    }
}
