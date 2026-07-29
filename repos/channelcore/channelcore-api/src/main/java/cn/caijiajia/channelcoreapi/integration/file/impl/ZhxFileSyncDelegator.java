package cn.caijiajia.channelcoreapi.integration.file.impl;

import cn.caijiajia.channelcoreapi.common.file.bean.FileInfo;
import cn.caijiajia.channelcoreapi.common.file.bean.FileTypeEnum;
import cn.caijiajia.channelcoreapi.constants.imagedata.ImageType;
import cn.caijiajia.channelcoreapi.convertor.FileMapper;
import cn.caijiajia.channelcoreapi.convertor.ZhxLendApplyMapping;
import cn.caijiajia.channelcoreapi.domain.file.ContractInfoBO;
import cn.caijiajia.channelcoreapi.domain.file.FileInfoBo;
import cn.caijiajia.channelcoreapi.domain.file.FileSyncBO;
import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.integration.BaseZhxDelegator;
import cn.caijiajia.channelcoreapi.integration.file.IFileSyncDelegator;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.tradengine.apply.common.bo.*;
import cn.caijiajia.tradengine.apply.common.req.AuditSyncReq;
import cn.caijiajia.tradengine.apply.common.req.FileSyncReq;
import cn.caijiajia.tradengine.apply.common.resp.AccountSyncResp;
import cn.caijiajia.tradengine.apply.common.resp.ApplyFileResp;
import cn.caijiajia.tradengine.apply.feignclient.TradengineApplyFeignClient;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <pre>
 * 调用ApplyCenter应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/25
 */
@Component
public class ZhxFileSyncDelegator extends BaseZhxDelegator implements IFileSyncDelegator {

    @Autowired
    private TradengineApplyFeignClient tradengineApplyFeignClient;

    @Override
    protected String callError() {
        return CallError.CALL_APPLY_CENTER_ERROR.getMsg();
    }

    @Override
    public FileSyncBO syncFile(FileSyncBO fileSyncBO) {
        FileSyncReq fileSyncReq = FileMapper.INSTANCE.buildApplyFileReq(fileSyncBO);
        FileSyncExtendBo fileSyncExtendBo = new FileSyncExtendBo();
        fileSyncExtendBo.setAssetBank(fileSyncBO.getAssetBank());
        fileSyncExtendBo.setAssetId(fileSyncBO.getAssetId());
        fileSyncReq.setExtendInfo(fileSyncExtendBo);
        ApplyFileResp applyFileResp = tradengineApplyFeignClient.fileSync(fileSyncReq);
        return FileMapper.INSTANCE.toSyncFileResp(applyFileResp);
    }
}
