package cn.caijiajia.fundcore.service.fundcore.file.analysis.impl;

import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.ObtainImageInfoService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp.ImageInfoResp;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
@FileGenType(value = FileGenTypeEnum.CREDITIMAGEFILE)
public class CreditImageFileAnalysisService extends FileAnalysisService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ObtainImageInfoService obtainImageInfoService;

    /**
     * @param applyNo 授信申请号
     * @param orderNo
     * @return
     */
    @Override
    public String analysis(String applyNo, String orderNo) {
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        ImageInfoResp rsp = obtainImageInfoService.getImageInfo(order.getUid());
        if (rsp != null) {
            rsp.setApplyNo(applyNo);
            rsp.setStageOrderNo(orderNo);
        }
        return JSONObject.toJSONString(rsp);
    }

    @Override
    public String analysis(String applyNo, String orderNo, Map<String, Object> exts) {
        String uid = null;
        if (exts.containsKey("uid")) {
            uid = (String) exts.get("uid");
        }
        if(StringUtils.isEmpty(uid)){
            return null;
        }
        ImageInfoResp rsp = obtainImageInfoService.getImageInfo(uid);
        if (rsp != null) {
            rsp.setApplyNo(applyNo);
            rsp.setStageOrderNo(orderNo == null ? uid : orderNo);
        }
        return JSONObject.toJSONString(rsp);
    }
}
