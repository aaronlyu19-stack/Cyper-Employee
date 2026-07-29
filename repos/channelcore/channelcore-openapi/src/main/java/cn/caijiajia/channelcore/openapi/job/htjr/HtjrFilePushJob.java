package cn.caijiajia.channelcore.openapi.job.htjr;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.job.BaseFilePushJob;
import cn.caijiajia.channelcore.openapi.service.BaseFilePushService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * HTJR对账文件推送作业
 */
@JobInfo
@Slf4j
public class HtjrFilePushJob extends BaseFilePushJob {

    @Autowired
    private BaseFilePushService baseFilePushService;

    /**
     * 实现文件推送功能。
     * 调用基础文件推送服务，向指定路由名称发送文件，文件名基于批次号和日期生成。
     * 此方法旨在处理特定路由下的文件推送逻辑，通过对批次号进行日期运算来生成目标文件名。
     *
     * @param batchNo 批次号，用于生成文件名的一部分。
     * @param fileType 文件类型，用于指定推送的文件类型。
     * @throws Exception 如果文件推送过程中发生错误，抛出异常。
     */
    @Override
    public void filePush(String batchNo, String fileType) throws Exception {
        // 调用基础文件推送服务，指定路由名称和生成的文件名，以及文件类型
        baseFilePushService.filePush(SystemConstant.HTJR_ROUTENAME, DateUtil.getDateAddN(batchNo, 1), fileType);
    }
}
