package cn.caijiajia.payment.service.manage;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.req.JointMerchPayConfigInfo;
import cn.caijiajia.payment.domain.bo.manage.mgr.BizCodeBo;
import cn.caijiajia.payment.service.manage.impl.BizCodeConfigServiceImpl;
import com.google.common.collect.Lists;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
public class BizCodeConfigServiceImplTest {

    private final BizCodeConfigServiceImpl service = new BizCodeConfigServiceImpl();

    @Test
    public void checkJointMerchPayConfigFunction_WhenNotJointMerch_ShouldNotThrowException() {
        // Arrange
        List<BizCodeBo.PayChannel> payChannelList = new ArrayList<>();
        BizCodeBo.PayChannel channel = new BizCodeBo.PayChannel();
        channel.setJointMerch(false);
        payChannelList.add(channel);

        // Act & Assert
        assertDoesNotThrow(() -> service.checkJointMerchPayConfigFunction(payChannelList));
    }

    @Test
    public void checkJointMerchPayConfigFunction_WhenJointMerchWithNullShareMerchInfos_ShouldThrowException() {
        // Arrange
        List<BizCodeBo.PayChannel> payChannelList = new ArrayList<>();
        BizCodeBo.PayChannel channel = new BizCodeBo.PayChannel();
        channel.setJointMerch(true);
        channel.setShareMerchInfos(null);
        payChannelList.add(channel);

        // Act & Assert
        Exception exception = assertThrows(RuntimeException.class,
                () -> service.checkJointMerchPayConfigFunction(payChannelList));
        assertEquals(ErrorRspCodeEnum.BIZCODE_ADD_ERROR.getCode(), ((CjjClientException) exception).getCode());
    }

    @Test
    public void checkJointMerchPayConfigFunction_WhenJointMerchWithEmptyShareMerchInfos_ShouldThrowException() {
        // Arrange
        List<BizCodeBo.PayChannel> payChannelList = new ArrayList<>();
        BizCodeBo.PayChannel channel = new BizCodeBo.PayChannel();
        channel.setJointMerch(true);
        BizCodeBo.ShareMerchInfos shareMerchInfos = new BizCodeBo.ShareMerchInfos();
        shareMerchInfos.setJointMerchPayConfigInfoList(new ArrayList<>());
        channel.setShareMerchInfos(shareMerchInfos);
        payChannelList.add(channel);

        // Act & Assert
        Exception exception = assertThrows(RuntimeException.class,
                () -> service.checkJointMerchPayConfigFunction(payChannelList));
        assertEquals(ErrorRspCodeEnum.BIZCODE_ADD_ERROR.getCode(), ((CjjClientException) exception).getCode());
    }

    @Test
    public void checkJointMerchPayConfigFunction_WhenJointMerchWithValidShareMerchInfos_ShouldNotThrowException() {
        // Arrange
        List<BizCodeBo.PayChannel> payChannelList = new ArrayList<>();
        BizCodeBo.PayChannel channel = new BizCodeBo.PayChannel();
        channel.setJointMerch(true);
        BizCodeBo.ShareMerchInfos shareMerchInfos = new BizCodeBo.ShareMerchInfos();
        List<JointMerchPayConfigInfo> configList = new ArrayList<>();
        configList.add(new JointMerchPayConfigInfo());
        shareMerchInfos.setJointMerchPayConfigInfoList(configList);
        channel.setShareMerchInfos(shareMerchInfos);
        payChannelList.add(channel);

        // Act & Assert
        assertDoesNotThrow(() -> service.checkJointMerchPayConfigFunction(payChannelList));
    }

    @Test
    public void checkJointMerchPayConfigFunction_WhenMultipleChannelsWithMixedConditions_ShouldHandleCorrectly() {
        // Arrange
        List<BizCodeBo.PayChannel> payChannelList = new ArrayList<>();

        // Valid channel
        BizCodeBo.PayChannel validChannel = new BizCodeBo.PayChannel();
        validChannel.setJointMerch(true);
        BizCodeBo.ShareMerchInfos validShareMerchInfos = new BizCodeBo.ShareMerchInfos();
        validShareMerchInfos.setJointMerchPayConfigInfoList(Lists.newArrayList(new JointMerchPayConfigInfo()));
        validChannel.setShareMerchInfos(validShareMerchInfos);

        // Invalid channel
        BizCodeBo.PayChannel invalidChannel = new BizCodeBo.PayChannel();
        invalidChannel.setJointMerch(true);
        invalidChannel.setShareMerchInfos(null);

        payChannelList.add(validChannel);
        payChannelList.add(invalidChannel);

        // Act & Assert
        Exception exception = assertThrows(RuntimeException.class,
                () -> service.checkJointMerchPayConfigFunction(payChannelList));
        assertEquals(ErrorRspCodeEnum.BIZCODE_ADD_ERROR.getCode(), ((CjjClientException) exception).getCode());
    }
}
