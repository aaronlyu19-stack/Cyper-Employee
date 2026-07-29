package cn.caijiajia.fundcore.service.fundcore.file.split.impl;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.file.split.IFileSplitService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp.ImageInfoResp;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.UuidUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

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
@FileGenType(value = FileGenTypeEnum.IMAGEFILE)
public class ImageFileSplitService implements IFileSplitService {

    private static final String U_ID_BACK = "u.%s.id.back";
    private static final String U_ID_FRONT = "u.%s.id.front";
    private static final String U_ID_LIVEPHOTO = "u.%s.livephoto";

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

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
                    String idNo = lendForm != null ? Optional.ofNullable(lendForm.getIdNo()).orElse(obtainUserInfoService.getUserInfo(lendForm.getUid()).getIdentificationNo()) : null;
                    // 身份证背面
                    Map<String, Object> exts = Maps.newHashMap();
                    exts.put("fileNo", imageInfo.getApplyNo());
                    exts.put("stageOrderNo", imageInfo.getStageOrderNo());
                    exts.put("idNo", idNo);
                    exts.put("applyNo", imageInfo.getApplyNo());
                    exts.put("time", lendForm != null ? DateUtils.dateToString(lendForm.getCreditTime(), DateStyle.YYYYMMDDHHMMSS) : null);
                    // 身份证背面
                    if (imageInfo.getBizDate() != null) {
                        exts.put("execDt", DateUtils.dateToString(imageInfo.getBizDate(), DateStyle.YYYYMMDD));
                    }
                    // 添加扩展项，用于filegw
                    if (imageInfo.getIdCardBo().getIdCardBackExt() != null) {
                        exts.putAll(imageInfo.getIdCardBo().getIdCardBackExt());
                    }
                    List<FileTransferNode> nodes = Lists.newArrayList();
                    String idCardBack = imageInfo.getIdCardBo().getIdCardBack();
                    FileTransferNode idCardBackNode = FileTransferNode.builder()
                            .interfaceId(String.format(U_ID_BACK, bank.toLowerCase()))
                            .bizSerial(UuidUtils.getUuid())
                            .fileName(idCardBack)
                            .ext(exts)
                            .bank(bank)
                            .uid(lendForm.getUid())
                            .build();
                    nodes.add(idCardBackNode);

                    // 身份证正面
                    Map<String, Object> extsFront = Maps.newHashMap();
                    extsFront.put("fileNo", imageInfo.getApplyNo());
                    extsFront.put("idNo", idNo);
                    extsFront.put("applyNo", imageInfo.getApplyNo());
                    extsFront.put("time", lendForm != null ? DateUtils.dateToString(lendForm.getCreditTime(), DateStyle.YYYYMMDDHHMMSS) : null);
                    if (imageInfo.getBizDate() != null) {
                        extsFront.put("execDt", DateUtils.dateToString(imageInfo.getBizDate(), DateStyle.YYYYMMDD));
                    }
                    // 添加扩展项，用于filegw
                    if (imageInfo.getIdCardBo().getIdCardFrontExt() != null) {
                        extsFront.putAll(imageInfo.getIdCardBo().getIdCardFrontExt());
                    }
                    String idCardFront = imageInfo.getIdCardBo().getIdCardFont();
                    FileTransferNode idCardFrontNode = FileTransferNode.builder()
                            .interfaceId(String.format(U_ID_FRONT, bank.toLowerCase()))
                            .bizSerial(UuidUtils.getUuid())
                            .fileName(idCardFront)
                            .ext(extsFront)
                            .bank(bank)
                            .uid(lendForm.getUid())
                            .build();
                    nodes.add(idCardFrontNode);
                    // 活体资料
                    List<String> livePhotos = imageInfo.getLivePhotos();
                    if (livePhotos != null && livePhotos.size() > 0) {
                        Map<String, Object> extsLive = Maps.newHashMap();
                        extsLive.put("fileNo", imageInfo.getApplyNo());
                        extsLive.put("idNo", idNo);
                        extsLive.put("applyNo", imageInfo.getApplyNo());
                        extsLive.put("time", lendForm != null ? DateUtils.dateToString(lendForm.getCreditTime(), DateStyle.YYYYMMDDHHMMSS) : null);
                        // 添加扩展项，用于filegw
                        if (imageInfo.getLivePhotosExt() != null) {
                            extsLive.putAll(imageInfo.getLivePhotosExt());
                        }
                        if (imageInfo.getBizDate() != null) {
                            extsLive.put("execDt", DateUtils.dateToString(imageInfo.getBizDate(), DateStyle.YYYYMMDD));
                        }
                        FileTransferNode livePhotoNode = FileTransferNode.builder()
                                .interfaceId(String.format(U_ID_LIVEPHOTO, bank.toLowerCase()))
                                .bizSerial(UuidUtils.getUuid())
                                .fileName(livePhotos.get(0))
                                .ext(extsLive)
                                .bank(bank)
                                .uid(lendForm.getUid())
                                .build();
                        nodes.add(livePhotoNode);
                    }
                    return nodes.stream();
                }
        )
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
