package cn.caijiajia.channelcore.components.service.file;

import cn.caijiajia.channelcore.components.base.BaseMockTest;
import cn.caijiajia.channelcore.components.common.ResponseEnum;
import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.domain.contract.ContractRechargeBO;
import cn.caijiajia.channelcore.components.domain.contract.ContractInfoBO;
import cn.caijiajia.channelcore.components.domain.file.FileInfo;
import cn.caijiajia.channelcore.components.domain.file.FileInfoBo;
import cn.caijiajia.channelcore.components.domain.file.FileSyncBO;
import cn.caijiajia.channelcore.components.integration.contract.ContractProxy;
import cn.caijiajia.channelcore.components.service.config.ConfigIntegrationService;
import cn.caijiajia.channelcore.components.service.credit.CreditIntegrationService;
import cn.caijiajia.channelcore.constants.enums.FileHandleStatus;
import cn.caijiajia.channelcore.repository.settlerule.FileSyncRepo;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;

public class CertFileSyncServiceImplTest extends BaseMockTest {

    @InjectMocks
    private CertFileSyncServiceImpl certFileSyncService;

    @Mock
    private FileSyncRepo fileSyncRepo;

    @Mock
    private FileIntegrationService fileIntegrationService;

    @Mock
    private ConfigIntegrationService configIntegrationService;

    @Mock
    private CreditIntegrationService creditIntegrationService;

    @Mock
    private ContractProxy contractProxy;

    @Before
    public void init() {
        super.init();
    }

    @Test
    public void testExecute_Success() {
        FileSyncBO fileSyncBO = buildFileSyncBO();
        ChannelConfigBo channelConfigBo = new ChannelConfigBo();
        channelConfigBo.setChannel("HB");

        List<ContractRechargeBO> contractRechargeBOList = new ArrayList<>();
        ContractRechargeBO contractRechargeBO = new ContractRechargeBO();
        contractRechargeBO.setCode(ResponseEnum.SUCCESS);
        contractRechargeBOList.add(contractRechargeBO);

        when(configIntegrationService.getChannelConfigBo(anyString())).thenReturn(channelConfigBo);
        doNothing().when(creditIntegrationService).enhanceFileSyncBO(any());
        doNothing().when(fileIntegrationService).sftpToOss(anyString(), anyString(), anyString(), anyString(), anyList(), any());
        when(contractProxy.contractRecharge(anyList())).thenReturn(contractRechargeBOList);

        certFileSyncService.execute(fileSyncBO);

        verify(fileSyncRepo, times(1)).updateBySerial(
                fileSyncBO.getId(),
                fileSyncBO.getBizSerialNo(),
                fileSyncBO.getChannel(),
                FileHandleStatus.INIT.name(),
                FileHandleStatus.PROCESSING.name()
        );
        verify(configIntegrationService, times(1)).getChannelConfigBo(fileSyncBO.getChannel());
        verify(creditIntegrationService, times(1)).enhanceFileSyncBO(fileSyncBO);
        verify(fileIntegrationService, times(1)).sftpToOss(
                eq(fileSyncBO.getChannel()),
                eq(fileSyncBO.getUid()),
                eq(fileSyncBO.getOpenId()),
                eq(fileSyncBO.getBizSerialNo()),
                eq(fileSyncBO.getFileInfoList()),
                eq(channelConfigBo)
        );
        verify(contractProxy, times(1)).contractRecharge(anyList());
        verify(fileSyncRepo, times(1)).updateBySerial(
                fileSyncBO.getId(),
                fileSyncBO.getBizSerialNo(),
                fileSyncBO.getChannel(),
                FileHandleStatus.PROCESSING.name(),
                FileHandleStatus.SUCCESS.name()
        );
    }

