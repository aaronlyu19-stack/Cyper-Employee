package cn.caijiajia.fundcore.service.fundcore.upload.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.fundcore.bo.common.SrcbUploadFileResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
import cn.caijiajia.fundcore.service.standard.infoupload.build.FundStandardFileGwTransferReqBuilder;
import cn.hutool.core.map.MapUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;

/**
 * @author machi
 */
@Slf4j
@Service
public class SftpFileTransferServie {

    @Autowired
    private FundStandardFileGwTransferReqBuilder transferReqBuilder;
    @Autowired
    private FileGwTransferAdapter fileGwTransferAdapter;

    public SrcbUploadFileResult upload(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {

        Map<String, Object> facts = context.getFacts();
        if (MapUtil.isEmpty(facts)){
            facts = MapUtil.newHashMap();
        }
        facts.put(DecisionInputConstant.ID_IMAGE_NEED_FOR_UPLOAD, Boolean.TRUE);

        List<FileGwTransferReq> fileGwTransferReq = transferReqBuilder.buildFileTransferReq(lendTransBo, facts);

        if (CollectionUtils.isEmpty(fileGwTransferReq)) {
            return null;
        }

        for (FileGwTransferReq req : fileGwTransferReq) {
            FileGwTransferResp fileGwTransferResp = fileGwTransferAdapter.transfer(req);
            if (fileGwTransferResp != null
                    && fileGwTransferResp.isAccept()
                    && "2000".equals(fileGwTransferResp.getCode())) {
                return SrcbUploadFileResult.builder()
                        .status(StatusEnum.SUCCESS)
                        .build();
            }
        }
        return null;
    }
}
