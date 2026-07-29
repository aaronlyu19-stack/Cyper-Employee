package cn.caijiajia.fundcore.service.collectfile;

import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import com.alibaba.fastjson.JSONObject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public interface ICollectionFileBuilderService {
    ThreadLocal<String> ERROR_MSG=ThreadLocal.withInitial(()->null);

    List<SubFileTransferReq> builder(LendTransBo lendTransBo, JSONObject extraParam);

    default Map<String, Object> getFileName(LendTransBo lendTransBo, JSONObject jsonObject) {
        return new HashMap<String, Object>();
    }
}
