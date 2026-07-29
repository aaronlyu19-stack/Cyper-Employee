package cn.caijiajia.fundcore.service.pipeline.v2.esign.second.zjrcbank;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.service.collectfile.CollectionFileBuilderService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.substitutor.DateFormatUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.PropertyPlaceholderHelper;

import java.util.*;

/**
 * @author liuhai
 * @Date : 2023/4/10
 */
@Slf4j
@Service
public class zjrcWtdbUploadProcess extends AutoNameProcess<LendTransBo> {
    private final PropertyPlaceholderHelper helper = new PropertyPlaceholderHelper("${", "}");

    @Autowired
    private FileGwTransferAdapter fileGwTransferAdapter;
    @Autowired
    private Configs configs;
    @Autowired
    private ObtainDataFlowService obtainDataFlowService;
    @Autowired
    private CollectionFileBuilderService collectionFileBuilderService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        try {
            List<SubFileTransferReq> builder = Lists.newArrayList();
            JSONObject jsonObject = obtainDataFlowService.obtainDate(lendTransBo.getBank(), ObtainTypeEnum.COLLECTION_FILE_UPLOAD, lendTransBo);
            collectionFileBuilderService.builderV2(lendTransBo, jsonObject, builder);
            Map<String, Object> extFiledMap = new HashMap<>();
            String fileName = String.format(jsonObject.getString("fileName"), lendTransBo.getLendProcess().getApplyNo());
            String interfaceId = configs.getLendFileTranserConfig().get(lendTransBo.getBank());
            Properties props = new Properties();
            if (StringUtils.isNotBlank(lendTransBo.getLendForm().getIdNo())) {
                props.setProperty("idNo", lendTransBo.getLendForm().getIdNo());
            }
            if (lendTransBo.getLendProcess() != null && lendTransBo.getLendProcess().getLendResult() != null &&
                    lendTransBo.getLendProcess().getLendResult().getActualLendDt() != null) {
                props.setProperty("actualLendDt", DateFormatUtil.formatYMDHmsDateTime(lendTransBo.getLendProcess().getLendResult().getActualLendDt()));
            } else {
                props.setProperty("actualLendDt", DateFormatUtil.formatYMDHmsDateTime(new Date()));
            }

            if (StringUtils.isNotBlank(lendTransBo.getLendForm().getStageOrderNo())) {
                props.setProperty("stageOrder", lendTransBo.getLendForm().getStageOrderNo());
            }
            extFiledMap.put("fileName", helper.replacePlaceholders(fileName, props));

            //紫金增加扩展选项
            extFiledMap.put("zipName", String.format(jsonObject.getString("fileName"), lendTransBo.getLendProcess().getApplyNo()));
//            extFiledMap.put("applyDate", DateUtils.dateToString(lendTransBo.getLendProcess().getLendApplyTime(), DateStyle.YYYY_MM_DD));
            extFiledMap.put("applyDate", lendTransBo.getDataJson().getString("zjrcApplyDate"));
            extFiledMap.put("applyNo", lendTransBo.getLendProcess().getApplyNo());
            extFiledMap.put("updateType", "policy");
            FileGwTransferResp fileGwTransferResp = fileGwTransferAdapter.transfer(FileGwTransferReq.builder().extField(extFiledMap).bizSerial(UUID.randomUUID().toString()).interfaceId(interfaceId).subFileTransferReqs(builder).build());
            if (fileGwTransferResp != null
                    && fileGwTransferResp.isAccept()
                    && "2000".equals(fileGwTransferResp.getCode())) {
                return createSuccessProcessResult();
            }
            return createPausedProcessResult("紫金担保文件上传失败");
        } catch (Exception e) {
            return createPausedProcessResult("紫金担保文件上传异常" + e);
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
