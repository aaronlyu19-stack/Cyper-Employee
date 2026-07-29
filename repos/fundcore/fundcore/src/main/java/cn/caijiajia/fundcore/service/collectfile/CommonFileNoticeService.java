package cn.caijiajia.fundcore.service.collectfile;


import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import static cn.caijiajia.fundcore.enums.TransCodeEnum.FILE_NOTICE;
import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.DATA;
import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.FILE_PATH;

@Service
@Primary
public class CommonFileNoticeService implements FileNoticeService {
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    public CommonResult notice(LendTransBo lendTransBo) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(FILE_PATH, lendTransBo.getCollectionFilePath());
        jsonObject.put(DATA, lendTransBo.getDataJson());

        return fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), FILE_NOTICE, jsonObject.toJSONString(), CommonResult.class);
    }

    /**
     * 文件通知接口
     *
     * @param bank
     * @param filePath
     * @param dataJson
     * @return
     */
    @Override
    public CommonResult notice(String bank, String filePath, JSONObject dataJson) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(FILE_PATH, filePath);
        jsonObject.put(DATA, dataJson);
        return fundGatewayAdaptor.sendMsg(bank, FILE_NOTICE, jsonObject.toJSONString(), CommonResult.class);
    }

    @Override
    public Boolean process(String bank) {
        return true;
    }
}
