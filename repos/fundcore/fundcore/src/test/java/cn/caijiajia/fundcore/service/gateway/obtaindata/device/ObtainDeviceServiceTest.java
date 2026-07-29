package cn.caijiajia.fundcore.service.gateway.obtaindata.device;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.feign.obtiandata.resp.device.DeviceDetailResp;
import cn.caijiajia.fundcore.service.gateway.obtaindata.base.ObtainDataAdaptor;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import junit.framework.TestCase;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

public class ObtainDeviceServiceTest extends BaseMockTest {

    @InjectMocks
    private ObtainDeviceService obtainDeviceService;

    @Mock
    private ObtainDataAdaptor obtainDataAdaptor;


    @Test
    public void testGetDeviceInfo() {
        String key = "r_deviceinfo_r_deviceDetail_API";
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(key, JSONObject.parseObject("{}"));
        when(obtainDataAdaptor.obtainData(eq(key), any())).thenReturn(jsonObject);

        obtainDeviceService.getDeviceInfo(key);

    }

    @Test
    public void testGetUserLatestDeviceInfo() {
        String key = "r_deviceinfo_r_userLatestDevice_API";
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(key, JSONObject.parseObject("{}"));
        when(obtainDataAdaptor.obtainData(eq(key), any())).thenReturn(jsonObject);

        obtainDeviceService.getUserLatestDeviceInfo(key);
    }

    @Test
    public void testGetIndustryPhyCode() {

        String key = "r_personas_r_industryCode";
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(key, JSONObject.parseObject("{}"));
        when(obtainDataAdaptor.obtainData(eq(key), any())).thenReturn(jsonObject);

        obtainDeviceService.getIndustryPhyCode(key);
    }

    @Test
    public void testGetBusinessLicenseInfo() {

        String key = "r_imagedata_r_businessLicenseInfo";
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(key, JSONObject.parseObject("{}"));
        when(obtainDataAdaptor.obtainData(eq(key), any())).thenReturn(jsonObject);

        obtainDeviceService.getBusinessLicenseInfo(key);
    }
}