package cn.caijiajia.feecalculator.service.repaytrial;

import cn.caijiajia.feecalculator.ApplicationTest;
import cn.sunline.feignclient.model.tnq.ContractInfoFeign;
import cn.sunline.feignclient.model.tnq.TNQContractRespFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.google.common.base.Charsets;
import org.apache.commons.lang3.StringUtils;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = {ApplicationTest.class})
@ActiveProfiles("local")
public class BaseTest {

  protected <T> List<T> loadTestObjArray(String path, String fileName, Class<T> clazz) {
    try {
      return JSON.parseArray(loadTestStr(path,fileName), clazz);
    } catch (Exception ex) {
      throw new RuntimeException(ex);
    }
  }


  protected <T> T loadTestObj(String path, String fileName, Class<T> clazz) {
    try {
      return JSON.parseObject(loadTestStr(path,fileName), clazz);
    } catch (Exception ex) {
      throw new RuntimeException(ex);
    }
  }

  protected String loadTestStr(String path, String fileName) {
    try {
      ClassLoader classLoader = this.getClass().getClassLoader();
      InputStream resource = StringUtils.isBlank(path) ? classLoader.getResourceAsStream(fileName) :
          classLoader.getResourceAsStream(path + File.separator + fileName);
      byte[] data = new byte[resource.available()];
      resource.read(data);
      String json = StringUtils.toEncodedString(data, Charsets.UTF_8);
      resource.close();
      return json;
    } catch (Exception ex) {
      throw new RuntimeException(ex);
    }
  }

  protected TnqBillRespFeignV2 covertContract2Bill(TNQContractRespFeign data) {
    TnqBillRespFeignV2 tnqBillRespFeignV2 = new TnqBillRespFeignV2();
    List<LoanInfoNewItemFeignV2> loanList = new ArrayList<>();
    for(ContractInfoFeign contract : data.getContrList()) {
      String contractStr = JSON.toJSONString(contract.getLoanList());
      List<LoanInfoNewItemFeignV2> bills = JSONArray.parseArray(contractStr, LoanInfoNewItemFeignV2.class);
      bills.forEach(bill -> bill.setUid(contract.getUid()));
      loanList.addAll(bills);
    }
    tnqBillRespFeignV2.setLoanList(loanList);
    return tnqBillRespFeignV2;
  }

}