    @Test
    public void testExecute_ContractRechargeFailure() {
        FileSyncBO fileSyncBO = buildFileSyncBO();
        ChannelConfigBo channelConfigBo = new ChannelConfigBo();
        channelConfigBo.setChannel("HB");

        List<ContractRechargeBO> contractRechargeBOList = new ArrayList<>();
        ContractRechargeBO contractRechargeBO = new ContractRechargeBO();
        contractRechargeBO.setCode(ResponseEnum.CALL_EXTERNAL_ERROR);
        contractRechargeBOList.add(contractRechargeBO);

        when(configIntegrationService.getChannelConfigBo(anyString())).thenReturn(channelConfigBo);
        doNothing().when(creditIntegrationService).enhanceFileSyncBO(any());
        doNothing().when(fileIntegrationService).sftpToOss(anyString(), anyString(), anyString(), anyString(), anyList(), any());
        when(contractProxy.contractRecharge(anyList())).thenReturn(contractRechargeBOList);

        certFileSyncService.execute(fileSyncBO);

        verify(fileSyncRepo, times(1)).updateBySerial(
                fileSyncBO.getId(),
                fileSyncBO.getBizSerialNo(),
                fileSyncBO.getChannel(),
                FileHandleStatus.INIT.name(),
                FileHandleStatus.PROCESSING.name()
        );
        verify(fileSyncRepo, times(1)).updateStatusAndRetryCount(
                fileSyncBO.getId(),
                fileSyncBO.getBizSerialNo(),
                fileSyncBO.getChannel(),
                FileHandleStatus.PROCESSING.name(),
                FileHandleStatus.INIT.name()
        );
        verify(fileSyncRepo, times(0)).updateBySerial(
                anyLong(),
                anyString(),
                anyString(),
                eq(FileHandleStatus.PROCESSING.name()),
                eq(FileHandleStatus.SUCCESS.name())
        );
    }

    @Test
    public void testExecute_Exception() {
        FileSyncBO fileSyncBO = buildFileSyncBO();
        ChannelConfigBo channelConfigBo = new ChannelConfigBo();
        channelConfigBo.setChannel("HB");

        when(configIntegrationService.getChannelConfigBo(anyString())).thenReturn(channelConfigBo);
        doNothing().when(creditIntegrationService).enhanceFileSyncBO(any());
        doThrow(new RuntimeException("Test exception")).when(fileIntegrationService)
                .sftpToOss(anyString(), anyString(), anyString(), anyString(), anyList(), any());

        certFileSyncService.execute(fileSyncBO);

        verify(fileSyncRepo, times(1)).updateBySerial(
                fileSyncBO.getId(),
                fileSyncBO.getBizSerialNo(),
                fileSyncBO.getChannel(),
                FileHandleStatus.INIT.name(),
                FileHandleStatus.PROCESSING.name()
        );
        verify(fileSyncRepo, times(1)).updateStatusAndRetryCount(
                fileSyncBO.getId(),
                fileSyncBO.getBizSerialNo(),
                fileSyncBO.getChannel(),
                FileHandleStatus.PROCESSING.name(),
                FileHandleStatus.INIT.name()
        );
        verify(fileSyncRepo, times(0)).updateBySerial(
                anyLong(),
                anyString(),
                anyString(),
                eq(FileHandleStatus.PROCESSING.name()),
                eq(FileHandleStatus.SUCCESS.name())
        );
    }

    private FileSyncBO buildFileSyncBO() {
        FileSyncBO fileSyncBO = new FileSyncBO();
        fileSyncBO.setId(1L);
        fileSyncBO.setBizSerialNo("test-serial-no");
        fileSyncBO.setChannel("HB");
        fileSyncBO.setUid("test-uid");
        fileSyncBO.setOpenId("test-openid");

        List<FileInfoBo> fileInfoList = new ArrayList<>();
        FileInfoBo fileInfoBo = new FileInfoBo();

        FileInfo fileInfo = new FileInfo();
        fileInfo.setBucketName("test-bucket");
        fileInfo.setFilePath("test/path");
        fileInfo.setFileName("test-file.pdf");
        fileInfoBo.setFileInfo(fileInfo);

        ContractInfoBO contractInfo = new ContractInfoBO();
        contractInfo.setTemplateCode("test-template-code");
        fileInfoBo.setContractInfo(contractInfo);

        fileInfoList.add(fileInfoBo);
        fileSyncBO.setFileInfoList(fileInfoList);

        return fileSyncBO;
    }
}
