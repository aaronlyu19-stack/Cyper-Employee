package cn.caijiajia.fundcore.service.collectfile;

import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import com.alibaba.fastjson.JSONObject;

public interface FileNoticeService {
    CommonResult notice(LendTransBo lendTransBo);

    /**
     * 文件通知接口
     *
     * @param bank
     * @param filePath
     * @param dataJson
     * @return
     */
    CommonResult notice(String bank, String filePath, JSONObject dataJson);

    Boolean process(String bank);
}
