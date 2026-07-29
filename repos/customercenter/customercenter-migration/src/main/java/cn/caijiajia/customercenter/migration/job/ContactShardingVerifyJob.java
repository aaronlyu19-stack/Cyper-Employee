package cn.caijiajia.customercenter.migration.job;

import cn.caijiajia.customercenter.customer.po.CustomerContactCollection;
import cn.caijiajia.customercenter.customer.repository.CustomerContactCollectionRepo;
import cn.caijiajia.framework.util.EnvUtil;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 号码服务分表验证job
 *
 * @author 黄士民
 * @date 2024/8/12 14:12
 */
@Slf4j
@JobInfo
public class ContactShardingVerifyJob extends JobExecutor {

    @Autowired
    private CustomerContactCollectionRepo customerContactCollectionRepo;

    private static final String CONTACT_COLLECTION = "contact_collection_%s";
    private static final int CONTACT_COLLECTION_NUM = 16;

    @Override
    public JobResult execute(String externalData) {
        List<String> contactShardingUid = Arrays.stream(externalData.split(",")).collect(Collectors.toList());
        for (String uid : contactShardingUid) {
            int index = getIndex(EnvUtil.isProd() ? CONTACT_COLLECTION_NUM : 2, uid);
            String tableName = String.format(CONTACT_COLLECTION, index);
            CustomerContactCollection contactByUidAndCustomer = customerContactCollectionRepo.findContactByUid(uid);
            log.info("查询号码服务，uid:{},从表:{},获取到的数据为:{}", uid, tableName, JSONObject.toJSONString(contactByUidAndCustomer));
        }
        return JobResult.success();
    }


    public int getIndex(int length, String value) {
        int h;
        if (value == null) {
            return 0;
        } else {
            h = value.hashCode();
            int hash = h ^ (h >>> 16);
            return (length - 1) & hash;
        }
    }
}
