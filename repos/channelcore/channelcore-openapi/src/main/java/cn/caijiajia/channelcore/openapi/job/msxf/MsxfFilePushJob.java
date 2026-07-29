package cn.caijiajia.channelcore.openapi.job.msxf;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchFile;
import cn.caijiajia.channelcore.openapi.job.BaseFilePushJob;
import cn.caijiajia.channelcore.openapi.service.BaseFilePushService;
import cn.caijiajia.channelcore.service.common.batchfile.ITradeBatchFileService;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * 马上消费对账文件推送作业
 * <p>
 * 此类继承自BaseFilePushJob，实现了具体的文件推送逻辑。
 * 利用@Autowired自动注入MsxfFilePushService来处理快手对账文件的推送任务。
 *
 * @author wangtaotao
 * @since 2024/6/3
 */
@JobInfo
@Slf4j
public class MsxfFilePushJob extends BaseFilePushJob {

    @Autowired
    private BaseFilePushService baseFilePushService;

    @Autowired
    private ITradeBatchFileService tradeBatchFileServiceImpl;

    @Override
    public void filePush(String batchNo, String fileType) throws Exception {
        if("okFile".equals(fileType) ){
            List<TradeBatchFile> tradeBatchFiles = tradeBatchFileServiceImpl.findAllByChannelAndBatchNo(SystemConstant.MSXJ_ROUTENAME, batchNo);
            if(tradeBatchFiles.size() >= 5){
                baseFilePushService.filePush(SystemConstant.MSXJ_ROUTENAME, batchNo, fileType);
            }
        }else{
            baseFilePushService.filePush(SystemConstant.MSXJ_ROUTENAME, batchNo, fileType);
        }
    }
}
