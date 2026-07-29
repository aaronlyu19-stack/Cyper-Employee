package cn.caijiajia.fundcore.service.pipeline.v2.file;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.common.SyncFlowConfig;
import cn.caijiajia.fundcore.bo.trans.ISyncTransferFlowBo;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.BizStageEnum;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.ConfigUtils;
import cn.caijiajia.fundcore.service.fundcore.file.FileTransNodeService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.FileTransferNodeUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.toList;

/**
 * 同步文件传输Process
 *
 * @Author wangjingyuan
 * @Date 2019-07-17 10:43
 * @Version 1.0
 **/
@Slf4j
public class SyncTransferFlowProcess extends AutoNameProcess<ISyncTransferFlowBo> {

    private static final String FILE_TRANSFER_FLOW_KEY = "file_transfer";
    @Autowired
    private FileTransNodeService fileTransNodeService;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private ConfigUtils configUtils;

    /**
     * 执行同步文件上传
     *
     * @param context
     * @param transferFlowBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<ISyncTransferFlowBo> context, ISyncTransferFlowBo transferFlowBo) {
        try {
            log.info("同步文件传输开始：{}", JSONObject.toJSONString(transferFlowBo));

            String bank = transferFlowBo.getBank();
            // 未设置决策流ID则创建传输流
            // 解析文件传输节点
            String rawContent = transferFlowBo.getRawContent();
            BizStageEnum curStage = transferFlowBo.getCurStage();
            SyncFlowConfig config = configUtils.getSyncFlowConfig(bank, curStage);
            if (config == null) {
                log.info("资方{}无同步上传配置", bank);
                return next();
            }

            String bizSerial = sequenceUtil.getSeqNo(bank, BizSupportEnum.FILE_TRANSFER);
            Map<String, Object> exts = Maps.newHashMap();
            exts.put(CommonConstant.FILE_TRANSFER_SERIAL, bizSerial);
            // 获取上传类型
            List<FileGenTypeEnum> fileGenTypes = config.getConfig().getTransferType();
            List<Tuple<FileTransferNode, List<String>>> nodes = fileGenTypes.parallelStream()
                    .map(fileGenType -> fileTransNodeService.encapNode(fileGenType, rawContent, transferFlowBo.getBank(), exts))
                    .collect(toList());
            // 展开节点
            FileTransferNode headNode = FileTransferNodeUtils.joinNodes(nodes.stream().map(node -> node.getLeft()).collect(toList()));
            // 保存传输的文件路径列表
            List<String> filePaths = nodes.stream().map(node -> node.getRight()).flatMap(List::stream).collect(toList());
            transferFlowBo.setContractNames(filePaths);

            // 创建文件传输决策流
            FileTransferBo bo = FileTransferBo.builder().bank(bank).first(headNode).build();
            bizFlowFactory.runBizFlow(bank, FILE_TRANSFER_FLOW_KEY, bizSerial, Maps.newHashMap(), bo);
            // 保存决策流ID
            transferFlowBo.setFlowSerial(bizSerial);
            // 保存传输请求ID(复用bizFlow的值)
            transferFlowBo.setTransferSeq(bizSerial);
            // 暂时写死，以后再根据资方决定如何处理
            String contractType = null;
            switch (transferFlowBo.getCurStage()) {
                case PRECREDIT:
                    contractType = "01";
                    break;
                case PRELEND:
                    contractType = "02";
                    break;
                default:
            }
            transferFlowBo.setContractType(contractType);
            return next();
        } catch (Exception e) {
            log.warn("文件传输失败", e);
            return pause("文件传输失败");
        }
    }

    /**
     * 仅实现影像资料，其他的暂不考虑
     *
     * @param node
     * @return
     */
    private List<String> getFileNames(FileTransferNode node) {
        List<String> filePaths = Lists.newArrayList();
        String frontFilePath = (String) node.getExt().get(CommonConstant.ID_CARD_FRONT_FILE_PATH);
        String backFilePath = (String) node.getExt().get(CommonConstant.ID_CARD_BACK_FILE_PATH);
        String livePhotoFilePath = (String) node.getExt().get(CommonConstant.LIVE_PHOTO_FILE_PATH);
        if (!Strings.isNullOrEmpty(frontFilePath)) {
            filePaths.add(frontFilePath);
        }
        if (!Strings.isNullOrEmpty(backFilePath)) {
            filePaths.add(backFilePath);
        }
        if (!Strings.isNullOrEmpty(livePhotoFilePath)) {
            filePaths.add(livePhotoFilePath);
        }
        return filePaths;
    }
}
