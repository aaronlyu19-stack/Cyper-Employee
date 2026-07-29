package cn.caijiajia.fundcore.service.fundcore.file.split.impl;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.file.split.IFileSplitService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp.ImageInfoResp;
import cn.caijiajia.fundcore.util.UuidUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.toList;

/**
 * 影像资料拆分
 *
 * @Author wangjingyuan
 * @Date 2019-06-22 15:39
 * @Version 1.0
 **/
@Slf4j
@Service
@FileGenType(value = FileGenTypeEnum.LIVEPHOTO)
public class LivePhotoSplitService implements IFileSplitService {

    private static final String U_ID_LIVEPHOTO = "u.%s.livephoto";

    /**
     * 将影像资料拆分成传输点
     *
     * @param fileContents
     * @return
     */
    @Override
    public FileTransferNode splitToTransferNode(List<String> fileContents, LendForm lendForm) {
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        List<FileTransferNode> transferNodes = fileContents.stream().map(fileContent -> JSONObject.parseObject(fileContent, ImageInfoResp.class)).flatMap(
                imageInfo -> {
                    List<FileTransferNode> nodes = Lists.newArrayList();
                    // 活体资料
                    List<String> livePhotos = imageInfo.getLivePhotos();
                    if (livePhotos != null && livePhotos.size() > 0) {
                        Map<String, Object> extsLive = Maps.newHashMap();
                        extsLive.put("fileNo", imageInfo.getApplyNo());
                        // 添加扩展项，用于filegw
                        if (imageInfo.getLivePhotosExt() != null) {
                            extsLive.putAll(imageInfo.getLivePhotosExt());
                        }
                        FileTransferNode livePhotoNode = FileTransferNode.builder()
                                .interfaceId(String.format(U_ID_LIVEPHOTO, bank.toLowerCase()))
                                .bizSerial(UuidUtils.getUuid())
                                .fileName(livePhotos.get(0))
                                .ext(extsLive)
                                .build();
                        nodes.add(livePhotoNode);
                    }
                    return nodes.stream();
                })
                .collect(toList());

        FileTransferNode finalNode = null;
        FileTransferNode curNode = null;
        for (FileTransferNode node : transferNodes) {
            if (finalNode == null) {
                finalNode = node;
            } else {
                curNode.setNext(node);
            }
            curNode = node;
        }

        return finalNode;
    }

}
