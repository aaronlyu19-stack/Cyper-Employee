package cn.caijiajia.fundcore.job.esign.lanzhoubank;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.LanZhouEsginService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * @author liuhai
 * @Date : 2023/3/7
 */
@JobInfo(jobName = "lanZhouBankEsignRechargeJob")
public class LanZhouBankEsignRechargeJob extends FundcoreJobExecutor {
    @Autowired
    private LanZhouEsginService lanZhouEsginService;

    //1。获取上一天放款成功的数据
    //2。从协议表里拿到对应生成的放款协议路径
    //3。调用资方协议签章接口，在fundgw处理将路径下文件转换为文件流，请求资方，返回的签章文件流，再生成对应文件在recharge下面
    //4。这里返回的文件流生成的文件再传到资方sftp对应路径下面
    @Override
    public void executeInternal(String json) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.LANZHOUBANK.name());
        LanZhouRechargeDto lanZhouRechargeDto = JSONObject.parseObject(json, LanZhouRechargeDto.class);
        Date generateDate ;
        if (lanZhouRechargeDto == null) {
            generateDate = DateTime.now().withTimeAtStartOfDay().toDate();
            lanZhouEsginService.rechargeEsgin(generateDate, null);
        } else if (null != lanZhouRechargeDto.getDate()) {
            generateDate = DateUtils.stringToDate(lanZhouRechargeDto.getDate(), DateStyle.YYYYMMDD);
            lanZhouEsginService.rechargeEsgin(generateDate, null);
        } else if (CollectionUtils.isNotEmpty(lanZhouRechargeDto.getOrders())) {
            lanZhouEsginService.rechargeEsgin(null, lanZhouRechargeDto.getOrders());
        }
    }
}
