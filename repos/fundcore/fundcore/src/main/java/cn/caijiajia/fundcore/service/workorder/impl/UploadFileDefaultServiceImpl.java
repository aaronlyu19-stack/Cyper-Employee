package cn.caijiajia.fundcore.service.workorder.impl;

import cn.caijiajia.fundcore.bo.workorder.HandleResultReq;
import cn.caijiajia.fundcore.bo.workorder.UploadFileGwResp;
import cn.caijiajia.fundcore.service.workorder.IWorkOrderUploadFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class UploadFileDefaultServiceImpl implements IWorkOrderUploadFileService {

    @Override
    public UploadFileGwResp uploadFile(String channel, String channelWorkOrderNo, List<HandleResultReq.FileInfo> files) {
        return null;
    }
}
