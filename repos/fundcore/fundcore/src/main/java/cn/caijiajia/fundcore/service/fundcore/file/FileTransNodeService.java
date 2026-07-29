package cn.caijiajia.fundcore.service.fundcore.file;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.FileAnalysisServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.IFileAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.file.split.FileSplitServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.file.split.IFileSplitService;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 解析文件传输节点
 *
 * @Author wangjingyuan
 * @Date 2019-07-16 19:21
 * @Version 1.0
 **/
@Slf4j
@Service
public class FileTransNodeService {

    @Autowired
    private FileAnalysisServiceFactory fileAnalysisServiceFactory;
    @Autowired
    private FileSplitServiceFactory splitServiceFactory;

    private static final int IMAGE_NUM = 3;

    /**
     * 单个解析node
     *
     * @param fileGenType
     * @param item
     * @param bank
     * @return
     */
    public Tuple<FileTransferNode, List<String>> encapNode(FileGenTypeEnum fileGenType, String item, String bank, Map<String, Object> exts) {
        IFileAnalysisService fileAnalysisService = fileAnalysisServiceFactory
                .getSupportService(fileGenType);

        List<String> fileContent = Lists.newArrayList();
        fileContent.add(fileAnalysisService.analysis(bank, item, exts));
        FileTransferNode node = splitServiceFactory.getSupportService(fileGenType)
                .splitToTransferNode(fileContent,null);
        checkImageFileCompleteness(fileGenType, node);
        List<String> targetFileNames = getFileNames(node, fileGenType);
        return new Tuple<>(node, targetFileNames);
    }

    /**
     * 批量解析node
     *
     * @param fileGenType
     * @param items
     * @param bank
     * @return
     */
    public List<FileTransferNode> encapNodes(FileGenTypeEnum fileGenType, List<String> items, String bank) {
        IFileAnalysisService fileAnalysisService = fileAnalysisServiceFactory
                .getSupportService(fileGenType);
        IFileSplitService fileSplitService = splitServiceFactory.getSupportService(fileGenType);
        List<FileTransferNode> nodes = items.parallelStream().map(item -> {
            DbKeyThreadlocalStore.setBankThreadLocal(bank);
            List<String> fileContent = Lists.newArrayList();
            fileContent.add(fileAnalysisService.analysis(bank, item));
            FileTransferNode node = fileSplitService.splitToTransferNode(fileContent, null);
            return node;
        }).collect(Collectors.toList());
        return nodes;
    }

    /**
     * 检查影像资料是否完整
     *
     * @param fileGenType
     * @param node
     */
    private void checkImageFileCompleteness(FileGenTypeEnum fileGenType, FileTransferNode node) {
        int nodeNm = 0;
        while (node != null) {
            ++nodeNm;
            node = node.getNext();
        }
        // 影像资料存在3张
        if (fileGenType == FileGenTypeEnum.IMAGEFILE) {
            if (nodeNm != IMAGE_NUM) {
                throw new CjjClientException(ErrorResponse.FILE_ERR_CODE, "影像资料文件缺失");
            }
        }
        // 活体照片一张
        else if (fileGenType == FileGenTypeEnum.LIVEPHOTO) {
            if (nodeNm != 1) {
                throw new CjjClientException(ErrorResponse.FILE_ERR_CODE, "活体照片文件缺失");
            }
        }
    }

    private List<String> getFileNames(FileTransferNode node, FileGenTypeEnum fileGenType) {
        List<String> filePaths = Lists.newArrayList();
        switch (fileGenType) {
            case IMAGEFILE:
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
            case LIVEPHOTO:
                String livePhotoFilePath1 = (String) node.getExt().get(CommonConstant.LIVE_PHOTO_FILE_PATH);
                if (!Strings.isNullOrEmpty(livePhotoFilePath1)) {
                    filePaths.add(livePhotoFilePath1);
                }
                return filePaths;
            default:
                return filePaths;
        }

    }
}
