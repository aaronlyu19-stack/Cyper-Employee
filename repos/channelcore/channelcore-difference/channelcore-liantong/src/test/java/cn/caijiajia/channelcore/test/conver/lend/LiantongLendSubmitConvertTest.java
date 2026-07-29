package cn.caijiajia.channelcore.test.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.liantong.conver.lend.LiantongLendSubmitConvert;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.LiantongOutDTO;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.lend.LiantongLendSubmitResponse;
import cn.caijiajia.channelcore.difference.liantong.enums.RespLiantongSysCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class LiantongLendSubmitConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private LiantongLendSubmitConvert liantongLendSubmitConvert;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;


    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        LendOrder lendOrder =new LendOrder();
        lendOrder.setLoanStatus("PROCESSING");
        when(userApplyWrapMapper, "getUserApplyBySerial", any(), any()).thenReturn(new UserApply());
        when(configsUtil, "getChannelParam", any()).thenReturn(new JSONObject() {
        });
        when(userApplyLogWrapMapper, "getUserApplyLogBySerialAndChannelLatest", any(),any()).thenReturn(new UserApplyLog() {
        });
        liantongLendSubmitConvert.convertorToRequest(JSONObject.parseObject("{\"debitCardInfo\":{\"bankCode\":\"PSBC\",\"bankCard\":\"6217***39\",\"bankMobile\":\"1850***35\",\"bankName\":\"邮储银行\"},\"relationNo\":\"\",\"otherCreditInfo\":{\"bigdata\":{\"epay_tag_1\":\"0\",\"epay_tag_10\":\"3\",\"epay_tag_11\":\"-90\",\"epay_tag_12\":\"-90\",\"epay_tag_13\":\"0\",\"epay_tag_14\":\"0\",\"epay_tag_15\":\"-90\",\"epay_tag_16\":\"3\",\"epay_tag_17\":\"-90\",\"epay_tag_18\":\"-90\",\"epay_tag_19\":\"-90\",\"epay_tag_2\":\"2\",\"epay_tag_20\":\"-90\",\"epay_tag_3\":\"0\",\"epay_tag_4\":\"0\",\"epay_tag_5\":\"0\",\"epay_tag_6\":\"0\",\"epay_tag_7\":\"0\",\"epay_tag_8\":\"0\",\"epay_tag_9\":\"3\"},\"person\":[{\"person_mobile\":\"1583***03\",\"person_name\":\"陈桂真\",\"person_relation\":\"00\"},{\"person_mobile\":\"1818***43\",\"person_name\":\"高清\",\"person_relation\":\"04\"}],\"deviceInfo\":{\"meid\":\"\",\"faceCompany\":\"anicert\",\"manufacturers\":\"vivo\",\"idfa\":\"\",\"ip\":\"111.48.114.134\",\"latitude\":\"\",\"mobileType\":\"V1818A\",\"accuracy\":\"\",\"uuid\":\"\",\"mac\":\"\",\"appChannel\":\"2\",\"locationSytesmType\":\"gcj02\",\"deviceversion\":\"8.1.0\",\"phoneBook\":\"\",\"systemType\":\"android\",\"imei\":\"861448045051553\",\"idfv\":\"\",\"networkType\":\"\",\"androidId\":\"\",\"longitude\":\"\"},\"ocr\":{\"certBackImage\":\"6a99eb9c-0d0a-4d47-9aa9-5b0220e30e7b\",\"certFrontImage\":\"09dfe287-9e33-4ef8-8401-b6cd68ffb426\",\"ocrAddress\":\"河南省鹿邑县杨湖口镇邬庄行政村邬庄\",\"ocrCertNo\":\"4127***97X\",\"ocrGender\":\"男\",\"ocrIssuedBy\":\"鹿邑县公安局\",\"ocrName\":\"楚亚鹏\",\"ocrNation\":\"汉\",\"ocrValidDate\":\"20210609-20310609\"}},\"totalInstallmentNo\":\"3\",\"loanNo\":\"26737220512183615268\",\"faceReconImage\":\"472d09b5-2e05-44a4-81cd-9ce4b011eabd\",\"channel\":\"\",\"mobile\":\"1850***35\",\"loanAmount\":\"500\",\"faceReconNo\":\"101\",\"repayWay\":\"20\",\"fundCode\":\"35\",\"vouchersId\":\"\",\"loanMode\":\"1\",\"loanDate\":\"20220512\",\"loanPurpose\":\"1\",\"creditNo\":\"2022021072709960\",\"triaNo\":\"\"} "));
        LiantongLendSubmitResponse lendSubmitResponse=new LiantongLendSubmitResponse();
        liantongLendSubmitConvert.convertToDto(lendSubmitResponse);

        //公共异常处理
        ServiceException serviceException=new ServiceException();
        serviceException.setErrorCode("aaa");
        liantongLendSubmitConvert.exceptionConvert(serviceException);
        liantongLendSubmitConvert.exceptionConvert(new BizException());
        liantongLendSubmitConvert.exceptionConvert(new TerminationException(LiantongOutDTO.builder()
                .code(RespLiantongSysCode.FAIL.getCode())
                .msg("error")
                .build()));

    }


}
