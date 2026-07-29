package cn.caijiajia.fundcore.consumer;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.AccountFileBo;
import cn.caijiajia.fundcore.infrustracture.mq.consumer.FileConsumer;
import cn.caijiajia.fundcore.service.fundcore.repay.message.BuyBackService;
import cn.caijiajia.fundcore.support.BankSupportCheckService;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Mockito.*;

public class FileConsumerTest extends BaseMockTest {

    @InjectMocks
    private FileConsumer fileConsumer;

    @Mock
    private S3Service s3Service;
    @Mock
    private BankSupportCheckService bankSupportCheckService;
    @Mock
    private DistributedLock distributedLock;
    @Mock
    private BuyBackService buyBackService;

    @Test
    public void testReceiveFileInfo() {
        String message = "{\"bucketName\":\"lattebank-bankgateway-dev\",\"assetLabel\":\"BUYBACK\",\"assetBank\":\"SDICTKTRUST\",\"fileName\":\"sdictktrust/buyback/file/buyback.txt\"}";
        AccountFileBo accountFileBo = JSONObject.parseObject(message, AccountFileBo.class);

        when(bankSupportCheckService.isAppSupportBank(accountFileBo.getAssetBank())).thenReturn(true);
        when(s3Service.doesObjectExist(accountFileBo.getBucketName(), accountFileBo.getFileName())).thenReturn(false);
        when(distributedLock.lock(anyString())).thenReturn(any());
        fileConsumer.receiveFileInfo(message);

        when(s3Service.doesObjectExist(accountFileBo.getBucketName(), accountFileBo.getFileName())).thenReturn(true);
        fileConsumer.receiveFileInfo(message);


        try {
            when(bankSupportCheckService.isAppSupportBank(accountFileBo.getAssetBank())).thenThrow(new Exception());
            fileConsumer.receiveFileInfo(message);
        }catch (Exception e){

        }
    }
}
