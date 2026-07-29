package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.fundcore.infrustracture.mq.consumer.idcard.CommonIdCardPhotoChangeConsumer;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * 用于补传过期的身份证影像件信息
 * Created by huangshimin on 2021-09-10.
 */
@JobInfo
public class RepairUserImageInfoJob extends FundcoreJobExecutor {

    @Autowired
    private CommonIdCardPhotoChangeConsumer commonIdCardPhotoChangeConsumer;
    @Autowired
    private S3FileTransferService s3FileTransferService;

    @Override
    protected void executeInternal(String externalData) {
        List<String> stringList;
        if (externalData.startsWith("orderNos")) {
            String substring = externalData.substring(externalData.indexOf("=") + 1);
            stringList = Splitter.on(",").splitToList(substring);
        } else {
            stringList = s3FileTransferService.downloadList(externalData, "UTF-8");
        }
        stringList.forEach(uid -> {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("uid", uid);
            commonIdCardPhotoChangeConsumer.receiveIdCardPhotoChangeMsg(jsonObject);
        });
    }
}
