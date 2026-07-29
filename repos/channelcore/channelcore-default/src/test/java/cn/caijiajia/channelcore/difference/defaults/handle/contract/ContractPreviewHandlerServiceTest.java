package cn.caijiajia.channelcore.difference.defaults.handle.contract;

import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.ContractPreviewRequest;
import cn.caijiajia.channelcore.service.common.contract.IContractService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.contract.common.resp.ContractTemplateResp;
import com.alibaba.fastjson.JSON;
import junit.framework.TestCase;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @author wuxiaoxing
 * @date 2024/4/7 16:01
 */
@RunWith(PowerMockRunner.class)
public class ContractPreviewHandlerServiceTest extends TestCase {
    @InjectMocks
    private ContractPreviewHandlerService contractPreviewHandlerService;
    @Mock
    private IUserService userService;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private IContractService contractService;

    @Test
    public void handle() {

        Mockito.when(userService.queryByCuidAndChannel(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"channel\":\"DXM\",\"createdAt\":1691147315000,\"cuid\":\"123456654214\",\"defaultLendCard\":\"6222023605477761762\",\"defaultRepayCard\":\"6222023605477761762\",\"id\":6174,\"md5\":\"37fee7c2aed561f22b659a82f47504a6\",\"mobile\":\"13004711513\",\"name\":\"萧翔\",\"uid\":\"485238a2-d9f7-477d-bd08-308fea2251ac\",\"updatedAt\":1701756666000}";
                    return JSON.parseObject(result, UserInfo.class);
                });

        Mockito.when(configsUtil.commonInGray(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(true);

        Mockito.when(contractService.getStaticContractContentV2(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    ContractTemplateResp contractTemplateResp = new ContractTemplateResp();
                    return contractTemplateResp;
                });

        ContractPreviewRequest contractPreviewRequest = new ContractPreviewRequest();
        contractPreviewRequest.setContractId("1111");
        contractPreviewRequest.setCuid("11111");
        contractPreviewHandlerService.handle(contractPreviewRequest);


        Mockito.when(contractService.getStaticContractContent(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    ContractTemplateResp contractTemplateResp = new ContractTemplateResp();
                    return contractTemplateResp;
                });
        Mockito.when(configsUtil.commonInGray(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(false);
        contractPreviewHandlerService.handle(contractPreviewRequest);
    }
}