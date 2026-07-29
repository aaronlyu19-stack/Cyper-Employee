package cn.caijiajia.accountingoperation.accountAdjust;

import cn.caijiajia.accountingoperation.BaseTestMock;
import cn.caijiajia.accountingoperation.common.bo.CommonGraySwitchConfigBo;
import cn.caijiajia.accountingoperation.common.constants.CommonGrayEnum;
import cn.caijiajia.accountingoperation.common.req.accountadjust.customer.StartWorkOrderReq;
import cn.caijiajia.accountingoperation.common.resp.accountadjust.customer.QueryCustomerOrderInfoResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.domain.AccountAdjustAutoPlan;
import cn.caijiajia.accountingoperation.service.accountadjust.customer.CustomerAccountAdjustService;
import cn.caijiajia.accountingoperation.service.adjust.AccountAdjustAutoPlanService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.hutool.core.util.ReflectUtil;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;

import java.util.List;

import static org.powermock.api.mockito.PowerMockito.doCallRealMethod;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/4/24 17:14
 */
@Slf4j
public class AccountAdjustTest  extends BaseTestMock{

    @Spy
    private AccountAdjustAutoPlanService accountAdjustAutoPlanService;

    @Spy
    private CustomerAccountAdjustService customerAccountAdjustService;


    @Mock
    private Configs configs;

    public static final String PATH = "accountAdjust";

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        configs = Mockito.mock(Configs.class);
        customerAccountAdjustService = Mockito.mock(CustomerAccountAdjustService.class);
        doCallRealMethod().when(customerAccountAdjustService).checkAdjustAmountGraySwitch(Mockito.anyString());
        doCallRealMethod().when(customerAccountAdjustService).getMaxAdjustAmount(Mockito.any(),Mockito.anyString(), Mockito.anyListOf(String.class));
        doCallRealMethod().when(customerAccountAdjustService).checkAdjustAmount(Mockito.any(), Mockito.any());
        ReflectUtil.setFieldValue(customerAccountAdjustService, "configs", configs);


    }


    /**
     * 查询需要处理的数据(d+3,跨月)
     */
    @Test
    @Ignore
    public void selectHandleStatusTest() {
        try {
            List<AccountAdjustAutoPlan> accountAdjustAutoPlans = accountAdjustAutoPlanService.selectHandleStatus(1);
            log.info("accountAdjustAutoPlans:{}", JSON.toJSONString(accountAdjustAutoPlans));
            Checker.checkAndThrowException(CollectionUtils.isEmpty(accountAdjustAutoPlans), "未查询到数据");
        } catch (Exception e) {
            log.info("出现异常", e);
        }
    }


    /**
     * 校验调账最大可调金额 - 开关关闭
     */
    @Test
    public void checkAdjustAmountTest() {
        try {
            CommonGraySwitchConfigBo configBo = new CommonGraySwitchConfigBo();
            configBo.setCommonGrayFlag(CommonGrayEnum.GRAY);
            configBo.setGrayUidPrefixList(Lists.newArrayList("1"));
            Mockito.when(configs.getCheckAdjustAmountGraySwitchConfigBo()).thenReturn(configBo);
            Mockito.when(customerAccountAdjustService.queryCustomerOrderInfo(Mockito.any())).thenReturn(QueryCustomerOrderInfoResp.builder().orderMaxAdjustAmount(100).build());

            String uid = "23456";
            StartWorkOrderReq startWorkOrderReq = StartWorkOrderReq.builder().adjustTotalAmount(1000).build();
            TnqBillRespFeignV2 tnqBillRespFeignV2 = loadTestObj(PATH, "check_adjust_amount.json", TnqBillRespFeignV2.class);
            if (customerAccountAdjustService.checkAdjustAmountGraySwitch(uid)) {
                log.info("重新试算校验调账最大可调金额, uid:{}", uid);
                customerAccountAdjustService.checkAdjustAmount(startWorkOrderReq, tnqBillRespFeignV2);
            }
            log.info("【校验调账最大可调金额 -开关关闭】result:[true]");
        } catch (Exception e) {
            log.info("【校验调账最大可调金额 -开关关闭】result:[false]", e);

        }
    }


    /**
     * 校验调账最大可调金额 - 开关打开 校验通过
     */
    @Test
    public void checkAdjustAmountTest2() {
        try {
            CommonGraySwitchConfigBo configBo = new CommonGraySwitchConfigBo();
            configBo.setCommonGrayFlag(CommonGrayEnum.GRAY);
            configBo.setGrayUidPrefixList(Lists.newArrayList("1"));
            Mockito.when(configs.getCheckAdjustAmountGraySwitchConfigBo()).thenReturn(configBo);
            Mockito.when(customerAccountAdjustService.queryCustomerOrderInfo(Mockito.any())).thenReturn(QueryCustomerOrderInfoResp.builder().orderMaxAdjustAmount(1200).build());

            String uid = "123456";
            StartWorkOrderReq startWorkOrderReq = StartWorkOrderReq.builder().adjustTotalAmount(1000).build();
            TnqBillRespFeignV2 tnqBillRespFeignV2 = loadTestObj(PATH, "check_adjust_amount.json", TnqBillRespFeignV2.class);
            if (customerAccountAdjustService.checkAdjustAmountGraySwitch(uid)) {
                log.info("重新试算校验调账最大可调金额, uid:{}", uid);
                customerAccountAdjustService.checkAdjustAmount(startWorkOrderReq, tnqBillRespFeignV2);
                log.info("【校验调账最大可调金额 - 开关打开 校验通过】result:[true]");

            }
        } catch (Exception e) {
            log.info("【校验调账最大可调金额 - 开关打开 校验通过】result:[false]", e);
        }
    }


    /**
     * 校验调账最大可调金额 - 开关打开 校验不通过
     */
    @Test
    public void checkAdjustAmountTest3() {
        try {
            CommonGraySwitchConfigBo configBo = new CommonGraySwitchConfigBo();
            configBo.setCommonGrayFlag(CommonGrayEnum.GRAY);
            configBo.setGrayUidPrefixList(Lists.newArrayList("1"));
            Mockito.when(configs.getCheckAdjustAmountGraySwitchConfigBo()).thenReturn(configBo);
            Mockito.when(customerAccountAdjustService.queryCustomerOrderInfo(Mockito.any())).thenReturn(QueryCustomerOrderInfoResp.builder().orderMaxAdjustAmount(900).build());

            String uid = "123456";
            StartWorkOrderReq startWorkOrderReq = StartWorkOrderReq.builder().adjustTotalAmount(1000).build();
            TnqBillRespFeignV2 tnqBillRespFeignV2 = loadTestObj(PATH, "check_adjust_amount.json", TnqBillRespFeignV2.class);
            if (customerAccountAdjustService.checkAdjustAmountGraySwitch(uid)) {
                log.info("重新试算校验调账最大可调金额, uid:{}", uid);
                customerAccountAdjustService.checkAdjustAmount(startWorkOrderReq, tnqBillRespFeignV2);
            }
            log.info("【校验调账最大可调金额 - 开关打开 校验不通过】result:[false]");
        } catch (Exception e) {
            log.info("【校验调账最大可调金额 - 开关打开 校验不通过】result:[true]", e);
        }
    }
}