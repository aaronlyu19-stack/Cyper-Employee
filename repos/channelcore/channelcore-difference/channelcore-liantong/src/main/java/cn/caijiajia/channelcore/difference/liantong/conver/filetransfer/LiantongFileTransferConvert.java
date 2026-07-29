package cn.caijiajia.channelcore.difference.liantong.conver.filetransfer;

import cn.caijiajia.channelcore.difference.liantong.constants.LiantongSystemConstant;
import cn.caijiajia.channelcore.difference.liantong.conver.LiantongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.LiantongInDTO;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.filetransfer.LiantongFileTransferRequest;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.filetransfer.LiantongFileTransferResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.file.FileTransferReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.file.FileTransferRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.file.FileTransferResponse;
import cn.caijiajia.channelcore.enums.FileTypeEnum;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.Validator;

@HttpHandlerConvertor(routeName = LiantongSystemConstant.RouteName_Code, routeKey = "fileTransfer")
public class LiantongFileTransferConvert extends LiantongGroovyHttpConvertor {
    @Autowired
    private Validator validator;

    @Override
    public Request convertorToRequest(Object obj) {
        LiantongFileTransferRequest liantongFileTransfer = JSONObject
                .parseObject(obj.toString(), LiantongFileTransferRequest.class);
        ValidateUtil.validate(validator, liantongFileTransfer);
        LiantongInDTO inDto = (LiantongInDTO) HttpReqContextLocal.get().getRequest();
        FileTransferReq fileTransferReq = FileTransferReq.builder()
                .type(convertToHbType(liantongFileTransfer.getType()))
                .content(liantongFileTransfer.getPicture())
                .build();
        return FileTransferRequest.builder()
                .cuid(inDto.getUserNo())
                .serial(String.valueOf(System.currentTimeMillis()))
                .files(Lists.newArrayList(fileTransferReq))
                .build();


    }

    @Override
    public Response convertToDto(Object obj) {
        FileTransferResponse reponse = (FileTransferResponse) obj;
        LiantongFileTransferResponse liantongResponse = LiantongFileTransferResponse.builder().build();
        liantongResponse.setPictureToken(reponse.getFileList().get(0).getFileName());
        return liantongResponse;
    }

    private FileTypeEnum convertToHbType(String type) {
        switch (type) {
            case "1":
                return FileTypeEnum.idCardFront;
            case "2":
                return FileTypeEnum.idCardBack;
            case "3":
                return FileTypeEnum.facePhoto;
            default:
                return FileTypeEnum.other;
        }
    }
}
