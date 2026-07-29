package cn.caijiajia.fundcore.service.pipeline.upload;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.FileInfo;
import cn.caijiajia.fundcore.bo.common.UploadOcrInfoResultBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;

import static cn.caijiajia.fundcore.constant.common.OcrInfoConst.PHOTO_NAMES;

/**
 * Created by zhanghao on 2019/6/17.
 */
@Slf4j
public class UploadOcrInfoProcess extends AutoNameProcess<LendTransBo> {
    private static final String FILE_INFO = "fileInfo";

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        UploadOcrInfoResultBo uploadOcrInfoResultBo = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.UPLOAD_OCR_INFO, JSONObject.toJSONString(lendTransBo.getDataJson()), UploadOcrInfoResultBo.class);
        return Optional.ofNullable(uploadOcrInfoResultBo).map(uploadOcrInfoResult -> handleResult(uploadOcrInfoResult, lendTransBo))
                .orElseGet(() -> createPausedProcessResult("用户影像文件上传异常"));
    }

    private ProcessResult handleResult(UploadOcrInfoResultBo uploadOcrInfoResultBo, LendTransBo lendTransBo) {
        if (StatusEnum.SUCCESS.equals(uploadOcrInfoResultBo.getStatus())) {
            Optional.ofNullable(uploadOcrInfoResultBo.getFileList()).ifPresent(fileInfos ->
                lendTransBo.getDataJson().put(FILE_INFO, buildFileInfoJson(fileInfos))
            );
            return createSuccessProcessResult();
        }
        return createPausedProcessResult(uploadOcrInfoResultBo.getRetMsg());
    }

    private JSONObject buildFileInfoJson(List<FileInfo> fileList) {
        JSONObject fileInfoJson = new JSONObject();
        fileList.stream().flatMap(fileInfo -> PHOTO_NAMES.stream().map(name -> {
            if (fileInfo.getFileName().contains(name)) {
                fileInfoJson.put(name, fileInfo.getFileCode());
            }
            return fileInfo;
        })).count();
        return fileInfoJson;
    }
}
