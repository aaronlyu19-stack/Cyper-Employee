package cn.caijiajia.channelcore.test.service.track;

import cn.caijiajia.applycenter.common.bo.apply.UserBaseInfoBO;
import cn.caijiajia.channelcore.entity.mqdto.UploadTdActionData;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.service.common.track.action.TrackActionUploadService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

/**
 * <p>
 * </p>
 *
 * @author xun.wang
 * @since 2020-11-06 12:05:28
 */
@Ignore
public class TrackActionUploadServiceTest extends PowerMockBaseTest {
    @InjectMocks
    private TrackActionUploadService trackActionUploadService;

    @Mock
    private CjjRabbitTemplate cjjRabbitTemplate;
    @Test
    public void applyCompleteUpload() throws Exception {
        CreditApplyRequest applyInfoBO=new CreditApplyRequest();
        UserBaseInfoBO userBaseInfoBO=new UserBaseInfoBO();
//        when(cjjRabbitTemplate,"convertAndSend",any(),any(),any()).thenReturn(null);
        trackActionUploadService.applyCompleteUpload("","",applyInfoBO);
    }
    @Test
    public void uploadAction() throws Exception {
//        doAnswer(invocation -> {return null; }).when(cjjRabbitTemplate,"convertAndSend",any(),any(),any());
        trackActionUploadService.uploadAction("","", UploadTdActionData.Type.FIRST_LOGIN_COUNTS);
    }
}

