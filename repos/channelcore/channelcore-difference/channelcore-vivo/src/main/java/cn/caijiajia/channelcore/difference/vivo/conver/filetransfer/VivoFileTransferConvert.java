package cn.caijiajia.channelcore.difference.vivo.conver.filetransfer;

import cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant;
import cn.caijiajia.channelcore.difference.vivo.conver.VivoGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoResponseBody;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.filetransfer.VivoFileTransferRequest;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.filetransfer.VivoFileTransferResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.file.FileTransferReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.file.FileTransferRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.file.FileTransferResponse;
import cn.caijiajia.channelcore.enums.FileTypeEnum;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.Validator;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@HttpHandlerConvertor(routeName = VivoSystemConstant.RouteName_Code, routeKey = "fileTransfer")
public class VivoFileTransferConvert extends VivoGroovyHttpConvertor {
    @Autowired
    private Validator validator;

    @Override
    public Request convertorToRequest(Object obj) {
        VivoFileTransferRequest vivoFileTransfer = JSONObject
                .parseObject(obj.toString(), VivoFileTransferRequest.class);
        ValidateUtil.validate(validator, vivoFileTransfer);
        return FileTransferRequest.builder()
                .cuid(vivoFileTransfer.getOpenId())
                .serial(vivoFileTransfer.getCreditRefNo())
                .files(vivoFileTransfer.getAttachmentInfo().stream().map(attachmentInfo -> {
                    FileTransferReq fileTransferReq = FileTransferReq.builder()
                            .type(convertToHbType(attachmentInfo.getAttachmentType()))
                            .content(attachmentInfo.getBase64Content())
                            .build();
                    return fileTransferReq;
                }).collect(Collectors.toList()))
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        FileTransferResponse reponse = (FileTransferResponse) obj;
        List<String> reworkList = new ArrayList<>();

        return VivoResponseBody.success(VivoFileTransferResponse.builder()
                .reworkList(reworkList)
                .build());
    }

    private FileTypeEnum convertToHbType(String type) {
        switch (type) {
            case "01":
                return FileTypeEnum.idCardFront;
            case "02":
                return FileTypeEnum.idCardBack;
            case "03":
                return FileTypeEnum.facePhoto;
            default:
                return FileTypeEnum.other;
        }
    }


    private String convertToVivoType(String type) {
        FileTypeEnum fileTypeEnum = FileTypeEnum.valueOf(type);
        switch (fileTypeEnum) {
            case idCardFront:
                return "01";
            case idCardBack:
                return "02";
            case facePhoto:
                return "03";
            default:
                return "04";
        }
    }
}
