package cn.caijiajia.fundcore.service.fundcore.notify;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.bo.req.FileNotifyReq;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.collectfile.FileNoticeService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 桥接外部请求与资方接口
 *
 * @Author wangjingyuan
 * @Date 2019-09-07 16:25
 * @Version 1.0
 **/
@Slf4j
@Service
public class FileNotifyBridge {

    @Autowired
    private FileNoticeService fileNoticeService;
    @Autowired
    private List<IFileObtainDataService> obtainDataServices;

    /**
     * 通知资方文件上传
     *
     * @param fileNotifyReq
     * @return
     */
    public CommonResult connectAndNotify(FileNotifyReq fileNotifyReq) {
        String bank = fileNotifyReq.getBank();
        String type = fileNotifyReq.getType();
        String filePath = fileNotifyReq.getFilePath();
        if (Strings.isNullOrEmpty(bank)
                || Strings.isNullOrEmpty(type)
                || Strings.isNullOrEmpty(filePath)) {
            throw new CjjClientException(ErrorResponse.REQ_PARAM_ERROR_CODE, ErrorResponse.REQ_PARAM_ERROR_MSG);
        }

        JSONObject dataJson = getDataJson(bank, type, fileNotifyReq);
        CommonResult commonResult = fileNoticeService.notice(bank, filePath, dataJson);
        return commonResult;
    }

    /**
     * 获取资方需求的业务处理数据
     *
     * @param bank
     * @param type
     * @return
     */
    private JSONObject getDataJson(String bank, String type, FileNotifyReq fileNotifyReq) {
        return obtainDataServices.stream().filter(service -> {
            Class<?> clazz = service.getClass();
            if (clazz.isAnnotationPresent(SupportBank.class)
                    && clazz.getAnnotation(SupportBank.class).value() == BankEnum.valueOf(bank)) {
                return true;
            }
            return false;
        }).findFirst().orElseThrow(
                () -> new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "未实现相应服务类")
        ).getDataJson(type, fileNotifyReq.getExts());
    }

}
