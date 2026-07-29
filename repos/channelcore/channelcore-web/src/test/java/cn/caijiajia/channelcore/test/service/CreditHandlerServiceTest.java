package cn.caijiajia.channelcore.test.service;

import cn.caijiajia.channelcore.difference.defaults.handle.credit.CreditApplyHandlerService;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.test.BaseSpringTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Ignore;
import org.springframework.beans.factory.annotation.Autowired;

@Ignore
public class CreditHandlerServiceTest extends BaseSpringTest {
  @Autowired
  private CreditApplyHandlerService creditApplyHandlerService;

  //@Test
  public void testHandle(){
    HttpReqContextLocal.creation();
    HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, "testChannel");
    creditApplyHandlerService.handle(buildRequest());
  }

  private CreditApplyRequest buildRequest(){
    String str = "{\"applyNo\":\"htjr202407250913021\",\"channel\":\"HTJR\",\"channelParams\":{\"api_appen_audit_apply_ip_info_mark\":1,\"api_append_access_outs\":{\"idt_cty\":\"杭州\",\"if_strategyError_flg\":\"0\",\"bizType\":\"API_ADMIT_APPLY_AUDIT\",\"add_code\":\"API0001\",\"channel\":\"HTJR\",\"if_blk\":\"0\",\"if_lgt_ent_flg\":\"0\",\"reqSerialNo\":\"84621f6c-b18c-48c9-b1e2-4b9f5b73d108\",\"idt_prv\":\"浙江\",\"lightList\":[],\"result\":\"SUCCESS\",\"uid\":\"00000000-0000-0000-0000-000000000000\",\"businessNo\":\"cf66ce31-49e7-4875-aa27-0f76f7d787af\",\"bizSerialNo\":\"cf66ce31-49e7-4875-aa27-0f76f7d787af\",\"if_blk_lxr\":\"0\",\"qm_mdl_lvl\":\"5\",\"api_cus_flg\":\"a\",\"if_ent_flg\":\"1\",\"riskAuditRouteBizScene\":\"DF_API_ADMIT_APPLY_AUDIT\",\"mobile\":\"15678908981\",\"mob_cty\":\"杭州\",\"extendInfo\":{},\"if_blc_cod\":\"0\",\"mob_prv\":\"浙江\",\"desc\":\"SUCCESS\"},\"api_appen_audit_nation\":\"汉\"},\"contactInfoBO\":{\"closeMobile\":\"15987765467\",\"closeName\":\"测试\",\"commonMobile\":\"15987765467\",\"commonName\":\"李四\",\"contactRelFst\":\"同事\",\"contactRelSec\":\"其他\"},\"cuid\":\"htjr17091389625\",\"extendData\":{\"originRequest\":{\"method\":\"limit.apply\",\"profile\":\"test\",\"params\":{\"incomeMonth\":\"3001-4000\",\"ocrResult\":{\"ethnic\":\"汉\",\"ocrAddress\":\"青海省海东市化隆回族自治县\",\"gender\":\"女\",\"cardInvalidDate\":\"20300405\",\"ocrIdNo\":\"42010119730822584X\",\"ocrName\":\"潘美欣\",\"cardEffectiveDate\":\"20100405\",\"signOrg\":\"江苏省淮安市\"},\"relationInfos\":[{\"name\":\"测试\",\"mobileNo\":\"15987765467\",\"relation\":\"WORKMATE\"},{\"name\":\"李四\",\"mobileNo\":\"15987765467\",\"relation\":\"SISTER1\"}],\"applyNo\":\"htjr20240725091301\",\"name\":\"潘美欣\",\"mobileNo\":\"15678908981\",\"fileInfos\":[],\"job\":\"2\",\"userId\":\"htjr1709138965\",\"idNo\":\"42010119730822584X\",\"deviceInfo\":{\"os\":\"os\",\"ip\":\"233.46.135.25\",\"latitude\":\"23\",\"Imei\":\"8e27E3DF-dEE8-Ca9d-1Ef7-45Bf578489c3\",\"oaid\":\"2e9FefbA-11FE-7Ca5-c9Ae-Fa33FE81eece\",\"longitude\":\"123\"}}},\"diversionFlag\":false},\"identificationInfoBO\":{\"identificationAddress\":\"青海省海东市化隆回族自治县\",\"identificationNo\":\"42010119720822584X\",\"issueGroup\":\"江苏省淮安市\",\"name\":\"潘美欣\",\"nation\":\"汉\",\"validDate\":\"2010.04.05 - 2030.04.05\"},\"lawId\":\"29ebbaf5-65e3-4a7a-8bff-6ac2082fb674\",\"lbsInfoBO\":{\"ip\":\"233.46.135.25\"},\"uid\":\"750afd5d-9cb7-4c1c-8eb3-00b00f7641d4\",\"userBaseInfoBO\":{\"auditMobile\":\"15678903981\",\"companyName\":\"未知\",\"identificationNo\":\"42019119730822584X\",\"marriageEnum\":\"OTHERS\",\"mobile\":\"15678208981\",\"monthlyIncome\":\"3001-4000\",\"name\":\"潘美欣\",\"sex\":\"女\",\"workType\":\"销售/中介/业务代表/促销\"},\"userId\":\"htjr17091389625\"}";
    return JSONObject.parseObject(str, CreditApplyRequest.class);

  }

}
