package cn.caijiajia.fundcore.service.fundcore.notify.impl;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.notify.IFileObtainDataService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 福琪-渤海文件获取数据服务类
 *
 * @Author wangjingyuan
 * @Date 2019-09-07 16:49
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(BankEnum.FUQICBHB)
public class FuqicbhbFileObtainDataService implements IFileObtainDataService {

    /**
     * 获取资方文件数据类型
     *
     * @param type
     * @param exts
     * @return
     */
    @Override
    public JSONObject getDataJson(String type, Map<String, Object> exts) {

        JSONObject dataJson = new JSONObject();
        switch (type) {
            case "PAYMENT":
                dataJson.put("fileType", "04");
                dataJson.put("md5", exts.get("md5"));
                break;
            default:
                throw new CjjClientException(ErrorResponse.NOT_SUPPORTED_CODE,
                        String.format("资方%s不支持的处理类型：%s", BankEnum.FUQICBHB.name(), type));
        }
        return dataJson;
    }

}
