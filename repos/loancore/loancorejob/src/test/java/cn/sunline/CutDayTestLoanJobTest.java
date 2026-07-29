package cn.sunline;

import cn.sunline.batch.exectorJob.CutDayTestBo;
import cn.sunline.batch.exectorJob.CutDayTestJob;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.lang.time.DateUtils;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;

import java.util.Date;

@Profile("local")
public class CutDayTestLoanJobTest extends BaseTest{

  @Autowired
  private CutDayTestJob cutDayTestLoanJob;

  @Test
  public void execute(){
    CutDayTestBo testBo = new CutDayTestBo();
    testBo.setDay(new Date());
    testBo.setUids(Lists.newArrayList("cyy000055"));
//    testBo.setLoanIds(Lists.newArrayList(53877730L));
    cutDayTestLoanJob.execute(JSONObject.toJSONString(testBo));
  }
}
