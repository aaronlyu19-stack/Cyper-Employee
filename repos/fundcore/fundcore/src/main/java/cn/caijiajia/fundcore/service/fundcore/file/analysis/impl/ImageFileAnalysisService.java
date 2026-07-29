package cn.caijiajia.fundcore.service.fundcore.file.analysis.impl;

import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.ext.FileGwExtService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.ObtainImageInfoService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp.ImageInfoResp;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;

/**
 * 影像资料上传解析
 *
 * @Author wangjingyuan
 * @Date 2019-06-22 12:35
 * @Version 1.0
 **/
@Slf4j
@Service
@FileGenType(value = FileGenTypeEnum.IMAGEFILE)
public class ImageFileAnalysisService extends FileAnalysisService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ObtainImageInfoService obtainImageInfoService;
    @Autowired
    private FileGwExtService fileGwExtService;

    /**
     * 分析影像资料-贷后
     *
     * @param bank    资方名称
     * @param orderNo
     * @return
     */
    @Override
    public String analysis(String bank, String orderNo) {
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        ImageInfoResp rsp = obtainImageInfoService.getImageInfo(order.getUid());
        if (rsp != null) {
            rsp.setApplyNo(order.getTransSerial());
            rsp.setBizDate(order.getBizDate() == null ? new Date() : order.getBizDate());
        }
        return JSONObject.toJSONString(rsp);
    }

    /**
     * 分析影像资料信息-贷前
     *
     * @param bank
     * @param orderNo
     * @param exts
     * @return
     */
    @Override
    public String analysis(String bank, String orderNo, Map<String, Object> exts) {
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        ImageInfoResp rsp = obtainImageInfoService.getImageInfo(order.getUid());
        if (rsp != null) {
            rsp.setApplyNo(order.getTransSerial());
            rsp.setBizDate(order.getBizDate() == null ? new Date() : order.getBizDate());
            // 设置活体照片的扩展字段信息
            rsp.setLivePhotosExt(fileGwExtService.getFileGwExt(orderNo, FileGenTypeEnum.IMAGEFILE, exts));

            ImageInfoResp.IdCardInfo idCardInfo = rsp.getIdCardBo();
            // 设置身份证背面的扩展字段信息
            idCardInfo.setIdCardBackExt(fileGwExtService.getFileGwExt(orderNo, FileGenTypeEnum.IMAGEFILE, exts));
            // 设置身份证正面的扩展字段信息
            idCardInfo.setIdCardFrontExt(fileGwExtService.getFileGwExt(orderNo, FileGenTypeEnum.IMAGEFILE, exts));
        }
        return JSONObject.toJSONString(rsp);
    }
}
