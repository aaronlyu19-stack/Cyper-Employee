package cn.caijiajia.accountingoperation.service.chargeup;

import cn.caijiajia.accountingoperation.common.bo.TemplateFileBo;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.ChargeOffStatusEnum;
import cn.caijiajia.accountingoperation.constant.ChargeOffTypeEnum;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.mapper.OfflineRepayWorkOrderMapper;
import cn.caijiajia.accountingoperation.mapper.RefundMapper;
import cn.caijiajia.accountingoperation.mapper.TChargeOffDetailMapper;
import cn.caijiajia.accountingoperation.mapper.WorkOrderRepayReverseMapper;
import cn.caijiajia.accountingoperation.service.FileUploadService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.accountingoperation.util.DateTransUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

import static cn.caijiajia.accountingoperation.constant.ChargeOffStatusEnum.CHARGE_OFF_SUCCESS;

/**
 * 处理各类工单
 * create date: 2020/12/18
 * @author yuzhimin
 */
@Slf4j
@Component
public class WorkOrderService {

    @Autowired
    Configs configs;

    @Autowired
    RefundMapper refundMapper;

    @Autowired
    OfflineRepayWorkOrderMapper offlineRepayWorkOrderMapper;

    @Autowired
    WorkOrderRepayReverseMapper workOrderRepayReverseMapper;

    @Autowired
    TChargeOffDetailMapper chargeOffDetailMapper;

    @Autowired
    private FileUploadService fileUploadService;

    /**
     * 获取工单任务状态
     * @param workOrderNo
     * @param type
     * @return
     */
    public String getTaskStatus(String workOrderNo, String type) {
        switch (type) {
            case "SYSTEM_OFFLINE_PAY":
            case "OFFLINE_PAY":
                return getOfflineRepayWorkOrderStatus(workOrderNo);
            case "SYSTEM_REFUND":
                return getSingleRefundWorkOrderStatus(workOrderNo);
            case "REPAY_REVERSE":
                return getRepayReverseWorkOrderStatus(workOrderNo);
            default:
                JSONObject chargeConfigs = JSONObject.parseObject(configs.getChargeConfigsV2().toString());
                JSONObject jsonObject = chargeConfigs.getJSONObject("CHARGE_OFF_TYPE");
                if (jsonObject.keySet().contains(type)) {
                    return getChargeOffWorkOrderStatus(workOrderNo);
                }
        }
        return "";
    }


    /**
     * 获取线下还款工单状态
     * @param workOrderNo
     * @return
     */
    private String getOfflineRepayWorkOrderStatus(String workOrderNo) {
        OfflineRepayWorkOrder offlineRepayWorkOrder = offlineRepayWorkOrderMapper.selectByWorkOrderNo(workOrderNo);
        if (offlineRepayWorkOrder == null) {
            return null;
        }
        return WorkOrderStatusEnum.valueOf(offlineRepayWorkOrder.getStatus()).getName();
    }

    /**
     * 获取单笔退款工单状态
     * @param workOrderNo
     * @return
     */
    private String getSingleRefundWorkOrderStatus(String workOrderNo) {
        RefundExample example = new RefundExample();
        example.createCriteria().andRefundNoEqualTo(workOrderNo);
        List<Refund> refundList = refundMapper.selectByExample(example);
        return CollectionUtils.isEmpty(refundList) ? ""
                :WorkOrderStatusEnum.valueOf(refundList.get(0).getStatus()).getName();
    }

    private String getChargeOffWorkOrderStatus(String workOrderNo) {
        TChargeOffDetailExample chargeOffDetailExample = new TChargeOffDetailExample();
        chargeOffDetailExample.createCriteria().andWorkNoEqualTo(workOrderNo);
        List<TChargeOffDetail> chargeOffDetailList = chargeOffDetailMapper.selectByExample(chargeOffDetailExample);
        if (CollectionUtils.isEmpty(chargeOffDetailList)) {
            return "";
        }
        try {
           return WorkOrderStatusEnum.valueOf(chargeOffDetailList.get(0).getStatus()).getName();
        } catch ( Exception e) {
            return ChargeOffStatusEnum.valueOf(chargeOffDetailList.get(0).getStatus()).getDesc();
        }
    }

    /**
     * 获取还款重新工单状态
     * @param workOrderNo
     * @return
     */
    private String getRepayReverseWorkOrderStatus(String workOrderNo) {
        WorkOrderRepayReverseExample example = new WorkOrderRepayReverseExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        List<WorkOrderRepayReverse> workOrderRepayReverseList = workOrderRepayReverseMapper.selectByExample(example);
        return CollectionUtils.isEmpty(workOrderRepayReverseList) ? ""
                : WorkOrderStatusEnum.valueOf(workOrderRepayReverseList.get(0).getStatus()).getName();
    }

    public Pair<String, InputStream> getChargeFile(String fileId) {
        try {
            InputStream inputStream = fileUploadService.download(fileId, chargeFolderPath());
            int i = fileId.indexOf("_");
            String fileName = fileId.substring(i++);
            return Pair.of(fileName, inputStream);
        }catch (Exception ex){
            log.warn("getChargeFile error:{}", ex.getMessage());
        }
        return null;
    }

    public List<TemplateFileBo> getFileBo(List<String> fileIds){
        List<TemplateFileBo> fileBos = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(fileIds)){
            for (String fileId : fileIds){
                int i = fileId.indexOf("_");
                String fileName = fileId.substring(i++);
                TemplateFileBo fileBo = TemplateFileBo.builder().fileName(fileName).keyName(fileId).build();
                fileBos.add(fileBo);
            }
        }
        return fileBos;
    }

    public String uploadChargeFile(MultipartFile file){
        String originalFilename = file.getOriginalFilename();
        String timeStr = DateTransUtil.localDateTimeToString(DateTransUtil.dateToLocalDateTime(new Date()), "yyyyMMddhhmmssSSS");
        String fileId = timeStr + "_" + originalFilename;
        fileUploadService.upload(fileId, chargeFolderPath(), file);
        return fileId;
    }

    /**
     * 获取文件路径
     * @return String
     */
    public String chargeFolderPath(){
        Map<String, Object> config = configs.getChargeUpWorkOrderConfig();
        String folderPath = (String) config.get("folderPath");
        Checker.checkArgument(StringUtils.isNotBlank(folderPath), "附件路径未配置，请核对");
        return folderPath;
    }

}
